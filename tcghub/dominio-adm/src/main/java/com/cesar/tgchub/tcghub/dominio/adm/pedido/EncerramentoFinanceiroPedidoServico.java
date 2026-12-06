package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.time.Clock;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.carteira.CarteiraVendedorServico;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IEventoPedidoAdmRegistro;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoAdmRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoLojaConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoLojaSincronizacao;
import com.cesar.tgchub.tcghub.dominio.adm.produto.MovimentacaoEstoqueServico;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/**
 * Contexto do padrão Strategy da T2: recebe as estratégias de encerramento
 * financeiro e escolhe a certa pelo tipo, por consulta a um mapa, sem switch
 * nem if por tipo. O efeito comum fica aqui e no agregado: a custódia volta ao
 * comprador (debitando a carteira se já tinha sido liberada, RN006), as
 * unidades voltam ao estoque do catálogo (RN005, RN007), o evento é registrado
 * e a loja é sincronizada. Tudo ocorre na mesma chamada, que o BFF executa em
 * uma única transação (POST do D5).
 */
public final class EncerramentoFinanceiroPedidoServico {
	public static final String TIPO_SEM_ESTRATEGIA_MODELO = "Não há estratégia de encerramento para o tipo %s";
	public static final String ESTRATEGIA_DUPLICADA_MODELO = "Há mais de uma estratégia de encerramento para o tipo %s";
	public static final String MOTIVO_LOJA = "Reembolso solicitado na loja";
	public static final String MOTIVO_GATEWAY = "Transação revogada pelo meio de pagamento";

	private final ISegurancaServico segurancaServico;
	private final IPedidoAdmRepositorio repositorio;
	private final Map<TipoEncerramentoFinanceiro, IEncerramentoFinanceiroPedidoStrategy> estrategias;
	private final IPedidoLojaConsulta lojaConsulta;
	private final IPedidoLojaSincronizacao lojaSincronizacao;
	private final IEventoPedidoAdmRegistro eventoRegistro;
	private final CarteiraVendedorServico carteiraServico;
	private final MovimentacaoEstoqueServico movimentacaoEstoque;
	private final Clock relogio;

	public EncerramentoFinanceiroPedidoServico(ISegurancaServico segurancaServico, IPedidoAdmRepositorio repositorio,
			List<IEncerramentoFinanceiroPedidoStrategy> estrategias, IPedidoLojaConsulta lojaConsulta,
			IPedidoLojaSincronizacao lojaSincronizacao, IEventoPedidoAdmRegistro eventoRegistro,
			CarteiraVendedorServico carteiraServico, MovimentacaoEstoqueServico movimentacaoEstoque, Clock relogio) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.estrategias = indexar(Objects.requireNonNull(estrategias));
		this.lojaConsulta = Objects.requireNonNull(lojaConsulta);
		this.lojaSincronizacao = Objects.requireNonNull(lojaSincronizacao);
		this.eventoRegistro = Objects.requireNonNull(eventoRegistro);
		this.carteiraServico = Objects.requireNonNull(carteiraServico);
		this.movimentacaoEstoque = Objects.requireNonNull(movimentacaoEstoque);
		this.relogio = Objects.requireNonNull(relogio);
	}

	private static Map<TipoEncerramentoFinanceiro, IEncerramentoFinanceiroPedidoStrategy> indexar(
			List<IEncerramentoFinanceiroPedidoStrategy> estrategias) {
		var mapa = new EnumMap<TipoEncerramentoFinanceiro, IEncerramentoFinanceiroPedidoStrategy>(
				TipoEncerramentoFinanceiro.class);
		for (var estrategia : estrategias) {
			var anterior = mapa.putIfAbsent(estrategia.tipo(), estrategia);
			Validate.isTrue(anterior == null, ESTRATEGIA_DUPLICADA_MODELO, estrategia.tipo());
		}
		return Map.copyOf(mapa);
	}

	/** Estratégia do tipo, escolhida em tempo de execução. */
	IEncerramentoFinanceiroPedidoStrategy estrategiaPara(TipoEncerramentoFinanceiro tipo) {
		return Optional.ofNullable(estrategias.get(Objects.requireNonNull(tipo)))
				.orElseThrow(() -> new IllegalArgumentException(TIPO_SEM_ESTRATEGIA_MODELO.formatted(tipo)));
	}

	/** RN006 e RN007: cancelamento pelo administrador. */
	public PedidoAdm cancelar(NumeroPedido numero, Optional<String> motivo) {
		return encerrarPeloAdministrador(numero, TipoEncerramentoFinanceiro.CANCELAMENTO, motivo);
	}

	/** RN005 e RN006: reembolso pelo administrador, com motivo. */
	public PedidoAdm reembolsar(NumeroPedido numero, Optional<String> motivo) {
		return encerrarPeloAdministrador(numero, TipoEncerramentoFinanceiro.REEMBOLSO, motivo);
	}

	/** RN005: o meio de pagamento revogou a transação; executado pelo sistema, sem administrador. */
	public PedidoAdm registrarTransacaoRevogada(NumeroPedido numero) {
		return encerrar(numero, TipoEncerramentoFinanceiro.ESTORNO, Optional.of(MOTIVO_GATEWAY), Optional.empty(),
				true);
	}

	/**
	 * A loja encerrou o pedido por conta própria (cancelamento, expiração ou
	 * reembolso pedido pelo cliente). Idempotente: um pedido já encerrado no adm,
	 * inclusive pelo próprio administrador, não é alterado de novo.
	 */
	public Optional<PedidoAdm> sincronizarEncerramentoDaLoja(NumeroPedido numero, TipoEncerramentoFinanceiro tipo,
			Optional<String> motivo) {
		Objects.requireNonNull(numero);
		if (!repositorio.existePorIdentificador(numero)
				|| repositorio.buscarPorIdentificador(numero).getStatus().encerrado()) {
			return Optional.empty();
		}
		return Optional.of(encerrar(numero, tipo, motivo, Optional.empty(), false));
	}

	private PedidoAdm encerrarPeloAdministrador(NumeroPedido numero, TipoEncerramentoFinanceiro tipo,
			Optional<String> motivo) {
		if (!segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())) {
			throw new NaoAutorizadoExcecao("Ação não autorizada");
		}
		return encerrar(numero, tipo, motivo, Optional.of(new UsuarioIdentificador(segurancaServico.getUsuario())),
				true);
	}

	private PedidoAdm encerrar(NumeroPedido numero, TipoEncerramentoFinanceiro tipo, Optional<String> motivo,
			Optional<UsuarioIdentificador> responsavel, boolean sincronizarLoja) {
		Objects.requireNonNull(numero);
		Objects.requireNonNull(motivo);
		if (!repositorio.existePorIdentificador(numero)) {
			throw new AgregadoInexistenteExcecao(PedidoAdmServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(numero));
		}
		var agora = relogio.instant();
		var resultado = repositorio.buscarPorIdentificador(numero).encerrar(estrategiaPara(tipo), motivo,
				responsavel, agora);
		var encerrado = resultado.pedido();
		repositorio.alterar(encerrado);

		if (resultado.custodiaEstavaLiberada()) {
			carteiraServico.debitarReembolso(numero.toString(), resultado.valorDevolvido(), agora);
		}
		if (resultado.houvePagamento()) {
			movimentacaoEstoque.devolverPorPedido(numero.toString(), skusDoPedido(numero));
		}
		resultado.evento().ifPresent(eventoRegistro::registrar);
		if (sincronizarLoja) {
			lojaSincronizacao.encerrar(numero, tipo, resultado.houvePagamento());
		}
		return encerrado;
	}

	private List<Sku> skusDoPedido(NumeroPedido numero) {
		return lojaConsulta.consultar(numero).map(ResumoPedidoLoja::itens).orElse(List.of()).stream()
				.map(ResumoPedidoLoja.Item::produto).flatMap(codigo -> skuValido(codigo).stream()).distinct()
				.toList();
	}

	private static Optional<Sku> skuValido(String codigo) {
		try {
			return Optional.of(new Sku(codigo));
		} catch (IllegalArgumentException excecao) {
			return Optional.empty();
		}
	}
}

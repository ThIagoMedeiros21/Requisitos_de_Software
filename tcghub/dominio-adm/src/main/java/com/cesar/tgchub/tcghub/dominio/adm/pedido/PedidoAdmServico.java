package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.carteira.CarteiraVendedor;
import com.cesar.tgchub.tcghub.dominio.adm.carteira.CarteiraVendedorServico;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IEventoPedidoAdmRegistro;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoAdmRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoLojaConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoLojaSincronizacao;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Ambiente de pedidos do administrador (F003): consulta (RN001, RN002, RN008),
 * expedição (RN003, RN004) e liberação da custódia na entrega (RN007). Também
 * recebe, em nome do sistema, a criação do pedido e a aprovação do pagamento
 * vindas da loja; essas duas operações não exigem administrador (RN009).
 */
public final class PedidoAdmServico
		extends AgregadoServicoAbstrato<NumeroPedido, PedidoAdm, PedidoAdmAutorizacoes> {
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe pedido com o número %s";
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe pedido com o número %s";
	private static final ClientePedido CLIENTE_DESCONHECIDO = new ClientePedido("—", "—");

	private final IPedidoAdmRepositorio repositorio;
	private final IPedidoLojaConsulta lojaConsulta;
	private final IPedidoLojaSincronizacao lojaSincronizacao;
	private final IEventoPedidoAdmRegistro eventoRegistro;
	private final CarteiraVendedorServico carteiraServico;
	private final Clock relogio;

	public PedidoAdmServico(ISegurancaServico segurancaServico, IPedidoAdmRepositorio repositorio,
			IPedidoLojaConsulta lojaConsulta, IPedidoLojaSincronizacao lojaSincronizacao,
			IEventoPedidoAdmRegistro eventoRegistro, CarteiraVendedorServico carteiraServico, Clock relogio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.lojaConsulta = Objects.requireNonNull(lojaConsulta);
		this.lojaSincronizacao = Objects.requireNonNull(lojaSincronizacao);
		this.eventoRegistro = Objects.requireNonNull(eventoRegistro);
		this.carteiraServico = Objects.requireNonNull(carteiraServico);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public PedidoAdmAutorizacoes criarAutorizacoes(Optional<NumeroPedido> identificador) {
		Objects.requireNonNull(identificador);
		return PedidoAdmAutorizacoes
				.paraAdministrador(getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name()));
	}

	// ------------------------------------------------------------------ consulta

	/** RN001: detalhes completos; número inexistente é rejeitado. */
	public DetalhePedidoAdm detalhar(NumeroPedido numero) {
		Objects.requireNonNull(numero);
		validarAutorizacao(Optional.of(numero), PedidoAdmAutorizacoes::getBuscar);
		validarExistencia(numero);
		var pedido = repositorio.buscarPorIdentificador(numero);
		return new DetalhePedidoAdm(pedido, lojaConsulta.consultar(numero), pedido.prioridade(relogio.instant()));
	}

	/**
	 * RN002 e RN008: filtra por período e busca, conta os pedidos de cada status
	 * com esses filtros e devolve a aba escolhida, com os de prioridade ALTA
	 * primeiro e depois os mais recentes.
	 */
	public PesquisaPedidosAdm pesquisar(FiltroPedidoAdm filtro) {
		Objects.requireNonNull(filtro);
		validarAutorizacao(Optional.empty(), PedidoAdmAutorizacoes::getBuscar);
		var zona = relogio.getZone();
		var inicio = filtro.inicio().map(data -> data.atStartOfDay(zona).toInstant());
		var fim = filtro.fim().map(data -> data.plusDays(1).atStartOfDay(zona).toInstant());
		var noPeriodo = repositorio.listarCriadosEntre(inicio, fim).stream().filter(criterioDeBusca(filtro))
				.toList();

		var contagem = new EnumMap<StatusPedidoAdm, Long>(StatusPedidoAdm.class);
		noPeriodo.forEach(pedido -> contagem.merge(pedido.getStatus(), 1L, Long::sum));

		var agora = relogio.instant();
		var daAba = noPeriodo.stream().filter(p -> filtro.status().map(s -> p.getStatus() == s).orElse(true))
				.toList();
		var clientes = lojaConsulta.clientes(daAba.stream().map(PedidoAdm::getNumero).toList());
		var itens = daAba.stream()
				.map(p -> new PesquisaPedidosAdm.Item(p, clientes.getOrDefault(p.getNumero(), CLIENTE_DESCONHECIDO),
						p.prioridade(agora)))
				.sorted(Comparator.comparing((PesquisaPedidosAdm.Item i) -> i.prioridade() != PrioridadeDespacho.ALTA)
						.thenComparing(i -> i.pedido().getCriadoEm(), Comparator.reverseOrder()))
				.toList();
		return new PesquisaPedidosAdm(itens, Map.copyOf(contagem));
	}

	private Predicate<PedidoAdm> criterioDeBusca(FiltroPedidoAdm filtro) {
		if (filtro.termo().isEmpty()) {
			return pedido -> true;
		}
		var termo = filtro.termo().get();
		if (NumeroPedido.ehNumero(termo)) {
			var numero = new NumeroPedido(termo);
			return pedido -> pedido.getNumero().equals(numero);
		}
		var encontrados = lojaConsulta.buscarPorCliente(termo);
		return pedido -> encontrados.contains(pedido.getNumero());
	}

	/** RN007: saldo e lançamentos da carteira do vendedor. */
	public CarteiraVendedor consultarCarteira() {
		validarAutorizacao(Optional.empty(), PedidoAdmAutorizacoes::getBuscar);
		return carteiraServico.consultar();
	}

	// ------------------------------------------------------------------ expedição

	/** RN003: despacha um pedido PAGO e posta o envio na loja. */
	public PedidoAdm despachar(NumeroPedido numero, Despacho dados) {
		Objects.requireNonNull(dados);
		var despachado = aplicar(numero, PedidoAdmAutorizacoes::getDespachar, pedido -> pedido.despachar(dados));
		lojaSincronizacao.postarEnvio(numero, dados.codigoRastreio());
		return despachado;
	}

	/** RN003: registra um evento de rastreio em um pedido ENVIADO e leva o envio da loja a "em trânsito". */
	public PedidoAdm registrarRastreio(NumeroPedido numero, EventoRastreio evento) {
		Objects.requireNonNull(evento);
		var rastreado = aplicar(numero, PedidoAdmAutorizacoes::getDespachar,
				pedido -> pedido.registrarRastreio(evento));
		lojaSincronizacao.registrarTransito(numero, evento);
		return rastreado;
	}

	/**
	 * RN004 e RN007: confirma a entrega com comprovante e, na mesma transação,
	 * credita a custódia na carteira do vendedor.
	 */
	public PedidoAdm confirmarEntrega(NumeroPedido numero, ComprovanteEntrega comprovante) {
		Objects.requireNonNull(comprovante);
		var entregue = aplicar(numero, PedidoAdmAutorizacoes::getEntregar,
				pedido -> pedido.confirmarEntrega(comprovante));
		var agora = relogio.instant();
		entregue.getCustodia().ifPresent(
				custodia -> carteiraServico.creditarEntrega(numero.toString(), custodia.valor(), agora));
		eventoRegistro.registrar(entregue.evento(TipoEventoPedidoAdm.PEDIDO_ENTREGUE, agora));
		lojaSincronizacao.marcarEntregue(numero);
		return entregue;
	}

	private PedidoAdm aplicar(NumeroPedido numero, Predicate<PedidoAdmAutorizacoes> autorizacao,
			UnaryOperator<PedidoAdm> comportamento) {
		Objects.requireNonNull(numero);
		validarAutorizacao(Optional.of(numero), autorizacao);
		validarExistencia(numero);
		var alterado = comportamento.apply(repositorio.buscarPorIdentificador(numero));
		repositorio.alterar(alterado);
		return alterado;
	}

	// ------------------------------------------------------------------ sistema (loja → adm)

	/** Pedido criado na loja: cria a visão administrativa, se ainda não existir. */
	public PedidoAdm registrarCriacao(NumeroPedido numero, UsuarioIdentificador comprador, String metodoPagamento,
			BigDecimal valorTotal, Instant criadoEm) {
		Objects.requireNonNull(numero);
		if (repositorio.existePorIdentificador(numero)) {
			return repositorio.buscarPorIdentificador(numero);
		}
		return repositorio.incluir(PedidoAdm.criar(numero, comprador, metodoPagamento, valorTotal, criadoEm));
	}

	/**
	 * RN007: pagamento aprovado pelo meio de pagamento. Idempotente: um pedido que
	 * já saiu de CRIADO não é alterado de novo.
	 */
	public PedidoAdm aprovarPagamento(NumeroPedido numero) {
		Objects.requireNonNull(numero);
		validarExistencia(numero);
		var pedido = repositorio.buscarPorIdentificador(numero);
		if (pedido.getStatus() != StatusPedidoAdm.CRIADO) {
			return pedido;
		}
		var agora = relogio.instant();
		var pago = pedido.aprovarPagamento(agora);
		repositorio.alterar(pago);
		eventoRegistro.registrar(pago.evento(TipoEventoPedidoAdm.PEDIDO_PAGO, agora));
		return pago;
	}

	/** Pedidos existentes, para o retroativo da loja e para conferências. */
	public List<PedidoAdm> listarTodos() {
		return repositorio.listarCriadosEntre(Optional.empty(), Optional.empty());
	}
}

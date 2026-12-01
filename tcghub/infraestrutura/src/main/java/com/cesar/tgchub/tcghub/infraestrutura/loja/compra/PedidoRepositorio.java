package com.cesar.tgchub.tcghub.infraestrutura.loja.compra;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.jspecify.annotations.Nullable;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.CompraServico;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ConciliacaoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ConciliacaoPagamentoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.EnderecoEntrega;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Envio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.EventoPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ItemPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.MetodoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusEnvio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.TentativaPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.TentativaPagamentoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.TipoPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.TarifaFrete;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class PedidoRepositorio extends AgregadoRepositorioAbstrato<PedidoIdentificador, Pedido, Long, PedidoJpa>
		implements IPedidoRepositorio {
	private final IPedidoRepositorioJpa repositorioJpa;
	private final @Nullable TransactionTemplate transactionTemplate;

	public PedidoRepositorio(IPedidoRepositorioJpa repositorioJpa) {
		super(repositorioJpa, CompraServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transactionTemplate = null;
	}

	public PedidoRepositorio(IPedidoRepositorioJpa repositorioJpa, PlatformTransactionManager transactionManager) {
		super(repositorioJpa, CompraServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transactionTemplate = new TransactionTemplate(Objects.requireNonNull(transactionManager));
	}

	@Override
	public Pedido incluir(Pedido agregado) {
		Objects.requireNonNull(agregado);
		if (transactionTemplate != null) {
			return Objects.requireNonNull(transactionTemplate.execute(status -> incluirInterno(agregado)));
		}
		return incluirInterno(agregado);
	}

	@Override
	public void alterar(Pedido agregado) {
		Objects.requireNonNull(agregado);
		if (transactionTemplate != null) {
			transactionTemplate.executeWithoutResult(status -> super.alterar(agregado));
			return;
		}
		super.alterar(agregado);
	}

	@Override
	public void excluir(PedidoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		if (transactionTemplate != null) {
			transactionTemplate.executeWithoutResult(status -> super.excluir(identificador));
			return;
		}
		super.excluir(identificador);
	}

	@Override
	public Pedido buscarPorIdentificador(PedidoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		if (transactionTemplate != null) {
			return Objects.requireNonNull(transactionTemplate.execute(status -> buscarInterno(identificador)));
		}
		return buscarInterno(identificador);
	}

	@Override
	public List<Pedido> buscarPorUsuario(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario);
		if (transactionTemplate != null) {
			return Objects.requireNonNull(transactionTemplate.execute(status -> buscarPorUsuarioInterno(usuario)));
		}
		return buscarPorUsuarioInterno(usuario);
	}

	@Override
	public List<Pedido> buscarPendentesExpirados(Instant agora) {
		Objects.requireNonNull(agora);
		if (transactionTemplate != null) {
			return Objects.requireNonNull(transactionTemplate.execute(status -> buscarExpiradosInterno(agora)));
		}
		return buscarExpiradosInterno(agora);
	}

	private Pedido incluirInterno(Pedido agregado) {
		if (agregado.getIdentificador().isPresent()) {
			var salvo = repositorioJpa.saveAndFlush(paraJpa(agregado));
			return paraAgregado(salvo);
		}
		var codigoTemporario = "TMP-" + UUID.randomUUID();
		var entidade = construirNovoJpa(agregado, codigoTemporario);
		var salvo = repositorioJpa.saveAndFlush(entidade);
		long base = 1000L + Objects.requireNonNull(salvo.getIdentificador());
		var codigo = "PED-" + base;
		while (repositorioJpa.existsByCodigo(codigo)) {
			base++;
			codigo = "PED-" + base;
		}
		salvo.atualizarCodigo(codigo);
		return paraAgregado(repositorioJpa.saveAndFlush(salvo));
	}

	private Pedido buscarInterno(PedidoIdentificador identificador) {
		return repositorioJpa.findByCodigo(identificador.toString()).map(this::paraAgregado)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						CompraServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	private List<Pedido> buscarPorUsuarioInterno(UsuarioIdentificador usuario) {
		return repositorioJpa.findByCompradorOrderByCriadoEmDesc(usuario.toString()).stream()
				.map(this::paraAgregado)
				.toList();
	}

	private List<Pedido> buscarExpiradosInterno(Instant agora) {
		return repositorioJpa.findByStatusAndExpiraEmBefore(StatusPedido.PENDENTE.name(), agora).stream()
				.map(this::paraAgregado)
				.toList();
	}

	@Override
	protected PedidoJpa paraJpa(Pedido agregado) {
		Objects.requireNonNull(agregado);

		var codigo = agregado.getIdentificador().map(Object::toString).orElse(null);
		if (codigo != null && repositorioJpa.existsByCodigo(codigo)) {
			var existente = repositorioJpa.findByCodigo(codigo).orElseThrow(
					() -> new AgregadoInexistenteExcecao(
							CompraServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(codigo)));
			existente.getItens().clear();
			existente.getTentativas().clear();
			existente.getEventos().clear();
			existente.getConciliacoes().clear();
			repositorioJpa.flush();
			existente.atualizarDados(agregado);
			return existente;
		}

		var codigoFinal = Objects.requireNonNullElseGet(codigo, () -> "TMP-" + UUID.randomUUID());
		return construirNovoJpa(agregado, codigoFinal);
	}

	private PedidoJpa construirNovoJpa(Pedido agregado, String codigo) {
		var entidade = new PedidoJpa(null, codigo, agregado.getComprador().toString(),
				agregado.getDestinatario().map(Object::toString).orElse(null), agregado.getTipo().name(),
				agregado.getStatus().name(), agregado.getMetodoPagamentoAtual().name(),
				agregado.getTentativaVigente().map(Object::toString).orElse(null), agregado.getSubtotalProdutos(),
				agregado.getValorFrete(), agregado.getValorDesconto(), agregado.getValorTotal(),
				agregado.getFrete().getModalidade().name(), agregado.getFrete().getPrazoDias(),
				agregado.getEnderecoEntrega(), agregado.getCriadoEm(), agregado.getExpiraEm(),
				agregado.getPagoEm().orElse(null));
		entidade.atualizarEnvio(agregado.getEnvio());
		entidade.substituirFilhos(agregado.getItens(), agregado.getTentativas(), agregado.getEventos(),
				agregado.getConciliacoes());
		return entidade;
	}

	@Override
	protected Pedido paraAgregado(PedidoJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var identificador = new PedidoIdentificador(agregadoJpa.getCodigo());
		var comprador = new UsuarioIdentificador(agregadoJpa.getComprador());
		var destinatario = Optional.ofNullable(agregadoJpa.getDestinatario()).map(UsuarioIdentificador::new);

		var itens = agregadoJpa.getItens().stream()
				.map(i -> new ItemPedido(new ProdutoIdentificador(i.getProduto()),
						Optional.ofNullable(i.getCarta()).map(CartaIdentificador::new), i.getNomeProduto(),
						i.getQuantidade(), i.getPrecoUnitario()))
				.toList();

		var enderecoEntrega = new EnderecoEntrega(agregadoJpa.getEnderecoCep(), agregadoJpa.getEnderecoLogradouro(),
				agregadoJpa.getEnderecoNumero(), Optional.ofNullable(agregadoJpa.getEnderecoComplemento()),
				agregadoJpa.getEnderecoBairro(), agregadoJpa.getEnderecoCidade(), agregadoJpa.getEnderecoUf());

		var frete = new TarifaFrete(ModalidadeFrete.deTexto(agregadoJpa.getFreteModalidade()),
				agregadoJpa.getValorFrete(), agregadoJpa.getFretePrazoDias());

		var envioJpa = agregadoJpa.getEnvio();
		var envio = envioJpa != null
				? new Envio(StatusEnvio.valueOf(envioJpa.getStatus()), Optional.ofNullable(envioJpa.getCodigoRastreio()),
						Optional.ofNullable(envioJpa.getPostadoEm()), Optional.ofNullable(envioJpa.getEntregueEm()))
				: Envio.aguardandoPagamento();

		var tentativas = agregadoJpa.getTentativas().stream()
				.map(t -> new TentativaPagamento(new TentativaPagamentoIdentificador(t.getCodigo()), t.getMetodo(),
						t.getValor(), t.getStatus(), Optional.ofNullable(t.getReferenciaExterna()), t.getCriadoEm(),
						Optional.ofNullable(t.getFinalizadoEm())))
				.toList();

		var eventos = agregadoJpa.getEventos().stream()
				.map(ev -> new EventoPedido(ev.getTipoEvento(), ev.getDescricao(), ev.getOcorridoEm()))
				.toList();

		var conciliacoes = agregadoJpa.getConciliacoes().stream()
				.map(c -> new ConciliacaoPagamento(new ConciliacaoPagamentoIdentificador(c.getCodigo()),
						Optional.ofNullable(c.getTentativa()).map(TentativaPagamentoIdentificador::new), c.getMetodo(),
						c.getValorRecebido(), Optional.ofNullable(c.getValorEsperado()), c.getMotivo(), c.getStatus(),
						Optional.ofNullable(c.getReferenciaExterna()), c.getRegistradoEm()))
				.toList();

		return new Pedido(Optional.of(identificador), comprador, destinatario, itens, enderecoEntrega, frete, envio,
				tentativas, Optional.ofNullable(agregadoJpa.getTentativaVigente()).map(TentativaPagamentoIdentificador::new),
				eventos, conciliacoes, TipoPedido.valueOf(agregadoJpa.getTipo()),
				StatusPedido.valueOf(agregadoJpa.getStatus()),
				MetodoPagamento.deTexto(agregadoJpa.getMetodoPagamentoAtual()), agregadoJpa.getSubtotalProdutos(),
				agregadoJpa.getValorFrete(), agregadoJpa.getValorDesconto(), agregadoJpa.getValorTotal(),
				agregadoJpa.getCriadoEm(), agregadoJpa.getExpiraEm(), Optional.ofNullable(agregadoJpa.getPagoEm()));
	}

	@Override
	protected Long paraIdentificadorJpa(PedidoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return repositorioJpa.findByCodigo(identificador.toString())
				.map(PedidoJpa::getIdentificador)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						CompraServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	@Override
	public boolean existePorIdentificador(PedidoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return repositorioJpa.existsByCodigo(identificador.toString());
	}
}

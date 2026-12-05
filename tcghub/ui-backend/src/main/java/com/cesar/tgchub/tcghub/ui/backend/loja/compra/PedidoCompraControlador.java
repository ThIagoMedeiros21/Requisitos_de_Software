package com.cesar.tgchub.tcghub.ui.backend.loja.compra;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cesar.tgchub.tcghub.aplicacao.loja.compra.PedidoAplicacaoServico;
import com.cesar.tgchub.tcghub.aplicacao.loja.compra.PedidoConsulta;
import com.cesar.tgchub.tcghub.aplicacao.loja.compra.PedidoOrdenacao;
import com.cesar.tgchub.tcghub.aplicacao.loja.compra.PedidoProjecao;
import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICatalogoCartaConsulta;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.CompraServico;
import com.cesar.tgchub.tcghub.dominio.loja.compra.MetodoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.TentativaPagamentoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.TipoPedido;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoClienteIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoClienteServico;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "loja/pedidos")
public class PedidoCompraControlador {
	private final ISegurancaServico segurancaServico;
	private final CompraServico compraServico;
	private final PedidoAplicacaoServico pedidoAplicacaoServico;
	private final EnderecoClienteServico enderecoClienteServico;
	private final ICatalogoCartaConsulta catalogoCartaConsulta;

	public PedidoCompraControlador(ISegurancaServico segurancaServico, CompraServico compraServico,
			PedidoAplicacaoServico pedidoAplicacaoServico, EnderecoClienteServico enderecoClienteServico,
			ICatalogoCartaConsulta catalogoCartaConsulta) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.compraServico = Objects.requireNonNull(compraServico);
		this.pedidoAplicacaoServico = Objects.requireNonNull(pedidoAplicacaoServico);
		this.enderecoClienteServico = Objects.requireNonNull(enderecoClienteServico);
		this.catalogoCartaConsulta = Objects.requireNonNull(catalogoCartaConsulta);
	}

	@PostMapping("resumo")
	public ResumoCheckoutRecurso calcularResumo(@RequestBody ResumoCheckoutRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var solicitante = usuarioAutenticado();
		var modalidade = ModalidadeFrete.deTexto(Objects.requireNonNullElse(requisicao.modalidadeFrete(), ""));
		var metodo = MetodoPagamento.deTexto(Objects.requireNonNullElse(requisicao.metodoPagamento(), ""));

		String cepResolvido;
		if (requisicao.cep() != null && !requisicao.cep().isBlank()) {
			cepResolvido = requisicao.cep().trim();
		} else if (requisicao.enderecoId() != null && !requisicao.enderecoId().isBlank()) {
			var endereco = enderecoClienteServico.buscarDoUsuario(solicitante,
					new EnderecoClienteIdentificador(requisicao.enderecoId().trim()));
			cepResolvido = endereco.getCep();
		} else {
			throw new IllegalArgumentException("Informe um endereço ou CEP para calcular o resumo");
		}

		var resumo = compraServico.calcularResumoCheckout(solicitante, cepResolvido, modalidade, metodo);
		return new ResumoCheckoutRecurso(resumo.getSubtotalProdutos(), resumo.getValorFrete(),
				resumo.getValorDesconto(), resumo.getValorTotal(), resumo.getPrazoEntregaDias(),
				resumo.getMetodoPagamento().name(), resumo.getModalidadeFrete().name());
	}

	@PostMapping("incluir")
	public PedidoDetalheRecurso incluir(@RequestBody CriarPedidoRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var solicitante = usuarioAutenticado();
		var enderecoId = Objects.requireNonNullElse(requisicao.enderecoId(), "").trim();
		Validate.notBlank(enderecoId, "O endereço de entrega é obrigatório");
		var endereco = enderecoClienteServico.buscarDoUsuario(solicitante,
				new EnderecoClienteIdentificador(enderecoId));
		var modalidade = ModalidadeFrete.deTexto(Objects.requireNonNullElse(requisicao.modalidadeFrete(), ""));
		var metodo = MetodoPagamento.deTexto(Objects.requireNonNullElse(requisicao.metodoPagamento(), ""));

		var criado = compraServico.criarPedido(solicitante, endereco.paraSnapshotEntrega(), modalidade, metodo);
		return paraDetalheRecurso(criado);
	}

	@GetMapping
	public List<PedidoResumoRecurso> listar(@RequestParam(required = false) @Nullable String status,
			@RequestParam(required = false) @Nullable String termo,
			@RequestParam(required = false) @Nullable String ordenacao) {
		var ord = resolverOrdenacao(ordenacao);
		var consulta = new PedidoConsulta(Optional.of(ord), Optional.of(ord == PedidoOrdenacao.CRIADO_EM),
				Optional.of(0), Optional.of(100), Optional.ofNullable(status), Optional.ofNullable(termo));
		var resultado = pedidoAplicacaoServico.pesquisar(consulta);
		return resultado.getProjecoes().stream()
				.map(this::paraResumoRecurso)
				.toList();
	}

	@GetMapping("{pedidoId}")
	public PedidoDetalheRecurso detalhar(@PathVariable String pedidoId) {
		Objects.requireNonNull(pedidoId);
		var pedido = compraServico.consultarPedidoUsuario(usuarioAutenticado(),
				new PedidoIdentificador(pedidoId.trim()));
		return paraDetalheRecurso(pedido);
	}

	@PostMapping("{pedidoId}/tentativas")
	public PedidoDetalheRecurso iniciarTentativa(@PathVariable String pedidoId,
			@RequestBody IniciarTentativaRequisicao requisicao) {
		Objects.requireNonNull(pedidoId);
		Objects.requireNonNull(requisicao);
		var metodo = MetodoPagamento.deTexto(Objects.requireNonNullElse(requisicao.metodo(), ""));
		var atualizado = compraServico.iniciarNovaTentativa(usuarioAutenticado(),
				new PedidoIdentificador(pedidoId.trim()), metodo);
		return paraDetalheRecurso(atualizado);
	}

	@PostMapping("{pedidoId}/confirmar-pagamento")
	public PedidoDetalheRecurso confirmarPagamento(@PathVariable String pedidoId,
			@RequestBody ConfirmarPagamentoRequisicao requisicao) {
		Objects.requireNonNull(pedidoId);
		Objects.requireNonNull(requisicao);
		var id = new PedidoIdentificador(pedidoId.trim());
		compraServico.consultarPedidoUsuario(usuarioAutenticado(), id);

		var tentativaId = Optional.ofNullable(requisicao.tentativaId()).map(String::trim)
				.filter(v -> !v.isEmpty()).map(TentativaPagamentoIdentificador::new);
		var metodo = MetodoPagamento.deTexto(Objects.requireNonNullElse(requisicao.metodo(), ""));
		var valor = Objects.requireNonNull(requisicao.valor(), "O valor recebido é obrigatório");

		var atualizado = compraServico.confirmarPagamento(id, tentativaId, metodo, valor,
				Optional.ofNullable(requisicao.referenciaExterna()));
		return paraDetalheRecurso(atualizado);
	}

	@PostMapping("{pedidoId}/recusar-pagamento")
	public PedidoDetalheRecurso recusarPagamento(@PathVariable String pedidoId,
			@RequestBody RecusarPagamentoRequisicao requisicao) {
		Objects.requireNonNull(pedidoId);
		Objects.requireNonNull(requisicao);
		var id = new PedidoIdentificador(pedidoId.trim());
		compraServico.consultarPedidoUsuario(usuarioAutenticado(), id);

		var tentativaId = new TentativaPagamentoIdentificador(
				Objects.requireNonNullElse(requisicao.tentativaId(), "").trim());
		var atualizado = compraServico.recusarPagamento(id, tentativaId, Optional.ofNullable(requisicao.motivo()));
		return paraDetalheRecurso(atualizado);
	}

	@PostMapping("{pedidoId}/cancelar")
	public PedidoDetalheRecurso cancelar(@PathVariable String pedidoId) {
		Objects.requireNonNull(pedidoId);
		var atualizado = compraServico.cancelarPedido(usuarioAutenticado(), new PedidoIdentificador(pedidoId.trim()));
		return paraDetalheRecurso(atualizado);
	}

	@PostMapping("{pedidoId}/reembolsar")
	public PedidoDetalheRecurso reembolsar(@PathVariable String pedidoId) {
		Objects.requireNonNull(pedidoId);
		var atualizado = compraServico.reembolsarPedido(usuarioAutenticado(), new PedidoIdentificador(pedidoId.trim()));
		return paraDetalheRecurso(atualizado);
	}

	@PostMapping("expirar")
	public List<PedidoDetalheRecurso> expirar() {
		var solicitante = usuarioAutenticado();
		var ehAdmin = segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		return compraServico.expirarPedidosPendentes().stream()
				.filter(p -> ehAdmin || p.getComprador().equals(solicitante))
				.map(p -> paraDetalheRecurso(p, solicitante, ehAdmin))
				.toList();
	}

	private static PedidoOrdenacao resolverOrdenacao(@Nullable String ordenacao) {
		if (ordenacao == null || ordenacao.isBlank()) {
			return PedidoOrdenacao.CRIADO_EM;
		}
		return switch (ordenacao.trim().toUpperCase(Locale.ROOT)) {
		case "IDENTIFICADOR" -> PedidoOrdenacao.IDENTIFICADOR;
		case "VALOR_TOTAL" -> PedidoOrdenacao.VALOR_TOTAL;
		case "STATUS" -> PedidoOrdenacao.STATUS;
		case "CRIADO_EM", "RECENTES" -> PedidoOrdenacao.CRIADO_EM;
		default -> throw new IllegalArgumentException("Critério de ordenação de pedidos inválido: " + ordenacao);
		};
	}

	private PedidoResumoRecurso paraResumoRecurso(PedidoProjecao p) {
		var codigo = p.getIdentificador().toString();
		var itens = pedidoAplicacaoServico.listarItensDoPedido(p.getIdentificador()).stream()
				.map(i -> new ItemPedidoRecurso(i.getProdutoId().toString(),
						i.getCartaId().map(Object::toString).orElse(null), i.getNomeProduto(), i.getQuantidade(),
						i.getPrecoUnitario(), i.getSubtotalItem(),
						resolverImagemItem(i.getProdutoId().toString(), i.getCartaId())))
				.toList();
		var destinatario = p.getDestinatario().map(Object::toString).orElse(p.getComprador().toString());
		return new PedidoResumoRecurso(codigo, p.getComprador().toString(), destinatario,
				p.getTipo().name(), p.getStatus().name(), p.getMetodoPagamentoAtual().name(), p.getSubtotalProdutos(),
				p.getValorFrete(), p.getValorDesconto(), p.getValorTotal(), p.getFreteModalidade().name(),
				p.getFretePrazoDias(), p.getStatusEnvio().name(), p.getCodigoRastreio().orElse(null),
				p.getQuantidadeItens(), p.getCriadoEm(), p.getExpiraEm(), p.getPagoEm().orElse(null), itens);
	}

	private PedidoDetalheRecurso paraDetalheRecurso(Pedido pedido) {
		return paraDetalheRecurso(pedido, usuarioAutenticado(),
				segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name()));
	}

	public PedidoDetalheRecurso paraDetalheRecurso(Pedido pedido, UsuarioIdentificador solicitante, boolean ehAdmin) {
		Objects.requireNonNull(pedido, "O pedido é obrigatório");
		Objects.requireNonNull(solicitante, "O solicitante é obrigatório");
		var end = pedido.getEnderecoEntrega();
		boolean ocultarEndereco = pedido.getTipo() == TipoPedido.PRESENTE
				&& !ehAdmin
				&& !solicitante.equals(pedido.getDestinatario().orElse(null));
		var enderecoRecurso = ocultarEndereco
				? new EnderecoEntregaRecurso("*****-***", "Endereço protegido do destinatário", "***", null,
						"Protegido", "Protegida", "**")
				: new EnderecoEntregaRecurso(end.getCep(), end.getLogradouro(), end.getNumero(),
						end.getComplemento().orElse(null), end.getBairro(), end.getCidade(), end.getUf());
		var freteRecurso = new FretePedidoRecurso(pedido.getFrete().getModalidade().name(),
				pedido.getFrete().getValor(), pedido.getFrete().getPrazoDias());
		var env = pedido.getEnvio();
		var envioRecurso = new EnvioRecurso(env.getStatus().name(), env.getCodigoRastreio().orElse(null),
				env.getPostadoEm().orElse(null), env.getEntregueEm().orElse(null));

		var itens = pedido.getItens().stream()
				.map(i -> new ItemPedidoRecurso(i.getProduto().toString(),
						i.getCarta().map(Object::toString).orElse(null), i.getNomeProduto(), i.getQuantidade(),
						i.getPrecoUnitario(), i.getSubtotalItem(),
						resolverImagemItem(i.getProduto().toString(), i.getCarta())))
				.toList();

		var tentativas = pedido.getTentativas().stream()
				.map(t -> new TentativaPagamentoRecurso(t.getIdentificador().toString(), t.getMetodo().name(),
						t.getValor(), t.getStatus().name(), t.getReferenciaExterna().orElse(null), t.getCriadoEm(),
						t.getFinalizadoEm().orElse(null)))
				.toList();

		var eventos = pedido.getEventos().stream()
				.map(ev -> new EventoPedidoRecurso(ev.getTipoEvento(), ev.getDescricao(), ev.getOcorridoEm()))
				.toList();

		var conciliacoes = pedido.getConciliacoes().stream()
				.map(c -> new ConciliacaoPagamentoRecurso(c.getIdentificador().toString(),
						c.getTentativa().map(Object::toString).orElse(null), c.getMetodo().name(), c.getValorRecebido(),
						c.getValorEsperado().orElse(null), c.getMotivo(), c.getStatus().name(),
						c.getReferenciaExterna().orElse(null), c.getRegistradoEm()))
				.toList();

		var destinatario = pedido.getDestinatario().map(Object::toString).orElse(pedido.getComprador().toString());
		return new PedidoDetalheRecurso(pedido.getIdentificador().orElseThrow().toString(),
				pedido.getComprador().toString(), destinatario, pedido.getTipo().name(), pedido.getStatus().name(),
				pedido.getMetodoPagamentoAtual().name(),
				pedido.getTentativaVigente().map(Object::toString).orElse(null), pedido.getSubtotalProdutos(),
				pedido.getValorFrete(), pedido.getValorDesconto(), pedido.getValorTotal(), pedido.getCriadoEm(),
				pedido.getExpiraEm(), pedido.getPagoEm().orElse(null), enderecoRecurso, freteRecurso, envioRecurso,
				itens, tentativas, eventos, conciliacoes);
	}

	private String resolverImagemItem(String produtoId, Optional<CartaIdentificador> cartaId) {
		if (cartaId.isPresent()) {
			var encontrada = catalogoCartaConsulta.buscarCartaPorIdentificador(cartaId.get());
			if (encontrada.isPresent() && encontrada.get().getImagem().isPresent()) {
				return encontrada.get().getImagem().get();
			}
			return "https://optcgapi.com/media/static/Card_Images/" + cartaId.get() + ".jpg";
		}
		if (produtoId.contains("ST01")) {
			return "https://optcgapi.com/media/static/Card_Images/ST01-001.jpg";
		}
		return "https://optcgapi.com/media/static/Card_Images/OP01-001.jpg";
	}

	private UsuarioIdentificador usuarioAutenticado() {
		return new UsuarioIdentificador(segurancaServico.getUsuario());
	}

	public record ResumoCheckoutRequisicao(@Nullable String enderecoId, @Nullable String cep,
			@Nullable String modalidadeFrete, @Nullable String metodoPagamento) {
	}

	public record ResumoCheckoutRecurso(BigDecimal subtotalProdutos, BigDecimal valorFrete, BigDecimal valorDesconto,
			BigDecimal valorTotal, int prazoEntregaDias, String metodoPagamento, String modalidadeFrete) {
	}

	public record CriarPedidoRequisicao(@Nullable String enderecoId, @Nullable String modalidadeFrete,
			@Nullable String metodoPagamento) {
	}

	public record IniciarTentativaRequisicao(@Nullable String metodo) {
	}

	public record ConfirmarPagamentoRequisicao(@Nullable String tentativaId, @Nullable String metodo,
			@Nullable BigDecimal valor, @Nullable String referenciaExterna) {
	}

	public record RecusarPagamentoRequisicao(@Nullable String tentativaId, @Nullable String motivo) {
	}

	public record EnderecoEntregaRecurso(String cep, String logradouro, String numero, @Nullable String complemento,
			String bairro, String cidade, String uf) {
	}

	public record FretePedidoRecurso(String modalidade, BigDecimal valor, int prazoDias) {
	}

	public record EnvioRecurso(String status, @Nullable String codigoRastreio, @Nullable Instant postadoEm,
			@Nullable Instant entregueEm) {
	}

	public record ItemPedidoRecurso(String produtoId, @Nullable String cartaId, String nomeProduto, int quantidade,
			BigDecimal precoUnitario, BigDecimal subtotalItem, @Nullable String card_image) {
	}

	public record TentativaPagamentoRecurso(String tentativaId, String metodo, BigDecimal valor, String status,
			@Nullable String referenciaExterna, Instant criadoEm, @Nullable Instant finalizadoEm) {
	}

	public record EventoPedidoRecurso(String tipoEvento, String descricao, Instant ocorridoEm) {
	}

	public record ConciliacaoPagamentoRecurso(String conciliacaoId, @Nullable String tentativaId, String metodo,
			BigDecimal valorRecebido, @Nullable BigDecimal valorEsperado, String motivo, String status,
			@Nullable String referenciaExterna, Instant registradoEm) {
	}

	public record PedidoResumoRecurso(String pedidoId, String comprador, String destinatario, String tipo,
			String status, String metodoPagamentoAtual, BigDecimal subtotalProdutos, BigDecimal valorFrete,
			BigDecimal valorDesconto, BigDecimal valorTotal, String freteModalidade, int fretePrazoDias,
			String statusEnvio, @Nullable String codigoRastreio, int quantidadeItens, Instant criadoEm,
			Instant expiraEm, @Nullable Instant pagoEm, List<ItemPedidoRecurso> itens) {
	}

	public record PedidoDetalheRecurso(String pedidoId, String comprador, String destinatario, String tipo,
			String status, String metodoPagamentoAtual, @Nullable String tentativaVigenteId,
			BigDecimal subtotalProdutos, BigDecimal valorFrete, BigDecimal valorDesconto, BigDecimal valorTotal,
			Instant criadoEm, Instant expiraEm, @Nullable Instant pagoEm, EnderecoEntregaRecurso enderecoEntrega,
			FretePedidoRecurso frete, EnvioRecurso envio, List<ItemPedidoRecurso> itens,
			List<TentativaPagamentoRecurso> tentativas, List<EventoPedidoRecurso> eventos,
			List<ConciliacaoPagamentoRecurso> conciliacoes) {
	}
}

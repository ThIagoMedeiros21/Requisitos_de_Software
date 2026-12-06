package com.cesar.tgchub.tcghub.ui.backend.adm.pedido;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cesar.tgchub.tcghub.dominio.adm.carteira.LancamentoCarteira;
import com.cesar.tgchub.tcghub.dominio.adm.carteira.TipoLancamentoCarteira;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.ComprovanteEntrega;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.Despacho;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.EncerramentoFinanceiroPedidoServico;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.EventoRastreio;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.FiltroPedidoAdm;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.NumeroPedido;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.PedidoAdm;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.PedidoAdmAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.PedidoAdmServico;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.PrioridadeDespacho;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.ResumoPedidoLoja;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.StatusCustodia;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.StatusPagamentoAdm;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.StatusPedidoAdm;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.TipoEncerramentoFinanceiro;

import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import dev.sauloaraujo.d5.framework.ui.Backend;

/**
 * BFF da Gestão de pedidos (T2). Leitura e transições passam pelo
 * {@link PedidoAdmServico}; cancelamento, reembolso e transação revogada, pelo
 * {@link EncerramentoFinanceiroPedidoServico}, que escolhe a estratégia de
 * encerramento. Cada POST roda numa única transação (D5), o que mantém
 * pedido, custódia, carteira e estoque consistentes (RN007).
 */
@RestController
@RequestMapping(Backend.PREFIXO + "adm/pedido")
public class PedidoAdmControlador {
	private static final int TAMANHO_PAGINA_PADRAO = 10;
	private static final int TAMANHO_PAGINA_MAXIMO = 100;

	private final PedidoAdmServico servico;
	private final EncerramentoFinanceiroPedidoServico encerramentoServico;

	public PedidoAdmControlador(PedidoAdmServico servico, EncerramentoFinanceiroPedidoServico encerramentoServico) {
		this.servico = Objects.requireNonNull(servico);
		this.encerramentoServico = Objects.requireNonNull(encerramentoServico);
	}

	@GetMapping("pesquisa")
	public PesquisaPedidoRecurso pesquisar(@RequestParam(required = false) @Nullable StatusPedidoAdm status,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate inicio,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate fim,
			@RequestParam(required = false) @Nullable String termo,
			@RequestParam(required = false) @Nullable Integer pagina,
			@RequestParam(required = false) @Nullable Integer tamanho) {
		var indice = Math.max(0, Objects.requireNonNullElse(pagina, 0));
		var tamanhoPagina = Math.clamp(Objects.requireNonNullElse(tamanho, TAMANHO_PAGINA_PADRAO), 1,
				TAMANHO_PAGINA_MAXIMO);
		var resultado = servico.pesquisar(new FiltroPedidoAdm(Optional.ofNullable(status),
				Optional.ofNullable(inicio), Optional.ofNullable(fim), texto(termo)));
		var contagem = new LinkedHashMap<StatusPedidoAdm, Long>();
		Arrays.stream(StatusPedidoAdm.values()).forEach(s -> contagem.put(s, resultado.quantidade(s)));
		var todos = resultado.itens();
		var de = Math.min(todos.size(), indice * tamanhoPagina);
		var ate = Math.min(todos.size(), de + tamanhoPagina);
		var itens = todos.subList(de, ate).stream()
				.map(item -> new PedidoItemRecurso(item.pedido().getNumero().toString(), item.cliente().nome(),
						item.cliente().email(), item.pedido().getCriadoEm(), dinheiro(item.pedido().getValorTotal()),
						item.pedido().getStatus(), item.pedido().getStatusPagamento(), item.prioridade()))
				.toList();
		return new PesquisaPedidoRecurso(todos.size(), indice, tamanhoPagina, contagem, itens);
	}

	@GetMapping("carteira")
	public CarteiraRecurso carteira() {
		var carteira = servico.consultarCarteira();
		var lancamentos = carteira.getLancamentos().reversed().stream().map(PedidoAdmControlador::paraRecurso)
				.toList();
		return new CarteiraRecurso(carteira.getCodigo().toString(), dinheiro(carteira.getSaldo()), lancamentos);
	}

	@GetMapping("{numero}/visualizacao")
	public PedidoRecurso visualizar(@PathVariable String numero) {
		var identificador = numero(numero);
		var detalhe = servico.detalhar(identificador);
		return paraRecurso(detalhe.pedido(), detalhe.loja(), detalhe.prioridade(),
				servico.criarAutorizacoes(Optional.of(identificador)));
	}

	@PostMapping("{numero}/despachar")
	public PedidoRecurso despachar(@PathVariable String numero, @RequestBody DespachoRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var identificador = numero(numero);
		servico.despachar(identificador, Despacho.informar(requisicao.transportadora(), requisicao.codigoRastreio(),
				requisicao.dataEnvio(), requisicao.previsaoEntrega()));
		return visualizar(identificador.toString());
	}

	@PostMapping("{numero}/rastreio")
	public PedidoRecurso registrarRastreio(@PathVariable String numero, @RequestBody RastreioRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var identificador = numero(numero);
		servico.registrarRastreio(identificador,
				new EventoRastreio(Objects.requireNonNullElse(requisicao.descricao(), ""),
						Objects.requireNonNullElse(requisicao.local(), ""),
						Objects.requireNonNull(requisicao.ocorridoEm(), "Informe a data e hora do evento")));
		return visualizar(identificador.toString());
	}

	@PostMapping("{numero}/entregar")
	public PedidoRecurso confirmarEntrega(@PathVariable String numero, @RequestBody EntregaRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var identificador = numero(numero);
		servico.confirmarEntrega(identificador, ComprovanteEntrega.informar(requisicao.recebedor(),
				requisicao.entregueEm(), requisicao.assinatura()));
		return visualizar(identificador.toString());
	}

	@PostMapping("{numero}/cancelar")
	public PedidoRecurso cancelar(@PathVariable String numero, @RequestBody MotivoRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var identificador = numero(numero);
		encerramentoServico.cancelar(identificador, texto(requisicao.motivo()));
		return visualizar(identificador.toString());
	}

	@PostMapping("{numero}/reembolsar")
	public PedidoRecurso reembolsar(@PathVariable String numero, @RequestBody MotivoRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var identificador = numero(numero);
		encerramentoServico.reembolsar(identificador, texto(requisicao.motivo()));
		return visualizar(identificador.toString());
	}

	/**
	 * Decisão D3: simula a notificação do meio de pagamento de que a transação
	 * foi revogada. Em produção, quem chama é o gateway; aqui, só o administrador.
	 */
	@PostMapping("{numero}/revogar-transacao")
	public PedidoRecurso revogarTransacao(@PathVariable String numero) {
		var identificador = numero(numero);
		if (!servico.criarAutorizacoes(Optional.of(identificador)).getEncerrar()) {
			throw new NaoAutorizadoExcecao("Ação não autorizada");
		}
		encerramentoServico.registrarTransacaoRevogada(identificador);
		return visualizar(identificador.toString());
	}

	private static NumeroPedido numero(String numero) {
		var limpo = Objects.requireNonNull(numero).trim();
		if (!NumeroPedido.ehNumero(limpo)) {
			throw new IllegalArgumentException("Número de pedido inválido: " + limpo);
		}
		return new NumeroPedido(limpo);
	}

	private static Optional<String> texto(@Nullable String valor) {
		return Optional.ofNullable(valor).map(String::trim).filter(v -> !v.isEmpty());
	}

	private static String dinheiro(BigDecimal valor) {
		return valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
	}

	private static LancamentoRecurso paraRecurso(LancamentoCarteira lancamento) {
		return new LancamentoRecurso(lancamento.tipo(), dinheiro(lancamento.efeito()), lancamento.pedido(),
				lancamento.ocorridoEm());
	}

	private static PedidoRecurso paraRecurso(PedidoAdm pedido, Optional<ResumoPedidoLoja> loja,
			PrioridadeDespacho prioridade, PedidoAdmAutorizacoes autorizacoes) {
		var status = pedido.getStatus();
		var podeEncerrar = autorizacoes.getEncerrar() && !status.encerrado();
		var acoes = new AcoesRecurso(autorizacoes.getDespachar() && status == StatusPedidoAdm.PAGO,
				autorizacoes.getDespachar() && status == StatusPedidoAdm.ENVIADO,
				autorizacoes.getEntregar() && status == StatusPedidoAdm.ENVIADO,
				podeEncerrar && (status == StatusPedidoAdm.CRIADO || status == StatusPedidoAdm.PAGO),
				podeEncerrar && status.pagoNoFluxo(), podeEncerrar && status.pagoNoFluxo());
		var custodia = pedido.getCustodia();
		var despacho = pedido.getDespacho().map(d -> new DespachoRecurso(d.transportadora(), d.codigoRastreio(),
				d.dataEnvio(), d.previsaoEntrega()));
		var comprovante = pedido.getComprovante()
				.map(c -> new ComprovanteRecurso(c.recebedor(), c.entregueEm(), c.assinatura()));
		var encerramento = pedido.getEncerramento().map(e -> new EncerramentoRecurso(e.tipo(), e.motivo().orElse(null),
				e.responsavel().map(Object::toString).orElse(null), e.ocorridoEm()));
		var rastreio = pedido.getRastreio().stream()
				.map(e -> new RastreioRecurso(e.descricao(), e.local(), e.ocorridoEm())).toList();
		var itens = loja.map(l -> l.itens().stream().map(i -> new ItemRecurso(i.produto(), i.nome(), i.quantidade(),
				dinheiro(i.precoUnitario()), dinheiro(i.subtotal()))).toList()).orElse(List.of());
		var endereco = loja.map(ResumoPedidoLoja::endereco)
				.map(e -> new EnderecoRecurso(e.logradouro(), e.numero(), e.complemento().orElse(null), e.bairro(),
						e.cidade(), e.uf(), e.cep()))
				.orElse(null);
		return new PedidoRecurso(pedido.getNumero().toString(), loja.map(l -> l.cliente().nome()).orElse(null),
				loja.map(l -> l.cliente().email()).orElse(null), pedido.getComprador().toString(),
				pedido.getMetodoPagamento(), pedido.getCriadoEm(), pedido.getPagoEm().orElse(null), status,
				pedido.getStatusPagamento(), prioridade, custodia.map(c -> c.status()).orElse(null),
				custodia.map(c -> dinheiro(c.valor())).orElse(null),
				loja.map(l -> dinheiro(l.subtotal())).orElse(null), loja.map(l -> dinheiro(l.frete())).orElse(null),
				loja.map(l -> dinheiro(l.desconto())).orElse(null), dinheiro(pedido.getValorTotal()), itens, endereco,
				despacho.orElse(null), rastreio, comprovante.orElse(null), encerramento.orElse(null), acoes);
	}

	public record DespachoRequisicao(@Nullable String transportadora, @Nullable String codigoRastreio,
			@Nullable LocalDate dataEnvio, @Nullable LocalDate previsaoEntrega) {
	}

	public record RastreioRequisicao(@Nullable String descricao, @Nullable String local,
			@Nullable Instant ocorridoEm) {
	}

	public record EntregaRequisicao(@Nullable String recebedor, @Nullable Instant entregueEm,
			@Nullable String assinatura) {
	}

	public record MotivoRequisicao(@Nullable String motivo) {
	}

	public record PesquisaPedidoRecurso(long total, int pagina, int tamanho, Map<StatusPedidoAdm, Long> contagemPorStatus,
			List<PedidoItemRecurso> itens) {
	}

	public record PedidoItemRecurso(String numero, String cliente, String email, Instant criadoEm, String total,
			StatusPedidoAdm status, StatusPagamentoAdm statusPagamento, PrioridadeDespacho prioridade) {
	}

	public record CarteiraRecurso(String codigo, String saldo, List<LancamentoRecurso> lancamentos) {
	}

	public record LancamentoRecurso(TipoLancamentoCarteira tipo, String valor, String pedido, Instant ocorridoEm) {
	}

	public record PedidoRecurso(String numero, @Nullable String cliente, @Nullable String email, String comprador,
			String metodoPagamento, Instant criadoEm, @Nullable Instant pagoEm, StatusPedidoAdm status,
			StatusPagamentoAdm statusPagamento, PrioridadeDespacho prioridade, @Nullable StatusCustodia custodia,
			@Nullable String valorCustodia, @Nullable String subtotal, @Nullable String frete,
			@Nullable String desconto, String total, List<ItemRecurso> itens, @Nullable EnderecoRecurso endereco,
			@Nullable DespachoRecurso despacho, List<RastreioRecurso> rastreio,
			@Nullable ComprovanteRecurso comprovante, @Nullable EncerramentoRecurso encerramento, AcoesRecurso acoes) {
	}

	public record ItemRecurso(String produto, String nome, int quantidade, String precoUnitario, String subtotal) {
	}

	public record EnderecoRecurso(String logradouro, String numero, @Nullable String complemento, String bairro,
			String cidade, String uf, String cep) {
	}

	public record DespachoRecurso(String transportadora, String codigoRastreio, LocalDate dataEnvio,
			LocalDate previsaoEntrega) {
	}

	public record RastreioRecurso(String descricao, String local, Instant ocorridoEm) {
	}

	public record ComprovanteRecurso(String recebedor, Instant entregueEm, String assinatura) {
	}

	public record EncerramentoRecurso(TipoEncerramentoFinanceiro tipo, @Nullable String motivo,
			@Nullable String responsavel, Instant ocorridoEm) {
	}

	/** Botões que a tela mostra, já filtrados pela autorização (RN009) e pelo status atual. */
	public record AcoesRecurso(boolean despachar, boolean registrarRastreio, boolean confirmarEntrega,
			boolean cancelar, boolean reembolsar, boolean revogarTransacao) {
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Visão administrativa de um pedido da loja (F003). Raiz do agregado que guarda
 * o status do fluxo (RN003), o pagamento e a custódia (RN007), o despacho, o
 * rastreio e o comprovante de entrega (RN003, RN004) e o encerramento
 * financeiro (RN005, RN006). Cliente, itens, frete e endereço pertencem ao
 * pedido da loja e são lidos pela SPI {@code IPedidoLojaConsulta} (decisão D2).
 * Imutável: cada comportamento devolve um novo estado.
 */
public final class PedidoAdm implements IAgregado<NumeroPedido> {
	public static final Duration PRAZO_DESPACHO = Duration.ofHours(24);
	public static final int TAMANHO_METODO_PAGAMENTO = 30;

	public static final String APENAS_CRIADO_PAGA = "Apenas pedidos com status CRIADO podem ter o pagamento aprovado";
	public static final String APENAS_PAGO_DESPACHA = "Apenas pedidos com status PAGO podem ser despachados";
	public static final String APENAS_ENVIADO_RASTREIA = "Apenas pedidos com status ENVIADO recebem eventos de rastreio";
	public static final String APENAS_ENVIADO_ENTREGA = "Apenas pedidos com status ENVIADO podem ser entregues";
	public static final String SEM_PULAR_ETAPAS = "O pedido deve seguir CRIADO, PAGO, ENVIADO e ENTREGUE sem pular etapas";

	private final NumeroPedido numero;
	private final UsuarioIdentificador comprador;
	private final String metodoPagamento;
	private final BigDecimal valorTotal;
	private final Instant criadoEm;
	private final StatusPedidoAdm status;
	private final StatusPagamentoAdm statusPagamento;
	private final Optional<Instant> pagoEm;
	private final Optional<Custodia> custodia;
	private final Optional<Despacho> despacho;
	private final List<EventoRastreio> rastreio;
	private final Optional<ComprovanteEntrega> comprovante;
	private final Optional<Encerramento> encerramento;

	public PedidoAdm(NumeroPedido numero, UsuarioIdentificador comprador, String metodoPagamento,
			BigDecimal valorTotal, Instant criadoEm, StatusPedidoAdm status, StatusPagamentoAdm statusPagamento,
			Optional<Instant> pagoEm, Optional<Custodia> custodia, Optional<Despacho> despacho,
			List<EventoRastreio> rastreio, Optional<ComprovanteEntrega> comprovante,
			Optional<Encerramento> encerramento) {
		this.numero = Objects.requireNonNull(numero, "O número do pedido é obrigatório");
		this.comprador = Objects.requireNonNull(comprador, "O comprador do pedido é obrigatório");
		var metodo = Objects.requireNonNull(metodoPagamento, "O método de pagamento é obrigatório").trim();
		Validate.notBlank(metodo, "O método de pagamento é obrigatório");
		Validate.isTrue(metodo.length() <= TAMANHO_METODO_PAGAMENTO,
				"O método de pagamento não pode ter mais de %d caracteres", TAMANHO_METODO_PAGAMENTO);
		this.metodoPagamento = metodo;
		this.valorTotal = Objects.requireNonNull(valorTotal, "O valor total é obrigatório").setScale(2,
				RoundingMode.HALF_UP);
		Validate.isTrue(this.valorTotal.signum() >= 0, "O valor total não pode ser negativo");
		this.criadoEm = Objects.requireNonNull(criadoEm, "A data de criação é obrigatória");
		this.status = Objects.requireNonNull(status, "O status do pedido é obrigatório");
		this.statusPagamento = Objects.requireNonNull(statusPagamento, "O status do pagamento é obrigatório");
		this.pagoEm = Objects.requireNonNull(pagoEm);
		this.custodia = Objects.requireNonNull(custodia);
		this.despacho = Objects.requireNonNull(despacho);
		this.rastreio = Objects.requireNonNull(rastreio).stream()
				.sorted(Comparator.comparing(EventoRastreio::ocorridoEm)).toList();
		this.comprovante = Objects.requireNonNull(comprovante);
		this.encerramento = Objects.requireNonNull(encerramento);
		Validate.isTrue(!status.pagoNoFluxo() || (pagoEm.isPresent() && custodia.isPresent()),
				"Um pedido pago precisa da data do pagamento e da custódia");
		Validate.isTrue(status != StatusPedidoAdm.ENVIADO || despacho.isPresent(),
				"Um pedido enviado precisa dos dados de despacho");
		Validate.isTrue(status != StatusPedidoAdm.ENTREGUE || comprovante.isPresent(),
				"Um pedido entregue precisa do comprovante de entrega");
		Validate.isTrue(!status.encerrado() || encerramento.isPresent(),
				"Um pedido encerrado precisa do registro do encerramento");
	}

	/** Pedido recém-criado na loja, aguardando pagamento. */
	public static PedidoAdm criar(NumeroPedido numero, UsuarioIdentificador comprador, String metodoPagamento,
			BigDecimal valorTotal, Instant criadoEm) {
		return new PedidoAdm(numero, comprador, metodoPagamento, valorTotal, criadoEm, StatusPedidoAdm.CRIADO,
				StatusPagamentoAdm.PENDENTE, Optional.empty(), Optional.empty(), Optional.empty(), List.of(),
				Optional.empty(), Optional.empty());
	}

	private PedidoAdm com(StatusPedidoAdm novoStatus, StatusPagamentoAdm novoPagamento, Optional<Instant> novoPagoEm,
			Optional<Custodia> novaCustodia, Optional<Despacho> novoDespacho, List<EventoRastreio> novoRastreio,
			Optional<ComprovanteEntrega> novoComprovante, Optional<Encerramento> novoEncerramento) {
		return new PedidoAdm(numero, comprador, metodoPagamento, valorTotal, criadoEm, novoStatus, novoPagamento,
				novoPagoEm, novaCustodia, novoDespacho, novoRastreio, novoComprovante, novoEncerramento);
	}

	/** RN007: o pagamento aprovado leva o pedido a PAGO e retém o valor total em custódia. */
	public PedidoAdm aprovarPagamento(Instant agora) {
		Objects.requireNonNull(agora);
		Validate.validState(status == StatusPedidoAdm.CRIADO, APENAS_CRIADO_PAGA);
		return com(StatusPedidoAdm.PAGO, StatusPagamentoAdm.APROVADO, Optional.of(agora),
				Optional.of(Custodia.reter(valorTotal)), despacho, rastreio, comprovante, encerramento);
	}

	/** RN003: só um pedido PAGO é despachado, com todos os dados de envio. */
	public PedidoAdm despachar(Despacho dados) {
		Objects.requireNonNull(dados, Despacho.DADOS_OBRIGATORIOS);
		Validate.validState(status == StatusPedidoAdm.PAGO, APENAS_PAGO_DESPACHA);
		return com(StatusPedidoAdm.ENVIADO, statusPagamento, pagoEm, custodia, Optional.of(dados), rastreio,
				comprovante, encerramento);
	}

	/** RN003: acompanha o trânsito de um pedido ENVIADO. */
	public PedidoAdm registrarRastreio(EventoRastreio evento) {
		Objects.requireNonNull(evento);
		Validate.validState(status == StatusPedidoAdm.ENVIADO, APENAS_ENVIADO_RASTREIA);
		var novoRastreio = new ArrayList<>(rastreio);
		novoRastreio.add(evento);
		return com(status, statusPagamento, pagoEm, custodia, despacho, novoRastreio, comprovante, encerramento);
	}

	/**
	 * RN004 e RN007: só um pedido ENVIADO é entregue, com comprovante completo; a
	 * custódia passa a LIBERADA (o serviço credita a carteira do vendedor). Um
	 * pedido ainda não pago pularia etapas do fluxo (RN003).
	 */
	public PedidoAdm confirmarEntrega(ComprovanteEntrega dados) {
		Objects.requireNonNull(dados, ComprovanteEntrega.COMPROVANTE_INCOMPLETO);
		Validate.validState(status != StatusPedidoAdm.CRIADO, SEM_PULAR_ETAPAS);
		Validate.validState(status == StatusPedidoAdm.ENVIADO, APENAS_ENVIADO_ENTREGA);
		return com(StatusPedidoAdm.ENTREGUE, statusPagamento, pagoEm, custodia.map(Custodia::liberar), despacho,
				rastreio, Optional.of(dados), encerramento);
	}

	/**
	 * RN005 a RN007: encerramento financeiro decidido pela estratégia. O efeito
	 * comum (custódia devolvida ao comprador) é aplicado aqui; o que varia
	 * (pré-condição, status finais e evento) vem da estratégia.
	 */
	public ResultadoEncerramentoPedido encerrar(IEncerramentoFinanceiroPedidoStrategy estrategia,
			Optional<String> motivo, Optional<UsuarioIdentificador> responsavel, Instant agora) {
		Objects.requireNonNull(estrategia);
		Objects.requireNonNull(motivo);
		Objects.requireNonNull(responsavel);
		Objects.requireNonNull(agora);
		estrategia.validar(this, motivo);
		var registro = new Encerramento(estrategia.tipo(), motivo, responsavel, agora);
		var encerrado = com(estrategia.statusFinal(), estrategia.statusPagamentoFinal(this), pagoEm,
				custodia.map(Custodia::devolver), despacho, rastreio, comprovante, Optional.of(registro));
		var valorDevolvido = custodia.map(Custodia::valor).orElse(BigDecimal.ZERO.setScale(2));
		var evento = estrategia.evento().map(tipo -> new EventoPedidoAdm(tipo, numero, valorDevolvido,
				registro.motivo(), agora));
		return new ResultadoEncerramentoPedido(encerrado, custodia, valorDevolvido, evento);
	}

	/** RN008: PAGO há mais de 24 horas sem despacho tem prioridade ALTA. */
	public PrioridadeDespacho prioridade(Instant agora) {
		Objects.requireNonNull(agora);
		var vencido = status == StatusPedidoAdm.PAGO
				&& pagoEm.map(pago -> Duration.between(pago, agora).compareTo(PRAZO_DESPACHO) > 0).orElse(false);
		return vencido ? PrioridadeDespacho.ALTA : PrioridadeDespacho.NORMAL;
	}

	/** Evento de negócio do próprio pedido (pagamento ou entrega), com o valor total. */
	public EventoPedidoAdm evento(TipoEventoPedidoAdm tipo, Instant agora) {
		return new EventoPedidoAdm(tipo, numero, valorTotal, Optional.empty(), agora);
	}

	@Override
	public Optional<NumeroPedido> getIdentificador() {
		return Optional.of(numero);
	}

	public NumeroPedido getNumero() {
		return numero;
	}

	public UsuarioIdentificador getComprador() {
		return comprador;
	}

	public String getMetodoPagamento() {
		return metodoPagamento;
	}

	public BigDecimal getValorTotal() {
		return valorTotal;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public StatusPedidoAdm getStatus() {
		return status;
	}

	public StatusPagamentoAdm getStatusPagamento() {
		return statusPagamento;
	}

	public Optional<Instant> getPagoEm() {
		return pagoEm;
	}

	public Optional<Custodia> getCustodia() {
		return custodia;
	}

	public Optional<Despacho> getDespacho() {
		return despacho;
	}

	public List<EventoRastreio> getRastreio() {
		return rastreio;
	}

	public Optional<ComprovanteEntrega> getComprovante() {
		return comprovante;
	}

	public Optional<Encerramento> getEncerramento() {
		return encerramento;
	}
}

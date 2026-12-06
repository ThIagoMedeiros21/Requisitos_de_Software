package com.cesar.tgchub.tcghub.dominio.loja.compra;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.frete.TarifaFrete;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class Pedido implements IAgregado<PedidoIdentificador> {
	public static final int PRAZO_EXPIRACAO_MINUTOS = 30;
	public static final BigDecimal PERCENTUAL_DESCONTO_PIX = new BigDecimal("0.05");

	private final Optional<PedidoIdentificador> identificador;
	private final UsuarioIdentificador comprador;
	private final Optional<UsuarioIdentificador> destinatario;
	private final List<ItemPedido> itens;
	private final EnderecoEntrega enderecoEntrega;
	private final TarifaFrete frete;
	private final Envio envio;
	private final List<TentativaPagamento> tentativas;
	private final Optional<TentativaPagamentoIdentificador> tentativaVigente;
	private final List<EventoPedido> eventos;
	private final List<ConciliacaoPagamento> conciliacoes;
	private final TipoPedido tipo;
	private final StatusPedido status;
	private final MetodoPagamento metodoPagamentoAtual;
	private final BigDecimal subtotalProdutos;
	private final BigDecimal valorFrete;
	private final BigDecimal valorDesconto;
	private final BigDecimal valorTotal;
	private final Instant criadoEm;
	private final Instant expiraEm;
	private final Optional<Instant> pagoEm;

	public Pedido(Optional<PedidoIdentificador> identificador, UsuarioIdentificador comprador,
			Optional<UsuarioIdentificador> destinatario, List<ItemPedido> itens, EnderecoEntrega enderecoEntrega,
			TarifaFrete frete, Envio envio, List<TentativaPagamento> tentativas,
			Optional<TentativaPagamentoIdentificador> tentativaVigente, List<EventoPedido> eventos,
			List<ConciliacaoPagamento> conciliacoes, TipoPedido tipo, StatusPedido status,
			MetodoPagamento metodoPagamentoAtual, BigDecimal subtotalProdutos, BigDecimal valorFrete,
			BigDecimal valorDesconto, BigDecimal valorTotal, Instant criadoEm, Instant expiraEm,
			Optional<Instant> pagoEm) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador não pode ser nulo");
		this.comprador = Objects.requireNonNull(comprador, "O comprador do pedido é obrigatório");
		this.destinatario = Objects.requireNonNull(destinatario, "O destinatário opcional não pode ser nulo");
		Objects.requireNonNull(itens, "A lista de itens do pedido não pode ser nula");
		Validate.isTrue(!itens.isEmpty(), "O pedido deve possuir ao menos um item");
		this.itens = List.copyOf(itens);
		this.enderecoEntrega = Objects.requireNonNull(enderecoEntrega, "O endereço de entrega é obrigatório");
		this.frete = Objects.requireNonNull(frete, "A tarifa de frete é obrigatória");
		this.envio = Objects.requireNonNull(envio, "O envio é obrigatório");
		Objects.requireNonNull(tentativas, "A lista de tentativas não pode ser nula");
		this.tentativas = List.copyOf(tentativas);
		this.tentativaVigente = Objects.requireNonNull(tentativaVigente, "A tentativa vigente opcional não pode ser nula");
		Objects.requireNonNull(eventos, "A lista de eventos não pode ser nula");
		this.eventos = List.copyOf(eventos);
		Objects.requireNonNull(conciliacoes, "A lista de conciliações não pode ser nula");
		this.conciliacoes = List.copyOf(conciliacoes);
		this.tipo = Objects.requireNonNull(tipo, "O tipo do pedido é obrigatório");
		this.status = Objects.requireNonNull(status, "O status do pedido é obrigatório");
		this.metodoPagamentoAtual = Objects.requireNonNull(metodoPagamentoAtual,
				"O método de pagamento atual é obrigatório");
		this.subtotalProdutos = validarMonetario(subtotalProdutos, "O subtotal dos produtos");
		this.valorFrete = validarMonetario(valorFrete, "O valor do frete");
		this.valorDesconto = validarMonetario(valorDesconto, "O valor do desconto");
		this.valorTotal = validarMonetario(valorTotal, "O valor total");
		this.criadoEm = Objects.requireNonNull(criadoEm, "A data de criação é obrigatória");
		this.expiraEm = Objects.requireNonNull(expiraEm, "A data de expiração é obrigatória");
		this.pagoEm = Objects.requireNonNull(pagoEm, "A data de pagamento opcional não pode ser nula");
	}

	private static BigDecimal validarMonetario(BigDecimal valor, String campo) {
		Objects.requireNonNull(valor, campo + " é obrigatório");
		Validate.isTrue(valor.compareTo(BigDecimal.ZERO) >= 0, "%s não pode ser negativo", campo);
		return valor.setScale(2, RoundingMode.HALF_UP);
	}

	public static BigDecimal calcularSubtotal(List<ItemPedido> itens) {
		Objects.requireNonNull(itens, "Os itens do pedido são obrigatórios");
		return itens.stream()
				.map(ItemPedido::getSubtotalItem)
				.reduce(BigDecimal.ZERO, BigDecimal::add)
				.setScale(2, RoundingMode.HALF_UP);
	}

	public static BigDecimal calcularDesconto(MetodoPagamento metodo, BigDecimal subtotalProdutos) {
		Objects.requireNonNull(metodo, "O método de pagamento é obrigatório");
		Objects.requireNonNull(subtotalProdutos, "O subtotal dos produtos é obrigatório");
		if (metodo == MetodoPagamento.PIX) {
			return subtotalProdutos.multiply(PERCENTUAL_DESCONTO_PIX).setScale(2, RoundingMode.HALF_UP);
		}
		return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
	}

	public static BigDecimal calcularTotal(BigDecimal subtotalProdutos, BigDecimal valorFrete,
			BigDecimal valorDesconto) {
		Objects.requireNonNull(subtotalProdutos, "O subtotal é obrigatório");
		Objects.requireNonNull(valorFrete, "O valor do frete é obrigatório");
		Objects.requireNonNull(valorDesconto, "O valor do desconto é obrigatório");
		return subtotalProdutos.add(valorFrete).subtract(valorDesconto).setScale(2, RoundingMode.HALF_UP);
	}

	public static Pedido criar(UsuarioIdentificador comprador, Optional<UsuarioIdentificador> destinatario,
			List<ItemPedido> itens, EnderecoEntrega enderecoEntrega, TarifaFrete frete,
			MetodoPagamento metodoPagamento, Instant criadoEm) {
		Objects.requireNonNull(comprador, "O comprador é obrigatório");
		Objects.requireNonNull(destinatario, "O destinatário não pode ser nulo");
		Objects.requireNonNull(itens, "Os itens são obrigatórios");
		Objects.requireNonNull(enderecoEntrega, "O endereço de entrega é obrigatório");
		Objects.requireNonNull(frete, "A tarifa de frete é obrigatória");
		Objects.requireNonNull(metodoPagamento, "O método de pagamento é obrigatório");
		Objects.requireNonNull(criadoEm, "A data de criação é obrigatória");

		var subtotal = calcularSubtotal(itens);
		var valorFrete = frete.getValor();
		var desconto = calcularDesconto(metodoPagamento, subtotal);
		var total = calcularTotal(subtotal, valorFrete, desconto);
		var expiraEm = criadoEm.plus(PRAZO_EXPIRACAO_MINUTOS, ChronoUnit.MINUTES);
		var tentativaId = new TentativaPagamentoIdentificador("TENT-1");
		var tentativaInicial = new TentativaPagamento(tentativaId, metodoPagamento, total,
				StatusTentativaPagamento.PENDENTE, Optional.empty(), criadoEm, Optional.empty());
		var eventoCriacao = new EventoPedido("PEDIDO_CRIADO",
				"Pedido criado com reserva válida por 30 minutos.", criadoEm);

		return new Pedido(Optional.empty(), comprador, destinatario, itens, enderecoEntrega, frete,
				Envio.aguardandoPagamento(), List.of(tentativaInicial), Optional.of(tentativaId),
				List.of(eventoCriacao), List.of(), TipoPedido.COMPRA_DIRETA, StatusPedido.PENDENTE,
				metodoPagamento, subtotal, valorFrete, desconto, total, criadoEm, expiraEm, Optional.empty());
	}

	public static Pedido criarPresente(UsuarioIdentificador comprador, UsuarioIdentificador destinatario,
			List<ItemPedido> itens, EnderecoEntrega enderecoEntrega, TarifaFrete frete,
			MetodoPagamento metodoPagamento, Instant criadoEm) {
		Objects.requireNonNull(comprador, "O comprador é obrigatório");
		Objects.requireNonNull(destinatario, "O destinatário do presente é obrigatório");
		Validate.isTrue(!comprador.equals(destinatario), "Não é permitido criar pedido de presente para si mesmo");
		Objects.requireNonNull(itens, "Os itens são obrigatórios");
		Objects.requireNonNull(enderecoEntrega, "O endereço de entrega é obrigatório");
		Objects.requireNonNull(frete, "A tarifa de frete é obrigatória");
		Objects.requireNonNull(metodoPagamento, "O método de pagamento é obrigatório");
		Objects.requireNonNull(criadoEm, "A data de criação é obrigatória");

		var subtotal = calcularSubtotal(itens);
		var valorFrete = frete.getValor();
		var desconto = calcularDesconto(metodoPagamento, subtotal);
		var total = calcularTotal(subtotal, valorFrete, desconto);
		var expiraEm = criadoEm.plus(PRAZO_EXPIRACAO_MINUTOS, ChronoUnit.MINUTES);
		var tentativaId = new TentativaPagamentoIdentificador("TENT-1");
		var tentativaInicial = new TentativaPagamento(tentativaId, metodoPagamento, total,
				StatusTentativaPagamento.PENDENTE, Optional.empty(), criadoEm, Optional.empty());
		var eventoCriacao = new EventoPedido("PEDIDO_CRIADO",
				"Pedido de presente criado com reserva válida por 30 minutos.", criadoEm);

		return new Pedido(Optional.empty(), comprador, Optional.of(destinatario), itens, enderecoEntrega, frete,
				Envio.aguardandoPagamento(), List.of(tentativaInicial), Optional.of(tentativaId),
				List.of(eventoCriacao), List.of(), TipoPedido.PRESENTE, StatusPedido.PENDENTE, metodoPagamento,
				subtotal, valorFrete, desconto, total, criadoEm, expiraEm, Optional.empty());
	}

	public boolean estaExpirado(Instant agora) {
		Objects.requireNonNull(agora, "O momento atual é obrigatório");
		return status == StatusPedido.PENDENTE && agora.isAfter(expiraEm);
	}

	public Optional<TentativaPagamento> buscarTentativa(TentativaPagamentoIdentificador tentativaId) {
		Objects.requireNonNull(tentativaId, "O identificador da tentativa é obrigatório");
		return tentativas.stream().filter(t -> t.getIdentificador().equals(tentativaId)).findFirst();
	}

	public Pedido iniciarTentativa(MetodoPagamento metodo, Instant agora) {
		Objects.requireNonNull(metodo, "O método de pagamento é obrigatório");
		Objects.requireNonNull(agora, "O momento da nova tentativa é obrigatório");
		Validate.validState(status == StatusPedido.PENDENTE && !estaExpirado(agora),
				"Não é possível iniciar nova tentativa porque o pedido está expirado ou cancelado");

		var novasTentativas = new ArrayList<TentativaPagamento>(tentativas.size() + 1);
		for (var tentativa : tentativas) {
			if (tentativa.getStatus() == StatusTentativaPagamento.PENDENTE) {
				novasTentativas.add(tentativa.invalidar(agora));
			} else {
				novasTentativas.add(tentativa);
			}
		}

		var novoDesconto = calcularDesconto(metodo, subtotalProdutos);
		var novoTotal = calcularTotal(subtotalProdutos, valorFrete, novoDesconto);
		var novoId = new TentativaPagamentoIdentificador("TENT-" + (novasTentativas.size() + 1));
		var novaTentativa = new TentativaPagamento(novoId, metodo, novoTotal, StatusTentativaPagamento.PENDENTE,
				Optional.empty(), agora, Optional.empty());
		novasTentativas.add(novaTentativa);

		var novosEventos = new ArrayList<>(eventos);
		novosEventos.add(new EventoPedido("TENTATIVA_PAGAMENTO_INICIADA",
				"Nova tentativa %s iniciada via %s no valor de %s.".formatted(novoId, metodo, novoTotal), agora));

		return new Pedido(identificador, comprador, destinatario, itens, enderecoEntrega, frete, envio,
				novasTentativas, Optional.of(novoId), novosEventos, conciliacoes, tipo, status, metodo,
				subtotalProdutos, valorFrete, novoDesconto, novoTotal, criadoEm, expiraEm, pagoEm);
	}

	public Pedido recusarTentativa(TentativaPagamentoIdentificador tentativaId, Optional<String> motivo, Instant agora) {
		Objects.requireNonNull(tentativaId, "O identificador da tentativa é obrigatório");
		Objects.requireNonNull(motivo, "O motivo não pode ser nulo");
		Objects.requireNonNull(agora, "O momento da recusa é obrigatório");
		Validate.validState(status == StatusPedido.PENDENTE,
				"Somente pedidos pendentes podem registrar recusa de tentativa");

		int indice = indiceTentativa(tentativaId);
		if (indice < 0) {
			throw new AgregadoInexistenteExcecao("Tentativa de pagamento inexistente: " + tentativaId);
		}
		var novasTentativas = new ArrayList<>(tentativas);
		novasTentativas.set(indice, novasTentativas.get(indice).recusar(agora));

		var descricaoMotivo = motivo.map(String::trim).filter(v -> !v.isEmpty())
				.map(m -> " Motivo: " + m)
				.orElse("");
		var novosEventos = new ArrayList<>(eventos);
		novosEventos.add(new EventoPedido("PAGAMENTO_RECUSADO",
				"Tentativa %s recusada.%s".formatted(tentativaId, descricaoMotivo), agora));

		return new Pedido(identificador, comprador, destinatario, itens, enderecoEntrega, frete, envio,
				novasTentativas, tentativaVigente, novosEventos, conciliacoes, tipo, status, metodoPagamentoAtual,
				subtotalProdutos, valorFrete, valorDesconto, valorTotal, criadoEm, expiraEm, pagoEm);
	}

	public ResultadoConfirmacaoPagamento confirmarPagamento(Optional<TentativaPagamentoIdentificador> tentativaIdOpt,
			MetodoPagamento metodo, BigDecimal valorRecebido, Optional<String> referenciaExterna, Instant agora) {
		Objects.requireNonNull(tentativaIdOpt, "A tentativa opcional não pode ser nula");
		Objects.requireNonNull(metodo, "O método de pagamento é obrigatório");
		Objects.requireNonNull(valorRecebido, "O valor recebido é obrigatório");
		Validate.isTrue(valorRecebido.compareTo(BigDecimal.ZERO) >= 0, "O valor recebido não pode ser negativo");
		Objects.requireNonNull(referenciaExterna, "A referência externa não pode ser nula");
		Objects.requireNonNull(agora, "O momento da confirmação é obrigatório");

		var valorNormalizado = valorRecebido.setScale(2, RoundingMode.HALF_UP);
		var alvoId = tentativaIdOpt.or(() -> tentativaVigente);

		if (status == StatusPedido.PAGO) {
			var aprovadaOpt = tentativas.stream()
					.filter(t -> t.getStatus() == StatusTentativaPagamento.APROVADA)
					.findFirst();
			if (aprovadaOpt.isPresent()) {
				var aprovada = aprovadaOpt.get();
				boolean mesmaTentativa = alvoId.isEmpty() || alvoId.get().equals(aprovada.getIdentificador());
				if (mesmaTentativa && metodo == aprovada.getMetodo()
						&& valorNormalizado.compareTo(aprovada.getValor()) == 0) {
					return new ResultadoConfirmacaoPagamento(this, false);
				}
			}
			var conciliado = adicionarConciliacao(alvoId, metodo, valorNormalizado, Optional.of(valorTotal),
					"Confirmação duplicada ou divergente recebida após aprovação do pedido",
					StatusConciliacao.ESTORNO_REGISTRADO, referenciaExterna, agora);
			return new ResultadoConfirmacaoPagamento(conciliado, false);
		}

		if (status == StatusPedido.CANCELADO || status == StatusPedido.REEMBOLSADO || estaExpirado(agora)) {
			var conciliado = adicionarConciliacao(alvoId, metodo, valorNormalizado, Optional.of(valorTotal),
					"Pagamento tardio recebido para pedido cancelado ou expirado",
					StatusConciliacao.ESTORNO_REGISTRADO, referenciaExterna, agora);
			return new ResultadoConfirmacaoPagamento(conciliado, false);
		}

		if (alvoId.isEmpty()) {
			var conciliado = adicionarConciliacao(Optional.empty(), metodo, valorNormalizado, Optional.of(valorTotal),
					"Confirmação recebida sem tentativa de pagamento vigente",
					StatusConciliacao.ESTORNO_REGISTRADO, referenciaExterna, agora);
			return new ResultadoConfirmacaoPagamento(conciliado, false);
		}

		int indiceAlvo = indiceTentativa(alvoId.get());
		if (indiceAlvo < 0) {
			throw new AgregadoInexistenteExcecao("Tentativa de pagamento inexistente: " + alvoId.get());
		}

		var tentativaAlvo = tentativas.get(indiceAlvo);
		boolean ehVigente = tentativaVigente.isPresent() && tentativaVigente.get().equals(tentativaAlvo.getIdentificador());
		if (!ehVigente || tentativaAlvo.getStatus() != StatusTentativaPagamento.PENDENTE) {
			var valorEsperado = tentativaVigente.flatMap(this::buscarTentativa).map(TentativaPagamento::getValor);
			var conciliado = adicionarConciliacao(Optional.of(tentativaAlvo.getIdentificador()), metodo,
					valorNormalizado, valorEsperado,
					"Confirmação tardia recebida para tentativa invalidada ou já encerrada",
					StatusConciliacao.ESTORNO_REGISTRADO, referenciaExterna, agora);
			return new ResultadoConfirmacaoPagamento(conciliado, false);
		}

		if (metodo != tentativaAlvo.getMetodo() || valorNormalizado.compareTo(tentativaAlvo.getValor()) != 0) {
			var conciliado = adicionarConciliacao(Optional.of(tentativaAlvo.getIdentificador()), metodo,
					valorNormalizado, Optional.of(tentativaAlvo.getValor()),
					"Valor ou método divergente do autorizado na tentativa vigente",
					StatusConciliacao.PENDENTE_ANALISE, referenciaExterna, agora);
			return new ResultadoConfirmacaoPagamento(conciliado, false);
		}

		var novasTentativas = new ArrayList<>(tentativas);
		novasTentativas.set(indiceAlvo, tentativaAlvo.aprovar(referenciaExterna, agora));
		var novosEventos = new ArrayList<>(eventos);
		novosEventos.add(new EventoPedido("PAGAMENTO_APROVADO",
				"Pagamento aprovado na tentativa %s via %s.".formatted(tentativaAlvo.getIdentificador(), metodo),
				agora));

		var atualizado = new Pedido(identificador, comprador, destinatario, itens, enderecoEntrega, frete,
				envio.emPreparacao(), novasTentativas, tentativaVigente, novosEventos, conciliacoes, tipo,
				StatusPedido.PAGO, metodo, subtotalProdutos, valorFrete, valorDesconto, valorTotal, criadoEm,
				expiraEm, Optional.of(agora));
		return new ResultadoConfirmacaoPagamento(atualizado, true);
	}

	private Pedido adicionarConciliacao(Optional<TentativaPagamentoIdentificador> tentativaId,
			MetodoPagamento metodo, BigDecimal valorRecebido, Optional<BigDecimal> valorEsperado, String motivo,
			StatusConciliacao statusConciliacao, Optional<String> referenciaExterna, Instant agora) {
		var concId = new ConciliacaoPagamentoIdentificador("CONC-" + (conciliacoes.size() + 1));
		var registro = new ConciliacaoPagamento(concId, tentativaId, metodo, valorRecebido, valorEsperado, motivo,
				statusConciliacao, referenciaExterna, agora);
		var novasConciliacoes = new ArrayList<>(conciliacoes);
		novasConciliacoes.add(registro);
		var novosEventos = new ArrayList<>(eventos);
		novosEventos.add(new EventoPedido("CONCILIACAO_REGISTRADA", motivo, agora));

		return new Pedido(identificador, comprador, destinatario, itens, enderecoEntrega, frete, envio, tentativas,
				tentativaVigente, novosEventos, novasConciliacoes, tipo, status, metodoPagamentoAtual,
				subtotalProdutos, valorFrete, valorDesconto, valorTotal, criadoEm, expiraEm, pagoEm);
	}

	public Pedido expirar(Instant agora) {
		Objects.requireNonNull(agora, "O momento da expiração é obrigatório");
		Validate.validState(status == StatusPedido.PENDENTE && estaExpirado(agora),
				"Somente pedidos pendentes após o prazo de 30 minutos podem ser expirados");

		var novasTentativas = invalidarTentativasPendentes(agora);
		var novosEventos = new ArrayList<>(eventos);
		novosEventos.add(new EventoPedido("PEDIDO_EXPIRADO",
				"Pedido cancelado automaticamente por expiração do prazo de 30 minutos.", agora));

		return new Pedido(identificador, comprador, destinatario, itens, enderecoEntrega, frete, envio,
				novasTentativas, Optional.empty(), novosEventos, conciliacoes, tipo, StatusPedido.CANCELADO,
				metodoPagamentoAtual, subtotalProdutos, valorFrete, valorDesconto, valorTotal, criadoEm, expiraEm,
				pagoEm);
	}

	public Pedido cancelar(Instant agora) {
		Objects.requireNonNull(agora, "O momento do cancelamento é obrigatório");
		Validate.validState(status == StatusPedido.PENDENTE,
				"Somente pedidos pendentes podem ser cancelados pelo cliente");

		var novasTentativas = invalidarTentativasPendentes(agora);
		var novosEventos = new ArrayList<>(eventos);
		novosEventos.add(new EventoPedido("PEDIDO_CANCELADO", "Pedido cancelado pelo comprador.", agora));

		return new Pedido(identificador, comprador, destinatario, itens, enderecoEntrega, frete, envio,
				novasTentativas, Optional.empty(), novosEventos, conciliacoes, tipo, StatusPedido.CANCELADO,
				metodoPagamentoAtual, subtotalProdutos, valorFrete, valorDesconto, valorTotal, criadoEm, expiraEm,
				pagoEm);
	}

	public Pedido reembolsar(Instant agora) {
		Objects.requireNonNull(agora, "O momento do reembolso é obrigatório");
		Validate.validState(status == StatusPedido.PAGO, "Somente pedidos pagos podem ser reembolsados");

		var novosEventos = new ArrayList<>(eventos);
		novosEventos.add(new EventoPedido("PEDIDO_REEMBOLSADO", "Pedido reembolsado.", agora));

		return new Pedido(identificador, comprador, destinatario, itens, enderecoEntrega, frete, envio, tentativas,
				tentativaVigente, novosEventos, conciliacoes, tipo, StatusPedido.REEMBOLSADO, metodoPagamentoAtual,
				subtotalProdutos, valorFrete, valorDesconto, valorTotal, criadoEm, expiraEm, pagoEm);
	}

	public Pedido postarEnvio(String codigoRastreio, Instant postadoEm) {
		Validate.validState(status == StatusPedido.PAGO, "Somente pedidos pagos podem ser postados");
		var novoEnvio = envio.postar(codigoRastreio, postadoEm);
		var novosEventos = new ArrayList<>(eventos);
		novosEventos.add(new EventoPedido("ENVIO_POSTADO",
				"Pedido postado com código de rastreio %s.".formatted(novoEnvio.getCodigoRastreio().orElse("")),
				postadoEm));

		return new Pedido(identificador, comprador, destinatario, itens, enderecoEntrega, frete, novoEnvio, tentativas,
				tentativaVigente, novosEventos, conciliacoes, tipo, status, metodoPagamentoAtual, subtotalProdutos,
				valorFrete, valorDesconto, valorTotal, criadoEm, expiraEm, pagoEm);
	}

	public Pedido marcarEntregue(Instant entregueEm) {
		Validate.validState(status == StatusPedido.PAGO, "Somente pedidos pagos podem ser marcados como entregues");
		var novoEnvio = envio.marcarEntregue(entregueEm);
		var novosEventos = new ArrayList<>(eventos);
		novosEventos.add(new EventoPedido("ENVIO_ENTREGUE", "Pedido entregue ao destinatário.", entregueEm));

		return new Pedido(identificador, comprador, destinatario, itens, enderecoEntrega, frete, novoEnvio, tentativas,
				tentativaVigente, novosEventos, conciliacoes, tipo, status, metodoPagamentoAtual, subtotalProdutos,
				valorFrete, valorDesconto, valorTotal, criadoEm, expiraEm, pagoEm);
	}

	private List<TentativaPagamento> invalidarTentativasPendentes(Instant agora) {
		var atualizadas = new ArrayList<TentativaPagamento>(tentativas.size());
		for (var tentativa : tentativas) {
			if (tentativa.getStatus() == StatusTentativaPagamento.PENDENTE) {
				atualizadas.add(tentativa.invalidar(agora));
			} else {
				atualizadas.add(tentativa);
			}
		}
		return atualizadas;
	}

	private int indiceTentativa(TentativaPagamentoIdentificador tentativaId) {
		for (int i = 0; i < tentativas.size(); i++) {
			if (tentativas.get(i).getIdentificador().equals(tentativaId)) {
				return i;
			}
		}
		return -1;
	}

	@Override
	public Optional<PedidoIdentificador> getIdentificador() {
		return identificador;
	}

	public UsuarioIdentificador getComprador() {
		return comprador;
	}

	public Optional<UsuarioIdentificador> getDestinatario() {
		return destinatario;
	}

	public List<ItemPedido> getItens() {
		return itens;
	}

	public EnderecoEntrega getEnderecoEntrega() {
		return enderecoEntrega;
	}

	public TarifaFrete getFrete() {
		return frete;
	}

	public Envio getEnvio() {
		return envio;
	}

	public List<TentativaPagamento> getTentativas() {
		return tentativas;
	}

	public Optional<TentativaPagamentoIdentificador> getTentativaVigente() {
		return tentativaVigente;
	}

	public List<EventoPedido> getEventos() {
		return eventos;
	}

	public List<ConciliacaoPagamento> getConciliacoes() {
		return conciliacoes;
	}

	public TipoPedido getTipo() {
		return tipo;
	}

	public StatusPedido getStatus() {
		return status;
	}

	public MetodoPagamento getMetodoPagamentoAtual() {
		return metodoPagamentoAtual;
	}

	public BigDecimal getSubtotalProdutos() {
		return subtotalProdutos;
	}

	public BigDecimal getValorFrete() {
		return valorFrete;
	}

	public BigDecimal getValorDesconto() {
		return valorDesconto;
	}

	public BigDecimal getValorTotal() {
		return valorTotal;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Instant getExpiraEm() {
		return expiraEm;
	}

	public Optional<Instant> getPagoEm() {
		return pagoEm;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (Pedido) objeto;
		return identificador.equals(outro.identificador) && comprador.equals(outro.comprador)
				&& destinatario.equals(outro.destinatario) && itens.equals(outro.itens)
				&& enderecoEntrega.equals(outro.enderecoEntrega) && frete.equals(outro.frete)
				&& envio.equals(outro.envio) && tentativas.equals(outro.tentativas)
				&& tentativaVigente.equals(outro.tentativaVigente) && eventos.equals(outro.eventos)
				&& conciliacoes.equals(outro.conciliacoes) && tipo == outro.tipo && status == outro.status
				&& metodoPagamentoAtual == outro.metodoPagamentoAtual
				&& subtotalProdutos.equals(outro.subtotalProdutos) && valorFrete.equals(outro.valorFrete)
				&& valorDesconto.equals(outro.valorDesconto) && valorTotal.equals(outro.valorTotal)
				&& criadoEm.equals(outro.criadoEm) && expiraEm.equals(outro.expiraEm) && pagoEm.equals(outro.pagoEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, comprador, destinatario, itens, enderecoEntrega, frete, envio, tentativas,
				tentativaVigente, eventos, conciliacoes, tipo, status, metodoPagamentoAtual, subtotalProdutos,
				valorFrete, valorDesconto, valorTotal, criadoEm, expiraEm, pagoEm);
	}
}

package com.cesar.tgchub.tcghub.aplicacao.loja.compra;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.MetodoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusEnvio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.TipoPedido;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

public final class PedidoProjecao implements IProjecao<Pedido> {
	private final PedidoIdentificador identificador;
	private final UsuarioIdentificador comprador;
	private final Optional<UsuarioIdentificador> destinatario;
	private final TipoPedido tipo;
	private final StatusPedido status;
	private final MetodoPagamento metodoPagamentoAtual;
	private final BigDecimal subtotalProdutos;
	private final BigDecimal valorFrete;
	private final BigDecimal valorDesconto;
	private final BigDecimal valorTotal;
	private final ModalidadeFrete freteModalidade;
	private final int fretePrazoDias;
	private final StatusEnvio statusEnvio;
	private final Optional<String> codigoRastreio;
	private final int quantidadeItens;
	private final Instant criadoEm;
	private final Instant expiraEm;
	private final Optional<Instant> pagoEm;

	public PedidoProjecao(PedidoIdentificador identificador, UsuarioIdentificador comprador,
			Optional<UsuarioIdentificador> destinatario, TipoPedido tipo, StatusPedido status,
			MetodoPagamento metodoPagamentoAtual, BigDecimal subtotalProdutos, BigDecimal valorFrete,
			BigDecimal valorDesconto, BigDecimal valorTotal, ModalidadeFrete freteModalidade, int fretePrazoDias,
			StatusEnvio statusEnvio, Optional<String> codigoRastreio, int quantidadeItens, Instant criadoEm,
			Instant expiraEm, Optional<Instant> pagoEm) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador do pedido é obrigatório");
		this.comprador = Objects.requireNonNull(comprador, "O comprador do pedido é obrigatório");
		this.destinatario = Objects.requireNonNull(destinatario, "O destinatário opcional não pode ser nulo");
		this.tipo = Objects.requireNonNull(tipo, "O tipo do pedido é obrigatório");
		this.status = Objects.requireNonNull(status, "O status do pedido é obrigatório");
		this.metodoPagamentoAtual = Objects.requireNonNull(metodoPagamentoAtual,
				"O método de pagamento é obrigatório");
		this.subtotalProdutos = validarMonetario(subtotalProdutos, "O subtotal");
		this.valorFrete = validarMonetario(valorFrete, "O valor do frete");
		this.valorDesconto = validarMonetario(valorDesconto, "O valor do desconto");
		this.valorTotal = validarMonetario(valorTotal, "O valor total");
		this.freteModalidade = Objects.requireNonNull(freteModalidade, "A modalidade de frete é obrigatória");
		Validate.isTrue(fretePrazoDias > 0, "O prazo de entrega deve ser positivo");
		this.fretePrazoDias = fretePrazoDias;
		this.statusEnvio = Objects.requireNonNull(statusEnvio, "O status do envio é obrigatório");
		this.codigoRastreio = Objects.requireNonNull(codigoRastreio, "O código de rastreio não pode ser nulo");
		Validate.isTrue(quantidadeItens >= 0, "A quantidade de itens não pode ser negativa");
		this.quantidadeItens = quantidadeItens;
		this.criadoEm = Objects.requireNonNull(criadoEm, "A data de criação é obrigatória");
		this.expiraEm = Objects.requireNonNull(expiraEm, "A data de expiração é obrigatória");
		this.pagoEm = Objects.requireNonNull(pagoEm, "A data de pagamento não pode ser nula");
	}

	public PedidoProjecao(String codigo, String comprador, @Nullable String destinatario, String tipo, String status,
			String metodoPagamentoAtual, BigDecimal subtotalProdutos, BigDecimal valorFrete, BigDecimal valorDesconto,
			BigDecimal valorTotal, String freteModalidade, int fretePrazoDias, String statusEnvio,
			@Nullable String codigoRastreio, int quantidadeItens, Instant criadoEm, Instant expiraEm,
			@Nullable Instant pagoEm) {
		this(new PedidoIdentificador(codigo), new UsuarioIdentificador(comprador),
				Optional.ofNullable(destinatario).map(String::trim).filter(v -> !v.isEmpty())
						.map(UsuarioIdentificador::new),
				TipoPedido.valueOf(tipo), StatusPedido.valueOf(status), MetodoPagamento.deTexto(metodoPagamentoAtual),
				subtotalProdutos, valorFrete, valorDesconto, valorTotal, ModalidadeFrete.deTexto(freteModalidade),
				fretePrazoDias, StatusEnvio.valueOf(statusEnvio),
				Optional.ofNullable(codigoRastreio).map(String::trim).filter(v -> !v.isEmpty()), quantidadeItens,
				criadoEm, expiraEm, Optional.ofNullable(pagoEm));
	}

	private static BigDecimal validarMonetario(BigDecimal valor, String campo) {
		Objects.requireNonNull(valor, campo + " é obrigatório");
		Validate.isTrue(valor.compareTo(BigDecimal.ZERO) >= 0, "%s não pode ser negativo", campo);
		return valor.setScale(2, RoundingMode.HALF_UP);
	}

	public PedidoIdentificador getIdentificador() {
		return identificador;
	}

	public UsuarioIdentificador getComprador() {
		return comprador;
	}

	public Optional<UsuarioIdentificador> getDestinatario() {
		return destinatario;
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

	public ModalidadeFrete getFreteModalidade() {
		return freteModalidade;
	}

	public int getFretePrazoDias() {
		return fretePrazoDias;
	}

	public StatusEnvio getStatusEnvio() {
		return statusEnvio;
	}

	public Optional<String> getCodigoRastreio() {
		return codigoRastreio;
	}

	public int getQuantidadeItens() {
		return quantidadeItens;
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
}

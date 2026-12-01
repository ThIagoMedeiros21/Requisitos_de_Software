package com.cesar.tgchub.tcghub.dominio.loja.compra;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class ResumoCheckout implements IObjetoValor {
	private final BigDecimal subtotalProdutos;
	private final BigDecimal valorFrete;
	private final BigDecimal valorDesconto;
	private final BigDecimal valorTotal;
	private final int prazoEntregaDias;
	private final MetodoPagamento metodoPagamento;
	private final ModalidadeFrete modalidadeFrete;

	public ResumoCheckout(BigDecimal subtotalProdutos, BigDecimal valorFrete, BigDecimal valorDesconto,
			BigDecimal valorTotal, int prazoEntregaDias, MetodoPagamento metodoPagamento,
			ModalidadeFrete modalidadeFrete) {
		Objects.requireNonNull(subtotalProdutos, "O subtotal dos produtos é obrigatório");
		Objects.requireNonNull(valorFrete, "O valor do frete é obrigatório");
		Objects.requireNonNull(valorDesconto, "O valor do desconto é obrigatório");
		Objects.requireNonNull(valorTotal, "O valor total é obrigatório");
		Validate.isTrue(prazoEntregaDias > 0, "O prazo de entrega em dias deve ser positivo");
		this.subtotalProdutos = subtotalProdutos.setScale(2, RoundingMode.HALF_UP);
		this.valorFrete = valorFrete.setScale(2, RoundingMode.HALF_UP);
		this.valorDesconto = valorDesconto.setScale(2, RoundingMode.HALF_UP);
		this.valorTotal = valorTotal.setScale(2, RoundingMode.HALF_UP);
		this.prazoEntregaDias = prazoEntregaDias;
		this.metodoPagamento = Objects.requireNonNull(metodoPagamento, "O método de pagamento é obrigatório");
		this.modalidadeFrete = Objects.requireNonNull(modalidadeFrete, "A modalidade de frete é obrigatória");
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

	public int getPrazoEntregaDias() {
		return prazoEntregaDias;
	}

	public MetodoPagamento getMetodoPagamento() {
		return metodoPagamento;
	}

	public ModalidadeFrete getModalidadeFrete() {
		return modalidadeFrete;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (ResumoCheckout) objeto;
		return prazoEntregaDias == outro.prazoEntregaDias && subtotalProdutos.equals(outro.subtotalProdutos)
				&& valorFrete.equals(outro.valorFrete) && valorDesconto.equals(outro.valorDesconto)
				&& valorTotal.equals(outro.valorTotal) && metodoPagamento == outro.metodoPagamento
				&& modalidadeFrete == outro.modalidadeFrete;
	}

	@Override
	public int hashCode() {
		return Objects.hash(subtotalProdutos, valorFrete, valorDesconto, valorTotal, prazoEntregaDias,
				metodoPagamento, modalidadeFrete);
	}
}

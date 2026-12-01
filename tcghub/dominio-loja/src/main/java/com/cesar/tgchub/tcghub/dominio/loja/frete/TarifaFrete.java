package com.cesar.tgchub.tcghub.dominio.loja.frete;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class TarifaFrete implements IObjetoValor {
	private final ModalidadeFrete modalidade;
	private final BigDecimal valor;
	private final int prazoDias;

	public TarifaFrete(ModalidadeFrete modalidade, BigDecimal valor, int prazoDias) {
		this.modalidade = Objects.requireNonNull(modalidade, "A modalidade de frete é obrigatória");
		Objects.requireNonNull(valor, "O valor do frete é obrigatório");
		Validate.isTrue(valor.compareTo(BigDecimal.ZERO) >= 0, "O valor do frete não pode ser negativo");
		this.valor = valor.setScale(2, RoundingMode.HALF_UP);
		Validate.isTrue(prazoDias > 0, "O prazo de entrega em dias deve ser positivo");
		this.prazoDias = prazoDias;
	}

	public ModalidadeFrete getModalidade() {
		return modalidade;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public int getPrazoDias() {
		return prazoDias;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (TarifaFrete) objeto;
		return prazoDias == outro.prazoDias && modalidade == outro.modalidade && valor.equals(outro.valor);
	}

	@Override
	public int hashCode() {
		return Objects.hash(modalidade, valor, prazoDias);
	}
}

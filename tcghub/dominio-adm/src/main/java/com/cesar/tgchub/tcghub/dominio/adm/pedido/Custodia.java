package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** RN007: valor pago mantido em custódia até a entrega ou o encerramento do pedido. */
public record Custodia(StatusCustodia status, BigDecimal valor) implements IObjetoValor {
	public Custodia {
		Objects.requireNonNull(status, "A situação da custódia é obrigatória");
		valor = Objects.requireNonNull(valor, "O valor da custódia é obrigatório").setScale(2, RoundingMode.HALF_UP);
		Validate.isTrue(valor.signum() >= 0, "O valor da custódia não pode ser negativo");
	}

	static Custodia reter(BigDecimal valor) {
		return new Custodia(StatusCustodia.RETIDA, valor);
	}

	Custodia liberar() {
		Validate.validState(status == StatusCustodia.RETIDA, "Somente a custódia retida pode ser liberada");
		return new Custodia(StatusCustodia.LIBERADA, valor);
	}

	Custodia devolver() {
		Validate.validState(status != StatusCustodia.DEVOLVIDA, "A custódia já foi devolvida ao comprador");
		return new Custodia(StatusCustodia.DEVOLVIDA, valor);
	}
}

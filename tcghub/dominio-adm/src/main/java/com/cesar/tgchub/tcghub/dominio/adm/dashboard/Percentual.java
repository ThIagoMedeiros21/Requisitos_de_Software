package com.cesar.tgchub.tcghub.dominio.adm.dashboard;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.Optional;

/** Cálculos percentuais do dashboard, sempre com duas casas (RN001, RN002, RN003, RN008). */
public final class Percentual {
	private static final BigDecimal CEM = BigDecimal.valueOf(100);
	public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);

	private Percentual() {
	}

	/** Variação de {@code base} para {@code atual}; não é calculada quando a base é zero. */
	public static Optional<BigDecimal> variacao(BigDecimal base, BigDecimal atual) {
		Objects.requireNonNull(base);
		Objects.requireNonNull(atual);
		if (base.signum() == 0) {
			return Optional.empty();
		}
		return Optional.of(atual.subtract(base).multiply(CEM).divide(base.abs(), 2, RoundingMode.HALF_UP));
	}

	/** Parte sobre o total, em porcentagem; total zero dá {@code 0.00}. */
	public static BigDecimal razao(BigDecimal parte, BigDecimal total) {
		Objects.requireNonNull(parte);
		Objects.requireNonNull(total);
		if (total.signum() == 0) {
			return ZERO;
		}
		return parte.multiply(CEM).divide(total, 2, RoundingMode.HALF_UP);
	}

	public static BigDecimal razao(long parte, long total) {
		return razao(BigDecimal.valueOf(parte), BigDecimal.valueOf(total));
	}

	public static BigDecimal dinheiro(BigDecimal valor) {
		return Objects.requireNonNull(valor).setScale(2, RoundingMode.HALF_UP);
	}
}

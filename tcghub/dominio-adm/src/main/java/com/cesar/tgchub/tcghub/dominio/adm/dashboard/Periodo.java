package com.cesar.tgchub.tcghub.dominio.adm.dashboard;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Período fechado de datas do dashboard (RN005). O período anterior tem a
 * mesma duração e termina no dia antes do início (RN001).
 */
public record Periodo(LocalDate inicio, LocalDate fim) implements IObjetoValor {
	public static final String PERIODO_INVALIDO = "a data inicial não pode ser posterior à data final";
	public static final long MAXIMO_DIAS = 732;

	public Periodo {
		Objects.requireNonNull(inicio, "A data inicial é obrigatória");
		Objects.requireNonNull(fim, "A data final é obrigatória");
		Validate.isTrue(!inicio.isAfter(fim), PERIODO_INVALIDO);
		Validate.isTrue(ChronoUnit.DAYS.between(inicio, fim) < MAXIMO_DIAS,
				"o período do dashboard não pode passar de %d dias", MAXIMO_DIAS);
	}

	/** Quantidade de dias do período, contando o início e o fim. */
	public long dias() {
		return ChronoUnit.DAYS.between(inicio, fim) + 1;
	}

	/** RN001: período imediatamente anterior, de mesma duração. */
	public Periodo anterior() {
		return new Periodo(inicio.minusDays(dias()), inicio.minusDays(1));
	}

	public boolean contem(LocalDate data) {
		Objects.requireNonNull(data);
		return !data.isBefore(inicio) && !data.isAfter(fim);
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.dashboard;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Objects;

/** Granularidade por semana: a semana começa na segunda-feira e é identificada por ela (RN001). */
public final class PorSemanaGranularidadeStrategy implements IGranularidadeTemporalStrategy {
	@Override
	public Granularidade tipo() {
		return Granularidade.SEMANA;
	}

	@Override
	public LocalDate grupo(LocalDate data) {
		return Objects.requireNonNull(data).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
	}

	@Override
	public List<LocalDate> grupos(Periodo periodo) {
		Objects.requireNonNull(periodo);
		return grupo(periodo.inicio()).datesUntil(periodo.fim().plusDays(1), java.time.Period.ofWeeks(1)).toList();
	}

	/** A semana de mesma posição contada a partir da primeira semana do período anterior. */
	@Override
	public LocalDate grupoAnterior(LocalDate grupo, Periodo atual) {
		Objects.requireNonNull(grupo);
		Objects.requireNonNull(atual);
		var posicao = ChronoUnit.WEEKS.between(grupo(atual.inicio()), grupo(grupo));
		return grupo(atual.anterior().inicio()).plusWeeks(posicao);
	}
}

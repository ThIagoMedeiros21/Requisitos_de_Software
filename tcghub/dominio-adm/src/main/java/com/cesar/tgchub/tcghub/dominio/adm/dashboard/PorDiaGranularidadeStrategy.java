package com.cesar.tgchub.tcghub.dominio.adm.dashboard;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

/** Granularidade por dia: cada data é o seu grupo. */
public final class PorDiaGranularidadeStrategy implements IGranularidadeTemporalStrategy {
	@Override
	public Granularidade tipo() {
		return Granularidade.DIA;
	}

	@Override
	public LocalDate grupo(LocalDate data) {
		return Objects.requireNonNull(data);
	}

	@Override
	public List<LocalDate> grupos(Periodo periodo) {
		Objects.requireNonNull(periodo);
		return periodo.inicio().datesUntil(periodo.fim().plusDays(1)).toList();
	}

	/** Mesmo deslocamento em dias a partir do início do período anterior. */
	@Override
	public LocalDate grupoAnterior(LocalDate grupo, Periodo atual) {
		Objects.requireNonNull(grupo);
		Objects.requireNonNull(atual);
		return atual.anterior().inicio().plusDays(ChronoUnit.DAYS.between(atual.inicio(), grupo));
	}
}

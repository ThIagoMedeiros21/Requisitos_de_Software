package com.cesar.tgchub.tcghub.dominio.adm.dashboard;

import java.time.LocalDate;
import java.util.List;

/**
 * Padrão Strategy (F004): cada granularidade define como agrupar as datas e
 * como achar o grupo correspondente no período anterior de mesma duração. O
 * {@link DashboardVendasServico} escolhe a estratégia pela {@link Granularidade},
 * sem {@code switch}, e a reaproveita na série da receita (RN001), no ranking
 * (RN003) e no histórico de preço (RN004).
 */
public interface IGranularidadeTemporalStrategy {
	Granularidade tipo();

	/** Data que identifica o grupo de uma data (o próprio dia ou a segunda-feira da semana). */
	LocalDate grupo(LocalDate data);

	/** Todos os grupos que tocam o período, em ordem, inclusive os sem evento. */
	List<LocalDate> grupos(Periodo periodo);

	/** Grupo de mesma posição no período anterior de mesma duração. */
	LocalDate grupoAnterior(LocalDate grupo, Periodo atual);
}

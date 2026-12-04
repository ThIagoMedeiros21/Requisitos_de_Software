package com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** RN008: cada métrica presente nos dois snapshots, com a variação do primeiro para o segundo. */
public record ComparacaoSnapshots(SnapshotDashboard primeiro, SnapshotDashboard segundo, List<Linha> linhas)
		implements IObjetoValor {
	public ComparacaoSnapshots {
		Objects.requireNonNull(primeiro);
		Objects.requireNonNull(segundo);
		linhas = List.copyOf(linhas);
	}

	public Optional<Linha> linha(String metrica) {
		return linhas.stream().filter(l -> l.metrica().equals(metrica)).findFirst();
	}

	/** Variação vazia quando o valor do primeiro snapshot é zero. */
	public record Linha(String metrica, BigDecimal valorPrimeiro, BigDecimal valorSegundo,
			Optional<BigDecimal> variacao) implements IObjetoValor {
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.spi;

import java.util.List;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.CodigoSnapshot;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.SnapshotDashboard;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.TipoDashboard;

/**
 * Banco analítico dos snapshots (RN007). Só inclui e lê: não há alteração nem
 * exclusão, o que garante a imutabilidade também na persistência.
 */
public interface ISnapshotDashboardRepositorio {
	void incluir(SnapshotDashboard snapshot);

	Optional<SnapshotDashboard> buscar(CodigoSnapshot codigo);

	boolean existePorHash(String hash);

	/** Mais recentes primeiro; sem tipo, todos. */
	List<SnapshotDashboard> listar(Optional<TipoDashboard> tipo);

	CodigoSnapshot proximoCodigo();
}

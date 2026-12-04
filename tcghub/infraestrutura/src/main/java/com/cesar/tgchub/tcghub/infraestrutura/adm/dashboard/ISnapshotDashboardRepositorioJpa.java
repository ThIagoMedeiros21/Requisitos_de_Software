package com.cesar.tgchub.tcghub.infraestrutura.adm.dashboard;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.TipoDashboard;

public interface ISnapshotDashboardRepositorioJpa extends JpaRepository<SnapshotDashboardJpa, Long> {
	Optional<SnapshotDashboardJpa> findByCodigo(String codigo);

	boolean existsByCodigo(String codigo);

	boolean existsByHash(String hash);

	List<SnapshotDashboardJpa> findAllByOrderByExportadoEmDescCodigoDesc();

	List<SnapshotDashboardJpa> findByTipoOrderByExportadoEmDescCodigoDesc(TipoDashboard tipo);
}

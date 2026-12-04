package com.cesar.tgchub.tcghub.infraestrutura.adm.dashboard;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.CodigoSnapshot;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.SnapshotDashboard;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.TipoDashboard;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.spi.ISnapshotDashboardRepositorio;

/** Banco analítico dos snapshots (RN007): só inclui e consulta. */
public class SnapshotDashboardRepositorio implements ISnapshotDashboardRepositorio {
	private final ISnapshotDashboardRepositorioJpa repositorioJpa;
	private final TransactionTemplate transacao;

	public SnapshotDashboardRepositorio(ISnapshotDashboardRepositorioJpa repositorioJpa,
			PlatformTransactionManager transactionManager) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transacao = new TransactionTemplate(Objects.requireNonNull(transactionManager));
	}

	@Override
	public void incluir(SnapshotDashboard snapshot) {
		Objects.requireNonNull(snapshot);
		transacao.executeWithoutResult(status -> repositorioJpa.saveAndFlush(new SnapshotDashboardJpa(snapshot)));
	}

	@Override
	public Optional<SnapshotDashboard> buscar(CodigoSnapshot codigo) {
		return repositorioJpa.findByCodigo(codigo.toString()).map(SnapshotDashboardJpa::paraDominio);
	}

	@Override
	public boolean existePorHash(String hash) {
		return repositorioJpa.existsByHash(hash);
	}

	@Override
	public List<SnapshotDashboard> listar(Optional<TipoDashboard> tipo) {
		var entidades = tipo.map(repositorioJpa::findByTipoOrderByExportadoEmDescCodigoDesc)
				.orElseGet(repositorioJpa::findAllByOrderByExportadoEmDescCodigoDesc);
		return entidades.stream().map(SnapshotDashboardJpa::paraDominio).toList();
	}

	@Override
	public CodigoSnapshot proximoCodigo() {
		var numero = repositorioJpa.count() + 1;
		while (repositorioJpa.existsByCodigo(CodigoSnapshot.sequencial(numero).toString())) {
			numero++;
		}
		return CodigoSnapshot.sequencial(numero);
	}
}

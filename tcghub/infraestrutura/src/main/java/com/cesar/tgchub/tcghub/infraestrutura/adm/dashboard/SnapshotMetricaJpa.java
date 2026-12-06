package com.cesar.tgchub.tcghub.infraestrutura.adm.dashboard;

import java.math.BigDecimal;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.Metrica;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

/** Métrica de um snapshot, na ordem em que foi exibida. */
@Entity
@Table(name = "SNM_SNAPSHOT_METRICA", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "SNP_ID", "SNM_INDICE" }),
		@UniqueConstraint(columnNames = { "SNP_ID", "SNM_NOME" }) })
public class SnapshotMetricaJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "SNM_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "SNP_ID", nullable = false, updatable = false)
	@NotNull
	private SnapshotDashboardJpa snapshot;

	@Column(name = "SNM_INDICE", nullable = false, updatable = false)
	private int indice;

	@Column(name = "SNM_NOME", nullable = false, updatable = false, length = 60)
	@NotNull
	private String nome;

	@Column(name = "SNM_VALOR", nullable = false, updatable = false, precision = 14, scale = 2)
	@NotNull
	private BigDecimal valor;

	protected SnapshotMetricaJpa() {
	}

	SnapshotMetricaJpa(SnapshotDashboardJpa snapshot, int indice, Metrica metrica) {
		this.snapshot = snapshot;
		this.indice = indice;
		this.nome = metrica.nome();
		this.valor = metrica.valor();
	}

	Metrica paraDominio() {
		return new Metrica(nome, valor);
	}
}

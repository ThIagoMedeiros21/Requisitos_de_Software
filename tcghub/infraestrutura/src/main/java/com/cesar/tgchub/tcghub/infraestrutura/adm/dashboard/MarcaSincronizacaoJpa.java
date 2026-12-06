package com.cesar.tgchub.tcghub.infraestrutura.adm.dashboard;

import java.time.Instant;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.FonteSincronizacao;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

/** Marca d'água da sincronização analítica: o último ID convertido de cada fonte. */
@Entity
@Table(name = "SAN_MARCA_SINCRONIZACAO")
public class MarcaSincronizacaoJpa {
	@Id
	@Enumerated(EnumType.STRING)
	@Column(name = "SAN_FONTE", length = 30)
	@NotNull
	private FonteSincronizacao fonte;

	@Column(name = "SAN_ULTIMO_ID", nullable = false)
	private long ultimoId;

	@Column(name = "SAN_ATUALIZADO_EM", nullable = false)
	@NotNull
	private Instant atualizadoEm;

	protected MarcaSincronizacaoJpa() {
	}

	public MarcaSincronizacaoJpa(FonteSincronizacao fonte, long ultimoId, Instant atualizadoEm) {
		this.fonte = fonte;
		this.ultimoId = ultimoId;
		this.atualizadoEm = atualizadoEm;
	}

	public void avancar(long novoUltimoId, Instant agora) {
		this.ultimoId = Math.max(ultimoId, novoUltimoId);
		this.atualizadoEm = agora;
	}

	public long getUltimoId() {
		return ultimoId;
	}
}

package com.cesar.tgchub.tcghub.infraestrutura.adm.aviseme;

import java.time.Instant;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.aviseme.CanalNotificacao;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.EnvioCanal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

/** Envio da notificação por um canal (Strategy); um envio por canal e notificação. */
@Entity
@Table(name = "ECN_ENVIO_CANAL", uniqueConstraints = @UniqueConstraint(columnNames = { "NTF_ID", "ECN_CANAL" }))
public class EnvioCanalJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ECN_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "NTF_ID", nullable = false, updatable = false)
	@NotNull
	private NotificacaoJpa notificacao;

	@Enumerated(EnumType.STRING)
	@Column(name = "ECN_CANAL", nullable = false, updatable = false, length = 15)
	@NotNull
	private CanalNotificacao canal;

	@Column(name = "ECN_DESTINO", nullable = false, updatable = false, length = 200)
	@NotNull
	private String destino;

	@Column(name = "ECN_ENVIADO_EM", nullable = false, updatable = false)
	@NotNull
	private Instant enviadoEm;

	protected EnvioCanalJpa() {
	}

	EnvioCanalJpa(NotificacaoJpa notificacao, EnvioCanal envio) {
		this.notificacao = notificacao;
		this.canal = envio.canal();
		this.destino = envio.destino();
		this.enviadoEm = envio.enviadoEm();
	}

	EnvioCanal paraDominio() {
		return new EnvioCanal(canal, destino, enviadoEm);
	}
}

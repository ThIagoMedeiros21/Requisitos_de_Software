package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.RaridadeId;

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
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "PRR_PREFERENCIA_RARIDADE", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "PRE_ID", "PRR_INDICE" }),
		@UniqueConstraint(columnNames = { "PRE_ID", "PRR_RARIDADE" }) })
public class PreferenciaRaridadeJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PRR_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "PRE_ID", nullable = false)
	@NotNull
	private PreferenciasUsuarioJpa preferencias;

	@Column(name = "PRR_INDICE", nullable = false)
	private int indice;

	@Column(name = "PRR_RARIDADE", nullable = false, length = RaridadeId.TAMANHO)
	@NotNull
	@Size(max = RaridadeId.TAMANHO)
	private String raridade;

	protected PreferenciaRaridadeJpa() {
	}

	public PreferenciaRaridadeJpa(PreferenciasUsuarioJpa preferencias, int indice, String raridade) {
		this.preferencias = preferencias;
		this.indice = indice;
		this.raridade = raridade;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public PreferenciasUsuarioJpa getPreferencias() {
		return preferencias;
	}

	public int getIndice() {
		return indice;
	}

	public String getRaridade() {
		return raridade;
	}
}

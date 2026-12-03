package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.CorId;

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
@Table(name = "PCR_PREFERENCIA_COR", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "PRE_ID", "PCR_INDICE" }),
		@UniqueConstraint(columnNames = { "PRE_ID", "PCR_COR" }) })
public class PreferenciaCorJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PCR_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "PRE_ID", nullable = false)
	@NotNull
	private PreferenciasUsuarioJpa preferencias;

	@Column(name = "PCR_INDICE", nullable = false)
	private int indice;

	@Column(name = "PCR_COR", nullable = false, length = CorId.TAMANHO)
	@NotNull
	@Size(max = CorId.TAMANHO)
	private String cor;

	protected PreferenciaCorJpa() {
	}

	public PreferenciaCorJpa(PreferenciasUsuarioJpa preferencias, int indice, String cor) {
		this.preferencias = preferencias;
		this.indice = indice;
		this.cor = cor;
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

	public String getCor() {
		return cor;
	}
}

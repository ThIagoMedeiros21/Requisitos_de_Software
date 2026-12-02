package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.TipoCartaId;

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
@Table(name = "PTC_PREFERENCIA_TIPO", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "PRE_ID", "PTC_INDICE" }),
		@UniqueConstraint(columnNames = { "PRE_ID", "PTC_TIPO_CARTA" }) })
public class PreferenciaTipoJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PTC_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "PRE_ID", nullable = false)
	@NotNull
	private PreferenciasUsuarioJpa preferencias;

	@Column(name = "PTC_INDICE", nullable = false)
	private int indice;

	@Column(name = "PTC_TIPO_CARTA", nullable = false, length = TipoCartaId.TAMANHO)
	@NotNull
	@Size(max = TipoCartaId.TAMANHO)
	private String tipoCarta;

	protected PreferenciaTipoJpa() {
	}

	public PreferenciaTipoJpa(PreferenciasUsuarioJpa preferencias, int indice, String tipoCarta) {
		this.preferencias = preferencias;
		this.indice = indice;
		this.tipoCarta = tipoCarta;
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

	public String getTipoCarta() {
		return tipoCarta;
	}
}

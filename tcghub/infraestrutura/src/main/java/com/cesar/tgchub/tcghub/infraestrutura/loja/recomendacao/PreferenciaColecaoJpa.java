package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;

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
@Table(name = "PCO_PREFERENCIA_COLECAO", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "PRE_ID", "PCO_INDICE" }),
		@UniqueConstraint(columnNames = { "PRE_ID", "PCO_COLECAO_ID" }) })
public class PreferenciaColecaoJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PCO_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "PRE_ID", nullable = false)
	@NotNull
	private PreferenciasUsuarioJpa preferencias;

	@Column(name = "PCO_INDICE", nullable = false)
	private int indice;

	@Column(name = "PCO_COLECAO_ID", nullable = false, length = ColecaoIdentificador.TAMANHO)
	@NotNull
	@Size(max = ColecaoIdentificador.TAMANHO)
	private String colecao;

	protected PreferenciaColecaoJpa() {
	}

	public PreferenciaColecaoJpa(PreferenciasUsuarioJpa preferencias, int indice, String colecao) {
		this.preferencias = preferencias;
		this.indice = indice;
		this.colecao = colecao;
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

	public String getColecao() {
		return colecao;
	}
}

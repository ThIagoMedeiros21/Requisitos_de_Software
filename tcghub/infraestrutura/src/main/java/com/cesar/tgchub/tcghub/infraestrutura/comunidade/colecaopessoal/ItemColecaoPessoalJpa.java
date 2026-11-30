package com.cesar.tgchub.tcghub.infraestrutura.comunidade.colecaopessoal;

import java.time.Instant;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CondicaoCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.IdiomaCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ItemColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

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
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "ICP_ITEM_COLECAO_PESSOAL", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "CPE_ID", "ICP_INDICE" }),
		@UniqueConstraint(columnNames = { "CPE_ID", "ICP_CARTA_ID", "ICP_IDIOMA", "ICP_CONDICAO" }) })
public class ItemColecaoPessoalJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ICP_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "CPE_ID", nullable = false)
	@NotNull
	private ColecaoPessoalJpa colecao;

	@Column(name = "ICP_INDICE", nullable = false)
	private int indice;

	@Column(name = "ICP_CARTA_ID", nullable = false)
	@NotNull
	@Size(max = CartaIdentificador.TAMANHO)
	private String carta;

	@Enumerated(EnumType.STRING)
	@Column(name = "ICP_IDIOMA", nullable = false, length = 50)
	@NotNull
	private IdiomaCarta idioma;

	@Enumerated(EnumType.STRING)
	@Column(name = "ICP_CONDICAO", nullable = false, length = 50)
	@NotNull
	private CondicaoCarta condicao;

	@Column(name = "ICP_QUANTIDADE", nullable = false)
	private int quantidade;

	@Column(name = "ICP_OBSERVACOES")
	@Size(max = ItemColecaoPessoal.TAMANHO_OBSERVACOES)
	private @Nullable String observacoes;

	@Column(name = "ICP_CRIADO_EM", nullable = false)
	@NotNull
	private Instant criadoEm;

	@Column(name = "ICP_ATUALIZADO_EM", nullable = false)
	@NotNull
	private Instant atualizadoEm;

	protected ItemColecaoPessoalJpa() {
	}

	public ItemColecaoPessoalJpa(ColecaoPessoalJpa colecao, int indice, String carta, IdiomaCarta idioma,
			CondicaoCarta condicao, int quantidade, @Nullable String observacoes, Instant criadoEm,
			Instant atualizadoEm) {
		this.colecao = colecao;
		this.indice = indice;
		this.carta = carta;
		this.idioma = idioma;
		this.condicao = condicao;
		this.quantidade = quantidade;
		this.observacoes = observacoes;
		this.criadoEm = criadoEm;
		this.atualizadoEm = atualizadoEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public ColecaoPessoalJpa getColecao() {
		return colecao;
	}

	public int getIndice() {
		return indice;
	}

	public String getCarta() {
		return carta;
	}

	public IdiomaCarta getIdioma() {
		return idioma;
	}

	public CondicaoCarta getCondicao() {
		return condicao;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public @Nullable String getObservacoes() {
		return observacoes;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}
}

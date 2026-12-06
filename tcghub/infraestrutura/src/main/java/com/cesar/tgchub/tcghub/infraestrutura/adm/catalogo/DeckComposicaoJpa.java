package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;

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
@Table(name = "DCP_DECK_COMPOSICAO", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "DCK_ID", "DCP_INDICE" }),
		@UniqueConstraint(columnNames = { "DCK_ID", "DCP_CARTA_CODIGO" }) })
public class DeckComposicaoJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "DCP_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "DCK_ID", nullable = false)
	@NotNull
	private DeckJpa deck;

	@Column(name = "DCP_INDICE", nullable = false)
	private int indice;

	@Column(name = "DCP_CARTA_CODIGO", nullable = false, length = CodigoCarta.TAMANHO)
	@NotNull
	@Size(max = CodigoCarta.TAMANHO)
	private String cartaCodigo;

	@Column(name = "DCP_QUANTIDADE", nullable = false)
	private int quantidade;

	protected DeckComposicaoJpa() {
	}

	public DeckComposicaoJpa(DeckJpa deck, int indice, String cartaCodigo, int quantidade) {
		this.deck = deck;
		this.indice = indice;
		this.cartaCodigo = cartaCodigo;
		this.quantidade = quantidade;
	}

	public String getCartaCodigo() {
		return cartaCodigo;
	}

	public int getQuantidade() {
		return quantidade;
	}
}

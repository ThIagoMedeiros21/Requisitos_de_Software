package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.deck.Deck;
import com.cesar.tgchub.tcghub.dominio.adm.deck.ItemComposicaoDeck;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "DCK_DECK")
public class DeckJpa implements IAgregadoJpa<Deck> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "DCK_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "DCK_NOME", nullable = false, unique = true, length = Deck.TAMANHO_NOME)
	@NotNull
	@Size(max = Deck.TAMANHO_NOME)
	private String nome;

	@Column(name = "DCK_LIDER_CODIGO", nullable = false, length = CodigoCarta.TAMANHO)
	@NotNull
	@Size(max = CodigoCarta.TAMANHO)
	private String liderCodigo;

	@Column(name = "DCK_QUANTIDADE_DON", nullable = false)
	private int quantidadeDon;

	@OneToMany(mappedBy = "deck", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@OrderBy("indice ASC")
	private List<DeckComposicaoJpa> composicao = new ArrayList<>();

	protected DeckJpa() {
	}

	public DeckJpa(String nome, String liderCodigo, int quantidadeDon, List<ItemComposicaoDeck> itens) {
		atualizar(nome, liderCodigo, quantidadeDon);
		substituirComposicao(itens);
	}

	public final void atualizar(String nome, String liderCodigo, int quantidadeDon) {
		this.nome = nome;
		this.liderCodigo = liderCodigo;
		this.quantidadeDon = quantidadeDon;
	}

	public final void substituirComposicao(List<ItemComposicaoDeck> itens) {
		composicao.clear();
		for (int i = 0; i < itens.size(); i++) {
			var item = itens.get(i);
			composicao.add(new DeckComposicaoJpa(this, i, item.carta().toString(), item.quantidade()));
		}
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getNome() {
		return nome;
	}

	public String getLiderCodigo() {
		return liderCodigo;
	}

	public int getQuantidadeDon() {
		return quantidadeDon;
	}

	public List<DeckComposicaoJpa> getComposicao() {
		return composicao;
	}
}

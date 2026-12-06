package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.produto.AjusteEstoque;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.HistoricoPreco;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "PCT_PRODUTO_CATALOGO")
public class ProdutoCatalogoJpa implements IAgregadoJpa<Produto> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PCT_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "PCT_SKU", nullable = false, unique = true, length = Sku.TAMANHO)
	@NotNull
	@Size(max = Sku.TAMANHO)
	private String sku;

	@Column(name = "PCT_NOME", nullable = false, length = Produto.TAMANHO_NOME)
	@NotNull
	@Size(max = Produto.TAMANHO_NOME)
	private String nome;

	@Column(name = "PCT_DESCRICAO", length = Produto.TAMANHO_DESCRICAO)
	@Size(max = Produto.TAMANHO_DESCRICAO)
	private @Nullable String descricao;

	@Enumerated(EnumType.STRING)
	@Column(name = "PCT_CATEGORIA", nullable = false, length = 20)
	@NotNull
	private CategoriaProduto categoria;

	@Column(name = "PCT_ACABAMENTO", length = Produto.TAMANHO_ACABAMENTO)
	@Size(max = Produto.TAMANHO_ACABAMENTO)
	private @Nullable String acabamento;

	@Column(name = "PCT_PRECO", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal preco;

	@Column(name = "PCT_PRECO_MINIMO", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal precoMinimo;

	@Column(name = "PCT_ESTOQUE", nullable = false)
	private int estoque;

	@Enumerated(EnumType.STRING)
	@Column(name = "PCT_VISIBILIDADE", nullable = false, length = 20)
	@NotNull
	private Visibilidade visibilidade;

	@Column(name = "PCT_AVISE_ME_HABILITADO", nullable = false)
	private boolean aviseMeHabilitado;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "CLC_ID", nullable = false)
	@NotNull
	private ColecaoJpa colecao;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "CRT_ID")
	private @Nullable CartaJpa carta;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "DCK_ID")
	private @Nullable DeckJpa deck;

	@OneToMany(mappedBy = "produto", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@Fetch(FetchMode.SELECT)
	@OrderBy("indice ASC")
	private List<HistoricoPrecoJpa> historicoPrecos = new ArrayList<>();

	@OneToMany(mappedBy = "produto", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@Fetch(FetchMode.SELECT)
	@OrderBy("indice ASC")
	private List<AjusteEstoqueJpa> ajustesEstoque = new ArrayList<>();

	protected ProdutoCatalogoJpa() {
	}

	public ProdutoCatalogoJpa(Produto produto, ColecaoJpa colecaoJpa, @Nullable CartaJpa cartaJpa,
			@Nullable DeckJpa deckJpa) {
		this.sku = produto.getSku().toString();
		this.categoria = produto.getCategoria();
		this.nome = produto.getNome();
		this.preco = produto.getPreco();
		this.precoMinimo = produto.getPrecoMinimo();
		this.visibilidade = produto.getVisibilidade();
		this.colecao = colecaoJpa;
		atualizar(produto, colecaoJpa, cartaJpa, deckJpa);
	}

	/** Copia os dados vigentes do agregado e acrescenta o histórico e os ajustes ainda não gravados. */
	public final void atualizar(Produto produto, ColecaoJpa colecaoJpa, @Nullable CartaJpa cartaJpa,
			@Nullable DeckJpa deckJpa) {
		this.nome = produto.getNome();
		this.descricao = produto.getDescricao().orElse(null);
		this.acabamento = produto.getAcabamento().orElse(null);
		this.preco = produto.getPreco();
		this.precoMinimo = produto.getPrecoMinimo();
		this.estoque = produto.getEstoque();
		this.visibilidade = produto.getVisibilidade();
		this.aviseMeHabilitado = produto.isAviseMeHabilitado();
		this.colecao = colecaoJpa;
		this.carta = cartaJpa;
		this.deck = deckJpa;
		acrescentarHistorico(produto.getHistoricoPrecos());
		acrescentarAjustes(produto.getAjustesEstoque());
	}

	private void acrescentarHistorico(List<HistoricoPreco> historico) {
		for (int i = historicoPrecos.size(); i < historico.size(); i++) {
			var registro = historico.get(i);
			historicoPrecos.add(new HistoricoPrecoJpa(this, i, registro.precoAnterior(), registro.precoNovo(),
					registro.administrador().toString(), registro.data()));
		}
	}

	private void acrescentarAjustes(List<AjusteEstoque> ajustes) {
		for (int i = ajustesEstoque.size(); i < ajustes.size(); i++) {
			ajustesEstoque.add(new AjusteEstoqueJpa(this, i, ajustes.get(i)));
		}
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getSku() {
		return sku;
	}

	public String getNome() {
		return nome;
	}

	public @Nullable String getDescricao() {
		return descricao;
	}

	public CategoriaProduto getCategoria() {
		return categoria;
	}

	public @Nullable String getAcabamento() {
		return acabamento;
	}

	public BigDecimal getPreco() {
		return preco;
	}

	public BigDecimal getPrecoMinimo() {
		return precoMinimo;
	}

	public int getEstoque() {
		return estoque;
	}

	public Visibilidade getVisibilidade() {
		return visibilidade;
	}

	public boolean isAviseMeHabilitado() {
		return aviseMeHabilitado;
	}

	public ColecaoJpa getColecao() {
		return colecao;
	}

	public @Nullable CartaJpa getCarta() {
		return carta;
	}

	public @Nullable DeckJpa getDeck() {
		return deck;
	}

	public List<HistoricoPrecoJpa> getHistoricoPrecos() {
		return historicoPrecos;
	}

	public List<AjusteEstoqueJpa> getAjustesEstoque() {
		return ajustesEstoque;
	}
}

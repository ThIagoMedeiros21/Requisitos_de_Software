package com.cesar.tgchub.tcghub.aplicacao.adm.catalogo;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/** Linha da tabela "Gestão do Catálogo" (T-P01): dados vigentes e contadores de auditoria. */
public final class ProdutoCatalogoProjecao implements IProjecao<Produto> {
	private final ProdutoIdentificador identificador;
	private final String sku;
	private final String nome;
	private final CategoriaProduto categoria;
	private final String colecao;
	private final String colecaoNome;
	private final Optional<String> carta;
	private final Optional<String> acabamento;
	private final BigDecimal preco;
	private final BigDecimal precoMinimo;
	private final int estoque;
	private final Visibilidade visibilidade;
	private final boolean aviseMeHabilitado;
	private final long quantidadeAjustesPreco;
	private final long quantidadeAjustesEstoque;

	public ProdutoCatalogoProjecao(Long identificador, String sku, String nome, CategoriaProduto categoria,
			String colecao, String colecaoNome, @Nullable String carta, @Nullable String acabamento,
			BigDecimal preco, BigDecimal precoMinimo, int estoque, Visibilidade visibilidade,
			boolean aviseMeHabilitado, long quantidadeAjustesPreco, long quantidadeAjustesEstoque) {
		this.identificador = new ProdutoIdentificador(Objects.requireNonNull(identificador).toString());
		this.sku = Objects.requireNonNull(sku);
		this.nome = Objects.requireNonNull(nome);
		this.categoria = Objects.requireNonNull(categoria);
		this.colecao = Objects.requireNonNull(colecao);
		this.colecaoNome = Objects.requireNonNull(colecaoNome);
		this.carta = Optional.ofNullable(carta);
		this.acabamento = Optional.ofNullable(acabamento);
		this.preco = Objects.requireNonNull(preco);
		this.precoMinimo = Objects.requireNonNull(precoMinimo);
		this.estoque = estoque;
		this.visibilidade = Objects.requireNonNull(visibilidade);
		this.aviseMeHabilitado = aviseMeHabilitado;
		this.quantidadeAjustesPreco = quantidadeAjustesPreco;
		this.quantidadeAjustesEstoque = quantidadeAjustesEstoque;
	}

	public ProdutoIdentificador getIdentificador() {
		return identificador;
	}

	public String getSku() {
		return sku;
	}

	public String getNome() {
		return nome;
	}

	public CategoriaProduto getCategoria() {
		return categoria;
	}

	public String getColecao() {
		return colecao;
	}

	public String getColecaoNome() {
		return colecaoNome;
	}

	public Optional<String> getCarta() {
		return carta;
	}

	public Optional<String> getAcabamento() {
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

	public long getQuantidadeAjustesPreco() {
		return quantidadeAjustesPreco;
	}

	public long getQuantidadeAjustesEstoque() {
		return quantidadeAjustesEstoque;
	}
}

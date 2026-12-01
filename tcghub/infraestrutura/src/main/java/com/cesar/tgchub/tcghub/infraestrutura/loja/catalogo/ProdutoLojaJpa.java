package com.cesar.tgchub.tcghub.infraestrutura.loja.catalogo;

import java.math.BigDecimal;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.TipoProdutoLoja;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "PRD_PRODUTO")
public class ProdutoLojaJpa implements IAgregadoJpa<ProdutoLoja> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PRD_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "PRD_CODIGO", unique = true, nullable = false, length = ProdutoIdentificador.TAMANHO)
	@NotNull
	@Size(max = ProdutoIdentificador.TAMANHO)
	private String codigo;

	@Column(name = "PRD_CARTA_ID", length = CartaIdentificador.TAMANHO)
	@Size(max = CartaIdentificador.TAMANHO)
	private @Nullable String carta;

	@Column(name = "PRD_COLECAO_ID", length = ColecaoIdentificador.TAMANHO)
	@Size(max = ColecaoIdentificador.TAMANHO)
	private @Nullable String colecao;

	@Column(name = "PRD_NOME", nullable = false, length = ProdutoLoja.TAMANHO_NOME)
	@NotNull
	@Size(max = ProdutoLoja.TAMANHO_NOME)
	private String nome;

	@Enumerated(EnumType.STRING)
	@Column(name = "PRD_TIPO_PRODUTO", nullable = false, length = 30)
	@NotNull
	private TipoProdutoLoja tipoProduto;

	@Column(name = "PRD_CONDICAO", length = ProdutoLoja.TAMANHO_CONDICAO)
	@Size(max = ProdutoLoja.TAMANHO_CONDICAO)
	private @Nullable String condicao;

	@Column(name = "PRD_COR", length = ProdutoLoja.TAMANHO_COR)
	@Size(max = ProdutoLoja.TAMANHO_COR)
	private @Nullable String cor;

	@Column(name = "PRD_RARIDADE", length = ProdutoLoja.TAMANHO_RARIDADE)
	@Size(max = ProdutoLoja.TAMANHO_RARIDADE)
	private @Nullable String raridade;

	@Column(name = "PRD_TIPO_CARTA", length = ProdutoLoja.TAMANHO_TIPO_CARTA)
	@Size(max = ProdutoLoja.TAMANHO_TIPO_CARTA)
	private @Nullable String tipoCarta;

	@Column(name = "PRD_PRECO_ATUAL", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal precoAtual;

	@Column(name = "PRD_PESO_GRAMAS", nullable = false)
	private int pesoGramas;

	@Column(name = "PRD_ATIVO", nullable = false)
	private boolean ativo;

	protected ProdutoLojaJpa() {
	}

	public ProdutoLojaJpa(@Nullable Long identificador, String codigo, @Nullable String carta,
			@Nullable String colecao, String nome, TipoProdutoLoja tipoProduto, @Nullable String condicao,
			@Nullable String cor, @Nullable String raridade, @Nullable String tipoCarta, BigDecimal precoAtual,
			int pesoGramas, boolean ativo) {
		this.identificador = identificador;
		this.codigo = codigo;
		this.carta = carta;
		this.colecao = colecao;
		this.nome = nome;
		this.tipoProduto = tipoProduto;
		this.condicao = condicao;
		this.cor = cor;
		this.raridade = raridade;
		this.tipoCarta = tipoCarta;
		this.precoAtual = precoAtual;
		this.pesoGramas = pesoGramas;
		this.ativo = ativo;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getCodigo() {
		return codigo;
	}

	public @Nullable String getCarta() {
		return carta;
	}

	public @Nullable String getColecao() {
		return colecao;
	}

	public String getNome() {
		return nome;
	}

	public TipoProdutoLoja getTipoProduto() {
		return tipoProduto;
	}

	public @Nullable String getCondicao() {
		return condicao;
	}

	public @Nullable String getCor() {
		return cor;
	}

	public @Nullable String getRaridade() {
		return raridade;
	}

	public @Nullable String getTipoCarta() {
		return tipoCarta;
	}

	public BigDecimal getPrecoAtual() {
		return precoAtual;
	}

	public int getPesoGramas() {
		return pesoGramas;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public void atualizarCodigo(String codigo) {
		this.codigo = codigo;
	}

	public void atualizar(@Nullable String carta, @Nullable String colecao, String nome, TipoProdutoLoja tipoProduto,
			@Nullable String condicao, @Nullable String cor, @Nullable String raridade, @Nullable String tipoCarta,
			BigDecimal precoAtual, int pesoGramas, boolean ativo) {
		this.carta = carta;
		this.colecao = colecao;
		this.nome = nome;
		this.tipoProduto = tipoProduto;
		this.condicao = condicao;
		this.cor = cor;
		this.raridade = raridade;
		this.tipoCarta = tipoCarta;
		this.precoAtual = precoAtual;
		this.pesoGramas = pesoGramas;
		this.ativo = ativo;
	}
}

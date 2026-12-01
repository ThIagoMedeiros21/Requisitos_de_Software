package com.cesar.tgchub.tcghub.infraestrutura.loja.compra;

import java.math.BigDecimal;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;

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
@Table(name = "IPE_ITEM_PEDIDO", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "PED_ID", "IPE_INDICE" }),
		@UniqueConstraint(columnNames = { "PED_ID", "IPE_PRODUTO_ID" }) })
public class ItemPedidoJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "IPE_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "PED_ID", nullable = false)
	@NotNull
	private PedidoJpa pedido;

	@Column(name = "IPE_INDICE", nullable = false)
	private int indice;

	@Column(name = "IPE_PRODUTO_ID", nullable = false, length = ProdutoIdentificador.TAMANHO)
	@NotNull
	@Size(max = ProdutoIdentificador.TAMANHO)
	private String produto;

	@Column(name = "IPE_CARTA_ID", length = CartaIdentificador.TAMANHO)
	@Size(max = CartaIdentificador.TAMANHO)
	private @Nullable String carta;

	@Column(name = "IPE_NOME_PRODUTO", nullable = false, length = ProdutoLoja.TAMANHO_NOME)
	@NotNull
	@Size(max = ProdutoLoja.TAMANHO_NOME)
	private String nomeProduto;

	@Column(name = "IPE_QUANTIDADE", nullable = false)
	private int quantidade;

	@Column(name = "IPE_PRECO_UNITARIO", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal precoUnitario;

	protected ItemPedidoJpa() {
	}

	public ItemPedidoJpa(PedidoJpa pedido, int indice, String produto, @Nullable String carta, String nomeProduto,
			int quantidade, BigDecimal precoUnitario) {
		this.pedido = pedido;
		this.indice = indice;
		this.produto = produto;
		this.carta = carta;
		this.nomeProduto = nomeProduto;
		this.quantidade = quantidade;
		this.precoUnitario = precoUnitario;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public PedidoJpa getPedido() {
		return pedido;
	}

	public int getIndice() {
		return indice;
	}

	public String getProduto() {
		return produto;
	}

	public @Nullable String getCarta() {
		return carta;
	}

	public String getNomeProduto() {
		return nomeProduto;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public BigDecimal getPrecoUnitario() {
		return precoUnitario;
	}
}

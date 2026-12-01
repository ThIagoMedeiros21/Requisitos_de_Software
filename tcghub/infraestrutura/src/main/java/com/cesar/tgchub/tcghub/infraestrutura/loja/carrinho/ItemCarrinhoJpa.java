package com.cesar.tgchub.tcghub.infraestrutura.loja.carrinho;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;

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
@Table(name = "ICA_ITEM_CARRINHO", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "CAR_ID", "ICA_INDICE" }),
		@UniqueConstraint(columnNames = { "CAR_ID", "ICA_PRODUTO_ID" }) })
public class ItemCarrinhoJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ICA_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "CAR_ID", nullable = false)
	@NotNull
	private CarrinhoJpa carrinho;

	@Column(name = "ICA_INDICE", nullable = false)
	private int indice;

	@Column(name = "ICA_PRODUTO_ID", nullable = false, length = ProdutoIdentificador.TAMANHO)
	@NotNull
	@Size(max = ProdutoIdentificador.TAMANHO)
	private String produto;

	@Column(name = "ICA_QUANTIDADE", nullable = false)
	private int quantidade;

	protected ItemCarrinhoJpa() {
	}

	public ItemCarrinhoJpa(CarrinhoJpa carrinho, int indice, String produto, int quantidade) {
		this.carrinho = carrinho;
		this.indice = indice;
		this.produto = produto;
		this.quantidade = quantidade;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public CarrinhoJpa getCarrinho() {
		return carrinho;
	}

	public int getIndice() {
		return indice;
	}

	public String getProduto() {
		return produto;
	}

	public int getQuantidade() {
		return quantidade;
	}
}

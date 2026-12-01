package com.cesar.tgchub.tcghub.dominio.loja.carrinho;

import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class ItemCarrinho implements IObjetoValor {
	public static final String QUANTIDADE_POSITIVA_MENSAGEM = "A quantidade deve ser um inteiro positivo";

	private final ProdutoIdentificador produto;
	private final int quantidade;

	public ItemCarrinho(ProdutoIdentificador produto, int quantidade) {
		this.produto = Objects.requireNonNull(produto, "O identificador do produto é obrigatório");
		Validate.isTrue(quantidade >= 1, QUANTIDADE_POSITIVA_MENSAGEM);
		this.quantidade = quantidade;
	}

	public ItemCarrinho consolidar(int adicional) {
		Validate.isTrue(adicional >= 1, QUANTIDADE_POSITIVA_MENSAGEM);
		return new ItemCarrinho(produto, Math.addExact(quantidade, adicional));
	}

	public ItemCarrinho alterarQuantidade(int novaQuantidade) {
		Validate.isTrue(novaQuantidade >= 1, QUANTIDADE_POSITIVA_MENSAGEM);
		return new ItemCarrinho(produto, novaQuantidade);
	}

	public ProdutoIdentificador getProduto() {
		return produto;
	}

	public int getQuantidade() {
		return quantidade;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (ItemCarrinho) objeto;
		return quantidade == outro.quantidade && produto.equals(outro.produto);
	}

	@Override
	public int hashCode() {
		return Objects.hash(produto, quantidade);
	}
}

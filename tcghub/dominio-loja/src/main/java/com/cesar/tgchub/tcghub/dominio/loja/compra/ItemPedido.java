package com.cesar.tgchub.tcghub.dominio.loja.compra;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class ItemPedido implements IObjetoValor {
	private final ProdutoIdentificador produto;
	private final Optional<CartaIdentificador> carta;
	private final String nomeProduto;
	private final int quantidade;
	private final BigDecimal precoUnitario;

	public ItemPedido(ProdutoIdentificador produto, Optional<CartaIdentificador> carta, String nomeProduto,
			int quantidade, BigDecimal precoUnitario) {
		this.produto = Objects.requireNonNull(produto, "O identificador do produto é obrigatório");
		this.carta = Objects.requireNonNull(carta, "O identificador opcional da carta não pode ser nulo");
		Objects.requireNonNull(nomeProduto, "O nome do produto é obrigatório");
		var nomeLimpo = nomeProduto.trim();
		Validate.notBlank(nomeLimpo, "O nome do produto é obrigatório");
		this.nomeProduto = nomeLimpo;
		Validate.isTrue(quantidade >= 1, "A quantidade do item do pedido deve ser um inteiro positivo");
		this.quantidade = quantidade;
		Objects.requireNonNull(precoUnitario, "O preço unitário é obrigatório");
		Validate.isTrue(precoUnitario.compareTo(BigDecimal.ZERO) >= 0, "O preço unitário não pode ser negativo");
		this.precoUnitario = precoUnitario.setScale(2, RoundingMode.HALF_UP);
	}

	public ProdutoIdentificador getProduto() {
		return produto;
	}

	public Optional<CartaIdentificador> getCarta() {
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

	public BigDecimal getSubtotalItem() {
		return precoUnitario.multiply(BigDecimal.valueOf(quantidade)).setScale(2, RoundingMode.HALF_UP);
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (ItemPedido) objeto;
		return quantidade == outro.quantidade && produto.equals(outro.produto) && carta.equals(outro.carta)
				&& nomeProduto.equals(outro.nomeProduto) && precoUnitario.equals(outro.precoUnitario);
	}

	@Override
	public int hashCode() {
		return Objects.hash(produto, carta, nomeProduto, quantidade, precoUnitario);
	}
}

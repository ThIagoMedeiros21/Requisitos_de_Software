package com.cesar.tgchub.tcghub.aplicacao.loja.compra;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

public final class ItemPedidoProjecao implements IProjecao<Pedido> {
	private final ProdutoIdentificador produtoId;
	private final Optional<CartaIdentificador> cartaId;
	private final String nomeProduto;
	private final int quantidade;
	private final BigDecimal precoUnitario;
	private final BigDecimal subtotalItem;

	public ItemPedidoProjecao(ProdutoIdentificador produtoId, Optional<CartaIdentificador> cartaId, String nomeProduto,
			int quantidade, BigDecimal precoUnitario, BigDecimal subtotalItem) {
		this.produtoId = Objects.requireNonNull(produtoId, "O identificador do produto é obrigatório");
		this.cartaId = Objects.requireNonNull(cartaId, "O identificador opcional da carta não pode ser nulo");
		Objects.requireNonNull(nomeProduto, "O nome do produto é obrigatório");
		Validate.notBlank(nomeProduto, "O nome do produto é obrigatório");
		this.nomeProduto = nomeProduto.trim();
		Validate.isTrue(quantidade >= 1, "A quantidade do item deve ser positiva");
		this.quantidade = quantidade;
		Objects.requireNonNull(precoUnitario, "O preço unitário é obrigatório");
		Validate.isTrue(precoUnitario.compareTo(BigDecimal.ZERO) >= 0, "O preço unitário não pode ser negativo");
		this.precoUnitario = precoUnitario.setScale(2, RoundingMode.HALF_UP);
		Objects.requireNonNull(subtotalItem, "O subtotal do item é obrigatório");
		Validate.isTrue(subtotalItem.compareTo(BigDecimal.ZERO) >= 0, "O subtotal do item não pode ser negativo");
		this.subtotalItem = subtotalItem.setScale(2, RoundingMode.HALF_UP);
	}

	public ItemPedidoProjecao(String produtoId, @Nullable String cartaId, String nomeProduto, int quantidade,
			BigDecimal precoUnitario, BigDecimal subtotalItem) {
		this(new ProdutoIdentificador(produtoId),
				Optional.ofNullable(cartaId).map(String::trim).filter(v -> !v.isEmpty()).map(CartaIdentificador::new),
				nomeProduto, quantidade, precoUnitario, subtotalItem);
	}

	public ProdutoIdentificador getProdutoId() {
		return produtoId;
	}

	public Optional<CartaIdentificador> getCartaId() {
		return cartaId;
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
		return subtotalItem;
	}
}

package com.cesar.tgchub.tcghub.dominio.loja.wishlist.spi;

import java.math.BigDecimal;

import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;

public interface IWishlistAlertaObserver {
	void aoAlterarPrecoProduto(ProdutoIdentificador produto, BigDecimal novoPreco);

	void aoAlterarDisponibilidadeProduto(ProdutoIdentificador produto, int estoqueDisponivel);
}

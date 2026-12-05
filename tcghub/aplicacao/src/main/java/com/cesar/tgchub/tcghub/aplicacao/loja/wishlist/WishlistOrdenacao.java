package com.cesar.tgchub.tcghub.aplicacao.loja.wishlist;

import dev.sauloaraujo.d5.framework.aplicacao.IOrdenacao;

public enum WishlistOrdenacao implements IOrdenacao<WishlistResumoProjecao> {
	ADICIONADO_EM,
	MENOR_PRECO,
	NOME_AZ,
	DISPONIBILIDADE
}

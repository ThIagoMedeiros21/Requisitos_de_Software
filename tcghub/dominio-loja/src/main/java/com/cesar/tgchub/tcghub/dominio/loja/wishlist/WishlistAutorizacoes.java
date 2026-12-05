package com.cesar.tgchub.tcghub.dominio.loja.wishlist;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class WishlistAutorizacoes extends AgregadoAutorizacoes<Wishlist> {
	public WishlistAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir) {
		super(incluir, buscar, alterar, excluir);
	}
}

package com.cesar.tgchub.tcghub.dominio.loja.recomendacao;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class CartaPopularAutorizacoes extends AgregadoAutorizacoes<CartaPopular> {
	public CartaPopularAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir) {
		super(incluir, buscar, alterar, excluir);
	}
}

package com.cesar.tgchub.tcghub.dominio.loja.carrinho;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class CarrinhoAutorizacoes extends AgregadoAutorizacoes<Carrinho> {
	public CarrinhoAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir) {
		super(incluir, buscar, alterar, excluir);
	}
}

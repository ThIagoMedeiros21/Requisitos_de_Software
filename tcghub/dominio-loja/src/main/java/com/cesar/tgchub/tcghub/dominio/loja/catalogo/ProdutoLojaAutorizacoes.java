package com.cesar.tgchub.tcghub.dominio.loja.catalogo;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class ProdutoLojaAutorizacoes extends AgregadoAutorizacoes<ProdutoLoja> {
	public ProdutoLojaAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir) {
		super(incluir, buscar, alterar, excluir);
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.produto;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class ProdutoAutorizacoes extends AgregadoAutorizacoes<Produto> {
	private final boolean esgotar;
	private final boolean repor;

	public ProdutoAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir, boolean esgotar,
			boolean repor) {
		super(incluir, buscar, alterar, excluir);
		this.esgotar = esgotar;
		this.repor = repor;
	}

	public boolean getEsgotar() {
		return esgotar;
	}

	public boolean getRepor() {
		return repor;
	}
}

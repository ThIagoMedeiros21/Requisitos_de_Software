package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class ColecaoPessoalAutorizacoes extends AgregadoAutorizacoes<ColecaoPessoal> {
	private final boolean alterarVisibilidade;

	public ColecaoPessoalAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir,
			boolean alterarVisibilidade) {
		super(incluir, buscar, alterar, excluir);
		this.alterarVisibilidade = alterarVisibilidade;
	}

	public boolean getAlterarVisibilidade() {
		return alterarVisibilidade;
	}
}

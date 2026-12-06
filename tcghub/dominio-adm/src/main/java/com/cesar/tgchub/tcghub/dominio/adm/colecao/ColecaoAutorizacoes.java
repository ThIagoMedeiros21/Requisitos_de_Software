package com.cesar.tgchub.tcghub.dominio.adm.colecao;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class ColecaoAutorizacoes extends AgregadoAutorizacoes<Colecao> {
	public ColecaoAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir) {
		super(incluir, buscar, alterar, excluir);
	}
}

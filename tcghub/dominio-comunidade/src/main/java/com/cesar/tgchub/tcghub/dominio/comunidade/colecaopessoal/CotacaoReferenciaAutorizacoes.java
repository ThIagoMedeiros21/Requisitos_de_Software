package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class CotacaoReferenciaAutorizacoes extends AgregadoAutorizacoes<CotacaoReferencia> {
	public CotacaoReferenciaAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir) {
		super(incluir, buscar, alterar, excluir);
	}
}

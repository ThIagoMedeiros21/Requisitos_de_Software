package com.cesar.tgchub.tcghub.dominio.loja.estoque;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class DisponibilidadeProdutoAutorizacoes extends AgregadoAutorizacoes<DisponibilidadeProduto> {
	public DisponibilidadeProdutoAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir) {
		super(incluir, buscar, alterar, excluir);
	}
}

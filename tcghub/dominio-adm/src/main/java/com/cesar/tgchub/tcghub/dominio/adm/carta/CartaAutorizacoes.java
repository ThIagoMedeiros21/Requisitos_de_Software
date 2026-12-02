package com.cesar.tgchub.tcghub.dominio.adm.carta;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class CartaAutorizacoes extends AgregadoAutorizacoes<Carta> {
	public CartaAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir) {
		super(incluir, buscar, alterar, excluir);
	}
}

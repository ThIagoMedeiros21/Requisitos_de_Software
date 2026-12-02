package com.cesar.tgchub.tcghub.dominio.adm.deck;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class DeckAutorizacoes extends AgregadoAutorizacoes<Deck> {
	public DeckAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir) {
		super(incluir, buscar, alterar, excluir);
	}
}

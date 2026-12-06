package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.util.Objects;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** Indicadores do administrador: avisos na fila, produtos com fila e conversão (RN006, RN007). */
public record PainelAviseMe(int aguardando, int produtosComFila, TaxaConversao conversao) implements IObjetoValor {
	public PainelAviseMe {
		Objects.requireNonNull(conversao);
	}
}

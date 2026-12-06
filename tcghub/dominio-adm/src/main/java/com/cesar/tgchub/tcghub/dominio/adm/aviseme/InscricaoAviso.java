package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** Resultado da inscrição: o aviso gravado e a posição do cliente na fila. */
public record InscricaoAviso(AvisoReposicao aviso, int posicao) implements IObjetoValor {
	public InscricaoAviso {
		Objects.requireNonNull(aviso);
		Validate.isTrue(posicao > 0, "A posição na fila começa em 1");
	}
}

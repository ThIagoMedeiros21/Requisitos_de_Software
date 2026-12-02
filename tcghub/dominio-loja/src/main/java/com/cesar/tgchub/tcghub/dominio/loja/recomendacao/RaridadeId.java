package com.cesar.tgchub.tcghub.dominio.loja.recomendacao;

import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class RaridadeId extends ObjetoValorStringAbstrato {
	public static final int TAMANHO = 30;

	public RaridadeId(String valor) {
		super(validar(valor));
	}

	private static String validar(String valor) {
		Objects.requireNonNull(valor, "A raridade é obrigatória");
		var limpo = valor.trim();
		Validate.notBlank(limpo, "A raridade é obrigatória");
		Validate.isTrue(limpo.length() <= TAMANHO, "A raridade deve ter no máximo %d caracteres", TAMANHO);
		return limpo;
	}
}

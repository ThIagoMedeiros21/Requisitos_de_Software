package com.cesar.tgchub.tcghub.dominio.loja.recomendacao;

import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class TipoCartaId extends ObjetoValorStringAbstrato {
	public static final int TAMANHO = 50;

	public TipoCartaId(String valor) {
		super(validar(valor));
	}

	private static String validar(String valor) {
		Objects.requireNonNull(valor, "O tipo de carta é obrigatório");
		var limpo = valor.trim();
		Validate.notBlank(limpo, "O tipo de carta é obrigatório");
		Validate.isTrue(limpo.length() <= TAMANHO, "O tipo de carta deve ter no máximo %d caracteres", TAMANHO);
		return limpo;
	}
}

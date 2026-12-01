package com.cesar.tgchub.tcghub.dominio.loja.estoque;

import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class DisponibilidadeProdutoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public static final int TAMANHO = 100;

	public DisponibilidadeProdutoIdentificador(String valor) {
		super(validar(valor));
	}

	private static String validar(String valor) {
		Objects.requireNonNull(valor, "O identificador da disponibilidade do produto é obrigatório");
		var limpo = valor.trim();
		Validate.notBlank(limpo, "O identificador da disponibilidade do produto é obrigatório");
		Validate.isTrue(limpo.length() <= TAMANHO,
				"O identificador da disponibilidade do produto deve ter no máximo %d caracteres", TAMANHO);
		return limpo;
	}
}

package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal;

import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class CotacaoReferenciaIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public static final int TAMANHO = 100;

	public CotacaoReferenciaIdentificador(String valor) {
		super(validar(valor));
	}

	private static String validar(String valor) {
		Objects.requireNonNull(valor, "O identificador da cotação de referência é obrigatório");
		var limpo = valor.trim();
		Validate.notBlank(limpo, "O identificador da cotação de referência é obrigatório");
		Validate.isTrue(limpo.length() <= TAMANHO,
				"O identificador da cotação de referência deve ter no máximo %d caracteres", TAMANHO);
		return limpo;
	}
}

package com.cesar.tgchub.tcghub.dominio.loja.recomendacao;

import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class PreferenciasUsuarioIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public static final int TAMANHO = 100;

	public PreferenciasUsuarioIdentificador(String valor) {
		super(validar(valor));
	}

	private static String validar(String valor) {
		Objects.requireNonNull(valor, "O identificador das preferências do usuário é obrigatório");
		var limpo = valor.trim();
		Validate.notBlank(limpo, "O identificador das preferências do usuário é obrigatório");
		Validate.isTrue(limpo.length() <= TAMANHO,
				"O identificador das preferências do usuário deve ter no máximo %d caracteres", TAMANHO);
		return limpo;
	}
}

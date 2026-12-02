package com.cesar.tgchub.tcghub.dominio.adm.deck;

import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class DeckIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public static final int TAMANHO = 36;

	public DeckIdentificador(String valor) {
		super(validar(valor));
	}

	private static String validar(String valor) {
		var limpo = Objects.requireNonNull(valor, "O identificador do deck é obrigatório").trim();
		Validate.notBlank(limpo, "O identificador do deck é obrigatório");
		Validate.isTrue(limpo.length() <= TAMANHO, "O identificador do deck não pode ter mais de %d caracteres",
				TAMANHO);
		return limpo;
	}
}

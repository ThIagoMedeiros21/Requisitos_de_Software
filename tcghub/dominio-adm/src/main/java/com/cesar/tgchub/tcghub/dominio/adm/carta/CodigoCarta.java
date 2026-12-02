package com.cesar.tgchub.tcghub.dominio.adm.carta;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/**
 * Código oficial da carta (card_set_id), como "OP01-001", "ST01-001", "EB01-001"
 * ou "P-001". É o identificador da carta (RN001: código único).
 */
public final class CodigoCarta extends ObjetoValorStringAbstrato implements IIdentificador {
	public static final int TAMANHO = 30;
	public static final Pattern FORMATO = Pattern.compile("^[A-Z]{1,3}\\d{0,2}-\\d{3}$");

	public CodigoCarta(String valor) {
		super(validar(valor));
	}

	private static String validar(String valor) {
		var limpo = Objects.requireNonNull(valor, "O código da carta é obrigatório").trim()
				.toUpperCase(Locale.ROOT);
		Validate.notBlank(limpo, "O código da carta é obrigatório");
		Validate.isTrue(limpo.length() <= TAMANHO, "O código da carta não pode ter mais de %d caracteres", TAMANHO);
		Validate.isTrue(FORMATO.matcher(limpo).matches(),
				"O código da carta %s não segue o formato oficial (ex.: OP01-001)", limpo);
		return limpo;
	}
}

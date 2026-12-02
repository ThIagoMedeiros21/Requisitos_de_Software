package com.cesar.tgchub.tcghub.dominio.adm.produto;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/**
 * Código comercial único do produto. É a mesma chave do produto na vitrine da
 * loja (PRD_CODIGO), o que liga o catálogo administrativo à loja.
 */
public final class Sku extends ObjetoValorStringAbstrato {
	public static final int TAMANHO = 100;
	public static final Pattern FORMATO = Pattern.compile("^[A-Z0-9]+(-[A-Z0-9]+)*$");

	public Sku(String valor) {
		super(validar(valor));
	}

	private static String validar(String valor) {
		var limpo = Objects.requireNonNull(valor, "O SKU do produto é obrigatório").trim().toUpperCase(Locale.ROOT);
		Validate.notBlank(limpo, "O SKU do produto é obrigatório");
		Validate.isTrue(limpo.length() <= TAMANHO, "O SKU não pode ter mais de %d caracteres", TAMANHO);
		Validate.isTrue(FORMATO.matcher(limpo).matches(),
				"O SKU %s deve conter apenas letras, números e hífens", limpo);
		return limpo;
	}
}

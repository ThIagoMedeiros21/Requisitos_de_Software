package com.cesar.tgchub.tcghub.dominio.loja.frete;

import java.util.Locale;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

public enum ModalidadeFrete {
	PAC,
	SEDEX;

	public static ModalidadeFrete deTexto(String texto) {
		Objects.requireNonNull(texto, "A modalidade de frete é obrigatória");
		var limpo = texto.trim();
		Validate.notBlank(limpo, "A modalidade de frete é obrigatória");
		return switch (limpo.toUpperCase(Locale.ROOT)) {
			case "PAC" -> PAC;
			case "SEDEX" -> SEDEX;
			default -> throw new IllegalArgumentException("Modalidade de frete inválida: " + texto);
		};
	}
}

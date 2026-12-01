package com.cesar.tgchub.tcghub.dominio.loja.compra;

import java.util.Locale;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

public enum MetodoPagamento {
	CARTAO,
	PIX;

	public static MetodoPagamento deTexto(String texto) {
		Objects.requireNonNull(texto, "O método de pagamento é obrigatório");
		var limpo = texto.trim();
		Validate.notBlank(limpo, "O método de pagamento é obrigatório");
		return switch (limpo.toUpperCase(Locale.ROOT)) {
			case "CARTAO", "CARTÃO" -> CARTAO;
			case "PIX" -> PIX;
			default -> throw new IllegalArgumentException("Método de pagamento inválido: " + texto);
		};
	}
}

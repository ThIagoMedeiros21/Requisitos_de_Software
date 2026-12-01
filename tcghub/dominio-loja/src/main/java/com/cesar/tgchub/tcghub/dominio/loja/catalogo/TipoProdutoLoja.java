package com.cesar.tgchub.tcghub.dominio.loja.catalogo;

import java.util.Locale;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

public enum TipoProdutoLoja {
	CARTA_AVULSA("Carta avulsa"),
	BOOSTER_BOX("Booster Box"),
	DECK("Starter Deck");

	private final String rotulo;

	TipoProdutoLoja(String rotulo) {
		this.rotulo = rotulo;
	}

	public String getRotulo() {
		return rotulo;
	}

	public static TipoProdutoLoja deTexto(String texto) {
		Objects.requireNonNull(texto, "O tipo de produto é obrigatório");
		var limpo = texto.trim();
		Validate.notBlank(limpo, "O tipo de produto é obrigatório");
		return switch (limpo.toUpperCase(Locale.ROOT)) {
			case "CARTA_AVULSA", "CARTA AVULSA", "CARTA" -> CARTA_AVULSA;
			case "BOOSTER_BOX", "BOOSTER BOX", "BOX" -> BOOSTER_BOX;
			case "DECK", "STARTER DECK", "STARTER_DECK" -> DECK;
			default -> throw new IllegalArgumentException("Tipo de produto inválido: " + texto);
		};
	}
}

package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal;

import java.util.Locale;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

public enum CondicaoCarta {
	MINT("Mint", "MT"),
	NEAR_MINT("Near Mint", "NM"),
	SLIGHTLY_PLAYED("Slightly Played", "SP"),
	MODERATELY_PLAYED("Moderately Played", "MP"),
	PLAYED("Played", "PL");

	private final String rotulo;
	private final String sigla;

	CondicaoCarta(String rotulo, String sigla) {
		this.rotulo = rotulo;
		this.sigla = sigla;
	}

	public String getRotulo() {
		return rotulo;
	}

	public String getSigla() {
		return sigla;
	}

	public static CondicaoCarta deTexto(String valor) {
		Objects.requireNonNull(valor, "A condição de conservação é obrigatória");
		Validate.notBlank(valor, "A condição de conservação é obrigatória");
		var normalizado = valor.trim().toUpperCase(Locale.ROOT).replace('_', ' ').replace('-', ' ')
				.replaceAll("\\s+", " ");
		return switch (normalizado) {
			case "MINT", "MT" -> MINT;
			case "NEAR MINT", "NM" -> NEAR_MINT;
			case "SLIGHTLY PLAYED", "SP" -> SLIGHTLY_PLAYED;
			case "MODERATELY PLAYED", "MP" -> MODERATELY_PLAYED;
			case "PLAYED", "PL" -> PLAYED;
			default -> throw new IllegalArgumentException("Condição de conservação inválida: %s".formatted(valor));
		};
	}
}

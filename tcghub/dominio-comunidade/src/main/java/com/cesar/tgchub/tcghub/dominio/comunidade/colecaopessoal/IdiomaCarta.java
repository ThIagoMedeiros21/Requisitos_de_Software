package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

public enum IdiomaCarta {
	PORTUGUES("Português", "PT-BR"),
	INGLES("Inglês", "EN"),
	JAPONES("Japonês", "JP");

	private final String rotulo;
	private final String sigla;

	IdiomaCarta(String rotulo, String sigla) {
		this.rotulo = rotulo;
		this.sigla = sigla;
	}

	public String getRotulo() {
		return rotulo;
	}

	public String getSigla() {
		return sigla;
	}

	public static IdiomaCarta deTexto(String valor) {
		Objects.requireNonNull(valor, "O idioma da carta é obrigatório");
		Validate.notBlank(valor, "O idioma da carta é obrigatório");
		var semAcento = Normalizer.normalize(valor.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		var normalizado = semAcento.toUpperCase(Locale.ROOT).replace('_', '-').replaceAll("\\s+", " ");
		return switch (normalizado) {
			case "PORTUGUES", "PT-BR", "PT" -> PORTUGUES;
			case "INGLES", "EN" -> INGLES;
			case "JAPONES", "JP" -> JAPONES;
			default -> throw new IllegalArgumentException("Idioma de carta inválido: %s".formatted(valor));
		};
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.regex.Pattern;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** Métrica exportada no snapshot, com duas casas decimais (RN007). */
public record Metrica(String nome, BigDecimal valor) implements IObjetoValor {
	public static final Pattern FORMATO_NOME = Pattern.compile("^[a-z][A-Za-z0-9]{0,59}$");

	public Metrica {
		Objects.requireNonNull(nome, "O nome da métrica é obrigatório");
		Validate.isTrue(FORMATO_NOME.matcher(nome).matches(), "O nome da métrica %s é inválido", nome);
		valor = Objects.requireNonNull(valor, "O valor da métrica é obrigatório").setScale(2, RoundingMode.HALF_UP);
	}

	public static Metrica de(String nome, BigDecimal valor) {
		return new Metrica(nome, valor);
	}

	public static Metrica de(String nome, long valor) {
		return new Metrica(nome, BigDecimal.valueOf(valor));
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot;

import java.util.Objects;
import java.util.regex.Pattern;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** RN007: tabela do banco analítico que recebe o snapshot ({@code analitico.<nome>}). */
public record TabelaDestino(String nome) implements IObjetoValor {
	public static final Pattern FORMATO = Pattern.compile("^analitico\\.[a-z][a-z0-9_]{0,59}$");
	public static final String FORMATO_INVALIDO = "a tabela de destino deve estar no banco analítico, no formato analitico.<nome>";

	public TabelaDestino {
		Objects.requireNonNull(nome, "A tabela de destino é obrigatória");
		nome = nome.trim().toLowerCase();
		Validate.isTrue(FORMATO.matcher(nome).matches(), FORMATO_INVALIDO);
	}

	@Override
	public String toString() {
		return nome;
	}
}

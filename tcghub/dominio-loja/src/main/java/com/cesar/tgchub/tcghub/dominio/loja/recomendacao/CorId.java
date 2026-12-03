package com.cesar.tgchub.tcghub.dominio.loja.recomendacao;

import java.util.Objects;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.loja.catalogo.FiltroCatalogoLoja;

import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class CorId extends ObjetoValorStringAbstrato {
	public static final int TAMANHO = 50;

	public CorId(String valor) {
		super(validar(valor));
	}

	private static String validar(String valor) {
		Objects.requireNonNull(valor, "A cor é obrigatória");
		var limpo = valor.trim();
		Validate.notBlank(limpo, "A cor é obrigatória");
		Validate.isTrue(limpo.length() <= TAMANHO, "A cor deve ter no máximo %d caracteres", TAMANHO);
		return limpo;
	}

	public String normalizada() {
		return FiltroCatalogoLoja.normalizarCor(toString());
	}
}

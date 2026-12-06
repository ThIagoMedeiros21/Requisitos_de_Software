package com.cesar.tgchub.tcghub.dominio.adm.produto;

import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Identificador do produto do catálogo administrativo (gerado na inclusão). */
public final class ProdutoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public static final int TAMANHO = 36;

	public ProdutoIdentificador(String valor) {
		super(validar(valor));
	}

	private static String validar(String valor) {
		var limpo = Objects.requireNonNull(valor, "O identificador do produto é obrigatório").trim();
		Validate.notBlank(limpo, "O identificador do produto é obrigatório");
		Validate.isTrue(limpo.length() <= TAMANHO, "O identificador do produto não pode ter mais de %d caracteres",
				TAMANHO);
		return limpo;
	}
}

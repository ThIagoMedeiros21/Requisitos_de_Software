package com.cesar.tgchub.tcghub.dominio.loja.carrinho;

import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class CarrinhoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public static final int TAMANHO = 100;

	public CarrinhoIdentificador(String valor) {
		super(validar(valor));
	}

	private static String validar(String valor) {
		Objects.requireNonNull(valor, "O identificador do carrinho é obrigatório");
		var limpo = valor.trim();
		Validate.notBlank(limpo, "O identificador do carrinho é obrigatório");
		Validate.isTrue(limpo.length() <= TAMANHO, "O identificador do carrinho deve ter no máximo %d caracteres",
				TAMANHO);
		return limpo;
	}
}

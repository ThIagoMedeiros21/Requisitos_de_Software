package com.cesar.tgchub.tcghub.dominio.loja.wishlist;

import java.util.Objects;
import java.util.UUID;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class ItemWishlistIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public static final int TAMANHO = 100;

	public ItemWishlistIdentificador(String valor) {
		super(validar(valor));
	}

	public static ItemWishlistIdentificador novo() {
		return new ItemWishlistIdentificador("IWL-" + UUID.randomUUID());
	}

	private static String validar(String valor) {
		Objects.requireNonNull(valor, "O identificador do item da wishlist é obrigatório");
		var limpo = valor.trim();
		Validate.notBlank(limpo, "O identificador do item da wishlist é obrigatório");
		Validate.isTrue(limpo.length() <= TAMANHO,
				"O identificador do item da wishlist deve ter no máximo %d caracteres", TAMANHO);
		return limpo;
	}
}

package com.cesar.tgchub.tcghub.dominio.loja.wishlist;

import java.util.Objects;
import java.util.UUID;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class NotificacaoWishlistIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public static final int TAMANHO = 100;

	public NotificacaoWishlistIdentificador(String valor) {
		super(validar(valor));
	}

	public static NotificacaoWishlistIdentificador novo() {
		return new NotificacaoWishlistIdentificador("NWL-" + UUID.randomUUID());
	}

	private static String validar(String valor) {
		Objects.requireNonNull(valor, "O identificador da notificação da wishlist é obrigatório");
		var limpo = valor.trim();
		Validate.notBlank(limpo, "O identificador da notificação da wishlist é obrigatório");
		Validate.isTrue(limpo.length() <= TAMANHO,
				"O identificador da notificação da wishlist deve ter no máximo %d caracteres", TAMANHO);
		return limpo;
	}
}

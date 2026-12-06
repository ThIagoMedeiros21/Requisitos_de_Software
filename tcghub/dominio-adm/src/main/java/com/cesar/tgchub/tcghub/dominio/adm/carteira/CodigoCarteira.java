package com.cesar.tgchub.tcghub.dominio.adm.carteira;

import java.util.Locale;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Código da carteira do vendedor. O TCGHub tem uma carteira única, TCGHUB (decisão D5). */
public final class CodigoCarteira extends ObjetoValorStringAbstrato implements IIdentificador {
	public static final int TAMANHO = 40;
	public static final CodigoCarteira PRINCIPAL = new CodigoCarteira("TCGHUB");

	public CodigoCarteira(String valor) {
		super(validar(valor));
	}

	private static String validar(String valor) {
		var limpo = Objects.requireNonNull(valor, "O código da carteira é obrigatório").trim()
				.toUpperCase(Locale.ROOT);
		Validate.notBlank(limpo, "O código da carteira é obrigatório");
		Validate.isTrue(limpo.length() <= TAMANHO, "O código da carteira não pode ter mais de %d caracteres", TAMANHO);
		return limpo;
	}
}

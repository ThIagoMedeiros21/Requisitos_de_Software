package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.util.Objects;
import java.util.regex.Pattern;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/**
 * Número do pedido (exemplo: PED-1001). É a mesma chave do pedido na loja
 * (PED_CODIGO), o que liga a visão administrativa ao pedido real.
 */
public final class NumeroPedido extends ObjetoValorStringAbstrato implements IIdentificador {
	public static final int TAMANHO = 100;
	public static final Pattern FORMATO = Pattern.compile("^PED-\\d+$");

	public NumeroPedido(String valor) {
		super(validar(valor));
	}

	private static String validar(String valor) {
		var limpo = Objects.requireNonNull(valor, "O número do pedido é obrigatório").trim().toUpperCase();
		Validate.notBlank(limpo, "O número do pedido é obrigatório");
		Validate.isTrue(limpo.length() <= TAMANHO, "O número do pedido não pode ter mais de %d caracteres", TAMANHO);
		Validate.isTrue(FORMATO.matcher(limpo).matches(), "O número do pedido %s deve seguir o formato PED-<número>",
				limpo);
		return limpo;
	}

	/** Valida um termo de busca sem lançar exceção (RN002: busca por número exato). */
	public static boolean ehNumero(String termo) {
		return FORMATO.matcher(Objects.requireNonNull(termo).trim().toUpperCase()).matches();
	}
}

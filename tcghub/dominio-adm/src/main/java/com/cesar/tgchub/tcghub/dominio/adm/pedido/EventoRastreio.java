package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.time.Instant;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** RN003: movimentação do pedido em trânsito, registrada pelo administrador. */
public record EventoRastreio(String descricao, String local, Instant ocorridoEm) implements IObjetoValor {
	public static final int TAMANHO_DESCRICAO = 200;
	public static final int TAMANHO_LOCAL = 120;

	public EventoRastreio {
		descricao = texto(descricao, TAMANHO_DESCRICAO, "A descrição do evento de rastreio");
		local = texto(local, TAMANHO_LOCAL, "O local do evento de rastreio");
		Objects.requireNonNull(ocorridoEm, "A data e hora do evento de rastreio são obrigatórias");
	}

	private static String texto(String valor, int maximo, String campo) {
		var limpo = Objects.requireNonNull(valor, campo + " é obrigatório").trim();
		Validate.notBlank(limpo, "%s é obrigatório", campo);
		Validate.isTrue(limpo.length() <= maximo, "%s não pode ter mais de %d caracteres", campo, maximo);
		return limpo;
	}
}

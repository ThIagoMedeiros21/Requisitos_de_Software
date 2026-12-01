package com.cesar.tgchub.tcghub.dominio.loja.compra;

import java.time.Instant;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class EventoPedido implements IObjetoValor {
	private final String tipoEvento;
	private final String descricao;
	private final Instant ocorridoEm;

	public EventoPedido(String tipoEvento, String descricao, Instant ocorridoEm) {
		Objects.requireNonNull(tipoEvento, "O tipo do evento é obrigatório");
		var tipoLimpo = tipoEvento.trim();
		Validate.notBlank(tipoLimpo, "O tipo do evento é obrigatório");
		this.tipoEvento = tipoLimpo;
		Objects.requireNonNull(descricao, "A descrição do evento é obrigatória");
		var descLimpa = descricao.trim();
		Validate.notBlank(descLimpa, "A descrição do evento é obrigatória");
		this.descricao = descLimpa;
		this.ocorridoEm = Objects.requireNonNull(ocorridoEm, "O momento do evento é obrigatório");
	}

	public String getTipoEvento() {
		return tipoEvento;
	}

	public String getDescricao() {
		return descricao;
	}

	public Instant getOcorridoEm() {
		return ocorridoEm;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (EventoPedido) objeto;
		return tipoEvento.equals(outro.tipoEvento) && descricao.equals(outro.descricao)
				&& ocorridoEm.equals(outro.ocorridoEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(tipoEvento, descricao, ocorridoEm);
	}
}

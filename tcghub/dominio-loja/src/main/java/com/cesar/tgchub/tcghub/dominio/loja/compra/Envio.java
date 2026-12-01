package com.cesar.tgchub.tcghub.dominio.loja.compra;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class Envio implements IObjetoValor {
	private final StatusEnvio status;
	private final Optional<String> codigoRastreio;
	private final Optional<Instant> postadoEm;
	private final Optional<Instant> entregueEm;

	public Envio(StatusEnvio status, Optional<String> codigoRastreio, Optional<Instant> postadoEm,
			Optional<Instant> entregueEm) {
		this.status = Objects.requireNonNull(status, "O status do envio é obrigatório");
		Objects.requireNonNull(codigoRastreio, "O código de rastreio não pode ser nulo");
		this.codigoRastreio = codigoRastreio.map(String::trim).filter(v -> !v.isEmpty());
		this.postadoEm = Objects.requireNonNull(postadoEm, "A data de postagem não pode ser nula");
		this.entregueEm = Objects.requireNonNull(entregueEm, "A data de entrega não pode ser nula");
	}

	public static Envio aguardandoPagamento() {
		return new Envio(StatusEnvio.AGUARDANDO_PAGAMENTO, Optional.empty(), Optional.empty(), Optional.empty());
	}

	public Envio emPreparacao() {
		return new Envio(StatusEnvio.EM_PREPARACAO, codigoRastreio, postadoEm, entregueEm);
	}

	public Envio postar(String codigoRastreio, Instant postadoEm) {
		Objects.requireNonNull(codigoRastreio, "O código de rastreio é obrigatório");
		var codigoLimpo = codigoRastreio.trim();
		Validate.notBlank(codigoLimpo, "O código de rastreio é obrigatório");
		Objects.requireNonNull(postadoEm, "A data de postagem é obrigatória");
		return new Envio(StatusEnvio.POSTADO, Optional.of(codigoLimpo), Optional.of(postadoEm), entregueEm);
	}

	public Envio marcarEntregue(Instant entregueEm) {
		Objects.requireNonNull(entregueEm, "A data de entrega é obrigatória");
		return new Envio(StatusEnvio.ENTREGUE, codigoRastreio, postadoEm, Optional.of(entregueEm));
	}

	public StatusEnvio getStatus() {
		return status;
	}

	public Optional<String> getCodigoRastreio() {
		return codigoRastreio;
	}

	public Optional<Instant> getPostadoEm() {
		return postadoEm;
	}

	public Optional<Instant> getEntregueEm() {
		return entregueEm;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (Envio) objeto;
		return status == outro.status && codigoRastreio.equals(outro.codigoRastreio)
				&& postadoEm.equals(outro.postadoEm) && entregueEm.equals(outro.entregueEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(status, codigoRastreio, postadoEm, entregueEm);
	}
}

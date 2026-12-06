package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Objects;

/** Relógio dos cenários: parado num instante que os passos ajustam (RN003 e RN006 dependem do tempo). */
final class RelogioAjustavel extends Clock {
	private Instant agora;

	RelogioAjustavel(Instant inicio) {
		this.agora = Objects.requireNonNull(inicio);
	}

	void ajustar(Instant novo) {
		agora = Objects.requireNonNull(novo);
	}

	void avancar(Duration duracao) {
		agora = agora.plus(duracao);
	}

	@Override
	public ZoneId getZone() {
		return ZoneOffset.UTC;
	}

	@Override
	public Clock withZone(ZoneId zona) {
		return this;
	}

	@Override
	public Instant instant() {
		return agora;
	}
}

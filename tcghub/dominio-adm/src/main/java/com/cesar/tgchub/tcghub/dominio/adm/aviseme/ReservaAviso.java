package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * RN003: uma unidade separada para o cliente atendido durante 30 minutos. A
 * reserva só é usada enquanto está ativa e dentro do prazo; no prazo exato ela
 * já está vencida.
 */
public record ReservaAviso(StatusReserva status, Instant expiraEm) implements IObjetoValor {
	public static final Duration DURACAO = Duration.ofMinutes(30);
	public static final String RESERVA_INDISPONIVEL = "a reserva desta notificação não está mais ativa";

	public ReservaAviso {
		Objects.requireNonNull(status, "O status da reserva é obrigatório");
		Objects.requireNonNull(expiraEm, "O prazo da reserva é obrigatório");
	}

	public static ReservaAviso iniciar(Instant agora) {
		return new ReservaAviso(StatusReserva.ATIVA, Objects.requireNonNull(agora).plus(DURACAO));
	}

	/** Ativa e ainda no prazo: segura a unidade para o cliente. */
	public boolean vigente(Instant agora) {
		return status == StatusReserva.ATIVA && agora.isBefore(expiraEm);
	}

	/** Ativa, mas com o prazo vencido: deve virar EXPIRADA. */
	public boolean vencida(Instant agora) {
		return status == StatusReserva.ATIVA && !agora.isBefore(expiraEm);
	}

	/** Status visto agora: uma reserva ativa vencida já aparece como expirada. */
	public StatusReserva statusEm(Instant agora) {
		return vencida(agora) ? StatusReserva.EXPIRADA : status;
	}

	ReservaAviso usar(Instant agora) {
		Validate.validState(vigente(agora), RESERVA_INDISPONIVEL);
		return new ReservaAviso(StatusReserva.USADA, expiraEm);
	}

	ReservaAviso expirar(Instant agora) {
		return vencida(agora) ? new ReservaAviso(StatusReserva.EXPIRADA, expiraEm) : this;
	}

	ReservaAviso encerrar() {
		return status == StatusReserva.ATIVA ? new ReservaAviso(StatusReserva.ENCERRADA, expiraEm) : this;
	}
}

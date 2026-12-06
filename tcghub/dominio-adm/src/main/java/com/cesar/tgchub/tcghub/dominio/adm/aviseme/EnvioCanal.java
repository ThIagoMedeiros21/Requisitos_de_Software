package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.time.Instant;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** Registro de entrega da notificação em um canal, com o destino e a data e hora (RN003). */
public record EnvioCanal(CanalNotificacao canal, String destino, Instant enviadoEm) implements IObjetoValor {
	public EnvioCanal {
		Objects.requireNonNull(canal, "O canal do envio é obrigatório");
		Validate.notBlank(destino, "O destino do envio é obrigatório");
		Objects.requireNonNull(enviadoEm, "A data do envio é obrigatória");
	}
}

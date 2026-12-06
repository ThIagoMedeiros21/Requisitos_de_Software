package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/** Canal da plataforma: a própria notificação aparece na lista e no contador do menu (RN004). */
public final class PlataformaCanalNotificacaoStrategy implements ICanalNotificacaoStrategy {
	@Override
	public CanalNotificacao canal() {
		return CanalNotificacao.PLATAFORMA;
	}

	@Override
	public Optional<EnvioCanal> enviar(Notificacao notificacao, ContatoCliente contato, Instant agora) {
		Objects.requireNonNull(notificacao);
		Objects.requireNonNull(contato);
		return Optional.of(new EnvioCanal(canal(), notificacao.getCliente().toString(), agora));
	}
}

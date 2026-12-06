package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.ICaixaSaidaPush;

/** Canal de push: alerta do navegador com o nome do produto e o link. */
public final class PushCanalNotificacaoStrategy implements ICanalNotificacaoStrategy {
	public static final String TITULO_MODELO = "%s voltou ao estoque";

	private final ICaixaSaidaPush caixaSaida;

	public PushCanalNotificacaoStrategy(ICaixaSaidaPush caixaSaida) {
		this.caixaSaida = Objects.requireNonNull(caixaSaida);
	}

	@Override
	public CanalNotificacao canal() {
		return CanalNotificacao.PUSH;
	}

	@Override
	public Optional<EnvioCanal> enviar(Notificacao notificacao, ContatoCliente contato, Instant agora) {
		Objects.requireNonNull(notificacao);
		Objects.requireNonNull(contato);
		caixaSaida.enviar(notificacao.getCliente(), TITULO_MODELO.formatted(notificacao.getProdutoNome()),
				notificacao.link());
		return Optional.of(new EnvioCanal(canal(), notificacao.getCliente().toString(), agora));
	}
}

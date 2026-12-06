package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.ICaixaSaidaEmail;

/** Canal de e-mail: mensagem com o nome do produto, o link direto e o prazo da reserva. */
public final class EmailCanalNotificacaoStrategy implements ICanalNotificacaoStrategy {
	public static final String ASSUNTO_MODELO = "%s voltou ao estoque";
	private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
			.withZone(ZoneId.of("America/Sao_Paulo"));

	private final ICaixaSaidaEmail caixaSaida;

	public EmailCanalNotificacaoStrategy(ICaixaSaidaEmail caixaSaida) {
		this.caixaSaida = Objects.requireNonNull(caixaSaida);
	}

	@Override
	public CanalNotificacao canal() {
		return CanalNotificacao.EMAIL;
	}

	@Override
	public Optional<EnvioCanal> enviar(Notificacao notificacao, ContatoCliente contato, Instant agora) {
		Objects.requireNonNull(notificacao);
		return contato.email().map(email -> {
			caixaSaida.enviar(email, ASSUNTO_MODELO.formatted(notificacao.getProdutoNome()), corpo(notificacao));
			return new EnvioCanal(canal(), email, agora);
		});
	}

	static String corpo(Notificacao notificacao) {
		return """
				O produto %s voltou ao estoque e uma unidade está reservada para você até %s.
				Acesse: %s""".formatted(notificacao.getProdutoNome(),
				HORA.format(notificacao.getReserva().expiraEm()), notificacao.link());
	}
}

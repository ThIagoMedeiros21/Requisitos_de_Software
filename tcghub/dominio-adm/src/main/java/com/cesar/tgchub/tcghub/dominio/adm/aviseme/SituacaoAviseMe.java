package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * O que a página do produto mostra (RN001 a RN003): se o botão aparece, se o
 * cliente já está na fila e em que posição, e a reserva vigente dele, se houver.
 */
public record SituacaoAviseMe(boolean exibirBotao, boolean inscrito, Optional<Integer> posicao,
		Optional<Notificacao> reserva) implements IObjetoValor {
	public SituacaoAviseMe {
		Objects.requireNonNull(posicao);
		Objects.requireNonNull(reserva);
	}
}

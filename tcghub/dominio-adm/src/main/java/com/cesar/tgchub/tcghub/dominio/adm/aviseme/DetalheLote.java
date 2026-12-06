package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.util.List;
import java.util.Objects;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** Lote de disparo com as notificações que ele criou e os envios de cada uma (RN003). */
public record DetalheLote(LoteDisparo lote, List<Notificacao> notificacoes) implements IObjetoValor {
	public DetalheLote {
		Objects.requireNonNull(lote);
		notificacoes = List.copyOf(Objects.requireNonNull(notificacoes));
	}
}

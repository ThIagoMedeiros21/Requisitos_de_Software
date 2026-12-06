package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** RN004: contador do menu e as não lidas mais recentes (para o sino e o alerta do navegador). */
public record ResumoNotificacoes(int naoLidas, List<Notificacao> recentesNaoLidas) implements IObjetoValor {
	public ResumoNotificacoes {
		Validate.isTrue(naoLidas >= 0, "O total de não lidas não pode ser negativo");
		recentesNaoLidas = List.copyOf(Objects.requireNonNull(recentesNaoLidas));
	}
}

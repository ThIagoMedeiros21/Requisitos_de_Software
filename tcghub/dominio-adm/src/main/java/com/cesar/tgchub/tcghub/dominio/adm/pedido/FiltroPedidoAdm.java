package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * RN002: aba de status, período de criação (datas inclusivas) e termo de busca
 * (número exato, ou parte do nome ou do e-mail do cliente).
 */
public record FiltroPedidoAdm(Optional<StatusPedidoAdm> status, Optional<LocalDate> inicio,
		Optional<LocalDate> fim, Optional<String> termo) implements IObjetoValor {
	public static final FiltroPedidoAdm TODOS = new FiltroPedidoAdm(Optional.empty(), Optional.empty(),
			Optional.empty(), Optional.empty());

	public FiltroPedidoAdm {
		Objects.requireNonNull(status);
		Objects.requireNonNull(inicio);
		Objects.requireNonNull(fim);
		termo = Objects.requireNonNull(termo).map(String::trim).filter(t -> !t.isEmpty());
		Validate.isTrue(inicio.isEmpty() || fim.isEmpty() || !fim.get().isBefore(inicio.get()),
				"A data final do período não pode ser anterior à data inicial");
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Evento de negócio do pedido, devolvido pelo agregado e entregue pelo serviço,
 * por chamada direta, à SPI {@code IEventoPedidoAdmRegistro}. Não há lista de
 * assinantes: o padrão Observer é exclusivo de outro integrante.
 */
public record EventoPedidoAdm(TipoEventoPedidoAdm tipo, NumeroPedido pedido, BigDecimal valor,
		Optional<String> motivo, Instant data) implements IObjetoValor {
	public EventoPedidoAdm {
		Objects.requireNonNull(tipo, "O tipo do evento é obrigatório");
		Objects.requireNonNull(pedido, "O pedido do evento é obrigatório");
		Objects.requireNonNull(valor, "O valor do evento é obrigatório");
		Objects.requireNonNull(motivo);
		Objects.requireNonNull(data, "A data do evento é obrigatória");
	}
}

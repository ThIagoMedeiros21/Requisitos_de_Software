package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

/**
 * Resultado de {@link PedidoAdm#encerrar}: o novo estado, a custódia antes do
 * encerramento (para saber se já tinha sido liberada ao vendedor, RN006), o
 * valor devolvido ao comprador e o evento a registrar.
 */
public record ResultadoEncerramentoPedido(PedidoAdm pedido, Optional<Custodia> custodiaAnterior,
		BigDecimal valorDevolvido, Optional<EventoPedidoAdm> evento) {
	public ResultadoEncerramentoPedido {
		Objects.requireNonNull(pedido);
		Objects.requireNonNull(custodiaAnterior);
		Objects.requireNonNull(valorDevolvido);
		Objects.requireNonNull(evento);
	}

	/** A custódia já estava com o vendedor: o valor sai da carteira dele (RN006). */
	public boolean custodiaEstavaLiberada() {
		return custodiaAnterior.map(c -> c.status() == StatusCustodia.LIBERADA).orElse(false);
	}

	/** O pedido tinha sido pago, então houve venda e há estoque a devolver. */
	public boolean houvePagamento() {
		return custodiaAnterior.isPresent();
	}
}

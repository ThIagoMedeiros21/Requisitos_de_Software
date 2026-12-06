package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.util.Objects;
import java.util.Optional;

/** RN001: o pedido administrativo junto com os dados da loja e a prioridade de despacho. */
public record DetalhePedidoAdm(PedidoAdm pedido, Optional<ResumoPedidoLoja> loja, PrioridadeDespacho prioridade) {
	public DetalhePedidoAdm {
		Objects.requireNonNull(pedido);
		Objects.requireNonNull(loja);
		Objects.requireNonNull(prioridade);
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * RN002 e RN008: pedidos da aba escolhida e a quantidade de pedidos em cada
 * status, calculada com os mesmos filtros de período e busca.
 */
public record PesquisaPedidosAdm(List<Item> itens, Map<StatusPedidoAdm, Long> contagemPorStatus) {
	public PesquisaPedidosAdm {
		itens = List.copyOf(Objects.requireNonNull(itens));
		contagemPorStatus = Map.copyOf(Objects.requireNonNull(contagemPorStatus));
	}

	public long quantidade(StatusPedidoAdm status) {
		return contagemPorStatus.getOrDefault(status, 0L);
	}

	/** Linha da listagem: o pedido, o cliente e a prioridade de despacho. */
	public record Item(PedidoAdm pedido, ClientePedido cliente, PrioridadeDespacho prioridade) {
		public Item {
			Objects.requireNonNull(pedido);
			Objects.requireNonNull(cliente);
			Objects.requireNonNull(prioridade);
		}
	}
}

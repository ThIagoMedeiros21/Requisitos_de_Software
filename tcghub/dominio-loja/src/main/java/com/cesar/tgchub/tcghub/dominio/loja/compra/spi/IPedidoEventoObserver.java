package com.cesar.tgchub.tcghub.dominio.loja.compra.spi;

import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;

public interface IPedidoEventoObserver {
	void aoCriarPedido(PedidoIdentificador pedido);

	void aoAprovarPagamento(PedidoIdentificador pedido);

	void aoCancelarOuExpirarPedido(PedidoIdentificador pedido);

	void aoReembolsarPedido(PedidoIdentificador pedido);
}

package com.cesar.tgchub.tcghub.dominio.loja.estoque.spi;

import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;

public interface IDisponibilidadeEstoqueObserver {
	void aoCriarPedido(PedidoIdentificador pedido);

	void aoAprovarPagamento(PedidoIdentificador pedido);

	void aoCancelarOuExpirarPedido(PedidoIdentificador pedido);
}

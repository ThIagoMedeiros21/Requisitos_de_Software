package com.cesar.tgchub.tcghub.dominio.adm.produto.spi;

import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;

/** RN005: consulta se o produto já consta em algum item de pedido da loja. */
public interface IHistoricoVendaConsulta {
	boolean produtoJaVendido(Sku sku);
}

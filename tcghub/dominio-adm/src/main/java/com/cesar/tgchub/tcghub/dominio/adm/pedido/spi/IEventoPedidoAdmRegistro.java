package com.cesar.tgchub.tcghub.dominio.adm.pedido.spi;

import com.cesar.tgchub.tcghub.dominio.adm.pedido.EventoPedidoAdm;

/**
 * Destino único dos eventos do pedido (PedidoPago, PedidoEntregue,
 * PedidoCancelado, PedidoReembolsado e TransacaoRevogada). É um contrato
 * explícito chamado diretamente pelos serviços, sem lista de assinantes.
 */
public interface IEventoPedidoAdmRegistro {
	void registrar(EventoPedidoAdm evento);
}

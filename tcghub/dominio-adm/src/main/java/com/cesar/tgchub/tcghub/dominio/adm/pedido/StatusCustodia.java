package com.cesar.tgchub.tcghub.dominio.adm.pedido;

/**
 * Situação do valor pago (RN007): RETIDA desde o pagamento, LIBERADA para a
 * carteira do vendedor na entrega ou DEVOLVIDA ao comprador no encerramento.
 */
public enum StatusCustodia {
	RETIDA, LIBERADA, DEVOLVIDA
}

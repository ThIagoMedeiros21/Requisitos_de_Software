package com.cesar.tgchub.tcghub.dominio.adm.pedido;

/**
 * Status administrativo do pedido (RN003). O fluxo é CRIADO → PAGO → ENVIADO →
 * ENTREGUE; CANCELADO, REEMBOLSADO e ESTORNADO são finais.
 */
public enum StatusPedidoAdm {
	CRIADO, PAGO, ENVIADO, ENTREGUE, CANCELADO, REEMBOLSADO, ESTORNADO;

	/** Status de onde nenhuma transição sai. */
	public boolean encerrado() {
		return this == CANCELADO || this == REEMBOLSADO || this == ESTORNADO;
	}

	/** O pagamento já foi aprovado em algum momento e o pedido ainda está no fluxo. */
	public boolean pagoNoFluxo() {
		return this == PAGO || this == ENVIADO || this == ENTREGUE;
	}
}

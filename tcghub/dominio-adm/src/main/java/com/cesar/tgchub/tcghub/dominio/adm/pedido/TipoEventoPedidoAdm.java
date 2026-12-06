package com.cesar.tgchub.tcghub.dominio.adm.pedido;

/** Eventos de negócio do pedido, gravados pela SPI de registro e lidos pelo Dashboard (T3). */
public enum TipoEventoPedidoAdm {
	PEDIDO_PAGO("PedidoPago"),
	PEDIDO_ENTREGUE("PedidoEntregue"),
	PEDIDO_CANCELADO("PedidoCancelado"),
	PEDIDO_REEMBOLSADO("PedidoReembolsado"),
	TRANSACAO_REVOGADA("TransacaoRevogada");

	private final String nome;

	TipoEventoPedidoAdm(String nome) {
		this.nome = nome;
	}

	/** Nome do evento na linguagem do negócio (exemplo: PedidoReembolsado). */
	public String getNome() {
		return nome;
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.dashboard;

/**
 * Tipo do evento de negócio da projeção analítica (F004). Cada tipo sabe como
 * afeta a receita líquida (RN001) e as unidades vendidas (RN003).
 */
public enum TipoEventoNegocio {
	/** Pedido criado na loja: base das taxas de falha e de reembolso (RN002). */
	PEDIDO_CRIADO(0),
	/** Pagamento aprovado: um evento por item do pedido. */
	VENDA(1),
	/** Reembolso ou cancelamento de pedido pago: um evento por item devolvido. */
	REEMBOLSO(-1),
	/** Estorno pelo meio de pagamento: um evento por item estornado. */
	TRANSACAO_REVOGADA(-1),
	/** Tentativa de pagamento recusada na loja. */
	FALHA_PAGAMENTO(0),
	/** Alteração de preço no catálogo; o valor é o novo preço (RN004). */
	PRECO_ALTERADO(0);

	private final int sinal;

	TipoEventoNegocio(int sinal) {
		this.sinal = sinal;
	}

	/** +1 para o que entra na receita, -1 para o que sai, 0 para o que não a afeta. */
	public int sinalNaReceita() {
		return sinal;
	}
}

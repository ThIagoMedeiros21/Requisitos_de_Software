package com.cesar.tgchub.tcghub.dominio.adm.dashboard;

/**
 * Fontes da projeção analítica. A sigla é o prefixo da tabela lida e o início
 * da origem de cada evento gerado (exemplo: {@code EPA:15:PRD-OP01-001}).
 */
public enum FonteSincronizacao {
	/** Pedidos administrativos (T2): base das taxas. */
	PEDIDO_CRIADO("PAD"),
	/** Eventos do pedido administrativo (T2) com os itens do pedido da loja. */
	EVENTO_PEDIDO("EPA"),
	/** Tentativas de pagamento recusadas na loja. */
	FALHA_PAGAMENTO("TPA"),
	/** Histórico de preço do catálogo (T1). */
	ALTERACAO_PRECO("HPR");

	private final String sigla;

	FonteSincronizacao(String sigla) {
		this.sigla = sigla;
	}

	public String getSigla() {
		return sigla;
	}
}

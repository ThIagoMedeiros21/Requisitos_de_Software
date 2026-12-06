package com.cesar.tgchub.tcghub.dominio.adm.produto;

/**
 * Por que o estoque voltou: reposição manual, edição de estoque que tira o
 * produto de Esgotado ou devolução de um pedido. Acompanha o evento
 * EstoqueReposto até o Avise-me (F005 RN003).
 */
public enum OrigemReposicao {
	REPOSICAO, EDICAO_ESTOQUE, DEVOLUCAO
}

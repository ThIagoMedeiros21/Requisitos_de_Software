package com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao;

import dev.sauloaraujo.d5.framework.aplicacao.IOrdenacao;

public enum RecomendacaoOrdenacao implements IOrdenacao<RecomendacaoResumoProjecao> {
	RELEVANCIA,
	MENOR_PRECO,
	MAIOR_PRECO,
	NOME_AZ
}

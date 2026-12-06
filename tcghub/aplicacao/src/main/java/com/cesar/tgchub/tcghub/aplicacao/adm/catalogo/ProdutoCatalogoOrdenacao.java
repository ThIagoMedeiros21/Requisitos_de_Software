package com.cesar.tgchub.tcghub.aplicacao.adm.catalogo;

import dev.sauloaraujo.d5.framework.aplicacao.IOrdenacao;

public enum ProdutoCatalogoOrdenacao implements IOrdenacao<ProdutoCatalogoProjecao> {
	NOME, SKU, ESTOQUE, PRECO
}

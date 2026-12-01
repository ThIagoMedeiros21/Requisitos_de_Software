package com.cesar.tgchub.tcghub.aplicacao.loja.compra;

import dev.sauloaraujo.d5.framework.aplicacao.IOrdenacao;

public enum PedidoOrdenacao implements IOrdenacao<PedidoProjecao> {
	IDENTIFICADOR,
	CRIADO_EM,
	VALOR_TOTAL,
	STATUS
}

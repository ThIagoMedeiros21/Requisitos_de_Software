package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import org.apache.commons.lang3.Validate;

/** Pré-condição comum às três estratégias: um pedido só é encerrado uma vez (RN005). */
final class RegrasEncerramento {
	static final String JA_REEMBOLSADO_MODELO = "O pedido %s já foi reembolsado";
	static final String JA_ENCERRADO_MODELO = "O pedido %s já foi encerrado com status %s";

	private RegrasEncerramento() {
	}

	static void exigirNaoEncerrado(PedidoAdm pedido) {
		var status = pedido.getStatus();
		Validate.validState(status != StatusPedidoAdm.REEMBOLSADO, JA_REEMBOLSADO_MODELO, pedido.getNumero());
		Validate.validState(!status.encerrado(), JA_ENCERRADO_MODELO, pedido.getNumero(), status);
	}
}

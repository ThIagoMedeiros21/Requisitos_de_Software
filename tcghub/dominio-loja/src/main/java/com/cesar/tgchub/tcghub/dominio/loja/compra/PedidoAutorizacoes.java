package com.cesar.tgchub.tcghub.dominio.loja.compra;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class PedidoAutorizacoes extends AgregadoAutorizacoes<Pedido> {
	private final boolean reembolsar;

	public PedidoAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir, boolean reembolsar) {
		super(incluir, buscar, alterar, excluir);
		this.reembolsar = reembolsar;
	}

	public boolean getReembolsar() {
		return reembolsar;
	}
}

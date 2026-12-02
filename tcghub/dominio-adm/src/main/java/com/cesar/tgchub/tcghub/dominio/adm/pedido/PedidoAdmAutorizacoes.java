package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

/** RN009: ações do ambiente de pedidos, todas restritas ao administrador. */
public final class PedidoAdmAutorizacoes extends AgregadoAutorizacoes<PedidoAdm> {
	private final boolean despachar;
	private final boolean entregar;
	private final boolean encerrar;

	public PedidoAdmAutorizacoes(boolean buscar, boolean alterar, boolean despachar, boolean entregar,
			boolean encerrar) {
		super(false, buscar, alterar, false);
		this.despachar = despachar;
		this.entregar = entregar;
		this.encerrar = encerrar;
	}

	public static PedidoAdmAutorizacoes paraAdministrador(boolean ehAdministrador) {
		return new PedidoAdmAutorizacoes(ehAdministrador, ehAdministrador, ehAdministrador, ehAdministrador,
				ehAdministrador);
	}

	public boolean getDespachar() {
		return despachar;
	}

	public boolean getEntregar() {
		return entregar;
	}

	public boolean getEncerrar() {
		return encerrar;
	}
}

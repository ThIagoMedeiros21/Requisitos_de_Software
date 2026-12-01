package com.cesar.tgchub.tcghub.dominio.loja.endereco;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class EnderecoClienteAutorizacoes extends AgregadoAutorizacoes<EnderecoCliente> {
	public EnderecoClienteAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir) {
		super(incluir, buscar, alterar, excluir);
	}
}

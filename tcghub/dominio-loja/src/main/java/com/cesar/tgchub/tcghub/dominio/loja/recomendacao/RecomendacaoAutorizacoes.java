package com.cesar.tgchub.tcghub.dominio.loja.recomendacao;

import java.util.Objects;

import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class RecomendacaoAutorizacoes implements IObjetoValor {
	private final boolean incluir;
	private final boolean buscar;
	private final boolean alterar;
	private final boolean excluir;

	public RecomendacaoAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir) {
		this.incluir = incluir;
		this.buscar = buscar;
		this.alterar = alterar;
		this.excluir = excluir;
	}

	public boolean getIncluir() {
		return incluir;
	}

	public boolean getBuscar() {
		return buscar;
	}

	public boolean getAlterar() {
		return alterar;
	}

	public boolean getExcluir() {
		return excluir;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (RecomendacaoAutorizacoes) objeto;
		return incluir == outro.incluir && buscar == outro.buscar && alterar == outro.alterar
				&& excluir == outro.excluir;
	}

	@Override
	public int hashCode() {
		return Objects.hash(incluir, buscar, alterar, excluir);
	}
}

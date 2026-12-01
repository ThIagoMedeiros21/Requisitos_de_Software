package com.cesar.tgchub.tcghub.dominio.loja.compra;

import java.util.Objects;

import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class ResultadoConfirmacaoPagamento implements IObjetoValor {
	private final Pedido pedido;
	private final boolean aprovadoAgora;

	public ResultadoConfirmacaoPagamento(Pedido pedido, boolean aprovadoAgora) {
		this.pedido = Objects.requireNonNull(pedido, "O pedido atualizado é obrigatório");
		this.aprovadoAgora = aprovadoAgora;
	}

	public Pedido getPedido() {
		return pedido;
	}

	public boolean isAprovadoAgora() {
		return aprovadoAgora;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (ResultadoConfirmacaoPagamento) objeto;
		return aprovadoAgora == outro.aprovadoAgora && pedido.equals(outro.pedido);
	}

	@Override
	public int hashCode() {
		return Objects.hash(pedido, aprovadoAgora);
	}
}

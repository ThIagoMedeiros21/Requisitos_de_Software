package com.cesar.tgchub.tcghub.dominio.loja.estoque;

import java.time.Instant;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class ReservaEstoque implements IObjetoValor {
	private final PedidoIdentificador pedido;
	private final int quantidade;
	private final StatusReservaEstoque status;
	private final Instant expiraEm;

	public ReservaEstoque(PedidoIdentificador pedido, int quantidade, StatusReservaEstoque status, Instant expiraEm) {
		this.pedido = Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
		Validate.isTrue(quantidade >= 1, "A quantidade reservada deve ser um inteiro positivo");
		this.quantidade = quantidade;
		this.status = Objects.requireNonNull(status, "O status da reserva é obrigatório");
		this.expiraEm = Objects.requireNonNull(expiraEm, "O prazo de expiração da reserva é obrigatório");
	}

	public boolean estaAtiva() {
		return status == StatusReservaEstoque.ATIVA;
	}

	public ReservaEstoque efetivar() {
		if (status == StatusReservaEstoque.EFETIVADA) {
			return this;
		}
		Validate.validState(status == StatusReservaEstoque.ATIVA,
				"Somente reservas ativas podem ser efetivadas");
		return new ReservaEstoque(pedido, quantidade, StatusReservaEstoque.EFETIVADA, expiraEm);
	}

	public ReservaEstoque liberar() {
		if (status == StatusReservaEstoque.LIBERADA) {
			return this;
		}
		Validate.validState(status == StatusReservaEstoque.ATIVA,
				"Somente reservas ativas podem ser liberadas");
		return new ReservaEstoque(pedido, quantidade, StatusReservaEstoque.LIBERADA, expiraEm);
	}

	public PedidoIdentificador getPedido() {
		return pedido;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public StatusReservaEstoque getStatus() {
		return status;
	}

	public Instant getExpiraEm() {
		return expiraEm;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (ReservaEstoque) objeto;
		return quantidade == outro.quantidade && pedido.equals(outro.pedido) && status == outro.status
				&& expiraEm.equals(outro.expiraEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(pedido, quantidade, status, expiraEm);
	}
}

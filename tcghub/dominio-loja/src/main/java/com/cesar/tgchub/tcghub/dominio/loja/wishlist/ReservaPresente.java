package com.cesar.tgchub.tcghub.dominio.loja.wishlist;

import java.time.Instant;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class ReservaPresente implements IObjetoValor {
	private final PedidoIdentificador pedido;
	private final ProdutoIdentificador produto;
	private final int quantidade;
	private final StatusReservaPresente status;
	private final Instant criadoEm;
	private final Instant atualizadoEm;

	public ReservaPresente(PedidoIdentificador pedido, ProdutoIdentificador produto, int quantidade,
			StatusReservaPresente status, Instant criadoEm, Instant atualizadoEm) {
		this.pedido = Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
		this.produto = Objects.requireNonNull(produto, "O identificador do produto é obrigatório");
		Validate.isTrue(quantidade >= 1, "A quantidade da reserva de presente deve ser positiva");
		this.quantidade = quantidade;
		this.status = Objects.requireNonNull(status, "O status da reserva de presente é obrigatório");
		this.criadoEm = Objects.requireNonNull(criadoEm, "A data de criação da reserva é obrigatória");
		this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "A data de atualização da reserva é obrigatória");
	}

	public ReservaPresente efetivar(Instant momento) {
		Objects.requireNonNull(momento, "O momento da efetivação é obrigatório");
		if (status == StatusReservaPresente.ADQUIRIDA) {
			return this;
		}
		Validate.validState(status == StatusReservaPresente.RESERVADA,
				"Somente reservas pendentes podem ser efetivadas como adquiridas");
		return new ReservaPresente(pedido, produto, quantidade, StatusReservaPresente.ADQUIRIDA, criadoEm, momento);
	}

	public ReservaPresente liberar(Instant momento) {
		Objects.requireNonNull(momento, "O momento da liberação é obrigatório");
		if (status == StatusReservaPresente.LIBERADA) {
			return this;
		}
		return new ReservaPresente(pedido, produto, quantidade, StatusReservaPresente.LIBERADA, criadoEm, momento);
	}

	public boolean estaAtiva() {
		return status == StatusReservaPresente.RESERVADA;
	}

	public boolean estaAdquirida() {
		return status == StatusReservaPresente.ADQUIRIDA;
	}

	public PedidoIdentificador getPedido() {
		return pedido;
	}

	public ProdutoIdentificador getProduto() {
		return produto;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public StatusReservaPresente getStatus() {
		return status;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (ReservaPresente) objeto;
		return quantidade == outro.quantidade && pedido.equals(outro.pedido) && produto.equals(outro.produto)
				&& status == outro.status && criadoEm.equals(outro.criadoEm)
				&& atualizadoEm.equals(outro.atualizadoEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(pedido, produto, quantidade, status, criadoEm, atualizadoEm);
	}
}

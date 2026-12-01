package com.cesar.tgchub.tcghub.dominio.loja.compra;

import java.util.List;
import java.util.Objects;

import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoEventoObserver;

public class PedidoEventoObserver implements IPedidoEventoObserver {
	private final List<IPedidoEventoObserver> observadoresAdicionais;

	public PedidoEventoObserver() {
		this(List.of());
	}

	public PedidoEventoObserver(List<IPedidoEventoObserver> observadoresAdicionais) {
		this.observadoresAdicionais = List.copyOf(Objects.requireNonNull(observadoresAdicionais,
				"A lista de observadores adicionais não pode ser nula"));
	}

	public void notificarPedidoCriado(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
		for (var observador : observadoresAdicionais) {
			observador.aoCriarPedido(pedido);
		}
	}

	public void notificarPagamentoAprovado(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
		for (var observador : observadoresAdicionais) {
			observador.aoAprovarPagamento(pedido);
		}
	}

	public void notificarPedidoCanceladoOuExpirado(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
		for (var observador : observadoresAdicionais) {
			observador.aoCancelarOuExpirarPedido(pedido);
		}
	}

	public void notificarPedidoReembolsado(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
		for (var observador : observadoresAdicionais) {
			observador.aoReembolsarPedido(pedido);
		}
	}

	@Override
	public void aoCriarPedido(PedidoIdentificador pedido) {
		notificarPedidoCriado(pedido);
	}

	@Override
	public void aoAprovarPagamento(PedidoIdentificador pedido) {
		notificarPagamentoAprovado(pedido);
	}

	@Override
	public void aoCancelarOuExpirarPedido(PedidoIdentificador pedido) {
		notificarPedidoCanceladoOuExpirado(pedido);
	}

	@Override
	public void aoReembolsarPedido(PedidoIdentificador pedido) {
		notificarPedidoReembolsado(pedido);
	}
}

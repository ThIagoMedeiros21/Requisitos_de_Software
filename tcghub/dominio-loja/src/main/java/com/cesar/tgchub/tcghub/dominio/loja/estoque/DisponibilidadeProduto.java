package com.cesar.tgchub.tcghub.dominio.loja.estoque;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class DisponibilidadeProduto implements IAgregado<DisponibilidadeProdutoIdentificador> {
	public static final String ESTOQUE_INSUFICIENTE_MENSAGEM = "Estoque disponível insuficiente para o produto";

	private final Optional<DisponibilidadeProdutoIdentificador> identificador;
	private final ProdutoIdentificador produto;
	private final int quantidadeTotal;
	private final List<ReservaEstoque> reservas;

	public DisponibilidadeProduto(Optional<DisponibilidadeProdutoIdentificador> identificador,
			ProdutoIdentificador produto, int quantidadeTotal, List<ReservaEstoque> reservas) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador não pode ser nulo");
		this.produto = Objects.requireNonNull(produto, "O identificador do produto é obrigatório");
		Validate.isTrue(quantidadeTotal >= 0, "A quantidade total em estoque não pode ser negativa");
		this.quantidadeTotal = quantidadeTotal;
		Objects.requireNonNull(reservas, "A lista de reservas não pode ser nula");
		validarUnicidadeReservas(reservas);
		this.reservas = List.copyOf(reservas);
	}

	private static void validarUnicidadeReservas(List<ReservaEstoque> reservas) {
		Set<PedidoIdentificador> pedidos = new HashSet<>();
		for (var reserva : reservas) {
			Objects.requireNonNull(reserva, "A reserva não pode ser nula");
			Validate.isTrue(pedidos.add(reserva.getPedido()),
					"Já existe reserva registrada para o pedido %s", reserva.getPedido());
		}
	}

	public int quantidadeReservada() {
		return reservas.stream().filter(ReservaEstoque::estaAtiva).mapToInt(ReservaEstoque::getQuantidade).sum();
	}

	public int quantidadeDisponivel() {
		return Math.max(0, quantidadeTotal - quantidadeReservada());
	}

	public Optional<ReservaEstoque> buscarReservaPorPedido(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
		return reservas.stream().filter(r -> r.getPedido().equals(pedido)).findFirst();
	}

	public DisponibilidadeProduto reservar(PedidoIdentificador pedido, int quantidade, Instant expiraEm) {
		Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
		Validate.isTrue(quantidade >= 1, "A quantidade a reservar deve ser um inteiro positivo");
		Objects.requireNonNull(expiraEm, "O prazo de expiração da reserva é obrigatório");

		int indice = indiceReserva(pedido);
		if (indice >= 0) {
			var existente = reservas.get(indice);
			if (existente.estaAtiva() && existente.getQuantidade() == quantidade) {
				return this;
			}
			throw new IllegalStateException("Já existe reserva incompatível para o pedido " + pedido);
		}
		Validate.isTrue(quantidade <= quantidadeDisponivel(), ESTOQUE_INSUFICIENTE_MENSAGEM);
		var atualizadas = new ArrayList<>(reservas);
		atualizadas.add(new ReservaEstoque(pedido, quantidade, StatusReservaEstoque.ATIVA, expiraEm));
		return new DisponibilidadeProduto(identificador, produto, quantidadeTotal, atualizadas);
	}

	public DisponibilidadeProduto efetivarReserva(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
		int indice = indiceReserva(pedido);
		Validate.validState(indice >= 0, "Não existe reserva para o pedido %s", pedido);
		var existente = reservas.get(indice);
		if (existente.getStatus() == StatusReservaEstoque.EFETIVADA) {
			return this;
		}
		var efetivada = existente.efetivar();
		Validate.validState(quantidadeTotal >= efetivada.getQuantidade(),
				"Quantidade total em estoque insuficiente para efetivar a reserva");
		var atualizadas = new ArrayList<>(reservas);
		atualizadas.set(indice, efetivada);
		return new DisponibilidadeProduto(identificador, produto, quantidadeTotal - efetivada.getQuantidade(),
				atualizadas);
	}

	public DisponibilidadeProduto liberarReserva(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
		int indice = indiceReserva(pedido);
		if (indice < 0) {
			return this;
		}
		var existente = reservas.get(indice);
		if (existente.getStatus() == StatusReservaEstoque.LIBERADA) {
			return this;
		}
		var atualizadas = new ArrayList<>(reservas);
		atualizadas.set(indice, existente.liberar());
		return new DisponibilidadeProduto(identificador, produto, quantidadeTotal, atualizadas);
	}

	public DisponibilidadeProduto atualizarQuantidadeTotal(int novaQuantidadeTotal) {
		Validate.isTrue(novaQuantidadeTotal >= 0, "A quantidade total em estoque não pode ser negativa");
		return new DisponibilidadeProduto(identificador, produto, novaQuantidadeTotal, reservas);
	}

	private int indiceReserva(PedidoIdentificador pedido) {
		for (int i = 0; i < reservas.size(); i++) {
			if (reservas.get(i).getPedido().equals(pedido)) {
				return i;
			}
		}
		return -1;
	}

	@Override
	public Optional<DisponibilidadeProdutoIdentificador> getIdentificador() {
		return identificador;
	}

	public ProdutoIdentificador getProduto() {
		return produto;
	}

	public int getQuantidadeTotal() {
		return quantidadeTotal;
	}

	public List<ReservaEstoque> getReservas() {
		return reservas;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (DisponibilidadeProduto) objeto;
		return quantidadeTotal == outro.quantidadeTotal && identificador.equals(outro.identificador)
				&& produto.equals(outro.produto) && reservas.equals(outro.reservas);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, produto, quantidadeTotal, reservas);
	}
}

package com.cesar.tgchub.tcghub.dominio.loja.estoque;

import java.util.List;
import java.util.Objects;

import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoEventoObserver;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeEstoqueObserver;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.spi.IWishlistAlertaObserver;

public class DisponibilidadeEstoqueObserver implements IDisponibilidadeEstoqueObserver, IPedidoEventoObserver {
	private final IPedidoRepositorio pedidoRepositorio;
	private final IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio;
	private final List<IWishlistAlertaObserver> observadoresAlerta;

	public DisponibilidadeEstoqueObserver(IPedidoRepositorio pedidoRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio) {
		this(pedidoRepositorio, disponibilidadeRepositorio, List.of());
	}

	public DisponibilidadeEstoqueObserver(IPedidoRepositorio pedidoRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio,
			List<IWishlistAlertaObserver> observadoresAlerta) {
		this.pedidoRepositorio = Objects.requireNonNull(pedidoRepositorio, "O repositório de pedidos é obrigatório");
		this.disponibilidadeRepositorio = Objects.requireNonNull(disponibilidadeRepositorio,
				"O repositório de disponibilidade é obrigatório");
		this.observadoresAlerta = List.copyOf(Objects.requireNonNull(observadoresAlerta,
				"A lista de observadores de alerta não pode ser nula"));
	}

	@Override
	public void aoCriarPedido(PedidoIdentificador pedidoId) {
		Objects.requireNonNull(pedidoId, "O identificador do pedido é obrigatório");
		var pedido = pedidoRepositorio.buscarPorIdentificador(pedidoId);
		for (var item : pedido.getItens()) {
			var disponibilidade = disponibilidadeRepositorio.buscarPorProduto(item.getProduto());
			int disponivelAntes = disponibilidade.quantidadeDisponivel();
			var atualizada = disponibilidade.reservar(pedidoId, item.getQuantidade(), pedido.getExpiraEm());
			if (!atualizada.equals(disponibilidade)) {
				disponibilidadeRepositorio.alterar(atualizada);
				int disponivelDepois = atualizada.quantidadeDisponivel();
				if (disponivelAntes > 0 && disponivelDepois == 0) {
					for (var observador : observadoresAlerta) {
						observador.aoAlterarDisponibilidadeProduto(item.getProduto(), disponivelDepois);
					}
				}
			}
		}
	}

	@Override
	public void aoAprovarPagamento(PedidoIdentificador pedidoId) {
		Objects.requireNonNull(pedidoId, "O identificador do pedido é obrigatório");
		var pedido = pedidoRepositorio.buscarPorIdentificador(pedidoId);
		for (var item : pedido.getItens()) {
			var disponibilidade = disponibilidadeRepositorio.buscarPorProduto(item.getProduto());
			var atualizada = disponibilidade.efetivarReserva(pedidoId);
			if (!atualizada.equals(disponibilidade)) {
				disponibilidadeRepositorio.alterar(atualizada);
			}
		}
	}

	@Override
	public void aoCancelarOuExpirarPedido(PedidoIdentificador pedidoId) {
		Objects.requireNonNull(pedidoId, "O identificador do pedido é obrigatório");
		var pedido = pedidoRepositorio.buscarPorIdentificador(pedidoId);
		for (var item : pedido.getItens()) {
			var disponibilidade = disponibilidadeRepositorio.buscarPorProduto(item.getProduto());
			int disponivelAntes = disponibilidade.quantidadeDisponivel();
			var atualizada = disponibilidade.liberarReserva(pedidoId);
			if (!atualizada.equals(disponibilidade)) {
				disponibilidadeRepositorio.alterar(atualizada);
				int disponivelDepois = atualizada.quantidadeDisponivel();
				if (disponivelAntes <= 0 && disponivelDepois > 0) {
					for (var observador : observadoresAlerta) {
						observador.aoAlterarDisponibilidadeProduto(item.getProduto(), disponivelDepois);
					}
				}
			}
		}
	}

	@Override
	public void aoReembolsarPedido(PedidoIdentificador pedidoId) {
		Objects.requireNonNull(pedidoId, "O identificador do pedido é obrigatório");
	}
}

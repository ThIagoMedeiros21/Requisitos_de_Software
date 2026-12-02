package com.cesar.tgchub.tcghub.infraestrutura.loja.compra;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.produto.MovimentacaoEstoqueServico;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ItemPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoEventoObserver;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;

/**
 * Ponte da T1 (RN004) entre o ciclo de vida do pedido da loja e o estoque do
 * catálogo administrativo. O assunto observado é de Ricardo Freitas (Observer
 * exclusivo dele); do lado do catálogo não há assinantes nem eventos: a ponte
 * chama explicitamente o contrato {@link MovimentacaoEstoqueServico}, que é
 * idempotente por pedido. Deve ser registrada por último, depois do observer de
 * disponibilidade da loja, para que a reserva já esteja efetivada.
 */
public class EstoqueCatalogoPedidoObserver implements IPedidoEventoObserver {
	private final IPedidoRepositorio pedidoRepositorio;
	private final MovimentacaoEstoqueServico movimentacaoEstoque;

	public EstoqueCatalogoPedidoObserver(IPedidoRepositorio pedidoRepositorio,
			MovimentacaoEstoqueServico movimentacaoEstoque) {
		this.pedidoRepositorio = Objects.requireNonNull(pedidoRepositorio);
		this.movimentacaoEstoque = Objects.requireNonNull(movimentacaoEstoque);
	}

	@Override
	public void aoCriarPedido(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido);
	}

	@Override
	public void aoAprovarPagamento(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido);
		var quantidades = new LinkedHashMap<Sku, Integer>();
		for (var item : itens(pedido)) {
			sku(item).ifPresent(sku -> quantidades.merge(sku, item.getQuantidade(), Integer::sum));
		}
		if (!quantidades.isEmpty()) {
			movimentacaoEstoque.baixarPorVenda(pedido.toString(), Map.copyOf(quantidades));
		}
	}

	@Override
	public void aoCancelarOuExpirarPedido(PedidoIdentificador pedido) {
		devolver(pedido);
	}

	@Override
	public void aoReembolsarPedido(PedidoIdentificador pedido) {
		devolver(pedido);
	}

	/** Só devolve o que foi baixado por venda; pedido não pago é ignorado pelo serviço. */
	private void devolver(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido);
		var skus = itens(pedido).stream().map(EstoqueCatalogoPedidoObserver::sku).flatMap(Optional::stream)
				.distinct().toList();
		if (!skus.isEmpty()) {
			movimentacaoEstoque.devolverPorPedido(pedido.toString(), skus);
		}
	}

	private List<ItemPedido> itens(PedidoIdentificador pedido) {
		return pedidoRepositorio.buscarPorIdentificador(pedido).getItens();
	}

	private static Optional<Sku> sku(ItemPedido item) {
		try {
			return Optional.of(new Sku(item.getProduto().toString()));
		} catch (IllegalArgumentException excecao) {
			return Optional.empty();
		}
	}
}

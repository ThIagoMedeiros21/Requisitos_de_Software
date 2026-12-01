package com.cesar.tgchub.tcghub.infraestrutura.loja.compra;

import java.util.Objects;

import com.cesar.tgchub.tcghub.dominio.comunidade.avaliacaoproduto.AvaliacaoProdutoServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.CompraVerificadaServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.spi.ICompraVerificadaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ItemPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoEventoObserver;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;

public class CompraVerificadaPedidoObserver implements IPedidoEventoObserver {
	private final IPedidoRepositorio pedidoRepositorio;
	private final IProdutoLojaRepositorio produtoLojaRepositorio;
	private final CompraVerificadaServico compraVerificadaServico;
	private final AvaliacaoProdutoServico avaliacaoProdutoServico;
	private final ICompraVerificadaRepositorio compraVerificadaRepositorio;

	public CompraVerificadaPedidoObserver(IPedidoRepositorio pedidoRepositorio,
			IProdutoLojaRepositorio produtoLojaRepositorio, CompraVerificadaServico compraVerificadaServico,
			AvaliacaoProdutoServico avaliacaoProdutoServico,
			ICompraVerificadaRepositorio compraVerificadaRepositorio) {
		this.pedidoRepositorio = Objects.requireNonNull(pedidoRepositorio);
		this.produtoLojaRepositorio = Objects.requireNonNull(produtoLojaRepositorio);
		this.compraVerificadaServico = Objects.requireNonNull(compraVerificadaServico);
		this.avaliacaoProdutoServico = Objects.requireNonNull(avaliacaoProdutoServico);
		this.compraVerificadaRepositorio = Objects.requireNonNull(compraVerificadaRepositorio);
	}

	@Override
	public void aoCriarPedido(PedidoIdentificador pedidoId) {
		Objects.requireNonNull(pedidoId);
	}

	@Override
	public void aoAprovarPagamento(PedidoIdentificador pedidoId) {
		Objects.requireNonNull(pedidoId);
		var pedido = pedidoRepositorio.buscarPorIdentificador(pedidoId);
		var pedidoF003 = new com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.PedidoIdentificador(
				pedidoId.toString());

		for (var item : pedido.getItens()) {
			var chaveF003 = resolverChaveProdutoF003(item);
			compraVerificadaServico.registrarCompraPaga(pedido.getComprador(), pedidoF003,
					new com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.ProdutoIdentificador(chaveF003));
		}
	}

	@Override
	public void aoCancelarOuExpirarPedido(PedidoIdentificador pedidoId) {
		Objects.requireNonNull(pedidoId);
	}

	@Override
	public void aoReembolsarPedido(PedidoIdentificador pedidoId) {
		Objects.requireNonNull(pedidoId);
		var pedido = pedidoRepositorio.buscarPorIdentificador(pedidoId);
		var pedidoF003 = new com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.PedidoIdentificador(
				pedidoId.toString());

		for (var item : pedido.getItens()) {
			var chaveF003 = resolverChaveProdutoF003(item);
			var produtoF003 = new com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.ProdutoIdentificador(
					chaveF003);
			if (compraVerificadaRepositorio.existePorUsuarioEPedidoEProduto(pedido.getComprador(), pedidoF003,
					produtoF003)) {
				avaliacaoProdutoServico.invalidarPorReembolso(pedido.getComprador(), pedidoF003, produtoF003);
			}
		}
	}

	private String resolverChaveProdutoF003(ItemPedido item) {
		if (item.getCarta().isPresent()) {
			return item.getCarta().get().toString();
		}
		if (produtoLojaRepositorio.existePorIdentificador(item.getProduto())) {
			var produto = produtoLojaRepositorio.buscarPorIdentificador(item.getProduto());
			if (produto.getCarta().isPresent()) {
				return produto.getCarta().get().toString();
			}
		}
		return item.getProduto().toString();
	}
}

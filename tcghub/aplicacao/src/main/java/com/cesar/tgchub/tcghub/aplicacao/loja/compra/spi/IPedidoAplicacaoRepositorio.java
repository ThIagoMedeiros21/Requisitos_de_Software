package com.cesar.tgchub.tcghub.aplicacao.loja.compra.spi;

import java.util.List;

import com.cesar.tgchub.tcghub.aplicacao.loja.compra.ItemPedidoProjecao;
import com.cesar.tgchub.tcghub.aplicacao.loja.compra.PedidoConsulta;
import com.cesar.tgchub.tcghub.aplicacao.loja.compra.PedidoProjecao;

import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IPedidoAplicacaoRepositorio extends IAgregadoAplicacaoRepositorio<PedidoProjecao, PedidoConsulta> {
	List<ItemPedidoProjecao> listarItensPorPedido(String pedidoCodigo);
}

package com.cesar.tgchub.tcghub.dominio.loja.estoque.spi;

import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProduto;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProdutoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IDisponibilidadeProdutoRepositorio
		extends IAgregadoRepositorio<DisponibilidadeProdutoIdentificador, DisponibilidadeProduto> {
	boolean existePorProduto(ProdutoIdentificador produto);

	DisponibilidadeProduto buscarPorProduto(ProdutoIdentificador produto);
}

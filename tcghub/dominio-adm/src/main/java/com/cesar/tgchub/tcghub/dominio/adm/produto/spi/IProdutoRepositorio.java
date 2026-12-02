package com.cesar.tgchub.tcghub.dominio.adm.produto.spi;

import java.util.List;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.produto.FiltroProdutoCatalogo;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IProdutoRepositorio extends IAgregadoRepositorio<ProdutoIdentificador, Produto> {
	boolean existePorSku(Sku sku, Optional<ProdutoIdentificador> identificadorIgnorado);

	Optional<Produto> buscarPorSku(Sku sku);

	List<Produto> listar(FiltroProdutoCatalogo filtro);
}

package com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi;

import java.util.List;

import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.FiltroCatalogoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IProdutoLojaRepositorio extends IAgregadoRepositorio<ProdutoIdentificador, ProdutoLoja> {
	List<ProdutoLoja> listarAtivosPorFiltro(FiltroCatalogoLoja filtro);

	List<ProdutoLoja> listarPorCarta(CartaIdentificador carta);

	List<ProdutoLoja> listarTodosAtivos();
}

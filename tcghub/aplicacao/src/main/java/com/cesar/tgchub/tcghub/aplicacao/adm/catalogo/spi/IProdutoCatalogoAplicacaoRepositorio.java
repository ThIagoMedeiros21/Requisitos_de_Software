package com.cesar.tgchub.tcghub.aplicacao.adm.catalogo.spi;

import com.cesar.tgchub.tcghub.aplicacao.adm.catalogo.IndicadoresCatalogoProjecao;
import com.cesar.tgchub.tcghub.aplicacao.adm.catalogo.ProdutoCatalogoConsulta;
import com.cesar.tgchub.tcghub.aplicacao.adm.catalogo.ProdutoCatalogoProjecao;

import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IProdutoCatalogoAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<ProdutoCatalogoProjecao, ProdutoCatalogoConsulta> {
	IndicadoresCatalogoProjecao indicadores();
}

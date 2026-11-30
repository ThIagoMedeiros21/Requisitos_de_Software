package com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal.spi;

import com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal.ColecaoPessoalConsulta;
import com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal.ColecaoPessoalProjecao;

import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IColecaoPessoalAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<ColecaoPessoalProjecao, ColecaoPessoalConsulta> {
}

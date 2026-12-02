package com.cesar.tgchub.tcghub.dominio.adm.colecao.spi;

import java.util.List;

import com.cesar.tgchub.tcghub.dominio.adm.colecao.Colecao;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IColecaoRepositorio extends IAgregadoRepositorio<ColecaoIdentificador, Colecao> {
	/** RN008: a coleção tem cartas ou produtos do catálogo vinculados? */
	boolean possuiVinculos(ColecaoIdentificador codigo);

	List<Colecao> listarTodas();
}

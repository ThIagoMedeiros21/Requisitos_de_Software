package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoalIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IColecaoPessoalRepositorio
		extends IAgregadoRepositorio<ColecaoPessoalIdentificador, ColecaoPessoal> {
	boolean existePorUsuario(UsuarioIdentificador usuario);

	ColecaoPessoal buscarPorUsuario(UsuarioIdentificador usuario);
}

package com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PreferenciasUsuario;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PreferenciasUsuarioIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IPreferenciasUsuarioRepositorio
		extends IAgregadoRepositorio<PreferenciasUsuarioIdentificador, PreferenciasUsuario> {
	boolean existePorUsuario(UsuarioIdentificador usuario);

	PreferenciasUsuario buscarPorUsuario(UsuarioIdentificador usuario);
}

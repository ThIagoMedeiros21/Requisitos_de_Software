package com.cesar.tgchub.tcghub.dominio.loja.carrinho.spi;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.Carrinho;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.CarrinhoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface ICarrinhoRepositorio extends IAgregadoRepositorio<CarrinhoIdentificador, Carrinho> {
	boolean existePorUsuario(UsuarioIdentificador usuario);

	Carrinho buscarPorUsuario(UsuarioIdentificador usuario);
}

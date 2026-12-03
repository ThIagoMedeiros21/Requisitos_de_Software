package com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi;

import java.util.List;

import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.CartaPopular;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.CartaPopularIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface ICartaPopularRepositorio extends IAgregadoRepositorio<CartaPopularIdentificador, CartaPopular> {
	List<CartaPopular> listarAtivasOrdenadas();

	boolean existePorCarta(CartaIdentificador carta);
}

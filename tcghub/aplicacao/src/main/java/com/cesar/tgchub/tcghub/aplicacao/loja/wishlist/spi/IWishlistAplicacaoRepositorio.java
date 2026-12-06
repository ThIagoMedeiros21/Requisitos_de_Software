package com.cesar.tgchub.tcghub.aplicacao.loja.wishlist.spi;

import com.cesar.tgchub.tcghub.aplicacao.loja.wishlist.WishlistConsulta;
import com.cesar.tgchub.tcghub.aplicacao.loja.wishlist.WishlistResumoProjecao;

import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IWishlistAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<WishlistResumoProjecao, WishlistConsulta> {
}

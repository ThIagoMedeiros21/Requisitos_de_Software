package com.cesar.tgchub.tcghub.dominio.loja.wishlist.spi;

import java.util.List;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.Wishlist;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.WishlistIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IWishlistRepositorio extends IAgregadoRepositorio<WishlistIdentificador, Wishlist> {
	boolean existePorUsuario(UsuarioIdentificador usuario);

	Wishlist buscarPorUsuario(UsuarioIdentificador usuario);

	boolean existePorToken(String tokenPublico);

	Wishlist buscarPorToken(String tokenPublico);

	List<Wishlist> listarTodas();

	boolean existePorPedidoPresente(PedidoIdentificador pedido);

	Wishlist buscarPorPedidoPresente(PedidoIdentificador pedido);
}

package com.cesar.tgchub.tcghub.dominio.loja.compra.spi;

import java.time.Instant;
import java.util.List;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IPedidoRepositorio extends IAgregadoRepositorio<PedidoIdentificador, Pedido> {
	List<Pedido> buscarPorUsuario(UsuarioIdentificador usuario);

	List<Pedido> buscarPendentesExpirados(Instant agora);
}

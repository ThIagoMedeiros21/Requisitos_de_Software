package com.cesar.tgchub.tcghub.dominio.adm.pedido.spi;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.pedido.NumeroPedido;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.PedidoAdm;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IPedidoAdmRepositorio extends IAgregadoRepositorio<NumeroPedido, PedidoAdm> {
	/** RN002: pedidos criados no período [inicio, fimExclusivo), em qualquer status. */
	List<PedidoAdm> listarCriadosEntre(Optional<Instant> inicio, Optional<Instant> fimExclusivo);
}

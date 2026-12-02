package com.cesar.tgchub.tcghub.infraestrutura.adm.pedido;

import java.util.Objects;

import com.cesar.tgchub.tcghub.dominio.adm.pedido.EventoPedidoAdm;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IEventoPedidoAdmRegistro;

/** Grava cada evento do pedido em EPA_EVENTO_PEDIDO_ADM, no máximo uma vez por pedido e tipo. */
public class EventoPedidoAdmRegistroInfra implements IEventoPedidoAdmRegistro {
	private final IEventoPedidoAdmRepositorioJpa repositorioJpa;
	private final IPedidoAdmRepositorioJpa pedidoRepositorioJpa;

	public EventoPedidoAdmRegistroInfra(IEventoPedidoAdmRepositorioJpa repositorioJpa,
			IPedidoAdmRepositorioJpa pedidoRepositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.pedidoRepositorioJpa = Objects.requireNonNull(pedidoRepositorioJpa);
	}

	@Override
	public void registrar(EventoPedidoAdm evento) {
		Objects.requireNonNull(evento);
		var numero = evento.pedido().toString();
		var tipo = evento.tipo().getNome();
		if (repositorioJpa.existePorPedidoETipo(numero, tipo)) {
			return;
		}
		pedidoRepositorioJpa.findByNumero(numero).ifPresent(pedido -> repositorioJpa.save(
				new EventoPedidoAdmJpa(pedido, tipo, evento.valor(), evento.motivo().orElse(null), evento.data())));
	}
}

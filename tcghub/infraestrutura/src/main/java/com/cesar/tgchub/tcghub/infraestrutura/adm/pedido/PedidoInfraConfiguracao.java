package com.cesar.tgchub.tcghub.infraestrutura.adm.pedido;

import java.time.Clock;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IEventoPedidoAdmRegistro;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoLojaConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoLojaSincronizacao;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoEventoObserver;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;

import jakarta.persistence.EntityManager;

/** Implementações de infraestrutura das SPIs da Gestão de pedidos que não são repositórios de agregado. */
@Configuration
public class PedidoInfraConfiguracao {
	@Bean
	IEventoPedidoAdmRegistro eventoPedidoAdmRegistro(IEventoPedidoAdmRepositorioJpa repositorioJpa,
			IPedidoAdmRepositorioJpa pedidoRepositorioJpa) {
		return new EventoPedidoAdmRegistroInfra(repositorioJpa, pedidoRepositorioJpa);
	}

	@Bean
	IPedidoLojaConsulta pedidoLojaConsulta(IPedidoRepositorio pedidoRepositorio, EntityManager entityManager) {
		return new PedidoLojaConsultaInfra(pedidoRepositorio, entityManager);
	}

	@Bean
	IPedidoLojaSincronizacao pedidoLojaSincronizacao(IPedidoRepositorio pedidoRepositorio,
			ObjectProvider<PedidoEventoObserver> pedidoEventoObserver, Clock relogio) {
		return new PedidoLojaSincronizacaoInfra(pedidoRepositorio, pedidoEventoObserver, relogio);
	}
}

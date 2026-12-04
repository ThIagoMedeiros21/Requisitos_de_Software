package com.cesar.tgchub.tcghub.infraestrutura.adm.dashboard;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.spi.ISnapshotDashboardRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi.IEventoNegocioRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi.IFonteEventoNegocio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi.IMarcaSincronizacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoLojaConsulta;

import jakarta.persistence.EntityManager;

/** Implementações de infraestrutura das SPIs do Dashboard de vendas (F004). */
@Configuration
public class DashboardInfraConfiguracao {
	@Bean
	IEventoNegocioRepositorio eventoNegocioRepositorio(IEventoNegocioRepositorioJpa repositorioJpa,
			PlatformTransactionManager transactionManager) {
		return new EventoNegocioRepositorio(repositorioJpa, transactionManager);
	}

	@Bean
	IMarcaSincronizacaoRepositorio marcaSincronizacaoRepositorio(IMarcaSincronizacaoRepositorioJpa repositorioJpa) {
		return new MarcaSincronizacaoRepositorio(repositorioJpa);
	}

	@Bean
	ISnapshotDashboardRepositorio snapshotDashboardRepositorio(ISnapshotDashboardRepositorioJpa repositorioJpa,
			PlatformTransactionManager transactionManager) {
		return new SnapshotDashboardRepositorio(repositorioJpa, transactionManager);
	}

	@Bean
	IFonteEventoNegocio fonteEventoNegocio(EntityManager entityManager, IPedidoLojaConsulta pedidoLojaConsulta) {
		return new FonteEventoNegocioInfra(entityManager, pedidoLojaConsulta);
	}
}

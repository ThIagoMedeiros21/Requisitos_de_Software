package com.cesar.tgchub.tcghub.ui.backend.adm.dashboard;

import java.time.Clock;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.DashboardVendasServico;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.IGranularidadeTemporalStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.PorDiaGranularidadeStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.PorSemanaGranularidadeStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.SincronizacaoAnaliticaServico;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.SnapshotDashboardServico;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.spi.ISnapshotDashboardRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi.IEventoNegocioRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi.IFonteEventoNegocio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi.IMarcaSincronizacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Configuração do Dashboard de vendas (T3, Thiago Medeiros): as duas
 * estratégias de granularidade (Strategy), os serviços do painel, dos
 * snapshots e da sincronização analítica, a sincronização na partida e a
 * semente de demonstração (decisão D6), ligada pela propriedade
 * {@code tcghub.dashboard.demo}.
 */
@Configuration
public class DashboardAdmConfiguracao {
	private static final Logger LOG = LoggerFactory.getLogger(DashboardAdmConfiguracao.class);

	@Bean
	PorDiaGranularidadeStrategy porDiaGranularidadeStrategy() {
		return new PorDiaGranularidadeStrategy();
	}

	@Bean
	PorSemanaGranularidadeStrategy porSemanaGranularidadeStrategy() {
		return new PorSemanaGranularidadeStrategy();
	}

	@Bean
	DashboardVendasServico dashboardVendasServico(ISegurancaServico segurancaServico,
			IEventoNegocioRepositorio repositorio, List<IGranularidadeTemporalStrategy> estrategias) {
		return new DashboardVendasServico(segurancaServico, repositorio, estrategias);
	}

	@Bean
	SnapshotDashboardServico snapshotDashboardServico(ISegurancaServico segurancaServico,
			ISnapshotDashboardRepositorio repositorio, DashboardVendasServico dashboardServico,
			IProdutoRepositorio produtoRepositorio, Clock relogio) {
		return new SnapshotDashboardServico(segurancaServico, repositorio, dashboardServico, produtoRepositorio,
				relogio);
	}

	@Bean
	SincronizacaoAnaliticaServico sincronizacaoAnaliticaServico(IFonteEventoNegocio fonte,
			IMarcaSincronizacaoRepositorio marcas, IEventoNegocioRepositorio eventos, IProdutoRepositorio produtos,
			Clock relogio) {
		return new SincronizacaoAnaliticaServico(fonte, marcas, eventos, produtos, relogio);
	}

	/**
	 * Depois da carga retroativa dos pedidos (T2), converte o que as fontes já
	 * têm e, com a demonstração ligada, grava a semente {@code DEMO:}.
	 */
	@Bean
	@Order(Ordered.LOWEST_PRECEDENCE)
	ApplicationListener<ApplicationReadyEvent> inicializadorDashboard(SincronizacaoAnaliticaServico sincronizacao,
			IEventoNegocioRepositorio eventos, IProdutoRepositorio produtos, Clock relogio,
			@Value("${tcghub.dashboard.demo:false}") boolean demonstracao) {
		return evento -> {
			try {
				LOG.info("Dashboard: {} eventos de negócio sincronizados na partida", sincronizacao.sincronizar());
				if (demonstracao) {
					LOG.info("Dashboard: {} eventos de demonstração gravados",
							eventos.incluirNovos(DemonstracaoDashboard.gerar(produtos, relogio)));
				}
			} catch (RuntimeException excecao) {
				LOG.warn("Dashboard: a sincronização da partida falhou: {}", excecao.getMessage());
			}
		};
	}
}

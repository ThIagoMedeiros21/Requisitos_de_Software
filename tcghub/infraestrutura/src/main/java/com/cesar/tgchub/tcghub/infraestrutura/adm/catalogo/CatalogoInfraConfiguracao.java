package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.INotificacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.carta.spi.ICartaRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.deck.spi.IDeckRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IEventoCatalogoRegistro;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IHistoricoVendaConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IVitrineLojaSincronizacao;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;

/** Implementações de infraestrutura das SPIs do catálogo que não são repositórios de agregado. */
@Configuration
public class CatalogoInfraConfiguracao {
	@Bean
	IEventoCatalogoRegistro eventoCatalogoRegistro(IEventoCatalogoRepositorioJpa repositorioJpa) {
		return new EventoCatalogoRegistroInfra(repositorioJpa);
	}

	@Bean
	IHistoricoVendaConsulta historicoVendaConsulta(IProdutoCatalogoRepositorioJpa repositorioJpa) {
		return new HistoricoVendaConsultaInfra(repositorioJpa);
	}

	@Bean
	IVitrineLojaSincronizacao vitrineLojaSincronizacao(IProdutoLojaRepositorio produtoLojaRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio, ICartaRepositorio cartaRepositorio,
			IDeckRepositorio deckRepositorio, INotificacaoRepositorio notificacaoRepositorio, Clock relogio) {
		return new VitrineLojaSincronizacaoInfra(produtoLojaRepositorio, disponibilidadeRepositorio, cartaRepositorio,
				deckRepositorio, sku -> notificacaoRepositorio.contarReservasVigentes(sku, relogio.instant()));
	}
}

package com.cesar.tgchub.tcghub.infraestrutura.comunidade;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cesar.tgchub.tcghub.dominio.IUsuarioContaRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.abertura.spi.IAnimeThemesConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.spi.ICartaRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.spi.IColecaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.deck.spi.IDeckRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoalObserver;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICatalogoCartaConsulta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.IColecaoPessoalObserver;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.IColecaoPessoalRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.deckfavorito.spi.ICatalogoDeckConsulta;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.spi.IColecaoCartaConsulta;
import com.cesar.tgchub.tcghub.infraestrutura.adm.abertura.AnimeThemesConsultaInfra;
import com.cesar.tgchub.tcghub.infraestrutura.comunidade.colecaopessoal.CatalogoCartaInfra;
import com.cesar.tgchub.tcghub.infraestrutura.comunidade.conta.IUsuarioContaRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.comunidade.conta.UsuarioContaRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.comunidade.deckfavorito.CatalogoDeckConsultaInfra;
import com.cesar.tgchub.tcghub.infraestrutura.comunidade.perfil.ColecaoCartaConsultaInfra;

@Configuration
public class ComunidadeInfraConfiguracao {
	@Bean
	ICatalogoCartaConsulta catalogoCartaConsulta() {
		return new CatalogoCartaInfra();
	}

	@Bean
	IColecaoCartaConsulta colecaoCartaConsulta(IColecaoPessoalRepositorio colecaoPessoalRepositorio,
			ICatalogoCartaConsulta catalogoCartaConsulta) {
		return new ColecaoCartaConsultaInfra(colecaoPessoalRepositorio, catalogoCartaConsulta);
	}

	@Bean
	IColecaoPessoalObserver colecaoPessoalObserver() {
		return new ColecaoPessoalObserver();
	}

	@Bean
	ICatalogoDeckConsulta catalogoDeckConsulta(IDeckRepositorio deckRepositorio, ICartaRepositorio cartaRepositorio,
			IColecaoRepositorio colecaoRepositorio, IProdutoRepositorio produtoRepositorio,
			ICatalogoCartaConsulta catalogoCartaConsulta) {
		return new CatalogoDeckConsultaInfra(deckRepositorio, cartaRepositorio, colecaoRepositorio, produtoRepositorio,
				catalogoCartaConsulta);
	}

	@Bean
	IAnimeThemesConsulta animeThemesConsulta() {
		return new AnimeThemesConsultaInfra();
	}

	@Bean
	IUsuarioContaRepositorio usuarioContaRepositorio(IUsuarioContaRepositorioJpa repositorioJpa) {
		return new UsuarioContaRepositorio(repositorioJpa);
	}
}

package com.cesar.tgchub.tcghub.infraestrutura.comunidade.deckfavorito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.PlatformTransactionManager;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.carta.Carta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CorCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.RaridadeCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.TipoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.Colecao;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.deck.Deck;
import com.cesar.tgchub.tcghub.dominio.adm.deck.ItemComposicaoDeck;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;
import com.cesar.tgchub.tcghub.dominio.comunidade.deckfavorito.DeckFavorito;
import com.cesar.tgchub.tcghub.dominio.comunidade.deckfavorito.DeckFavoritoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.deckfavorito.DeckIdentificador;
import com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo.CartaRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo.ColecaoRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo.DeckRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo.ICartaRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo.IColecaoRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo.IDeckRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo.IProdutoCatalogoRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo.ProdutoCatalogoRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.comunidade.colecaopessoal.CatalogoCartaInfra;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

@DataJpaTest
class DeckFavoritoRepositorioTest {
	@Autowired
	private IDeckFavoritoRepositorioJpa repositorioJpa;
	@Autowired
	private IColecaoRepositorioJpa colecaoJpa;
	@Autowired
	private ICartaRepositorioJpa cartaJpa;
	@Autowired
	private IDeckRepositorioJpa deckJpa;
	@Autowired
	private IProdutoCatalogoRepositorioJpa produtoJpa;
	@Autowired
	private PlatformTransactionManager transactionManager;

	private DeckFavoritoRepositorio repositorio;
	private ColecaoRepositorio colecaoRepositorio;
	private CartaRepositorio cartaRepositorio;
	private DeckRepositorio deckRepositorio;
	private ProdutoCatalogoRepositorio produtoRepositorio;
	private CatalogoDeckConsultaInfra catalogo;

	@BeforeEach
	void configurar() {
		repositorio = new DeckFavoritoRepositorio(repositorioJpa);
		colecaoRepositorio = new ColecaoRepositorio(colecaoJpa, cartaJpa, produtoJpa);
		cartaRepositorio = new CartaRepositorio(cartaJpa, colecaoJpa, transactionManager);
		deckRepositorio = new DeckRepositorio(deckJpa, transactionManager);
		produtoRepositorio = new ProdutoCatalogoRepositorio(produtoJpa, colecaoJpa, cartaJpa, deckJpa,
				transactionManager);
		catalogo = new CatalogoDeckConsultaInfra(deckRepositorio, cartaRepositorio, colecaoRepositorio,
				produtoRepositorio, new CatalogoCartaInfra());
	}

	@Test
	void incluiListaOrdenadoPorOrdemEReordenaNaAlteracao() {
		var usuario = new UsuarioIdentificador("lucas");
		var primeiro = repositorio.incluir(new DeckFavorito(Optional.empty(), usuario, new DeckIdentificador("1"), 1,
				Instant.parse("2026-11-21T10:00:00Z")));
		var segundo = repositorio.incluir(new DeckFavorito(Optional.empty(), usuario, new DeckIdentificador("2"), 2,
				Instant.parse("2026-11-21T10:05:00Z")));

		assertEquals(2, repositorio.contarPorUsuario(usuario));
		assertTrue(repositorio.existePorUsuarioEDeck(usuario, new DeckIdentificador("1")));
		assertEquals(segundo.getIdentificador().orElseThrow(),
				repositorio.buscarPorUsuarioEDeck(usuario, new DeckIdentificador("2")).getIdentificador()
						.orElseThrow());

		repositorio.excluir(primeiro.getIdentificador().orElseThrow());
		repositorio.alterar(segundo.comOrdem(1));

		var restantes = repositorio.listarPorUsuario(usuario);
		assertEquals(1, restantes.size());
		assertEquals("2", restantes.get(0).getDeck().toString());
		assertEquals(1, restantes.get(0).getOrdem());
	}

	@Test
	void trataIdentificadorNaoNumericoEInexistente() {
		assertFalse(repositorio.existePorIdentificador(new DeckFavoritoIdentificador("abc")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new DeckFavoritoIdentificador("abc")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new DeckFavoritoIdentificador("999")));
	}

	@Test
	void consultaRealDoCatalogoAdmRetornaDecksAtivosEOcultaInativosEmConformidadeBandai() {
		var st01 = new ColecaoIdentificador("ST-01");
		colecaoRepositorio.incluir(new Colecao(st01, "Starter Deck Straw Hat Crew"));
		var liderAtivo = new CodigoCarta("ST01-001");
		cartaRepositorio.incluir(new Carta(liderAtivo, "Monkey.D.Luffy", TipoCarta.LIDER, RaridadeCarta.L,
				List.of(CorCarta.VERMELHO), st01, Optional.empty()));
		var compAtiva = new ArrayList<ItemComposicaoDeck>();
		for (int i = 0; i < 13; i++) {
			var codigo = new CodigoCarta("ST01-%03d".formatted(i + 2));
			cartaRepositorio.incluir(new Carta(codigo, "Personagem " + i, TipoCarta.PERSONAGEM, RaridadeCarta.C,
					List.of(CorCarta.VERMELHO), st01, Optional.empty()));
			compAtiva.add(new ItemComposicaoDeck(codigo, i == 12 ? 2 : 4));
		}
		var deckAtivo = deckRepositorio.incluir(new Deck(Optional.empty(), "Starter Deck Straw Hat Crew (ST-01)",
				Optional.of(liderAtivo), compAtiva, Deck.TOTAL_CARTAS_DON));
		var idAtivo = deckAtivo.getIdentificador().orElseThrow();
		produtoRepositorio.incluir(Produto.cadastrar(new Sku("PRD-DECK-ST01"), "Starter Deck ST-01", Optional.empty(),
				CategoriaProduto.DECK, Optional.empty(), st01, Optional.empty(), Optional.of(idAtivo),
				new BigDecimal("120.00"), new BigDecimal("80.00"), 3, Visibilidade.ATIVO,
				new UsuarioIdentificador("a"), Instant.now()));

		var st09 = new ColecaoIdentificador("ST-09");
		colecaoRepositorio.incluir(new Colecao(st09, "Yamato"));
		var liderInativo = new CodigoCarta("ST09-001");
		cartaRepositorio.incluir(new Carta(liderInativo, "Yamato", TipoCarta.LIDER, RaridadeCarta.L,
				List.of(CorCarta.AMARELO), st09, Optional.empty()));
		var compInativa = new ArrayList<ItemComposicaoDeck>();
		for (int i = 0; i < 13; i++) {
			var codigo = new CodigoCarta("ST09-%03d".formatted(i + 2));
			cartaRepositorio.incluir(new Carta(codigo, "Yamato Card " + i, TipoCarta.PERSONAGEM, RaridadeCarta.C,
					List.of(CorCarta.AMARELO), st09, Optional.empty()));
			compInativa.add(new ItemComposicaoDeck(codigo, i == 12 ? 2 : 4));
		}
		var deckOculto = deckRepositorio.incluir(new Deck(Optional.empty(), "Yamato Wano (Inativo)",
				Optional.of(liderInativo), compInativa, Deck.TOTAL_CARTAS_DON));
		var idOculto = deckOculto.getIdentificador().orElseThrow();
		produtoRepositorio.incluir(Produto.cadastrar(new Sku("PRD-DECK-ST09-INATIVO"), "Starter Deck ST-09",
				Optional.empty(), CategoriaProduto.DECK, Optional.empty(), st09, Optional.empty(),
				Optional.of(idOculto), new BigDecimal("120.00"), new BigDecimal("80.00"), 0, Visibilidade.OCULTO,
				new UsuarioIdentificador("a"), Instant.now()));

		var ativos = catalogo.pesquisarAtivos("");
		assertTrue(ativos.stream().anyMatch(d -> d.getDeck().toString().equals(idAtivo.toString())));
		assertFalse(ativos.stream().anyMatch(d -> d.getDeck().toString().equals(idOculto.toString())));

		var encontrado = catalogo.buscarPorIdentificador(new DeckIdentificador(idAtivo.toString())).orElseThrow();
		assertEquals(idAtivo.toString(), encontrado.getDeck().toString());
		assertTrue(encontrado.isAtivo());
		assertTrue(encontrado.isConformidadeBandai());
		assertEquals(50, encontrado.contarCartasMainDeck());
		assertEquals(51, encontrado.contarTotalComLider());
		assertEquals("Vermelho", encontrado.getCor());

		var inativo = catalogo.buscarPorIdentificador(new DeckIdentificador(idOculto.toString())).orElseThrow();
		assertFalse(inativo.isAtivo());
	}
}

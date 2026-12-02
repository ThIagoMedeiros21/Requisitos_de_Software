package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.PlatformTransactionManager;

import com.cesar.tgchub.tcghub.aplicacao.adm.catalogo.ProdutoCatalogoConsulta;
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
import com.cesar.tgchub.tcghub.dominio.adm.produto.EventoCatalogo;
import com.cesar.tgchub.tcghub.dominio.adm.produto.FiltroProdutoCatalogo;
import com.cesar.tgchub.tcghub.dominio.adm.produto.MotivoEsgotamento;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.TipoAjusteEstoque;
import com.cesar.tgchub.tcghub.dominio.adm.produto.TipoEventoCatalogo;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.infraestrutura.loja.catalogo.IProdutoLojaRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.loja.catalogo.ProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.loja.estoque.DisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.loja.estoque.IDisponibilidadeProdutoRepositorioJpa;

@DataJpaTest
class CatalogoAdmRepositorioTest {
	private static final Instant AGORA = Instant.parse("2026-12-02T12:00:00Z");
	private static final UsuarioIdentificador ADMIN = new UsuarioIdentificador("admin");
	private static final ColecaoIdentificador COLECAO = new ColecaoIdentificador("TS-01");

	@Autowired
	private IColecaoRepositorioJpa colecaoJpa;
	@Autowired
	private ICartaRepositorioJpa cartaJpa;
	@Autowired
	private IDeckRepositorioJpa deckJpa;
	@Autowired
	private IProdutoCatalogoRepositorioJpa produtoJpa;
	@Autowired
	private IEventoCatalogoRepositorioJpa eventoJpa;
	@Autowired
	private IProdutoLojaRepositorioJpa produtoLojaJpa;
	@Autowired
	private IDisponibilidadeProdutoRepositorioJpa disponibilidadeJpa;
	@Autowired
	private PlatformTransactionManager transactionManager;

	private ColecaoRepositorio colecoes;
	private CartaRepositorio cartas;
	private DeckRepositorio decks;
	private ProdutoCatalogoRepositorio produtos;

	@BeforeEach
	void configurar() {
		colecoes = new ColecaoRepositorio(colecaoJpa, cartaJpa, produtoJpa);
		cartas = new CartaRepositorio(cartaJpa, colecaoJpa, transactionManager);
		decks = new DeckRepositorio(deckJpa, transactionManager);
		produtos = new ProdutoCatalogoRepositorio(produtoJpa, colecaoJpa, cartaJpa, deckJpa, transactionManager);
		colecoes.incluir(new Colecao(COLECAO, "Coleção de Teste"));
	}

	private Carta carta(String codigo, TipoCarta tipo, CorCarta... cores) {
		return new Carta(new CodigoCarta(codigo), "Carta " + codigo, tipo, RaridadeCarta.SR, List.of(cores), COLECAO,
				Optional.empty());
	}

	private Produto produtoCartaAvulsa(String codigoCarta, int estoque) {
		return Produto.cadastrar(new Sku("PRD-" + codigoCarta + "-NM"), "Carta avulsa " + codigoCarta,
				Optional.empty(), CategoriaProduto.CARTA_AVULSA, Optional.of("Near Mint"), COLECAO,
				Optional.of(new CodigoCarta(codigoCarta)), Optional.empty(), new BigDecimal("80.00"),
				new BigDecimal("50.00"), estoque, Visibilidade.ATIVO, ADMIN, AGORA);
	}

	@Test
	void colecaoECartaPersistemCoresEVinculos() {
		assertFalse(colecoes.possuiVinculos(COLECAO));
		cartas.incluir(carta("TS01-001", TipoCarta.LIDER, CorCarta.VERMELHO));
		assertTrue(colecoes.possuiVinculos(COLECAO));

		var alterada = new Carta(new CodigoCarta("TS01-001"), "Líder renomeado", TipoCarta.LIDER, RaridadeCarta.L,
				List.of(CorCarta.VERMELHO, CorCarta.VERDE), COLECAO, Optional.of("https://img/ts01-001.png"));
		cartas.alterar(alterada);

		var recarregada = cartas.buscarPorIdentificador(new CodigoCarta("TS01-001"));
		assertEquals("Líder renomeado", recarregada.getNome());
		assertEquals(List.of(CorCarta.VERMELHO, CorCarta.VERDE), recarregada.getCores());
		assertEquals(1, cartas.pesquisar("renomeado").size());
		assertTrue(colecoes.listarTodas().stream().anyMatch(c -> c.getCodigo().equals(COLECAO)));
	}

	@Test
	void deckPersisteComposicaoValidaEConsultaPorNome() {
		cartas.incluir(carta("TS01-001", TipoCarta.LIDER, CorCarta.VERMELHO));
		var composicao = new ArrayList<ItemComposicaoDeck>();
		for (int i = 2; i <= 14; i++) {
			var codigo = "TS01-%03d".formatted(i);
			cartas.incluir(carta(codigo, TipoCarta.PERSONAGEM, CorCarta.VERMELHO));
			composicao.add(new ItemComposicaoDeck(new CodigoCarta(codigo), i == 14 ? 2 : 4));
		}
		var salvo = decks.incluir(new Deck(Optional.empty(), "Deck de Teste",
				Optional.of(new CodigoCarta("TS01-001")), composicao, 10));
		var id = salvo.getIdentificador().orElseThrow();

		assertTrue(decks.existePorNome("deck de teste", Optional.empty()));
		assertFalse(decks.existePorNome("Deck de Teste", Optional.of(id)));
		var recarregado = decks.buscarPorNome("DECK DE TESTE").orElseThrow();
		assertEquals(50, recarregado.getTotalCartasDeckPrincipal());
		assertEquals(13, recarregado.getComposicao().size());

		var trocado = new ArrayList<>(composicao.subList(1, 13));
		trocado.add(new ItemComposicaoDeck(new CodigoCarta("TS01-002"), 4));
		trocado.set(11, new ItemComposicaoDeck(trocado.get(11).carta(), 2));
		decks.alterar(new Deck(Optional.of(id), "Deck Renomeado", Optional.of(new CodigoCarta("TS01-001")), trocado,
				10));
		assertEquals("Deck Renomeado", decks.buscarPorIdentificador(id).getNome());
		assertEquals(50, decks.buscarPorIdentificador(id).getTotalCartasDeckPrincipal());
	}

	@Test
	void produtoAcrescentaHistoricoEAjustesSemDuplicar() {
		cartas.incluir(carta("TS01-001", TipoCarta.LIDER, CorCarta.VERMELHO));
		var salvo = produtos.incluir(produtoCartaAvulsa("TS01-001", 5));
		var id = salvo.getIdentificador().orElseThrow();
		assertTrue(produtos.existePorSku(salvo.getSku(), Optional.empty()));
		assertFalse(produtos.existePorSku(salvo.getSku(), Optional.of(id)));

		var comPreco = produtos.buscarPorIdentificador(id).alterarPreco(new BigDecimal("95.00"), ADMIN, AGORA)
				.produto();
		produtos.alterar(comPreco);
		var esgotado = produtos.buscarPorIdentificador(id)
				.esgotar(Optional.of(MotivoEsgotamento.DEFEITO_AVARIA), true, ADMIN, AGORA).produto();
		produtos.alterar(esgotado);

		var recarregado = produtos.buscarPorSku(new Sku("PRD-TS01-001-NM")).orElseThrow();
		assertEquals(0, new BigDecimal("95.00").compareTo(recarregado.getPreco()));
		assertEquals(1, recarregado.getHistoricoPrecos().size());
		assertEquals(Visibilidade.ESGOTADO, recarregado.getVisibilidade());
		assertEquals(0, recarregado.getEstoque());
		assertTrue(recarregado.isAviseMeHabilitado());
		assertEquals(List.of(TipoAjusteEstoque.CADASTRO, TipoAjusteEstoque.ESGOTAMENTO),
				recarregado.getAjustesEstoque().stream().map(a -> a.tipo()).toList());
		assertEquals(Optional.of(MotivoEsgotamento.DEFEITO_AVARIA), recarregado.ultimoAjuste().orElseThrow().motivo());

		var reposto = recarregado.repor(7, ADMIN, AGORA).produto();
		produtos.alterar(reposto);
		var final_ = produtos.buscarPorIdentificador(id);
		assertEquals(3, final_.getAjustesEstoque().size());
		assertEquals(Visibilidade.ATIVO, final_.getVisibilidade());
		assertEquals(1, produtos.listar(new FiltroProdutoCatalogo(Optional.of("ts01"), Optional.empty(),
				Optional.empty(), Optional.empty())).size());
	}

	@Test
	void pesquisaPaginadaEIndicadores() {
		cartas.incluir(carta("TS01-001", TipoCarta.LIDER, CorCarta.VERMELHO));
		cartas.incluir(carta("TS01-002", TipoCarta.PERSONAGEM, CorCarta.AZUL));
		produtos.incluir(produtoCartaAvulsa("TS01-001", 3));
		produtos.incluir(produtoCartaAvulsa("TS01-002", 10));
		var aplicacao = new ProdutoCatalogoAplicacaoRepositorio(produtoJpa);

		var pagina = aplicacao.pesquisar(new ProdutoCatalogoConsulta(Optional.empty(), Optional.empty(),
				Optional.of(0), Optional.of(10), Optional.of("ts01-00"), Optional.of("TS-01"),
				Optional.of(CategoriaProduto.CARTA_AVULSA), Optional.of(Visibilidade.ATIVO)));
		assertEquals(2, pagina.getTotal());
		var projecao = pagina.getProjecoes().getFirst();
		assertEquals("Coleção de Teste", projecao.getColecaoNome());
		assertEquals(1, projecao.getQuantidadeAjustesEstoque());

		var indicadores = aplicacao.indicadores();
		assertTrue(indicadores.totalCadastrado() >= 2);
		assertTrue(indicadores.estoqueBaixo() >= 1);
		assertTrue(indicadores.valorEmEstoque().compareTo(new BigDecimal("1040.00")) >= 0);
	}

	@Test
	void eventoEHistoricoDeVenda() {
		new EventoCatalogoRegistroInfra(eventoJpa).registrar(new EventoCatalogo(TipoEventoCatalogo.PRECO_ALTERADO,
				new Sku("PRD-TS01-001-NM"), Map.of("precoNovo", "95.00"), AGORA));
		assertTrue(eventoJpa.findAll().stream().anyMatch(e -> e.getDados().contains("\"precoNovo\":\"95.00\"")));
		assertEquals("{\"a\":\"x\\\"y\"}", EventoCatalogoRegistroInfra.paraJson(Map.of("a", "x\"y")));
		assertFalse(new HistoricoVendaConsultaInfra(produtoJpa).produtoJaVendido(new Sku("PRD-TS01-999-NM")));
	}

	@Test
	void vitrineDaLojaReflitaPrecoEstoqueEVisibilidade() {
		cartas.incluir(carta("TS01-001", TipoCarta.LIDER, CorCarta.ROXO));
		var produto = produtos.incluir(produtoCartaAvulsa("TS01-001", 6));
		var lojaProdutos = new ProdutoLojaRepositorio(produtoLojaJpa, transactionManager);
		var disponibilidades = new DisponibilidadeProdutoRepositorio(disponibilidadeJpa, transactionManager);
		var vitrine = new VitrineLojaSincronizacaoInfra(lojaProdutos, disponibilidades, cartas, decks);
		var identificador = new ProdutoIdentificador("PRD-TS01-001-NM");

		vitrine.sincronizar(produto);
		var naLoja = lojaProdutos.buscarPorIdentificador(identificador);
		assertTrue(naLoja.isAtivo());
		assertEquals(Optional.of("Roxo"), naLoja.getCor());
		assertEquals(Optional.of("Leader"), naLoja.getTipoCarta());
		assertEquals(6, disponibilidades.buscarPorProduto(identificador).getQuantidadeTotal());

		var oculto = produto.alterarPreco(new BigDecimal("70.00"), ADMIN, AGORA).produto().ocultar();
		vitrine.sincronizar(oculto);
		naLoja = lojaProdutos.buscarPorIdentificador(identificador);
		assertFalse(naLoja.isAtivo());
		assertEquals(0, new BigDecimal("70.00").compareTo(naLoja.getPrecoAtual()));

		vitrine.retirar(new Sku("PRD-TS01-001-NM"));
		assertFalse(lojaProdutos.buscarPorIdentificador(identificador).isAtivo());
	}
}

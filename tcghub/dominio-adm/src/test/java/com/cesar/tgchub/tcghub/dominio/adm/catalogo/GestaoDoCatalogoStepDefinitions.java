package com.cesar.tgchub.tcghub.dominio.adm.catalogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.ContextoUsuarioAdm;
import com.cesar.tgchub.tcghub.dominio.adm.carta.Carta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CartaServico;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CorCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.RaridadeCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.TipoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.spi.ICartaRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.Colecao;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoServico;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.spi.IColecaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.deck.Deck;
import com.cesar.tgchub.tcghub.dominio.adm.deck.DeckIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.deck.DeckServico;
import com.cesar.tgchub.tcghub.dominio.adm.deck.ItemComposicaoDeck;
import com.cesar.tgchub.tcghub.dominio.adm.deck.spi.IDeckRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.AjusteEstoque;
import com.cesar.tgchub.tcghub.dominio.adm.produto.BoosterBoxValidacaoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CartaAvulsaValidacaoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CodigoAuditoria;
import com.cesar.tgchub.tcghub.dominio.adm.produto.DeckValidacaoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.produto.EventoCatalogo;
import com.cesar.tgchub.tcghub.dominio.adm.produto.FiltroProdutoCatalogo;
import com.cesar.tgchub.tcghub.dominio.adm.produto.HistoricoPreco;
import com.cesar.tgchub.tcghub.dominio.adm.produto.IValidacaoCategoriaProdutoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.produto.MotivoEsgotamento;
import com.cesar.tgchub.tcghub.dominio.adm.produto.MovimentacaoEstoqueServico;
import com.cesar.tgchub.tcghub.dominio.adm.produto.NovoProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.produto.ProdutoServico;
import com.cesar.tgchub.tcghub.dominio.adm.produto.ResultadoExclusaoProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.TipoAjusteEstoque;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IEventoCatalogoRegistro;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IHistoricoVendaConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IVitrineLojaSincronizacao;

import dev.sauloaraujo.d5.framework.dominio.AgregadoExistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.Before;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

/**
 * Step Definitions de gestao-do-catalogo.feature (T1 — Thiago Medeiros). Os
 * serviços de domínio são reais; as SPIs (repositórios, registro de eventos,
 * histórico de vendas e vitrine da loja) são simuladas com Mockito sobre mapas
 * em memória.
 */
public final class GestaoDoCatalogoStepDefinitions {
	private static final Instant AGORA = Instant.parse("2026-12-02T12:00:00Z");
	private static final String ADMINISTRADOR = "admin";
	private static final CodigoCarta LIDER_PADRAO = new CodigoCarta("OP01-001");
	private static final ColecaoIdentificador COLECAO_PADRAO = new ColecaoIdentificador("OP-01");
	private static final Set<String> OPERACOES_DE_DEVOLUCAO = Set.of("cancelamento", "reembolso", "estorno");

	private final Map<ColecaoIdentificador, Colecao> colecoes = new LinkedHashMap<>();
	private final Map<CodigoCarta, Carta> cartas = new LinkedHashMap<>();
	private final Map<DeckIdentificador, Deck> decks = new LinkedHashMap<>();
	private final Map<ProdutoIdentificador, Produto> produtos = new LinkedHashMap<>();
	private final Map<String, ProdutoIdentificador> produtosPorNome = new HashMap<>();
	private final Map<String, Map<Sku, Integer>> pedidos = new HashMap<>();
	private final List<EventoCatalogo> eventos = new ArrayList<>();
	private final Set<Sku> skusVendidos = new HashSet<>();
	private final Map<Sku, Produto> vitrine = new HashMap<>();
	private final Set<Sku> retiradosDaVitrine = new HashSet<>();
	private final List<String> produtosCadastradosNoCenario = new ArrayList<>();
	private final AtomicInteger sequencia = new AtomicInteger();

	private ColecaoServico colecaoServico;
	private CartaServico cartaServico;
	private DeckServico deckServico;
	private ProdutoServico produtoServico;
	private MovimentacaoEstoqueServico movimentacaoServico;

	private Throwable ultimaExcecao;
	private List<Colecao> colecoesListadas = List.of();
	private List<Carta> cartasEncontradas = List.of();
	private List<Produto> produtosListados = List.of();
	private List<HistoricoPreco> historicoConsultado = List.of();
	private ResultadoExclusaoProduto resultadoExclusao;
	private FiltroEsperado filtroEsperado;
	private String ultimoProduto;

	private record FiltroEsperado(CategoriaProduto categoria, ColecaoIdentificador colecao,
			Visibilidade visibilidade) {
	}

	@Before
	public void configurarCenario() {
		ContextoUsuarioAdm.definirAdministrador(true);

		var segurancaServico = mock(ISegurancaServico.class);
		when(segurancaServico.getUsuario()).thenReturn(ADMINISTRADOR);
		when(segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name()))
				.thenAnswer(inv -> ContextoUsuarioAdm.ehAdministrador());
		when(segurancaServico.possuiAutorizacao(Autorizacao.USUARIO.name())).thenReturn(true);

		var colecaoRepositorio = simularColecaoRepositorio();
		var cartaRepositorio = simularCartaRepositorio();
		var deckRepositorio = simularDeckRepositorio();
		var produtoRepositorio = simularProdutoRepositorio();

		IEventoCatalogoRegistro eventoRegistro = eventos::add;
		IHistoricoVendaConsulta historicoVenda = skusVendidos::contains;
		var vitrineLoja = new IVitrineLojaSincronizacao() {
			@Override
			public void sincronizar(Produto produto) {
				vitrine.put(produto.getSku(), produto);
			}

			@Override
			public void retirar(Sku sku) {
				vitrine.remove(sku);
				retiradosDaVitrine.add(sku);
			}
		};
		var relogio = Clock.fixed(AGORA, ZoneOffset.UTC);

		colecaoServico = new ColecaoServico(segurancaServico, colecaoRepositorio);
		cartaServico = new CartaServico(segurancaServico, cartaRepositorio, colecaoRepositorio);
		deckServico = new DeckServico(segurancaServico, deckRepositorio, cartaRepositorio);
		var estrategias = List.<IValidacaoCategoriaProdutoStrategy>of(new CartaAvulsaValidacaoStrategy(cartaRepositorio),
				new BoosterBoxValidacaoStrategy(colecaoRepositorio),
				new DeckValidacaoStrategy(deckRepositorio, cartaRepositorio));
		produtoServico = new ProdutoServico(segurancaServico, produtoRepositorio, estrategias, eventoRegistro,
				historicoVenda, vitrineLoja, relogio);
		movimentacaoServico = new MovimentacaoEstoqueServico(produtoRepositorio, eventoRegistro, vitrineLoja,
				relogio);
	}

	// ---------------------------------------------------------------- SPIs simuladas

	private IColecaoRepositorio simularColecaoRepositorio() {
		var repositorio = mock(IColecaoRepositorio.class);
		when(repositorio.existePorIdentificador(any())).thenAnswer(inv -> colecoes.containsKey(inv.getArgument(0)));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(inv -> obter(colecoes, inv.getArgument(0),
				ColecaoServico.IDENTIFICADOR_INEXISTENTE_MODELO));
		when(repositorio.incluir(any())).thenAnswer(inv -> {
			Colecao colecao = inv.getArgument(0);
			colecoes.put(colecao.getCodigo(), colecao);
			return colecao;
		});
		doAnswer(inv -> {
			Colecao colecao = inv.getArgument(0);
			colecoes.put(colecao.getCodigo(), colecao);
			return null;
		}).when(repositorio).alterar(any());
		doAnswer(inv -> colecoes.remove(inv.getArgument(0))).when(repositorio).excluir(any());
		when(repositorio.possuiVinculos(any())).thenAnswer(inv -> {
			ColecaoIdentificador codigo = inv.getArgument(0);
			return cartas.values().stream().anyMatch(c -> c.getColecao().equals(codigo))
					|| produtos.values().stream().anyMatch(p -> p.getColecao().equals(codigo));
		});
		when(repositorio.listarTodas()).thenAnswer(inv -> colecoes.values().stream()
				.sorted(Comparator.comparing(c -> c.getCodigo().toString())).toList());
		return repositorio;
	}

	private ICartaRepositorio simularCartaRepositorio() {
		var repositorio = mock(ICartaRepositorio.class);
		when(repositorio.existePorIdentificador(any())).thenAnswer(inv -> cartas.containsKey(inv.getArgument(0)));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(
				inv -> obter(cartas, inv.getArgument(0), CartaServico.IDENTIFICADOR_INEXISTENTE_MODELO));
		when(repositorio.incluir(any())).thenAnswer(inv -> {
			Carta carta = inv.getArgument(0);
			cartas.put(carta.getCodigo(), carta);
			return carta;
		});
		when(repositorio.pesquisar(anyString())).thenAnswer(inv -> {
			String termo = ((String) inv.getArgument(0)).toLowerCase(Locale.ROOT);
			return cartas.values().stream()
					.filter(c -> c.getCodigo().toString().toLowerCase(Locale.ROOT).contains(termo)
							|| c.getNome().toLowerCase(Locale.ROOT).contains(termo))
					.sorted(Comparator.comparing(c -> c.getCodigo().toString())).toList();
		});
		return repositorio;
	}

	private IDeckRepositorio simularDeckRepositorio() {
		var repositorio = mock(IDeckRepositorio.class);
		when(repositorio.existePorIdentificador(any())).thenAnswer(inv -> decks.containsKey(inv.getArgument(0)));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(
				inv -> obter(decks, inv.getArgument(0), DeckServico.IDENTIFICADOR_INEXISTENTE_MODELO));
		when(repositorio.incluir(any())).thenAnswer(inv -> guardarDeck(inv.getArgument(0)));
		when(repositorio.existePorNome(anyString(), any())).thenAnswer(inv -> {
			String nome = inv.getArgument(0);
			Optional<DeckIdentificador> ignorado = inv.getArgument(1);
			return decks.values().stream().anyMatch(
					d -> d.getNome().equalsIgnoreCase(nome) && !d.getIdentificador().equals(ignorado));
		});
		when(repositorio.buscarPorNome(anyString())).thenAnswer(inv -> deckPorNome(inv.getArgument(0)));
		when(repositorio.listarTodos()).thenAnswer(inv -> List.copyOf(decks.values()));
		return repositorio;
	}

	private IProdutoRepositorio simularProdutoRepositorio() {
		var repositorio = mock(IProdutoRepositorio.class);
		when(repositorio.existePorIdentificador(any())).thenAnswer(inv -> produtos.containsKey(inv.getArgument(0)));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(
				inv -> obter(produtos, inv.getArgument(0), ProdutoServico.IDENTIFICADOR_INEXISTENTE_MODELO));
		when(repositorio.incluir(any())).thenAnswer(inv -> guardarProduto(inv.getArgument(0)));
		doAnswer(inv -> {
			Produto produto = inv.getArgument(0);
			produtos.put(produto.getIdentificador().orElseThrow(), produto);
			return null;
		}).when(repositorio).alterar(any());
		doAnswer(inv -> produtos.remove(inv.getArgument(0))).when(repositorio).excluir(any());
		when(repositorio.existePorSku(any(), any())).thenAnswer(inv -> {
			Sku sku = inv.getArgument(0);
			Optional<ProdutoIdentificador> ignorado = inv.getArgument(1);
			return produtos.values().stream()
					.anyMatch(p -> p.getSku().equals(sku) && !p.getIdentificador().equals(ignorado));
		});
		when(repositorio.buscarPorSku(any())).thenAnswer(inv -> {
			Sku sku = inv.getArgument(0);
			return produtos.values().stream().filter(p -> p.getSku().equals(sku)).findFirst();
		});
		when(repositorio.listar(any())).thenAnswer(inv -> {
			FiltroProdutoCatalogo filtro = inv.getArgument(0);
			return produtos.values().stream().filter(filtro::aceita).toList();
		});
		return repositorio;
	}

	private static <K, V> V obter(Map<K, V> mapa, K chave, String modelo) {
		var valor = mapa.get(chave);
		if (valor == null) {
			throw new AgregadoInexistenteExcecao(modelo.formatted(chave));
		}
		return valor;
	}

	private Deck guardarDeck(Deck deck) {
		var identificador = deck.getIdentificador()
				.orElseGet(() -> new DeckIdentificador(Integer.toString(sequencia.incrementAndGet())));
		var salvo = new Deck(Optional.of(identificador), deck.getNome(), Optional.of(deck.getLider()),
				deck.getComposicao(), deck.getQuantidadeDon());
		decks.put(identificador, salvo);
		return salvo;
	}

	private Produto guardarProduto(Produto produto) {
		var identificador = produto.getIdentificador()
				.orElseGet(() -> new ProdutoIdentificador(Integer.toString(sequencia.incrementAndGet())));
		var salvo = new Produto(Optional.of(identificador), produto.getSku(), produto.getNome(),
				produto.getDescricao(), produto.getCategoria(), produto.getAcabamento(), produto.getColecao(),
				produto.getCarta(), produto.getDeck(), produto.getPreco(), produto.getPrecoMinimo(),
				produto.getEstoque(), produto.getVisibilidade(), produto.isAviseMeHabilitado(),
				produto.getHistoricoPrecos(), produto.getAjustesEstoque());
		produtos.put(identificador, salvo);
		produtosPorNome.put(salvo.getNome(), identificador);
		return salvo;
	}

	// ---------------------------------------------------------------- utilitários

	private void executarCapturando(Runnable acao) {
		ultimaExcecao = null;
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			ultimaExcecao = excecao;
		}
	}

	private void semErro() {
		if (ultimaExcecao != null) {
			throw new AssertionError("A operação falhou: " + ultimaExcecao.getMessage(), ultimaExcecao);
		}
	}

	private <T extends Throwable> T erroEsperado(Class<T> tipo) {
		assertNotNull(ultimaExcecao, "Era esperada uma rejeição, mas a operação foi aceita");
		return assertInstanceOf(tipo, ultimaExcecao);
	}

	private static BigDecimal valor(String texto) {
		return new BigDecimal(texto);
	}

	private Optional<Deck> deckPorNome(String nome) {
		return decks.values().stream().filter(d -> d.getNome().equalsIgnoreCase(nome)).findFirst();
	}

	private Produto produto(String nome) {
		ultimoProduto = nome;
		var identificador = produtosPorNome.get(nome);
		assertNotNull(identificador, "Produto não encontrado no cenário: " + nome);
		var produto = produtos.get(identificador);
		assertNotNull(produto, "O produto " + nome + " não está mais no catálogo");
		return produto;
	}

	private ProdutoIdentificador idProduto(String nome) {
		return produto(nome).getIdentificador().orElseThrow();
	}

	private static Sku skuDoNome(String nome) {
		var semAcento = Normalizer.normalize(nome, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return new Sku("PRD-" + semAcento.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "-")
				.replaceAll("^-|-$", ""));
	}

	/** Composição com {@code total} cartas, no máximo {@code copias} de cada, sem repetir o código. */
	private static List<ItemComposicaoDeck> composicao(int total, int copias, int primeiroNumero) {
		var itens = new ArrayList<ItemComposicaoDeck>();
		var restante = total;
		var numero = primeiroNumero;
		while (restante > 0) {
			var quantidade = Math.min(copias, restante);
			itens.add(new ItemComposicaoDeck(new CodigoCarta("OP02-%03d".formatted(numero++)), quantidade));
			restante -= quantidade;
		}
		return itens;
	}

	private void cadastrarDeck(String nome, Optional<CodigoCarta> lider, List<ItemComposicaoDeck> composicao,
			int quantidadeDon) {
		executarCapturando(() -> deckServico.incluir(new Deck(Optional.empty(), nome, lider, composicao,
				quantidadeDon)));
	}

	private DeckIdentificador garantirDeck(String nome) {
		return deckPorNome(nome).map(d -> d.getIdentificador().orElseThrow())
				.orElseGet(() -> guardarDeck(new Deck(Optional.empty(), nome, Optional.of(LIDER_PADRAO),
						composicao(Deck.TOTAL_CARTAS_DECK_PRINCIPAL, Deck.MAXIMO_COPIAS_POR_CARTA, 1),
						Deck.TOTAL_CARTAS_DON)).getIdentificador().orElseThrow());
	}

	/** Dados de cadastro com o vínculo padrão de cada categoria. */
	private NovoProduto novoProduto(String nome, CategoriaProduto categoria, String preco, String precoMinimo,
			int estoque, Visibilidade visibilidade) {
		Optional<CodigoCarta> carta = categoria == CategoriaProduto.CARTA_AVULSA ? Optional.of(LIDER_PADRAO)
				: Optional.empty();
		Optional<ColecaoIdentificador> colecao = categoria == CategoriaProduto.BOOSTER_BOX
				? Optional.of(COLECAO_PADRAO)
				: Optional.empty();
		Optional<DeckIdentificador> deck = categoria == CategoriaProduto.DECK
				? Optional.of(garantirDeck("Deck " + nome))
				: Optional.empty();
		return new NovoProduto(nome, Optional.empty(), categoria, Optional.empty(), carta, colecao, deck,
				valor(preco), valor(precoMinimo), estoque, visibilidade, Optional.of(skuDoNome(nome)));
	}

	private void cadastrarProduto(NovoProduto dados) {
		ultimoProduto = dados.nome();
		produtosCadastradosNoCenario.add(dados.nome());
		executarCapturando(() -> produtoServico.cadastrar(dados));
	}

	/** Produto pronto no "banco", criado sem passar pelo serviço (passos Dado). */
	private Produto existirProduto(String nome, String preco, String precoMinimo, int estoque,
			Visibilidade visibilidade, CategoriaProduto categoria, ColecaoIdentificador colecao) {
		Optional<CodigoCarta> carta = categoria == CategoriaProduto.CARTA_AVULSA ? Optional.of(LIDER_PADRAO)
				: Optional.empty();
		Optional<DeckIdentificador> deck = categoria == CategoriaProduto.DECK
				? Optional.of(garantirDeck("Deck " + nome))
				: Optional.empty();
		var cadastro = new AjusteEstoque(CodigoAuditoria.gerar(), TipoAjusteEstoque.CADASTRO, 0, estoque,
				Optional.empty(), Optional.empty(), Optional.of(new UsuarioIdentificador(ADMINISTRADOR)), AGORA);
		var produto = new Produto(Optional.empty(), skuDoNome(nome), nome, Optional.empty(), categoria,
				Optional.empty(), colecao, carta, deck, valor(preco), valor(precoMinimo), estoque, visibilidade,
				false, List.of(), List.of(cadastro));
		ultimoProduto = nome;
		return guardarProduto(produto);
	}

	private static CategoriaProduto categoriaPeloNome(String nome) {
		var minusculo = nome.toLowerCase(Locale.ROOT);
		if (minusculo.contains("booster box")) {
			return CategoriaProduto.BOOSTER_BOX;
		}
		if (minusculo.contains("deck")) {
			return CategoriaProduto.DECK;
		}
		return CategoriaProduto.CARTA_AVULSA;
	}

	private AjusteEstoque ultimoAjusteDoTipo(Produto produto, TipoAjusteEstoque tipo) {
		return produto.ajustesRecentesPrimeiro().stream().filter(a -> a.tipo() == tipo).findFirst()
				.orElseThrow(() -> new AssertionError("Nenhum ajuste do tipo " + tipo + " em " + produto.getNome()));
	}

	// ---------------------------------------------------------------- Contexto

	@Dado("que existe a coleção {string} com nome {string}")
	public void que_existe_a_colecao_com_nome(String codigo, String nome) {
		var colecao = new Colecao(new ColecaoIdentificador(codigo), nome);
		colecoes.put(colecao.getCodigo(), colecao);
	}

	@Dado("que existe a carta {string} com nome {string} do tipo {string} na coleção {string}")
	public void que_existe_a_carta_com_nome_do_tipo_na_colecao(String codigo, String nome, String tipo,
			String colecao) {
		var tipoCarta = TipoCarta.valueOf(tipo);
		var raridade = tipoCarta == TipoCarta.LIDER ? RaridadeCarta.L : RaridadeCarta.C;
		var carta = new Carta(new CodigoCarta(codigo), nome, tipoCarta, raridade, List.of(CorCarta.VERMELHO),
				new ColecaoIdentificador(colecao), Optional.empty());
		cartas.put(carta.getCodigo(), carta);
	}

	// ---------------------------------------------------------------- Coleções (RN008)

	@Quando("eu cadastro a coleção {string} com nome {string}")
	public void eu_cadastro_a_colecao_com_nome(String codigo, String nome) {
		executarCapturando(() -> colecaoServico.incluir(new Colecao(new ColecaoIdentificador(codigo), nome)));
	}

	@Entao("a coleção {string} é cadastrada com sucesso")
	public void a_colecao_e_cadastrada_com_sucesso(String codigo) {
		semErro();
		assertTrue(colecoes.containsKey(new ColecaoIdentificador(codigo)));
	}

	@Quando("eu edito o nome da coleção {string} para {string}")
	public void eu_edito_o_nome_da_colecao_para(String codigo, String nome) {
		executarCapturando(() -> colecaoServico.renomear(new ColecaoIdentificador(codigo), nome));
	}

	@Entao("a coleção {string} passa a ter o nome {string}")
	public void a_colecao_passa_a_ter_o_nome(String codigo, String nome) {
		semErro();
		assertEquals(nome, colecoes.get(new ColecaoIdentificador(codigo)).getNome());
	}

	@Quando("eu listo as coleções do catálogo")
	public void eu_listo_as_colecoes_do_catalogo() {
		executarCapturando(() -> colecoesListadas = colecaoServico.listar());
	}

	@Entao("a listagem de coleções contém {string} e {string}")
	public void a_listagem_de_colecoes_contem_e(String primeira, String segunda) {
		semErro();
		var codigos = colecoesListadas.stream().map(c -> c.getCodigo().toString()).toList();
		assertTrue(codigos.contains(primeira) && codigos.contains(segunda), "Coleções listadas: " + codigos);
	}

	@Dado("que existe a coleção {string} com nome {string} sem cartas nem produtos vinculados")
	public void que_existe_a_colecao_com_nome_sem_cartas_nem_produtos_vinculados(String codigo, String nome) {
		que_existe_a_colecao_com_nome(codigo, nome);
	}

	@Quando("eu excluo a coleção {string}")
	public void eu_excluo_a_colecao(String codigo) {
		executarCapturando(() -> colecaoServico.excluir(new ColecaoIdentificador(codigo)));
	}

	@Entao("a coleção {string} é excluída com sucesso")
	public void a_colecao_e_excluida_com_sucesso(String codigo) {
		semErro();
	}

	@Entao("a coleção {string} deixa de existir no catálogo")
	public void a_colecao_deixa_de_existir_no_catalogo(String codigo) {
		assertFalse(colecoes.containsKey(new ColecaoIdentificador(codigo)));
	}

	@Quando("eu tento excluir a coleção {string}")
	public void eu_tento_excluir_a_colecao(String codigo) {
		eu_excluo_a_colecao(codigo);
	}

	@Entao("a exclusão da coleção é rejeitada porque a coleção {string} possui cartas ou produtos vinculados")
	public void a_exclusao_da_colecao_e_rejeitada_porque_a_colecao_possui_cartas_ou_produtos_vinculados(
			String codigo) {
		var erro = erroEsperado(IllegalStateException.class);
		assertEquals(ColecaoServico.COLECAO_COM_VINCULOS_MODELO.formatted(codigo), erro.getMessage());
	}

	@Entao("a coleção {string} continua a existir no catálogo")
	public void a_colecao_continua_a_existir_no_catalogo(String codigo) {
		assertTrue(colecoes.containsKey(new ColecaoIdentificador(codigo)));
	}

	@Quando("eu tento cadastrar a coleção {string} com nome {string}")
	public void eu_tento_cadastrar_a_colecao_com_nome(String codigo, String nome) {
		eu_cadastro_a_colecao_com_nome(codigo, nome);
	}

	@Entao("a operação no catálogo é rejeitada por falta de autorização")
	public void a_operacao_no_catalogo_e_rejeitada_por_falta_de_autorizacao() {
		erroEsperado(NaoAutorizadoExcecao.class);
		assertFalse(colecoes.containsKey(new ColecaoIdentificador("OP-03")));
	}

	// ---------------------------------------------------------------- Cartas (RN001)

	@Quando("eu cadastro a carta {string} com nome {string} do tipo {string}, cor {string} e raridade {string} na coleção {string}")
	public void eu_cadastro_a_carta(String codigo, String nome, String tipo, String cor, String raridade,
			String colecao) {
		executarCapturando(() -> cartaServico.incluir(new Carta(new CodigoCarta(codigo), nome, TipoCarta.valueOf(tipo),
				RaridadeCarta.valueOf(raridade), List.of(CorCarta.valueOf(cor)), new ColecaoIdentificador(colecao),
				Optional.empty())));
	}

	@Entao("a carta {string} é cadastrada com sucesso")
	public void a_carta_e_cadastrada_com_sucesso(String codigo) {
		semErro();
		assertTrue(cartas.containsKey(new CodigoCarta(codigo)));
	}

	@Quando("eu tento cadastrar a carta {string} com nome {string} do tipo {string}, cor {string} e raridade {string} na coleção {string}")
	public void eu_tento_cadastrar_a_carta(String codigo, String nome, String tipo, String cor, String raridade,
			String colecao) {
		eu_cadastro_a_carta(codigo, nome, tipo, cor, raridade, colecao);
	}

	@Entao("o cadastro da carta é rejeitado porque já existe uma carta com o código {string}")
	public void o_cadastro_da_carta_e_rejeitado_porque_ja_existe_uma_carta_com_o_codigo(String codigo) {
		var erro = erroEsperado(AgregadoExistenteExcecao.class);
		assertEquals(CartaServico.IDENTIFICADOR_EXISTENTE_MODELO.formatted(codigo), erro.getMessage());
		assertEquals("Roronoa Zoro", cartas.get(new CodigoCarta(codigo)).getNome());
	}

	@Quando("eu busco cartas pelo código {string}")
	public void eu_busco_cartas_pelo_codigo(String codigo) {
		executarCapturando(() -> cartasEncontradas = cartaServico.pesquisar(codigo));
	}

	@Entao("a busca de cartas retorna apenas a carta {string}")
	public void a_busca_de_cartas_retorna_apenas_a_carta(String codigo) {
		semErro();
		assertEquals(List.of(codigo), cartasEncontradas.stream().map(c -> c.getCodigo().toString()).toList());
	}

	@Quando("eu busco cartas pelo nome {string}")
	public void eu_busco_cartas_pelo_nome(String nome) {
		executarCapturando(() -> cartasEncontradas = cartaServico.pesquisar(nome));
	}

	// ---------------------------------------------------------------- Decks (RN002)

	@Quando("eu cadastro o deck {string} com o líder {string}, {string} cartas no deck principal com no máximo {string} cópias por carta e {string} cartas DON!!")
	public void eu_cadastro_o_deck(String nome, String lider, String total, String copias, String don) {
		cadastrarDeck(nome, Optional.of(new CodigoCarta(lider)),
				composicao(Integer.parseInt(total), Integer.parseInt(copias), 1), Integer.parseInt(don));
	}

	@Entao("o deck {string} é cadastrado com sucesso")
	public void o_deck_e_cadastrado_com_sucesso(String nome) {
		semErro();
		assertTrue(deckPorNome(nome).isPresent());
	}

	@Entao("a composição do deck {string} soma {string} cartas, {string} líder e {string} cartas DON!!")
	public void a_composicao_do_deck_soma(String nome, String total, String lideres, String don) {
		var deck = deckPorNome(nome).orElseThrow();
		assertEquals(Integer.parseInt(total), deck.getTotalCartasDeckPrincipal());
		assertEquals(Integer.parseInt(lideres), Deck.QUANTIDADE_LIDERES);
		assertEquals(LIDER_PADRAO, deck.getLider());
		assertEquals(Integer.parseInt(don), deck.getQuantidadeDon());
		assertTrue(deck.getComposicao().stream().allMatch(i -> i.quantidade() <= Deck.MAXIMO_COPIAS_POR_CARTA));
	}

	@Quando("eu tento cadastrar o deck {string} sem líder, com {string} cartas no deck principal e {string} cartas DON!!")
	public void eu_tento_cadastrar_o_deck_sem_lider(String nome, String total, String don) {
		cadastrarDeck(nome, Optional.empty(), composicao(Integer.parseInt(total), Deck.MAXIMO_COPIAS_POR_CARTA, 1),
				Integer.parseInt(don));
	}

	@Entao("o cadastro do deck é rejeitado porque o deck precisa de exatamente {string} líder")
	public void o_cadastro_do_deck_e_rejeitado_porque_precisa_de_lider(String lideres) {
		var erro = erroEsperado(IllegalArgumentException.class);
		assertEquals("O deck precisa de exatamente %s líder".formatted(lideres), erro.getMessage());
		assertTrue(decks.isEmpty());
	}

	@Quando("eu tento cadastrar o deck {string} com o líder {string}, {string} cartas no deck principal e {string} cartas DON!!")
	public void eu_tento_cadastrar_o_deck_com_o_lider(String nome, String lider, String total, String don) {
		cadastrarDeck(nome, Optional.of(new CodigoCarta(lider)),
				composicao(Integer.parseInt(total), Deck.MAXIMO_COPIAS_POR_CARTA, 1), Integer.parseInt(don));
	}

	@Entao("o cadastro do deck é rejeitado porque o deck principal deve ter exatamente {string} cartas")
	public void o_cadastro_do_deck_e_rejeitado_porque_deve_ter_cartas(String total) {
		var erro = erroEsperado(IllegalArgumentException.class);
		assertEquals("O deck principal deve ter exatamente %s cartas".formatted(total), erro.getMessage());
		assertTrue(decks.isEmpty());
	}

	@Quando("eu tento cadastrar o deck {string} com o líder {string}, {string} cartas no deck principal incluindo {string} cópias da carta {string} e {string} cartas DON!!")
	public void eu_tento_cadastrar_o_deck_com_copias_excedidas(String nome, String lider, String total,
			String copias, String carta, String don) {
		var quantidadeCarta = Integer.parseInt(copias);
		var itens = new ArrayList<ItemComposicaoDeck>();
		itens.add(new ItemComposicaoDeck(new CodigoCarta(carta), quantidadeCarta));
		itens.addAll(composicao(Integer.parseInt(total) - quantidadeCarta, Deck.MAXIMO_COPIAS_POR_CARTA, 1));
		cadastrarDeck(nome, Optional.of(new CodigoCarta(lider)), itens, Integer.parseInt(don));
	}

	@Entao("o cadastro do deck é rejeitado porque a carta {string} excede o limite de {string} cópias")
	public void o_cadastro_do_deck_e_rejeitado_porque_a_carta_excede_o_limite(String carta, String copias) {
		var erro = erroEsperado(IllegalArgumentException.class);
		assertEquals("A carta %s excede o limite de %s cópias".formatted(carta, copias), erro.getMessage());
		assertTrue(decks.isEmpty());
	}

	@Entao("o cadastro do deck é rejeitado porque o deck deve ter exatamente {string} cartas DON!!")
	public void o_cadastro_do_deck_e_rejeitado_porque_deve_ter_don(String don) {
		var erro = erroEsperado(IllegalArgumentException.class);
		assertEquals("O deck deve ter exatamente %s cartas DON!!".formatted(don), erro.getMessage());
		assertTrue(decks.isEmpty());
	}

	// ---------------------------------------------------------------- Produtos: cadastro, edição e listagem

	@Quando("eu cadastro o produto {string} da categoria {string} vinculado à carta {string}, preço {string}, preço mínimo de segurança {string} e estoque {string}")
	public void eu_cadastro_o_produto_vinculado_a_carta(String nome, String categoria, String carta, String preco,
			String precoMinimo, String estoque) {
		cadastrarProduto(new NovoProduto(nome, Optional.empty(), CategoriaProduto.valueOf(categoria), Optional.empty(),
				Optional.of(new CodigoCarta(carta)), Optional.empty(), Optional.empty(), valor(preco),
				valor(precoMinimo), Integer.parseInt(estoque), Visibilidade.ATIVO, Optional.empty()));
		semErro();
	}

	@Quando("eu cadastro o produto {string} da categoria {string} vinculado à coleção {string}, preço {string}, preço mínimo de segurança {string} e estoque {string}")
	public void eu_cadastro_o_produto_vinculado_a_colecao(String nome, String categoria, String colecao,
			String preco, String precoMinimo, String estoque) {
		cadastrarProduto(new NovoProduto(nome, Optional.empty(), CategoriaProduto.valueOf(categoria), Optional.empty(),
				Optional.empty(), Optional.of(new ColecaoIdentificador(colecao)), Optional.empty(), valor(preco),
				valor(precoMinimo), Integer.parseInt(estoque), Visibilidade.ATIVO, Optional.empty()));
		semErro();
	}

	@Quando("eu cadastro o produto {string} da categoria {string} vinculado ao deck {string}, preço {string}, preço mínimo de segurança {string} e estoque {string}")
	public void eu_cadastro_o_produto_vinculado_ao_deck(String nome, String categoria, String deck, String preco,
			String precoMinimo, String estoque) {
		var deckId = garantirDeck(deck);
		cadastrarProduto(new NovoProduto(nome, Optional.empty(), CategoriaProduto.valueOf(categoria), Optional.empty(),
				Optional.empty(), Optional.empty(), Optional.of(deckId), valor(preco), valor(precoMinimo),
				Integer.parseInt(estoque), Visibilidade.ATIVO, Optional.empty()));
		semErro();
	}

	@Entao("os produtos {string}, {string} e {string} são cadastrados com visibilidade {string}")
	public void os_produtos_sao_cadastrados_com_visibilidade(String primeiro, String segundo, String terceiro,
			String visibilidade) {
		semErro();
		for (var nome : List.of(primeiro, segundo, terceiro)) {
			var produto = produto(nome);
			assertEquals(Visibilidade.valueOf(visibilidade), produto.getVisibilidade(), nome);
			assertEquals(produto, vitrine.get(produto.getSku()), "Produto não sincronizado com a vitrine: " + nome);
		}
		assertEquals(Set.of("PRD-OP01-001-NM", "PRD-BOX-OP01", "PRD-DECK-STARTER-ZORO"),
				Set.of(produto(primeiro).getSku().toString(), produto(segundo).getSku().toString(),
						produto(terceiro).getSku().toString()),
				"SKU sugerido pela estratégia de cada categoria");
		assertEquals(COLECAO_PADRAO, produto(terceiro).getColecao(), "A coleção do deck é a coleção do líder");
	}

	@Entao("cada cadastro gera um ajuste de estoque do tipo {string} com a quantidade inicial")
	public void cada_cadastro_gera_um_ajuste_de_estoque_com_a_quantidade_inicial(String tipo) {
		for (var nome : produtosCadastradosNoCenario) {
			var produto = produto(nome);
			assertEquals(1, produto.getAjustesEstoque().size(), nome);
			var ajuste = produto.getAjustesEstoque().getFirst();
			assertEquals(TipoAjusteEstoque.valueOf(tipo), ajuste.tipo());
			assertEquals(0, ajuste.quantidadeAnterior());
			assertEquals(produto.getEstoque(), ajuste.quantidadeNova());
			assertEquals(Optional.of(new UsuarioIdentificador(ADMINISTRADOR)), ajuste.administrador());
		}
	}

	@Dado("que existe o produto {string} com preço {string}, preço mínimo de segurança {string}, estoque {string} e visibilidade {string}")
	public void que_existe_o_produto(String nome, String preco, String precoMinimo, String estoque,
			String visibilidade) {
		var categoria = categoriaPeloNome(nome);
		existirProduto(nome, preco, precoMinimo, Integer.parseInt(estoque), Visibilidade.valueOf(visibilidade),
				categoria, COLECAO_PADRAO);
	}

	@Quando("eu edito a descrição do produto {string} para {string}")
	public void eu_edito_a_descricao_do_produto_para(String nome, String descricao) {
		var id = idProduto(nome);
		executarCapturando(() -> produtoServico.editar(id, nome, Optional.of(descricao)));
	}

	@Entao("o produto {string} passa a ter a descrição {string}")
	public void o_produto_passa_a_ter_a_descricao(String nome, String descricao) {
		semErro();
		assertEquals(Optional.of(descricao), produto(nome).getDescricao());
	}

	@Dado("que existem produtos das categorias {string}, {string} e {string} com visibilidades {string}, {string} e {string}")
	public void que_existem_produtos_das_categorias_com_visibilidades(String c1, String c2, String c3, String v1,
			String v2, String v3) {
		que_existe_a_colecao_com_nome("OP-02", "Paramount War");
		for (var categoria : List.of(c1, c2, c3)) {
			for (var visibilidade : List.of(v1, v2, v3)) {
				var vis = Visibilidade.valueOf(visibilidade);
				var estoque = vis == Visibilidade.ESGOTADO ? 0 : 5;
				existirProduto(categoria + " " + visibilidade + " OP01", "50.00", "40.00", estoque, vis,
						CategoriaProduto.valueOf(categoria), COLECAO_PADRAO);
				existirProduto(categoria + " " + visibilidade + " OP02", "50.00", "40.00", estoque, vis,
						CategoriaProduto.valueOf(categoria), new ColecaoIdentificador("OP-02"));
			}
		}
	}

	@Quando("eu listo os produtos filtrando pela categoria {string}, coleção {string} e visibilidade {string}")
	public void eu_listo_os_produtos_filtrando(String categoria, String colecao, String visibilidade) {
		filtroEsperado = new FiltroEsperado(CategoriaProduto.valueOf(categoria), new ColecaoIdentificador(colecao),
				Visibilidade.valueOf(visibilidade));
		var filtro = new FiltroProdutoCatalogo(Optional.empty(), Optional.of(filtroEsperado.categoria()),
				Optional.of(filtroEsperado.colecao()), Optional.of(filtroEsperado.visibilidade()));
		executarCapturando(() -> produtosListados = produtoServico.listar(filtro));
	}

	@Entao("a listagem de produtos retorna apenas os produtos compatíveis com todos os filtros")
	public void a_listagem_de_produtos_retorna_apenas_os_compativeis() {
		semErro();
		var esperados = produtos.values().stream()
				.filter(p -> p.getCategoria() == filtroEsperado.categoria()
						&& p.getColecao().equals(filtroEsperado.colecao())
						&& p.getVisibilidade() == filtroEsperado.visibilidade())
				.map(Produto::getNome).toList();
		assertEquals(1, esperados.size());
		assertEquals(esperados, produtosListados.stream().map(Produto::getNome).toList());
		assertTrue(produtos.size() > produtosListados.size());
	}

	// ---------------------------------------------------------------- RN003: histórico de preço

	@Quando("eu altero o preço do produto {string} para {string}")
	public void eu_altero_o_preco_do_produto_para(String nome, String preco) {
		var id = idProduto(nome);
		executarCapturando(() -> produtoServico.alterarPreco(id, valor(preco)));
	}

	@Entao("o produto {string} passa a ter o preço {string}")
	public void o_produto_passa_a_ter_o_preco(String nome, String preco) {
		semErro();
		assertEquals(0, valor(preco).compareTo(produto(nome).getPreco()));
		assertEquals(0, valor(preco).compareTo(vitrine.get(produto(nome).getSku()).getPreco()));
	}

	@Entao("é gravado um registro de histórico de preço do produto {string} de {string} para {string} com o administrador responsável e a data da alteração")
	public void e_gravado_um_registro_de_historico_de_preco(String nome, String anterior, String novo) {
		var historico = produto(nome).getHistoricoPrecos().getLast();
		assertEquals(0, valor(anterior).compareTo(historico.precoAnterior()));
		assertEquals(0, valor(novo).compareTo(historico.precoNovo()));
		assertEquals(new UsuarioIdentificador(ADMINISTRADOR), historico.administrador());
		assertEquals(AGORA, historico.data());
	}

	@Entao("é disparado o evento {string} para o produto {string}")
	public void e_disparado_o_evento_para_o_produto(String evento, String nome) {
		var sku = produto(nome).getSku();
		assertTrue(eventos.stream().anyMatch(e -> e.tipo().getNome().equals(evento) && e.sku().equals(sku)),
				"Eventos registrados: " + eventos);
	}

	@Dado("que o produto {string} teve o preço alterado de {string} para {string} e depois de {string} para {string}")
	public void que_o_produto_teve_o_preco_alterado_duas_vezes(String nome, String inicial, String intermediario,
			String repetido, String finalPreco) {
		assertEquals(intermediario, repetido);
		var produto = existirProduto(nome, inicial, "15.00", 8, Visibilidade.ATIVO, CategoriaProduto.CARTA_AVULSA,
				COLECAO_PADRAO);
		var id = produto.getIdentificador().orElseThrow();
		produtoServico.alterarPreco(id, valor(intermediario));
		produtoServico.alterarPreco(id, valor(finalPreco));
	}

	@Quando("eu consulto o histórico de preços do produto {string}")
	public void eu_consulto_o_historico_de_precos_do_produto(String nome) {
		var id = idProduto(nome);
		executarCapturando(() -> historicoConsultado = produtoServico.historicoPrecos(id));
	}

	@Entao("o histórico de preços exibe {string} registros ordenados da alteração mais recente para a mais antiga")
	public void o_historico_de_precos_exibe_registros_ordenados(String quantidade) {
		semErro();
		assertEquals(Integer.parseInt(quantidade), historicoConsultado.size());
		assertEquals(0, valor("28.00").compareTo(historicoConsultado.getFirst().precoNovo()));
		assertEquals(0, valor("30.00").compareTo(historicoConsultado.getLast().precoNovo()));
	}

	// ---------------------------------------------------------------- RN004: estoque e preço válidos

	@Quando("eu tento cadastrar o produto {string} da categoria {string} com preço {string}, preço mínimo de segurança {string} e estoque {string}")
	public void eu_tento_cadastrar_o_produto(String nome, String categoria, String preco, String precoMinimo,
			String estoque) {
		cadastrarProduto(novoProduto(nome, CategoriaProduto.valueOf(categoria), preco, precoMinimo,
				Integer.parseInt(estoque), Visibilidade.ATIVO));
	}

	@Entao("a gravação do produto é rejeitada porque o preço deve ser maior que zero")
	public void a_gravacao_e_rejeitada_porque_o_preco_deve_ser_maior_que_zero() {
		var erro = erroEsperado(IllegalArgumentException.class);
		assertEquals(Produto.PRECO_NAO_POSITIVO, erro.getMessage());
		assertFalse(produtosPorNome.containsKey(ultimoProduto));
	}

	@Quando("eu tento alterar o preço do produto {string} para {string}")
	public void eu_tento_alterar_o_preco_do_produto_para(String nome, String preco) {
		eu_altero_o_preco_do_produto_para(nome, preco);
	}

	@Entao("a gravação do produto é rejeitada porque o preço não pode ser menor que o preço mínimo de segurança {string}")
	public void a_gravacao_e_rejeitada_porque_o_preco_nao_pode_ser_menor_que_o_minimo(String minimo) {
		var erro = erroEsperado(IllegalArgumentException.class);
		assertEquals(Produto.PRECO_ABAIXO_MINIMO_MODELO.formatted(minimo), erro.getMessage());
	}

	@Entao("nenhum registro de histórico de preço é gravado para o produto {string}")
	public void nenhum_registro_de_historico_de_preco_e_gravado(String nome) {
		var produto = produto(nome);
		assertTrue(produto.getHistoricoPrecos().isEmpty());
		assertTrue(eventos.isEmpty());
		assertEquals(0, valor("25.00").compareTo(produto.getPreco()));
	}

	@Entao("a gravação do produto é rejeitada porque o estoque não pode ser negativo")
	public void a_gravacao_e_rejeitada_porque_o_estoque_nao_pode_ser_negativo() {
		var erro = erroEsperado(IllegalArgumentException.class);
		assertEquals(Produto.ESTOQUE_NEGATIVO, erro.getMessage());
	}

	@Quando("eu edito a quantidade em estoque do produto {string} para {string}")
	public void eu_edito_a_quantidade_em_estoque_do_produto_para(String nome, String quantidade) {
		var id = idProduto(nome);
		executarCapturando(() -> produtoServico.editarEstoque(id, Integer.parseInt(quantidade)));
	}

	@Quando("eu tento editar a quantidade em estoque do produto {string} para {string}")
	public void eu_tento_editar_a_quantidade_em_estoque_do_produto_para(String nome, String quantidade) {
		eu_edito_a_quantidade_em_estoque_do_produto_para(nome, quantidade);
	}

	@Quando("eu cadastro o produto {string} da categoria {string} com preço {string}, preço mínimo de segurança {string}, estoque {string} e visibilidade {string}")
	public void eu_cadastro_o_produto_com_visibilidade(String nome, String categoria, String preco,
			String precoMinimo, String estoque, String visibilidade) {
		cadastrarProduto(novoProduto(nome, CategoriaProduto.valueOf(categoria), preco, precoMinimo,
				Integer.parseInt(estoque), Visibilidade.valueOf(visibilidade)));
	}

	@Entao("o produto {string} é cadastrado com visibilidade {string}")
	public void o_produto_e_cadastrado_com_visibilidade(String nome, String visibilidade) {
		semErro();
		assertEquals(Visibilidade.valueOf(visibilidade), produto(nome).getVisibilidade());
	}

	// ---------------------------------------------------------------- RN005: produto vendido não é apagado

	@Dado("que o produto {string} nunca foi vendido")
	public void que_o_produto_nunca_foi_vendido(String nome) {
		skusVendidos.remove(produto(nome).getSku());
	}

	@Quando("eu excluo o produto {string}")
	public void eu_excluo_o_produto(String nome) {
		var id = idProduto(nome);
		executarCapturando(() -> resultadoExclusao = produtoServico.excluirOuOcultar(id));
	}

	@Entao("o produto {string} é excluído do catálogo")
	public void o_produto_e_excluido_do_catalogo(String nome) {
		semErro();
		assertEquals(ResultadoExclusaoProduto.EXCLUIDO, resultadoExclusao);
		assertFalse(produtos.containsKey(produtosPorNome.get(nome)));
		assertTrue(retiradosDaVitrine.contains(skuDoNome(nome)));
	}

	@Dado("que o produto {string} já consta em itens de pedido")
	public void que_o_produto_ja_consta_em_itens_de_pedido(String nome) {
		skusVendidos.add(produto(nome).getSku());
	}

	@Quando("eu tento excluir o produto {string}")
	public void eu_tento_excluir_o_produto(String nome) {
		eu_excluo_o_produto(nome);
	}

	@Entao("a exclusão física do produto é bloqueada porque o produto {string} já foi vendido")
	public void a_exclusao_fisica_do_produto_e_bloqueada(String nome) {
		semErro();
		assertEquals(ResultadoExclusaoProduto.OCULTADO, resultadoExclusao);
		assertTrue(produtos.containsKey(produtosPorNome.get(nome)));
	}

	@Entao("o produto {string} passa a ter visibilidade {string}")
	public void o_produto_passa_a_ter_visibilidade(String nome, String visibilidade) {
		semErro();
		assertEquals(Visibilidade.valueOf(visibilidade), produto(nome).getVisibilidade());
	}

	@Entao("o produto {string} continua registrado no banco, mas indisponível para compra")
	public void o_produto_continua_registrado_mas_indisponivel(String nome) {
		var produto = produto(nome);
		assertFalse(produto.disponivelParaCompra());
		assertEquals(Visibilidade.OCULTO, vitrine.get(produto.getSku()).getVisibilidade());
		assertFalse(retiradosDaVitrine.contains(produto.getSku()));
	}

	@Quando("eu oculto o produto {string}")
	public void eu_oculto_o_produto(String nome) {
		var id = idProduto(nome);
		executarCapturando(() -> produtoServico.ocultar(id));
	}

	@Quando("eu reexibo o produto {string}")
	public void eu_reexibo_o_produto(String nome) {
		var id = idProduto(nome);
		executarCapturando(() -> produtoServico.reexibir(id));
	}

	// ---------------------------------------------------------------- RN006: esgotar com auditoria

	@Quando("eu esgoto o produto {string} com o motivo {string} e Avise-me {string}")
	public void eu_esgoto_o_produto_com_o_motivo(String nome, String motivo, String aviseMe) {
		var id = idProduto(nome);
		executarCapturando(() -> produtoServico.esgotar(id, Optional.of(MotivoEsgotamento.valueOf(motivo)),
				"habilitado".equals(aviseMe)));
	}

	@Entao("o produto {string} passa a ter estoque {string} e visibilidade {string}")
	public void o_produto_passa_a_ter_estoque_e_visibilidade(String nome, String estoque, String visibilidade) {
		semErro();
		var produto = produto(nome);
		assertEquals(Integer.parseInt(estoque), produto.getEstoque());
		assertEquals(Visibilidade.valueOf(visibilidade), produto.getVisibilidade());
		assertEquals(produto, vitrine.get(produto.getSku()), "Vitrine da loja desatualizada");
	}

	@Entao("é gerado um ajuste de estoque do tipo {string} com o motivo {string}, quantidade anterior {string} e um código de auditoria único")
	public void e_gerado_um_ajuste_de_esgotamento(String tipo, String motivo, String anterior) {
		var produto = produto(ultimoProduto);
		var ajuste = ultimoAjusteDoTipo(produto, TipoAjusteEstoque.valueOf(tipo));
		assertEquals(Optional.of(MotivoEsgotamento.valueOf(motivo)), ajuste.motivo());
		assertEquals(Integer.parseInt(anterior), ajuste.quantidadeAnterior());
		assertEquals(0, ajuste.quantidadeNova());
		assertTrue(ajuste.codigoAuditoria().toString().startsWith(CodigoAuditoria.PREFIXO));
		var codigos = produtos.values().stream().flatMap(p -> p.getAjustesEstoque().stream())
				.map(a -> a.codigoAuditoria().toString()).toList();
		assertEquals(codigos.size(), new HashSet<>(codigos).size(), "Códigos de auditoria repetidos");
	}

	@Entao("o botão Avise-me do produto {string} fica {string}")
	public void o_botao_avise_me_do_produto_fica(String nome, String estado) {
		assertEquals("habilitado".equals(estado), produto(nome).isAviseMeHabilitado());
	}

	@Quando("eu tento esgotar o produto {string} sem informar o motivo")
	public void eu_tento_esgotar_o_produto_sem_informar_o_motivo(String nome) {
		var id = idProduto(nome);
		executarCapturando(() -> produtoServico.esgotar(id, Optional.empty(), true));
	}

	@Entao("o esgotamento é rejeitado porque o motivo é obrigatório")
	public void o_esgotamento_e_rejeitado_porque_o_motivo_e_obrigatorio() {
		var erro = erroEsperado(IllegalArgumentException.class);
		assertEquals(Produto.MOTIVO_OBRIGATORIO, erro.getMessage());
		assertTrue(eventos.isEmpty());
	}

	@Entao("o produto {string} continua com estoque {string} e visibilidade {string}")
	public void o_produto_continua_com_estoque_e_visibilidade(String nome, String estoque, String visibilidade) {
		var produto = produto(nome);
		assertEquals(Integer.parseInt(estoque), produto.getEstoque());
		assertEquals(Visibilidade.valueOf(visibilidade), produto.getVisibilidade());
		assertEquals(1, produto.getAjustesEstoque().size(), "Nenhum ajuste novo deveria ter sido gravado");
	}

	// ---------------------------------------------------------------- RN007: movimentação automática

	@Quando("o pedido {string} com {string} unidades do produto {string} é pago")
	public void o_pedido_com_unidades_do_produto_e_pago(String pedido, String quantidade, String nome) {
		var sku = produto(nome).getSku();
		var itens = Map.of(sku, Integer.parseInt(quantidade));
		pedidos.put(pedido, itens);
		ContextoUsuarioAdm.definirAdministrador(false);
		executarCapturando(() -> movimentacaoServico.baixarPorVenda(pedido, itens));
		semErro();
		movimentacaoServico.baixarPorVenda(pedido, itens);
	}

	@Entao("o produto {string} passa a ter estoque {string}")
	public void o_produto_passa_a_ter_estoque(String nome, String estoque) {
		semErro();
		var produto = produto(nome);
		assertEquals(Integer.parseInt(estoque), produto.getEstoque());
		assertEquals(produto.getEstoque(), vitrine.get(produto.getSku()).getEstoque());
	}

	@Entao("é gerado um ajuste de estoque do tipo {string} de {string} unidades referente ao pedido {string}")
	public void e_gerado_um_ajuste_referente_ao_pedido(String tipo, String quantidade, String pedido) {
		var produto = produto(ultimoProduto);
		var tipoAjuste = TipoAjusteEstoque.valueOf(tipo);
		var ajustes = produto.getAjustesEstoque().stream().filter(a -> a.referenteAoPedido(tipoAjuste, pedido))
				.toList();
		assertEquals(1, ajustes.size(), "A movimentação deve ser idempotente por pedido");
		assertEquals(Integer.parseInt(quantidade), ajustes.getFirst().quantidadeMovimentada());
		assertTrue(ajustes.getFirst().administrador().isEmpty(), "Movimentação automática não tem administrador");
	}

	@Dado("que o pedido {string} com {string} unidades do produto {string} foi pago")
	public void que_o_pedido_com_unidades_do_produto_foi_pago(String pedido, String quantidade, String nome) {
		var produto = produto(nome);
		var unidades = Integer.parseInt(quantidade);
		var venda = new AjusteEstoque(CodigoAuditoria.gerar(), TipoAjusteEstoque.VENDA,
				produto.getEstoque() + unidades, produto.getEstoque(), Optional.empty(), Optional.of(pedido),
				Optional.empty(), AGORA);
		var ajustes = new ArrayList<>(produto.getAjustesEstoque());
		ajustes.add(venda);
		produtos.put(produto.getIdentificador().orElseThrow(),
				new Produto(produto.getIdentificador(), produto.getSku(), produto.getNome(), produto.getDescricao(),
						produto.getCategoria(), produto.getAcabamento(), produto.getColecao(), produto.getCarta(),
						produto.getDeck(), produto.getPreco(), produto.getPrecoMinimo(), produto.getEstoque(),
						produto.getVisibilidade(), produto.isAviseMeHabilitado(), produto.getHistoricoPrecos(),
						ajustes));
		pedidos.put(pedido, Map.of(produto.getSku(), unidades));
	}

	@Quando("o pedido {string} sofre {string}")
	public void o_pedido_sofre(String pedido, String operacao) {
		assertTrue(OPERACOES_DE_DEVOLUCAO.contains(operacao), "Operação desconhecida: " + operacao);
		var skus = pedidos.get(pedido).keySet();
		ContextoUsuarioAdm.definirAdministrador(false);
		executarCapturando(() -> movimentacaoServico.devolverPorPedido(pedido, skus));
		semErro();
		movimentacaoServico.devolverPorPedido(pedido, skus);
	}

	@Quando("eu reponho {string} unidades do produto {string}")
	public void eu_reponho_unidades_do_produto(String quantidade, String nome) {
		var id = idProduto(nome);
		executarCapturando(() -> produtoServico.repor(id, Integer.parseInt(quantidade)));
	}

	@Entao("é gerado um ajuste de estoque do tipo {string} de {string} unidades")
	public void e_gerado_um_ajuste_de_estoque_do_tipo_de_unidades(String tipo, String quantidade) {
		semErro();
		var produto = produto(ultimoProduto);
		var ajuste = ultimoAjusteDoTipo(produto, TipoAjusteEstoque.valueOf(tipo));
		assertEquals(Integer.parseInt(quantidade), ajuste.quantidadeMovimentada());
		assertEquals(produto.getEstoque(), ajuste.quantidadeNova());
		assertEquals(Optional.of(new UsuarioIdentificador(ADMINISTRADOR)), ajuste.administrador());
	}
}

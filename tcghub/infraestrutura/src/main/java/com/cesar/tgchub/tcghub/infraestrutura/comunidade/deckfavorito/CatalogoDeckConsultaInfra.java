package com.cesar.tgchub.tcghub.infraestrutura.comunidade.deckfavorito;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import com.cesar.tgchub.tcghub.dominio.adm.carta.Carta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CorCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.TipoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.spi.ICartaRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.spi.IColecaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.deck.Deck;
import com.cesar.tgchub.tcghub.dominio.adm.deck.spi.IDeckRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.FiltroProdutoCatalogo;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICatalogoCartaConsulta;
import com.cesar.tgchub.tcghub.dominio.comunidade.deckfavorito.ComposicaoDeck;
import com.cesar.tgchub.tcghub.dominio.comunidade.deckfavorito.DeckIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.deckfavorito.ItemComposicaoDeck;
import com.cesar.tgchub.tcghub.dominio.comunidade.deckfavorito.spi.ICatalogoDeckConsulta;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaColecaoResumo;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

/**
 * Implementação real do contrato {@link ICatalogoDeckConsulta} conectada
 * exclusivamente aos repositórios do catálogo administrativo ({@code adm/catalogo})
 * sem acoplamento ao banco da loja, mediada por {@code CatalogoDeckProxy}.
 */
public class CatalogoDeckConsultaInfra implements ICatalogoDeckConsulta {
	private static final String BASE_IMG = "https://optcgapi.com/media/static/Card_Images/";

	private static final Map<TipoCarta, String> TIPOS_OPTCG = Map.of(TipoCarta.LIDER, "Leader", TipoCarta.PERSONAGEM,
			"Character", TipoCarta.EVENTO, "Event", TipoCarta.PALCO, "Stage", TipoCarta.DON, "DON!!");

	private static final Map<CorCarta, String> CORES_PT = Map.of(CorCarta.VERMELHO, "Vermelho", CorCarta.VERDE,
			"Verde", CorCarta.AZUL, "Azul", CorCarta.ROXO, "Roxo", CorCarta.PRETO, "Preto", CorCarta.AMARELO,
			"Amarelo");

	private static final Map<String, List<String>> ALIASES_COR = Map.ofEntries(
			Map.entry("vermelho", List.of("vermelho", "red")),
			Map.entry("red", List.of("vermelho", "red")),
			Map.entry("verde", List.of("verde", "green")),
			Map.entry("green", List.of("verde", "green")),
			Map.entry("azul", List.of("azul", "blue")),
			Map.entry("blue", List.of("azul", "blue")),
			Map.entry("roxo", List.of("roxo", "purple")),
			Map.entry("purple", List.of("roxo", "purple")),
			Map.entry("preto", List.of("preto", "black")),
			Map.entry("black", List.of("preto", "black")),
			Map.entry("amarelo", List.of("amarelo", "yellow")),
			Map.entry("yellow", List.of("amarelo", "yellow")));

	private final IDeckRepositorio deckRepositorio;
	private final ICartaRepositorio cartaRepositorio;
	private final IColecaoRepositorio colecaoRepositorio;
	private final IProdutoRepositorio produtoRepositorio;
	private final ICatalogoCartaConsulta catalogoCartaConsulta;

	public CatalogoDeckConsultaInfra(IDeckRepositorio deckRepositorio, ICartaRepositorio cartaRepositorio,
			IColecaoRepositorio colecaoRepositorio, IProdutoRepositorio produtoRepositorio,
			ICatalogoCartaConsulta catalogoCartaConsulta) {
		this.deckRepositorio = Objects.requireNonNull(deckRepositorio, "O repositório de decks é obrigatório");
		this.cartaRepositorio = Objects.requireNonNull(cartaRepositorio, "O repositório de cartas é obrigatório");
		this.colecaoRepositorio = Objects.requireNonNull(colecaoRepositorio, "O repositório de coleções é obrigatório");
		this.produtoRepositorio = Objects.requireNonNull(produtoRepositorio, "O repositório de produtos é obrigatório");
		this.catalogoCartaConsulta = Objects.requireNonNull(catalogoCartaConsulta,
				"O catálogo de cartas é obrigatório");
	}

	@Override
	public List<ComposicaoDeck> pesquisarAtivos(String termo) {
		Objects.requireNonNull(termo);
		var filtro = termo.trim().toLowerCase(Locale.ROOT);
		var contexto = carregarContextoCatalogo();

		return deckRepositorio.listarTodos().stream()
				.map(deck -> paraComposicao(deck, contexto))
				.filter(ComposicaoDeck::isAtivo)
				.filter(deck -> correspondeTermo(deck, filtro))
				.toList();
	}

	@Override
	public Optional<ComposicaoDeck> buscarPorIdentificador(DeckIdentificador deck) {
		Objects.requireNonNull(deck);
		var admId = new com.cesar.tgchub.tcghub.dominio.adm.deck.DeckIdentificador(deck.toString());
		if (!deckRepositorio.existePorIdentificador(admId)) {
			return Optional.empty();
		}
		var encontrado = deckRepositorio.buscarPorIdentificador(admId);
		return Optional.of(paraComposicao(encontrado, carregarContextoCatalogo()));
	}

	public static boolean correspondeCor(String corDeck, String filtroCor) {
		var filtro = filtroCor.trim().toLowerCase(Locale.ROOT);
		if (filtro.isEmpty()) {
			return true;
		}
		var corNormalizada = corDeck.toLowerCase(Locale.ROOT);
		if (corNormalizada.contains(filtro)) {
			return true;
		}
		var aliases = ALIASES_COR.get(filtro);
		return aliases != null && aliases.stream().anyMatch(corNormalizada::contains);
	}

	private static boolean correspondeTermo(ComposicaoDeck deck, String filtro) {
		if (filtro.isEmpty()) {
			return true;
		}
		return deck.getDeck().toString().toLowerCase(Locale.ROOT).contains(filtro)
				|| deck.getNomeDeck().toLowerCase(Locale.ROOT).contains(filtro)
				|| deck.getLider().toLowerCase(Locale.ROOT).contains(filtro)
				|| deck.getLiderCodigo().toLowerCase(Locale.ROOT).contains(filtro)
				|| correspondeCor(deck.getCor(), filtro);
	}

	private ContextoCatalogo carregarContextoCatalogo() {
		var produtos = produtoRepositorio.listar(FiltroProdutoCatalogo.semFiltros());
		Map<String, List<Produto>> produtosPorDeck = new HashMap<>();
		Map<String, BigDecimal> precoCartaPorCodigo = new HashMap<>();

		for (var produto : produtos) {
			if (produto.getCategoria() == CategoriaProduto.DECK && produto.getDeck().isPresent()) {
				produtosPorDeck.computeIfAbsent(produto.getDeck().get().toString(), k -> new ArrayList<>()).add(produto);
			}
			if (produto.getCategoria() == CategoriaProduto.CARTA_AVULSA && produto.getCarta().isPresent()
					&& produto.getVisibilidade() != Visibilidade.OCULTO) {
				precoCartaPorCodigo.putIfAbsent(produto.getCarta().get().toString().toUpperCase(Locale.ROOT),
						produto.getPreco());
			}
		}
		return new ContextoCatalogo(produtosPorDeck, precoCartaPorCodigo);
	}

	private ComposicaoDeck paraComposicao(Deck deck, ContextoCatalogo contexto) {
		var admDeckId = deck.getIdentificador().orElseThrow().toString();
		var liderItem = montarItemCarta(deck.getLider(), 1, true, contexto);

		var itens = new ArrayList<ItemComposicaoDeck>(1 + deck.getComposicao().size());
		itens.add(liderItem);
		for (var itemAdm : deck.getComposicao()) {
			itens.add(montarItemCarta(itemAdm.carta(), itemAdm.quantidade(), false, contexto));
		}

		var liderRotulo = "%s (%s)".formatted(liderItem.getNomeCarta(), liderItem.getCarta().toString());
		var produtosDoDeck = contexto.produtosPorDeck().getOrDefault(admDeckId, List.of());
		boolean ativo = produtosDoDeck.isEmpty()
				|| produtosDoDeck.stream().anyMatch(p -> p.getVisibilidade() != Visibilidade.OCULTO);

		return new ComposicaoDeck(new DeckIdentificador(admDeckId), deck.getNome(), liderRotulo,
				liderItem.getCarta().toString(), liderItem.getCardImage(), liderItem.getCardColor(), ativo, itens);
	}

	private ItemComposicaoDeck montarItemCarta(CodigoCarta codigoCarta, int quantidade, boolean forcarLider,
			ContextoCatalogo contexto) {
		var codigo = codigoCarta.toString();
		Optional<Carta> cartaAdm = cartaRepositorio.existePorIdentificador(codigoCarta)
				? Optional.of(cartaRepositorio.buscarPorIdentificador(codigoCarta))
				: Optional.empty();
		Optional<CartaColecaoResumo> resumoOptcg = catalogoCartaConsulta
				.buscarCartaPorIdentificador(new CartaIdentificador(codigo));

		var nomeCarta = cartaAdm.map(Carta::getNome)
				.or(() -> resumoOptcg.map(CartaColecaoResumo::getNomeCarta))
				.orElse(codigo);
		var setId = cartaAdm.map(c -> c.getColecao().toString())
				.or(() -> resumoOptcg.map(CartaColecaoResumo::getColecao))
				.orElse(codigo.contains("-") ? codigo.substring(0, codigo.indexOf('-')) : "OP-01");
		var setName = resolverNomeColecao(setId, resumoOptcg);
		var raridade = cartaAdm.map(c -> c.getRaridade().name())
				.or(() -> resumoOptcg.map(CartaColecaoResumo::getRaridade))
				.orElse(forcarLider ? "L" : "C");
		var cor = resolverCorCarta(cartaAdm, resumoOptcg);
		var tipo = forcarLider
				? "Leader"
				: cartaAdm.map(c -> TIPOS_OPTCG.getOrDefault(c.getTipo(), "Character"))
						.or(() -> resumoOptcg.map(CartaColecaoResumo::getTipoCarta))
						.orElse("Character");

		Optional<String> custo = forcarLider
				? resumoOptcg.map(CartaColecaoResumo::getCustoCarta)
				: Optional.of(resumoOptcg.map(CartaColecaoResumo::getCustoCarta).orElse("3"));
		Optional<String> poder = resumoOptcg.map(CartaColecaoResumo::getPoderCarta)
				.or(() -> forcarLider ? Optional.of("5000")
						: ("Character".equals(tipo) ? Optional.of("4000") : Optional.empty()));
		Optional<String> subTipos = resumoOptcg.map(CartaColecaoResumo::getSubTipos);
		Optional<String> counter = resumoOptcg.filter(r -> r.getContraAtaque() > 0)
				.map(r -> Integer.toString(r.getContraAtaque()));
		Optional<String> atributo = resumoOptcg.map(CartaColecaoResumo::getAtributo);

		var precoMercado = resumoOptcg.map(CartaColecaoResumo::getPrecoMercado)
				.or(() -> Optional.ofNullable(contexto.precoCartaPorCodigo().get(codigo.toUpperCase(Locale.ROOT))))
				.orElse(BigDecimal.ZERO);
		var precoInventario = resumoOptcg.map(CartaColecaoResumo::getPrecoInventario).orElse(precoMercado);
		var imagemId = resumoOptcg.map(CartaColecaoResumo::getImagemId).orElse(codigo);
		var imagem = cartaAdm.flatMap(Carta::getImagem)
				.or(() -> resumoOptcg.flatMap(CartaColecaoResumo::getImagem))
				.orElse(BASE_IMG + codigo + ".jpg");

		return new ItemComposicaoDeck(new CartaIdentificador(codigo), nomeCarta, setId, setName, raridade, cor, tipo,
				custo, poder, subTipos, counter, atributo, quantidade, precoMercado, precoInventario, imagemId, imagem);
	}

	private String resolverNomeColecao(String setId, Optional<CartaColecaoResumo> resumoOptcg) {
		var colecaoId = new ColecaoIdentificador(setId);
		if (colecaoRepositorio.existePorIdentificador(colecaoId)) {
			return colecaoRepositorio.buscarPorIdentificador(colecaoId).getNome();
		}
		return resumoOptcg.map(CartaColecaoResumo::getNomeColecao).orElse(setId);
	}

	private static String resolverCorCarta(Optional<Carta> cartaAdm, Optional<CartaColecaoResumo> resumoOptcg) {
		if (cartaAdm.isPresent() && !cartaAdm.get().getCores().isEmpty()) {
			return cartaAdm.get().getCores().stream()
					.map(c -> CORES_PT.getOrDefault(c, c.name()))
					.collect(Collectors.joining("/"));
		}
		return resumoOptcg.map(CartaColecaoResumo::getCor).orElse("Vermelho");
	}

	private record ContextoCatalogo(Map<String, List<Produto>> produtosPorDeck,
			Map<String, BigDecimal> precoCartaPorCodigo) {
	}
}

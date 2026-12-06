package com.cesar.tgchub.tcghub.ui.backend.adm.catalogo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.carta.Carta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CorCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.RaridadeCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.TipoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.spi.ICartaRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.Colecao;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.spi.IColecaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.deck.Deck;
import com.cesar.tgchub.tcghub.dominio.adm.deck.DeckIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.deck.ItemComposicaoDeck;
import com.cesar.tgchub.tcghub.dominio.adm.deck.spi.IDeckRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.BoosterBoxValidacaoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CartaAvulsaValidacaoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.DeckValidacaoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.produto.MovimentacaoEstoqueServico;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IAvisoReposicaoGatilho;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IEventoCatalogoRegistro;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IVitrineLojaSincronizacao;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;

/**
 * Configuração da Gestão do Catálogo (T1, Thiago Medeiros): as três
 * estratégias de validação por categoria (Strategy), o serviço de movimentação
 * automática de estoque (RN007) e a semente inicial do catálogo administrativo.
 */
@Configuration
public class CatalogoAdmConfiguracao {
	private static final UsuarioIdentificador SEMEADOR = new UsuarioIdentificador("a");
	private static final Pattern SUFIXO_CONDICAO = Pattern.compile("\\s*\\((Near Mint|Played)\\)\\s*$");
	private static final BigDecimal FATOR_PRECO_MINIMO = new BigDecimal("0.60");
	private static final Map<String, String> NOMES_COLECOES = Map.of("OP-01", "Romance Dawn", "OP-02",
			"Paramount War", "OP-03", "Pillars of Strength", "OP-05", "Awakening of the New Era", "OP-07",
			"500 Years in the Future", "ST-01", "Starter Deck Straw Hat Crew");
	private static final Map<String, TipoCarta> TIPOS_CARTA = Map.of("Leader", TipoCarta.LIDER, "Character",
			TipoCarta.PERSONAGEM, "Event", TipoCarta.EVENTO, "Stage", TipoCarta.PALCO, "DON!!", TipoCarta.DON);
	private static final String SKU_DECK_ST01 = "PRD-DECK-ST01";
	private static final String NOME_DECK_ST01 = "Starter Deck Straw Hat Crew (ST-01)";
	private static final List<String> PERSONAGENS_ST01 = List.of("Usopp", "Karoo", "Sanji", "Jinbe",
			"Tony Tony.Chopper", "Nami", "Nico Robin", "Nefeltari Vivi", "Franky", "Brook", "Monkey.D.Luffy",
			"Roronoa Zoro", "Shanks");

	@Bean
	CartaAvulsaValidacaoStrategy cartaAvulsaValidacaoStrategy(ICartaRepositorio cartaRepositorio) {
		return new CartaAvulsaValidacaoStrategy(cartaRepositorio);
	}

	@Bean
	BoosterBoxValidacaoStrategy boosterBoxValidacaoStrategy(IColecaoRepositorio colecaoRepositorio) {
		return new BoosterBoxValidacaoStrategy(colecaoRepositorio);
	}

	@Bean
	DeckValidacaoStrategy deckValidacaoStrategy(IDeckRepositorio deckRepositorio,
			ICartaRepositorio cartaRepositorio) {
		return new DeckValidacaoStrategy(deckRepositorio, cartaRepositorio);
	}

	@Bean
	MovimentacaoEstoqueServico movimentacaoEstoqueServico(IProdutoRepositorio produtoRepositorio,
			IEventoCatalogoRegistro eventoRegistro, IVitrineLojaSincronizacao vitrine, IAvisoReposicaoGatilho aviseMe,
			Clock relogio) {
		return new MovimentacaoEstoqueServico(produtoRepositorio, eventoRegistro, vitrine, aviseMe, relogio);
	}

	/**
	 * Semente do catálogo administrativo a partir da vitrine da loja (D1): roda
	 * depois de todos os ApplicationRunner, para que a semente da loja já exista.
	 * Cada produto ativo da loja ganha o seu produto no catálogo com o mesmo SKU,
	 * preço e estoque total, e assim a sincronização posterior não muda a vitrine.
	 */
	@Bean
	ApplicationListener<ApplicationReadyEvent> inicializadorCatalogoAdm(IColecaoRepositorio colecaoRepositorio,
			ICartaRepositorio cartaRepositorio, IDeckRepositorio deckRepositorio,
			IProdutoRepositorio produtoRepositorio, IProdutoLojaRepositorio produtoLojaRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio, Clock relogio) {
		return evento -> {
			var agora = relogio.instant();
			NOMES_COLECOES.forEach((codigo, nome) -> {
				var identificador = new ColecaoIdentificador(codigo);
				if (!colecaoRepositorio.existePorIdentificador(identificador)) {
					colecaoRepositorio.incluir(new Colecao(identificador, nome));
				}
			});
			var deckSt01 = semearDeckSt01(cartaRepositorio, deckRepositorio);
			var vitrine = produtoLojaRepositorio.listarTodosAtivos().stream()
					.sorted(Comparator.comparing(p -> p.getIdentificador().orElseThrow().toString())).toList();
			for (var produtoLoja : vitrine) {
				var sku = new Sku(produtoLoja.getIdentificador().orElseThrow().toString());
				if (produtoRepositorio.buscarPorSku(sku).isPresent()) {
					continue;
				}
				var colecao = produtoLoja.getColecao().map(Object::toString).map(ColecaoIdentificador::new);
				if (colecao.isEmpty() || !colecaoRepositorio.existePorIdentificador(colecao.orElseThrow())) {
					continue;
				}
				var carta = produtoLoja.getCarta().map(c -> semearCarta(cartaRepositorio, produtoLoja, c.toString(),
						colecao.orElseThrow()));
				var categoria = CategoriaProduto.valueOf(produtoLoja.getTipoProduto().name());
				Optional<DeckIdentificador> deck = categoria == CategoriaProduto.DECK && SKU_DECK_ST01.equals(
						sku.toString()) ? Optional.of(deckSt01) : Optional.empty();
				if (categoria == CategoriaProduto.DECK && deck.isEmpty()) {
					continue;
				}
				var identificadorLoja = produtoLoja.getIdentificador().orElseThrow();
				var estoque = disponibilidadeRepositorio.existePorProduto(identificadorLoja)
						? disponibilidadeRepositorio.buscarPorProduto(identificadorLoja).getQuantidadeTotal()
						: 0;
				var preco = produtoLoja.getPrecoAtual();
				produtoRepositorio.incluir(Produto.cadastrar(sku, produtoLoja.getNome(), Optional.empty(), categoria,
						produtoLoja.getCondicao(), colecao.orElseThrow(), carta, deck, preco,
						preco.multiply(FATOR_PRECO_MINIMO).setScale(2, RoundingMode.HALF_UP), estoque,
						Visibilidade.ATIVO, SEMEADOR, agora));
			}
		};
	}

	private static CodigoCarta semearCarta(ICartaRepositorio cartaRepositorio, ProdutoLoja produtoLoja,
			String codigo, ColecaoIdentificador colecao) {
		var codigoCarta = new CodigoCarta(codigo);
		if (!cartaRepositorio.existePorIdentificador(codigoCarta)) {
			var nome = SUFIXO_CONDICAO.matcher(produtoLoja.getNome()).replaceFirst("");
			var tipo = produtoLoja.getTipoCarta().map(TIPOS_CARTA::get).orElse(TipoCarta.PERSONAGEM);
			var raridade = produtoLoja.getRaridade().map(RaridadeCarta::valueOf).orElse(RaridadeCarta.C);
			var cor = produtoLoja.getCor().map(c -> CorCarta.valueOf(c.toUpperCase(Locale.ROOT)))
					.orElse(CorCarta.VERMELHO);
			cartaRepositorio.incluir(new Carta(codigoCarta, nome, tipo, raridade, List.of(cor), colecao,
					Optional.empty()));
		}
		return codigoCarta;
	}

	/** Deck inicial ST-01: líder ST01-001 e 50 cartas de 13 personagens (12 × 4 + 1 × 2). */
	private static DeckIdentificador semearDeckSt01(ICartaRepositorio cartaRepositorio,
			IDeckRepositorio deckRepositorio) {
		var existente = deckRepositorio.buscarPorNome(NOME_DECK_ST01);
		if (existente.isPresent()) {
			return existente.orElseThrow().getIdentificador().orElseThrow();
		}
		var colecao = new ColecaoIdentificador("ST-01");
		var lider = new CodigoCarta("ST01-001");
		if (!cartaRepositorio.existePorIdentificador(lider)) {
			cartaRepositorio.incluir(new Carta(lider, "Monkey.D.Luffy", TipoCarta.LIDER, RaridadeCarta.L,
					List.of(CorCarta.VERMELHO), colecao, Optional.empty()));
		}
		var composicao = new ArrayList<ItemComposicaoDeck>();
		for (int i = 0; i < PERSONAGENS_ST01.size(); i++) {
			var codigo = new CodigoCarta("ST01-%03d".formatted(i + 2));
			if (!cartaRepositorio.existePorIdentificador(codigo)) {
				cartaRepositorio.incluir(new Carta(codigo, PERSONAGENS_ST01.get(i), TipoCarta.PERSONAGEM,
						RaridadeCarta.C, List.of(CorCarta.VERMELHO), colecao, Optional.empty()));
			}
			composicao.add(new ItemComposicaoDeck(codigo, i == PERSONAGENS_ST01.size() - 1 ? 2 : 4));
		}
		return deckRepositorio
				.incluir(new Deck(Optional.empty(), NOME_DECK_ST01, Optional.of(lider), composicao, Deck.TOTAL_CARTAS_DON))
				.getIdentificador().orElseThrow();
	}

}

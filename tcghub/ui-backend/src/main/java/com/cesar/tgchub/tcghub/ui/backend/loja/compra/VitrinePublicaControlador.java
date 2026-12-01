package com.cesar.tgchub.tcghub.ui.backend.loja.compra;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cesar.tgchub.tcghub.dominio.adm.abertura.Abertura;
import com.cesar.tgchub.tcghub.dominio.adm.abertura.spi.IAberturaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.TipoProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.ui.backend.loja.compra.CatalogoLojaControlador.ProdutoLojaRecurso;

import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "loja/vitrine")
public class VitrinePublicaControlador {
	private static final List<Integer> ABERTURAS_DESTAQUE = List.of(26, 20, 1);
	private static final Set<String> CARTAS_MAIS_FAMOSAS = Set.of("OP05-119", "OP01-120", "OP01-001", "OP01-003",
			"OP02-013", "OP03-123");
	private static final Set<String> CARTAS_WAIFUS = Set.of("OP07-038", "OP01-016", "OP01-121", "OP01-017", "OP02-120");

	private final IProdutoLojaRepositorio produtoLojaRepositorio;
	private final CatalogoLojaControlador catalogoLojaControlador;
	private final IAberturaRepositorio aberturaRepositorio;

	public VitrinePublicaControlador(IProdutoLojaRepositorio produtoLojaRepositorio,
			CatalogoLojaControlador catalogoLojaControlador, IAberturaRepositorio aberturaRepositorio) {
		this.produtoLojaRepositorio = Objects.requireNonNull(produtoLojaRepositorio);
		this.catalogoLojaControlador = Objects.requireNonNull(catalogoLojaControlador);
		this.aberturaRepositorio = Objects.requireNonNull(aberturaRepositorio);
	}

	@GetMapping
	public VitrinePublicaRecurso obterVitrine() {
		var bannerSlides = montarBannerSlides();
		var produtos = produtoLojaRepositorio.listarTodosAtivos().stream()
				.map(catalogoLojaControlador::paraProdutoRecurso)
				.toList();

		// Deduplica cartas por cartaId mantendo a variante Near Mint (ou mais cara) para a vitrine
		Map<String, ProdutoLojaRecurso> cartasUnicas = new LinkedHashMap<>();
		for (var p : produtos) {
			if (p.cartaId() != null) {
				var existente = cartasUnicas.get(p.cartaId());
				if (existente == null || ("Near Mint".equalsIgnoreCase(p.condicao())
						&& !"Near Mint".equalsIgnoreCase(existente.condicao()))) {
					cartasUnicas.put(p.cartaId(), p);
				}
			}
		}

		var maisBemAvaliadas = cartasUnicas.values().stream()
				.sorted(Comparator.comparing(ProdutoLojaRecurso::mediaAvaliacao).reversed()
						.thenComparing(Comparator.comparingInt(ProdutoLojaRecurso::quantidadeAvaliacoes).reversed())
						.thenComparing(ProdutoLojaRecurso::precoAtual, Comparator.reverseOrder()))
				.limit(4)
				.toList();

		var maisFamosas = cartasUnicas.values().stream()
				.filter(p -> p.cartaId() != null && CARTAS_MAIS_FAMOSAS.contains(p.cartaId()))
				.sorted(Comparator.comparing(ProdutoLojaRecurso::precoAtual).reversed())
				.limit(6)
				.toList();

		var waifus = cartasUnicas.values().stream()
				.filter(p -> p.cartaId() != null && CARTAS_WAIFUS.contains(p.cartaId()))
				.sorted(Comparator.comparing(ProdutoLojaRecurso::precoAtual).reversed())
				.toList();

		var seladosEDecks = produtos.stream()
				.filter(p -> TipoProdutoLoja.BOOSTER_BOX.name().equals(p.tipoProduto())
						|| TipoProdutoLoja.DECK.name().equals(p.tipoProduto()))
				.toList();

		var secoes = List.of(
				new SecaoTematicaRecurso("mais-bem-avaliadas", "Mais Bem Avaliadas",
						"Cartas com melhores notas verificadas da comunidade", "/catalogo", maisBemAvaliadas),
				new SecaoTematicaRecurso("mais-famosas", "Mais Famosas",
						"Ícones de One Piece TCG mais procurados por colecionadores", "/catalogo?ordenacao=MAIOR_PRECO",
						maisFamosas),
				new SecaoTematicaRecurso("waifus", "Waifus",
						"Seleção oficial de personagens icônicas do universo One Piece", "/catalogo", waifus),
				new SecaoTematicaRecurso("selados-e-decks", "Boosters & Starter Decks",
						"Produtos selados e decks prontos para jogar", "/catalogo?tipo=Booster", seladosEDecks));

		return new VitrinePublicaRecurso(bannerSlides, secoes);
	}

	private List<BannerSlideRecurso> montarBannerSlides() {
		List<BannerSlideRecurso> slides = new ArrayList<>();
		slides.add(new BannerSlideRecurso("promo-grand-line", "PROMOCAO", "DESTAQUE GRAND LINE",
				"Monkey.D.Luffy — Manga SEC", "Awakening of the New Era • Oferta Especial",
				"/banners/promo-grand-line.png", "https://optcgapi.com/media/static/Card_Images/OP05-119_p1.jpg", null,
				new BigDecimal("590.00"), new BigDecimal("490.00"), "Ver Promoção no Catálogo",
				"/catalogo/PRD-OP05-119-NM", null, null, null));

		var ativas = aberturaRepositorio.listarPorStatus(true);
		Map<Integer, Abertura> porNumero = new LinkedHashMap<>();
		for (var ab : ativas) {
			porNumero.put(ab.getNumeroValor(), ab);
		}
		List<Abertura> selecionadas = new ArrayList<>();
		for (int num : ABERTURAS_DESTAQUE) {
			var ab = porNumero.get(num);
			if (ab != null) {
				selecionadas.add(ab);
			}
		}
		if (selecionadas.size() < 3) {
			for (var ab : ativas) {
				if (selecionadas.size() >= 3) {
					break;
				}
				if (selecionadas.stream().noneMatch(s -> s.getNumeroValor() == ab.getNumeroValor())) {
					selecionadas.add(ab);
				}
			}
		}

		for (var ab : selecionadas) {
			slides.add(new BannerSlideRecurso("op-" + ab.getNumeroValor(), "ABERTURA_VIDEO",
					"OP. " + ab.getNumeroValor() + " • ANIMETHEMES", ab.getNome(),
					ab.getArtista() + " • Episódios " + ab.getEpisodios(), ab.getImagem(), null, ab.getVideo(), null,
					null, "Explorar Aberturas", "/comunidade/aberturas", ab.getNumeroValor(), ab.getArtista(),
					ab.getEpisodios()));
		}
		return slides;
	}

	public record BannerSlideRecurso(String id, String tipo, String badge, String titulo, String subtitulo,
			String imagemFundo, @Nullable String imagemCarta, @Nullable String videoUrl,
			@Nullable BigDecimal precoOriginal, @Nullable BigDecimal precoPromocional, String ctaTexto, String ctaLink,
			@Nullable Integer aberturaNumero, @Nullable String artista, @Nullable String episodios) {
	}

	public record SecaoTematicaRecurso(String id, String titulo, String subtitulo, String ctaLink,
			List<ProdutoLojaRecurso> produtos) {
	}

	public record VitrinePublicaRecurso(List<BannerSlideRecurso> bannerSlides,
			List<SecaoTematicaRecurso> secoesTematicas) {
	}
}

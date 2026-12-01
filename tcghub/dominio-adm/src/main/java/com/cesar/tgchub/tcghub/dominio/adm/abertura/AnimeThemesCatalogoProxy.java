package com.cesar.tgchub.tcghub.dominio.adm.abertura;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.adm.abertura.spi.IAnimeThemesConsulta;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public final class AnimeThemesCatalogoProxy implements IAnimeThemesCatalogoProxy {
	private static final Duration TTL_PADRAO = Duration.ofMinutes(30);
	private static final String BANNER_ONE_PIECE = "https://s4.anilist.co/file/anilistcdn/media/anime/banner/21-wf37VakJmZqs.jpg";
	private static final String COVER_ONE_PIECE = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/large/bx21-ELSYx3yMPcKM.jpg";
	private static final String STILL_OP_ACE = "https://img1.ak.crunchyroll.com/i/spire2-tmb/95c51c473c159ff872b70fd66130bd311394836164_full.jpg";
	private static final String STILL_OP_ROBIN = "https://img1.ak.crunchyroll.com/i/spire4-tmb/d80b3fbce742e6deb4d2caf37d08ca6e1395451246_full.jpg";
	private static final String STILL_OP_ALUBARNA = "https://img1.ak.crunchyroll.com/i/spire3-tmb/c2b6d2b272d1e4540c281948a0333f741395450563_full.jpg";
	private static final String STILL_OP_CHOPPER = "https://img1.ak.crunchyroll.com/i/spire1-tmb/ee5d997043bd977beb1a335724a5d45d1394836309_full.jpg";
	private static final String STILL_OP_ROYAL = "https://img1.ak.crunchyroll.com/i/spire4-tmb/b6888351895dc46598deb78d8d0b708c1395450706_full.jpg";
	private static final String STILL_OP_NIGHTMARE = "https://img1.ak.crunchyroll.com/i/spire3-tmb/f37c688368d79ad91fce89f59f283da31395450861_full.jpg";
	private static final String STILL_OP_USOPP = "https://img1.ak.crunchyroll.com/i/spire1-tmb/bdd85282f30723e2f63d1a66845f9cbc1394835379_full.jpg";
	private static final String STILL_OP_ISLAND = "https://img1.ak.crunchyroll.com/i/spire3-tmb/9b0bf7c4335ac47971e6f83921f655eb1394835098_full.jpg";

	private static final List<AberturaCatalogoExterno> CATALOGO_CANONICO_FALLBACK = List.of(
			itemFallback(1, "We Are!", "Hiroshi Kitadani", "1 a 47", BANNER_ONE_PIECE),
			itemFallback(2, "Believe", "Folder5", "48 a 115", STILL_OP_ACE),
			itemFallback(3, "Hikari e", "The Babystars", "116 a 168", STILL_OP_ROBIN),
			itemFallback(4, "BON VOYAGE!", "BON-BON BLANCO", "169 a 206", STILL_OP_ISLAND),
			itemFallback(5, "Kokoro no Chizu", "BOYSTYLE", "207 a 263", STILL_OP_USOPP),
			itemFallback(6, "Brand New World", "D-51", "264 a 278", STILL_OP_ALUBARNA),
			itemFallback(7, "We Are! (Straw Hat Pirates Ver.)", "Straw Hat Pirates", "279 a 283", BANNER_ONE_PIECE),
			itemFallback(8, "Crazy Rainbow", "Tackey & Tsubasa", "284 a 325", STILL_OP_CHOPPER),
			itemFallback(9, "Jungle P", "5050", "326 a 372", STILL_OP_ISLAND),
			itemFallback(10, "We Are! (Remix)", "TVXQ", "373 a 394", BANNER_ONE_PIECE),
			itemFallback(11, "Share The World", "TVXQ", "395 a 425", STILL_OP_ACE),
			itemFallback(12, "Kaze wo Sagashite", "Mari Yaguchi with Straw Hat", "426 a 458", STILL_OP_ROBIN),
			itemFallback(13, "One Day", "The ROOTLESS", "459 a 492", STILL_OP_ROYAL),
			itemFallback(14, "Fight Together", "Namie Amuro", "493 a 516", STILL_OP_ALUBARNA),
			itemFallback(15, "We Go!", "Hiroshi Kitadani", "517 a 590", STILL_OP_CHOPPER),
			itemFallback(16, "HANDS UP!", "Kota Shinzato", "591 a 628", STILL_OP_USOPP),
			itemFallback(17, "Wake up!", "AAA", "629 a 686", STILL_OP_ISLAND),
			itemFallback(18, "Hard Knock Days", "GENERATIONS from EXILE TRIBE", "687 a 746", STILL_OP_ACE),
			itemFallback(19, "We Can!", "Kishidan & Hiroshi Kitadani", "747 a 806", BANNER_ONE_PIECE),
			itemFallback(20, "Hope", "Namie Amuro", "807 a 855", STILL_OP_ROYAL),
			itemFallback(21, "Super Powers", "V6", "856 a 891", STILL_OP_ALUBARNA),
			itemFallback(22, "OVER THE TOP", "Hiroshi Kitadani", "892 a 934", STILL_OP_NIGHTMARE),
			itemFallback(23, "DREAMIN' ON", "Da-iCE", "935 a 999", STILL_OP_ROBIN),
			itemFallback(24, "PAINT", "I Don't Like Mondays.", "1000 a 1073", COVER_ONE_PIECE),
			itemFallback(25, "Saikou Toutatsuten", "SEKAI NO OWARI", "1074 a 1088", BANNER_ONE_PIECE),
			itemFallback(26, "UUUUUS!", "Hiroshi Kitadani", "1089 a 1122", COVER_ONE_PIECE));

	private final ISegurancaServico segurancaServico;
	private final IAnimeThemesConsulta consulta;
	private final Clock clock;
	private final Duration ttl;

	private @Nullable List<AberturaCatalogoExterno> cache;
	private @Nullable Instant cacheExpiracao;

	public AnimeThemesCatalogoProxy(ISegurancaServico segurancaServico, IAnimeThemesConsulta consulta) {
		this(segurancaServico, consulta, Clock.systemUTC(), TTL_PADRAO);
	}

	public AnimeThemesCatalogoProxy(ISegurancaServico segurancaServico, IAnimeThemesConsulta consulta, Clock clock,
			Duration ttl) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.consulta = Objects.requireNonNull(consulta);
		this.clock = Objects.requireNonNull(clock);
		this.ttl = Objects.requireNonNull(ttl);
	}

	@Override
	public List<AberturaCatalogoExterno> pesquisar(String termo) {
		Objects.requireNonNull(termo);
		if (!segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())) {
			throw new NaoAutorizadoExcecao("Apenas administradores podem consultar o catálogo AnimeThemes");
		}

		var catalogo = obterCatalogoEmCache();
		var filtro = termo.trim().toLowerCase(Locale.ROOT);
		if (filtro.isEmpty()) {
			return catalogo;
		}
		var filtroSemOp = filtro.startsWith("op") ? filtro.substring(2).replace("#", "").trim() : filtro.replace("#", "").trim();

		return catalogo.stream().filter(item -> {
			var numeroTexto = Integer.toString(item.getNumero());
			var slug = "op" + numeroTexto;
			return numeroTexto.equals(filtroSemOp)
					|| slug.contains(filtro)
					|| item.getNome().toLowerCase(Locale.ROOT).contains(filtro)
					|| item.getArtista().toLowerCase(Locale.ROOT).contains(filtro)
					|| item.getEpisodios().toLowerCase(Locale.ROOT).contains(filtro);
		}).toList();
	}

	private synchronized List<AberturaCatalogoExterno> obterCatalogoEmCache() {
		var agora = clock.instant();
		if (cache != null && cacheExpiracao != null && agora.isBefore(cacheExpiracao)) {
			return cache;
		}
		List<AberturaCatalogoExterno> carregado;
		try {
			var resposta = consulta.listarAberturasOnePiece();
			carregado = (resposta != null && !resposta.isEmpty())
					? resposta.stream().sorted(Comparator.comparingInt(AberturaCatalogoExterno::getNumero)).toList()
					: CATALOGO_CANONICO_FALLBACK;
		} catch (RuntimeException excecao) {
			carregado = CATALOGO_CANONICO_FALLBACK;
		}
		this.cache = carregado;
		this.cacheExpiracao = agora.plus(ttl);
		return carregado;
	}

	public static List<AberturaCatalogoExterno> catalogoCanonicoFallback() {
		return CATALOGO_CANONICO_FALLBACK;
	}

	private static AberturaCatalogoExterno itemFallback(int numero, String nome, String artista, String episodios,
			String imagem) {
		return new AberturaCatalogoExterno(numero, nome, artista, episodios, imagem,
				"https://v.animethemes.moe/OnePiece-OP" + numero + ".webm", AberturaCatalogoExterno.ORIGEM_FALLBACK);
	}
}

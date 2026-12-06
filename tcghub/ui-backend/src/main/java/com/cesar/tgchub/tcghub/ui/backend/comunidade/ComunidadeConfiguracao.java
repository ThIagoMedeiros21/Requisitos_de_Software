package com.cesar.tgchub.tcghub.ui.backend.comunidade;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.IUsuarioContaRepositorio;
import com.cesar.tgchub.tcghub.dominio.UsuarioConta;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.abertura.Abertura;
import com.cesar.tgchub.tcghub.dominio.adm.abertura.AnimeThemesCatalogoProxy;
import com.cesar.tgchub.tcghub.dominio.adm.abertura.IAnimeThemesCatalogoProxy;
import com.cesar.tgchub.tcghub.dominio.adm.abertura.spi.IAberturaRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.abertura.spi.IAnimeThemesConsulta;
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
import com.cesar.tgchub.tcghub.dominio.adm.deck.ItemComposicaoDeck;
import com.cesar.tgchub.tcghub.dominio.adm.deck.spi.IDeckRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.aberturapreferida.AberturaPreferida;
import com.cesar.tgchub.tcghub.dominio.comunidade.aberturapreferida.AberturaPreferidaPrivacidadeProxy;
import com.cesar.tgchub.tcghub.dominio.comunidade.aberturapreferida.AberturaPreferidaServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.aberturapreferida.IAberturaPreferidaPrivacidadeProxy;
import com.cesar.tgchub.tcghub.dominio.comunidade.aberturapreferida.spi.IAberturaPreferidaRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.amizade.spi.IAmizadeRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.avaliacaoproduto.AvaliacaoElegibilidadeProxy;
import com.cesar.tgchub.tcghub.dominio.comunidade.avaliacaoproduto.AvaliacaoProduto;
import com.cesar.tgchub.tcghub.dominio.comunidade.avaliacaoproduto.AvaliacaoProdutoServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.avaliacaoproduto.IAvaliacaoElegibilidadeProxy;
import com.cesar.tgchub.tcghub.dominio.comunidade.avaliacaoproduto.NotaAvaliacao;
import com.cesar.tgchub.tcghub.dominio.comunidade.avaliacaoproduto.spi.IAvaliacaoProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CondicaoCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CotacaoReferencia;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.IdiomaCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ItemColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.IColecaoPessoalRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICotacaoReferenciaRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.CompraVerificada;
import com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.spi.ICompraVerificadaRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.deckfavorito.CatalogoDeckProxy;
import com.cesar.tgchub.tcghub.dominio.comunidade.deckfavorito.DeckFavorito;
import com.cesar.tgchub.tcghub.dominio.comunidade.deckfavorito.DeckIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.deckfavorito.ICatalogoDeckProxy;
import com.cesar.tgchub.tcghub.dominio.comunidade.deckfavorito.spi.ICatalogoDeckConsulta;
import com.cesar.tgchub.tcghub.dominio.comunidade.deckfavorito.spi.IDeckFavoritoRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.Apelido;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.IPerfilComunitarioVisibilidadeProxy;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.PerfilComunitario;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.PerfilComunitarioServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.PerfilComunitarioVisibilidadeProxy;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.spi.IColecaoCartaConsulta;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.spi.IPerfilComunitarioRepositorio;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

@Configuration
public class ComunidadeConfiguracao {
	@Bean
	IAnimeThemesCatalogoProxy animeThemesCatalogoProxy(ISegurancaServico segurancaServico,
			IAnimeThemesConsulta animeThemesConsulta) {
		return new AnimeThemesCatalogoProxy(segurancaServico, animeThemesConsulta);
	}
	@Bean
	IPerfilComunitarioVisibilidadeProxy perfilComunitarioVisibilidadeProxy(PerfilComunitarioServico servico,
			IColecaoCartaConsulta colecaoCartaConsulta) {
		return new PerfilComunitarioVisibilidadeProxy(servico, colecaoCartaConsulta);
	}

	@Bean
	ICatalogoDeckProxy catalogoDeckProxy(ICatalogoDeckConsulta catalogoDeckConsulta) {
		return new CatalogoDeckProxy(catalogoDeckConsulta);
	}

	@Bean
	IAberturaPreferidaPrivacidadeProxy aberturaPreferidaPrivacidadeProxy(AberturaPreferidaServico servico,
			IAberturaPreferidaRepositorio preferidaRepositorio, IAberturaRepositorio aberturaRepositorio,
			IAmizadeRepositorio amizadeRepositorio) {
		return new AberturaPreferidaPrivacidadeProxy(servico, preferidaRepositorio, aberturaRepositorio,
				amizadeRepositorio);
	}

	@Bean
	IAvaliacaoElegibilidadeProxy avaliacaoElegibilidadeProxy(AvaliacaoProdutoServico servico,
			ICompraVerificadaRepositorio compraVerificadaRepositorio) {
		return new AvaliacaoElegibilidadeProxy(servico, compraVerificadaRepositorio);
	}

	@Bean
	ApplicationRunner inicializadorPerfisComunidade(IUsuarioContaRepositorio contaRepositorio,
			IPerfilComunitarioRepositorio perfilRepositorio, IDeckFavoritoRepositorio deckFavoritoRepositorio,
			IAberturaRepositorio aberturaRepositorio, IAberturaPreferidaRepositorio aberturaPreferidaRepositorio,
			ICompraVerificadaRepositorio compraVerificadaRepositorio,
			IAvaliacaoProdutoRepositorio avaliacaoProdutoRepositorio,
			IColecaoPessoalRepositorio colecaoPessoalRepositorio,
			ICotacaoReferenciaRepositorio cotacaoReferenciaRepositorio, PasswordEncoder codificadorSenha) {
		return args -> {
			criarContaEPerfilSeAusente(contaRepositorio, perfilRepositorio, codificadorSenha, "lucas",
					"lucas@tcghub.com", "lucas", Autorizacao.USUARIO, "LuffyBR", "Recife",
					"Colecionador de One Piece TCG e jogador de torneios locais.",
					List.of(new CartaIdentificador("OP01-001"), new CartaIdentificador("OP01-016")));
			criarContaEPerfilSeAusente(contaRepositorio, perfilRepositorio, codificadorSenha, "ricardo",
					"ricardo@tcghub.com", "ricardo", Autorizacao.USUARIO, "ZoroTC", "Olinda",
					"Foco em decks agressivos vermelhos e trocas presenciais.",
					List.of(new CartaIdentificador("OP01-025")));
			criarContaEPerfilSeAusente(contaRepositorio, perfilRepositorio, codificadorSenha, "thiago",
					"thiago@tcghub.com", "thiago", Autorizacao.USUARIO, "SanjiOP", "Recife",
					"Colecionando coleções clássicas OP-01 a OP-05.", List.of());
			criarContaEPerfilSeAusente(contaRepositorio, perfilRepositorio, codificadorSenha, "u", "u@tcghub.com", "u",
					Autorizacao.USUARIO, "ColecionadorU", "Recife", "Perfil padrão de testes do TCGHub.",
					List.of(new CartaIdentificador("OP01-001")));
			criarContaEPerfilSeAusente(contaRepositorio, perfilRepositorio, codificadorSenha, "a", "admin@tcghub.com",
					"a", Autorizacao.ADMINISTRADOR, "AdminTCGHub", "Recife",
					"Conta administrativa oficial do TCGHub.", List.of());

			criarAberturasOficiaisSeAusentes(aberturaRepositorio);
			criarAberturaPreferidaSeAusente(aberturaRepositorio, aberturaPreferidaRepositorio, "lucas", 1);
			criarAberturaPreferidaSeAusente(aberturaRepositorio, aberturaPreferidaRepositorio, "ricardo", 1);
			criarAberturaPreferidaSeAusente(aberturaRepositorio, aberturaPreferidaRepositorio, "thiago", 22);

			criarComprasEAvaliacoesIniciaisSeAusentes(compraVerificadaRepositorio, avaliacaoProdutoRepositorio);
			criarCotacoesReferenciaIniciaisSeAusentes(cotacaoReferenciaRepositorio);
			criarColecoesPessoaisIniciaisSeAusentes(colecaoPessoalRepositorio);
		};
	}

	private static void criarCotacoesReferenciaIniciaisSeAusentes(
			ICotacaoReferenciaRepositorio cotacaoRepositorio) {
		registrarCotacaoSeAusente(cotacaoRepositorio, "OP01-001", "68.90");
		registrarCotacaoSeAusente(cotacaoRepositorio, "OP01-016", "18.50");
		registrarCotacaoSeAusente(cotacaoRepositorio, "OP01-006", "9.90");
		registrarCotacaoSeAusente(cotacaoRepositorio, "OP01-025", "54.00");
		registrarCotacaoSeAusente(cotacaoRepositorio, "OP01-047", "42.00");
		registrarCotacaoSeAusente(cotacaoRepositorio, "OP01-120", "320.00");
		registrarCotacaoSeAusente(cotacaoRepositorio, "OP05-119", "490.00");
		registrarCotacaoSeAusente(cotacaoRepositorio, "OP02-013", "75.00");
		registrarCotacaoSeAusente(cotacaoRepositorio, "OP03-123", "110.00");
		registrarCotacaoSeAusente(cotacaoRepositorio, "OP01-003", "140.00");
		registrarCotacaoSeAusente(cotacaoRepositorio, "OP07-038", "95.00");
		registrarCotacaoSeAusente(cotacaoRepositorio, "OP01-013", "12.00");
		registrarCotacaoSeAusente(cotacaoRepositorio, "OP01-121", "165.00");
		registrarCotacaoSeAusente(cotacaoRepositorio, "OP01-017", "24.90");
		registrarCotacaoSeAusente(cotacaoRepositorio, "OP02-120", "135.00");
	}

	private static void registrarCotacaoSeAusente(ICotacaoReferenciaRepositorio cotacaoRepositorio, String carta,
			String valor) {
		var cartaId = new CartaIdentificador(carta);
		if (!cotacaoRepositorio.existePorChave(cartaId, IdiomaCarta.PORTUGUES, CondicaoCarta.NEAR_MINT)) {
			cotacaoRepositorio.incluir(new CotacaoReferencia(Optional.empty(), cartaId, IdiomaCarta.PORTUGUES,
					CondicaoCarta.NEAR_MINT, new BigDecimal(valor), Instant.now()));
		}
	}

	private static void criarColecoesPessoaisIniciaisSeAusentes(
			IColecaoPessoalRepositorio colecaoRepositorio) {
		criarColecaoPessoalSeAusente(colecaoRepositorio, "lucas",
				List.of("OP01-001", "OP01-016", "OP05-119", "OP02-013", "OP03-123"));
		criarColecaoPessoalSeAusente(colecaoRepositorio, "ricardo", List.of("OP01-025", "OP01-001", "OP07-038"));
		criarColecaoPessoalSeAusente(colecaoRepositorio, "u", List.of("OP01-001"));
	}

	private static void criarColecaoPessoalSeAusente(IColecaoPessoalRepositorio colecaoRepositorio, String usuario,
			List<String> cartas) {
		var usuarioId = new UsuarioIdentificador(usuario);
		if (!colecaoRepositorio.existePorUsuario(usuarioId)) {
			var agora = Instant.now();
			var colecao = ColecaoPessoal.nova(usuarioId, agora);
			for (var carta : cartas) {
				colecao = colecao.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador(carta),
						IdiomaCarta.PORTUGUES, CondicaoCarta.NEAR_MINT, 1, Optional.empty(), agora, agora));
			}
			colecaoRepositorio.incluir(colecao);
		}
	}

	private static void criarComprasEAvaliacoesIniciaisSeAusentes(ICompraVerificadaRepositorio compraRepositorio,
			IAvaliacaoProdutoRepositorio avaliacaoRepositorio) {
		registrarCompraSeAusente(compraRepositorio, "lucas", "PED-100", "OP05-119", true, false);
		registrarCompraSeAusente(compraRepositorio, "lucas", "PED-101", "OP01-001", true, false);
		registrarCompraSeAusente(compraRepositorio, "lucas", "PED-102", "OP01-016", true, false);
		registrarCompraSeAusente(compraRepositorio, "ricardo", "PED-200", "OP05-119", true, false);
		registrarCompraSeAusente(compraRepositorio, "ricardo", "PED-201", "OP01-025", false, false);
		registrarCompraSeAusente(compraRepositorio, "thiago", "PED-300", "OP05-119", true, true);

		registrarAvaliacaoSeAusente(avaliacaoRepositorio, "lucas", "OP05-119", 5,
				"Carta chegou impecável, centralização perfeita e foil brilhante!");
		registrarAvaliacaoSeAusente(avaliacaoRepositorio, "ricardo", "OP05-119", 4,
				"Excelente condição Near Mint, envio super protegido.");
		registrarAvaliacaoSeAusente(avaliacaoRepositorio, "lucas", "OP01-001", 5,
				"Líder clássico indispensável para decks agressivos vermelhos.");
	}

	private static void registrarCompraSeAusente(ICompraVerificadaRepositorio compraRepositorio, String usuario,
			String pedido, String produto, boolean paga, boolean reembolsada) {
		var u = new UsuarioIdentificador(usuario);
		var ped = new PedidoIdentificador(pedido);
		var prod = new ProdutoIdentificador(produto);
		if (!compraRepositorio.existePorUsuarioEPedidoEProduto(u, ped, prod)) {
			compraRepositorio.incluir(new CompraVerificada(Optional.empty(), u, prod, ped, paga, reembolsada,
					Instant.now()));
		}
	}

	private static void registrarAvaliacaoSeAusente(IAvaliacaoProdutoRepositorio avaliacaoRepositorio, String usuario,
			String produto, int nota, String comentario) {
		var u = new UsuarioIdentificador(usuario);
		var prod = new ProdutoIdentificador(produto);
		if (!avaliacaoRepositorio.existePorUsuarioEProduto(u, prod)) {
			avaliacaoRepositorio.incluir(new AvaliacaoProduto(Optional.empty(), u, prod, new NotaAvaliacao(nota),
					Optional.of(comentario), true, true, Instant.now()));
		}
	}

	private static void criarAberturasOficiaisSeAusentes(IAberturaRepositorio aberturaRepositorio) {
		List<Abertura> iniciais = List.of(
				new Abertura(Optional.empty(), 1, "We Are!", "Hiroshi Kitadani", "1 a 47",
						"https://s4.anilist.co/file/anilistcdn/media/anime/banner/21-wf37VakJmZqs.jpg",
						"https://v.animethemes.moe/OnePiece-OP1.webm", true),
				new Abertura(Optional.empty(), 2, "Believe", "Folder5", "48 a 115",
						"https://img1.ak.crunchyroll.com/i/spire2-tmb/95c51c473c159ff872b70fd66130bd311394836164_full.jpg",
						"https://v.animethemes.moe/OnePiece-OP2.webm", true),
				new Abertura(Optional.empty(), 3, "Hikari e", "The Babystars", "116 a 168",
						"https://img1.ak.crunchyroll.com/i/spire4-tmb/d80b3fbce742e6deb4d2caf37d08ca6e1395451246_full.jpg",
						"https://v.animethemes.moe/OnePiece-OP3.webm", true),
				new Abertura(Optional.empty(), 6, "Brand New World", "D-51", "264 a 278",
						"https://img1.ak.crunchyroll.com/i/spire3-tmb/c2b6d2b272d1e4540c281948a0333f741395450563_full.jpg",
						"https://v.animethemes.moe/OnePiece-OP6.webm", true),
				new Abertura(Optional.empty(), 15, "We Go!", "Hiroshi Kitadani", "517 a 590",
						"https://img1.ak.crunchyroll.com/i/spire1-tmb/ee5d997043bd977beb1a335724a5d45d1394836309_full.jpg",
						"https://v.animethemes.moe/OnePiece-OP15.webm", true),
				new Abertura(Optional.empty(), 20, "Hope", "Namie Amuro", "807 a 855",
						"https://img1.ak.crunchyroll.com/i/spire4-tmb/b6888351895dc46598deb78d8d0b708c1395450706_full.jpg",
						"https://v.animethemes.moe/OnePiece-OP20.webm", true),
				new Abertura(Optional.empty(), 22, "OVER THE TOP", "Hiroshi Kitadani", "892 a 934",
						"https://img1.ak.crunchyroll.com/i/spire3-tmb/f37c688368d79ad91fce89f59f283da31395450861_full.jpg",
						"https://v.animethemes.moe/OnePiece-OP22.webm", true),
				new Abertura(Optional.empty(), 26, "UUUUUS!", "Hiroshi Kitadani", "1089 a 1122",
						"https://s4.anilist.co/file/anilistcdn/media/anime/cover/large/bx21-ELSYx3yMPcKM.jpg",
						"https://v.animethemes.moe/OnePiece-OP26.webm", true));
		for (var ab : iniciais) {
			if (!aberturaRepositorio.existePorNumero(ab.getNumeroValor())) {
				aberturaRepositorio.incluir(ab);
			} else {
				var existente = aberturaRepositorio.buscarPorNumero(ab.getNumeroValor());
				var imgAtual = existente.getImagem();
				if (imgAtual.contains("r2.dev") || imgAtual.contains("myanimelist.net")
						|| imgAtual.contains("bx21-YCDoj1EkAxFn")) {
					aberturaRepositorio.alterar(existente.editar(existente.getNumero(), existente.getNome(),
							existente.getArtista(), existente.getEpisodios(), ab.getImagem(), existente.getVideo(),
							existente.getStatus()));
				}
			}
		}
	}

	private static void criarAberturaPreferidaSeAusente(IAberturaRepositorio aberturaRepositorio,
			IAberturaPreferidaRepositorio preferidaRepositorio, String usuario, int numeroAbertura) {
		var usuarioId = new UsuarioIdentificador(usuario);
		if (!preferidaRepositorio.existePorUsuario(usuarioId) && aberturaRepositorio.existePorNumero(numeroAbertura)) {
			var ab = aberturaRepositorio.buscarPorNumero(numeroAbertura);
			preferidaRepositorio.incluir(new AberturaPreferida(Optional.empty(), usuarioId,
					ab.getIdentificador().orElseThrow(), true, Instant.now()));
		}
	}

	@Bean
	@Order(Ordered.LOWEST_PRECEDENCE)
	ApplicationListener<ApplicationReadyEvent> inicializadorDecksOficiaisEMigracao(
			IColecaoRepositorio colecaoRepositorio, ICartaRepositorio cartaRepositorio, IDeckRepositorio deckRepositorio,
			IProdutoRepositorio produtoRepositorio, IDeckFavoritoRepositorio deckFavoritoRepositorio) {
		return evento -> {
			garantirColecao(colecaoRepositorio, "ST-01", "Starter Deck Straw Hat Crew");
			garantirColecao(colecaoRepositorio, "ST-10", "The Three Captains");
			garantirColecao(colecaoRepositorio, "ST-04", "Animal Kingdom Pirates");
			garantirColecao(colecaoRepositorio, "ST-09", "Yamato");
			garantirColecao(colecaoRepositorio, "OP-01", "Romance Dawn");

			var idSt01 = garantirDeckSt01(cartaRepositorio, deckRepositorio);
			garantirDeckSt10(cartaRepositorio, deckRepositorio);
			garantirDeckSt04(cartaRepositorio, deckRepositorio);
			var idZoro = garantirDeckRedZoroRush(cartaRepositorio, deckRepositorio);
			garantirDeckBlueCrocodileControl(cartaRepositorio, deckRepositorio);
			var idYamato = garantirDeckYamatoInativo(cartaRepositorio, deckRepositorio);
			garantirProdutoDeckOculto(produtoRepositorio, idYamato);

			migrarESemearDecksFavoritos(deckFavoritoRepositorio, "lucas",
					Map.of("ST01", idSt01, "OP01-ZORO", idZoro), List.of(idSt01, idZoro));
		};
	}

	private static void garantirColecao(IColecaoRepositorio colecaoRepositorio, String codigo, String nome) {
		var id = new ColecaoIdentificador(codigo);
		if (!colecaoRepositorio.existePorIdentificador(id)) {
			colecaoRepositorio.incluir(new Colecao(id, nome));
		}
	}

	private static String garantirDeckSt01(ICartaRepositorio cartaRepositorio, IDeckRepositorio deckRepositorio) {
		var nome = "Starter Deck Straw Hat Crew (ST-01)";
		var existente = deckRepositorio.buscarPorNome(nome);
		if (existente.isPresent()) {
			return existente.orElseThrow().getIdentificador().orElseThrow().toString();
		}
		var lider = garantirCarta(cartaRepositorio, "ST01-001", "Monkey.D.Luffy", TipoCarta.LIDER, RaridadeCarta.L,
				List.of(CorCarta.VERMELHO), "ST-01");
		var personagens = List.of("Usopp", "Karoo", "Sanji", "Jinbe", "Tony Tony.Chopper", "Nami", "Nico Robin",
				"Nefeltari Vivi", "Franky", "Brook", "Monkey.D.Luffy", "Roronoa Zoro", "Shanks");
		var composicao = new ArrayList<ItemComposicaoDeck>();
		for (int i = 0; i < personagens.size(); i++) {
			var codigo = garantirCarta(cartaRepositorio, "ST01-%03d".formatted(i + 2), personagens.get(i),
					TipoCarta.PERSONAGEM, RaridadeCarta.C, List.of(CorCarta.VERMELHO), "ST-01");
			composicao.add(new ItemComposicaoDeck(codigo, i == personagens.size() - 1 ? 2 : 4));
		}
		return deckRepositorio.incluir(new Deck(Optional.empty(), nome, Optional.of(lider), composicao,
				Deck.TOTAL_CARTAS_DON)).getIdentificador().orElseThrow().toString();
	}

	private static String garantirDeckSt10(ICartaRepositorio cartaRepositorio, IDeckRepositorio deckRepositorio) {
		var nome = "The Three Captains (ST-10)";
		var existente = deckRepositorio.buscarPorNome(nome);
		if (existente.isPresent()) {
			return existente.orElseThrow().getIdentificador().orElseThrow().toString();
		}
		var lider = garantirCarta(cartaRepositorio, "ST10-001", "Trafalgar Law", TipoCarta.LIDER, RaridadeCarta.L,
				List.of(CorCarta.VERMELHO, CorCarta.ROXO), "ST-10");
		var composicao = List.of(
				itemComCarta(cartaRepositorio, "ST10-004", "Sanji", TipoCarta.PERSONAGEM, RaridadeCarta.C,
						List.of(CorCarta.VERMELHO), "ST-10", 4),
				itemComCarta(cartaRepositorio, "ST10-005", "Jinbe", TipoCarta.PERSONAGEM, RaridadeCarta.C,
						List.of(CorCarta.VERMELHO), "ST-10", 4),
				itemComCarta(cartaRepositorio, "ST10-006", "Monkey.D.Luffy", TipoCarta.PERSONAGEM, RaridadeCarta.SR,
						List.of(CorCarta.VERMELHO), "ST-10", 4),
				itemComCarta(cartaRepositorio, "ST10-007", "Killer", TipoCarta.PERSONAGEM, RaridadeCarta.C,
						List.of(CorCarta.ROXO), "ST-10", 4),
				itemComCarta(cartaRepositorio, "ST10-008", "Shachi & Penguin", TipoCarta.PERSONAGEM, RaridadeCarta.C,
						List.of(CorCarta.ROXO), "ST-10", 4),
				itemComCarta(cartaRepositorio, "ST10-009", "Jean Bart", TipoCarta.PERSONAGEM, RaridadeCarta.C,
						List.of(CorCarta.ROXO), "ST-10", 4),
				itemComCarta(cartaRepositorio, "ST10-010", "Trafalgar Law", TipoCarta.PERSONAGEM, RaridadeCarta.SR,
						List.of(CorCarta.ROXO), "ST-10", 4),
				itemComCarta(cartaRepositorio, "ST10-011", "Heat", TipoCarta.PERSONAGEM, RaridadeCarta.C,
						List.of(CorCarta.ROXO), "ST-10", 4),
				itemComCarta(cartaRepositorio, "ST10-012", "Bepo", TipoCarta.PERSONAGEM, RaridadeCarta.C,
						List.of(CorCarta.ROXO), "ST-10", 4),
				itemComCarta(cartaRepositorio, "ST10-013", "Eustass\"Captain\"Kid", TipoCarta.PERSONAGEM,
						RaridadeCarta.SR, List.of(CorCarta.ROXO), "ST-10", 4),
				itemComCarta(cartaRepositorio, "ST10-014", "Wire", TipoCarta.PERSONAGEM, RaridadeCarta.C,
						List.of(CorCarta.ROXO), "ST-10", 4),
				itemComCarta(cartaRepositorio, "ST10-015", "Gum-Gum Giant Sumo Slap", TipoCarta.EVENTO, RaridadeCarta.C,
						List.of(CorCarta.VERMELHO), "ST-10", 4),
				itemComCarta(cartaRepositorio, "ST10-016", "Gum-Gum Kong Gatling", TipoCarta.EVENTO, RaridadeCarta.C,
						List.of(CorCarta.VERMELHO), "ST-10", 2));
		return deckRepositorio.incluir(new Deck(Optional.empty(), nome, Optional.of(lider), composicao,
				Deck.TOTAL_CARTAS_DON)).getIdentificador().orElseThrow().toString();
	}

	private static String garantirDeckSt04(ICartaRepositorio cartaRepositorio, IDeckRepositorio deckRepositorio) {
		var nome = "Animal Kingdom Pirates (ST-04)";
		var existente = deckRepositorio.buscarPorNome(nome);
		if (existente.isPresent()) {
			return existente.orElseThrow().getIdentificador().orElseThrow().toString();
		}
		var lider = garantirCarta(cartaRepositorio, "ST04-001", "Kaido", TipoCarta.LIDER, RaridadeCarta.L,
				List.of(CorCarta.ROXO), "ST-04");
		var composicao = List.of(
				itemComCarta(cartaRepositorio, "ST04-002", "Ulti", TipoCarta.PERSONAGEM, RaridadeCarta.C,
						List.of(CorCarta.ROXO), "ST-04", 4),
				itemComCarta(cartaRepositorio, "ST04-003", "Kaido", TipoCarta.PERSONAGEM, RaridadeCarta.SR,
						List.of(CorCarta.ROXO), "ST-04", 4),
				itemComCarta(cartaRepositorio, "ST04-004", "King", TipoCarta.PERSONAGEM, RaridadeCarta.SR,
						List.of(CorCarta.ROXO), "ST-04", 4),
				itemComCarta(cartaRepositorio, "ST04-005", "Queen", TipoCarta.PERSONAGEM, RaridadeCarta.C,
						List.of(CorCarta.ROXO), "ST-04", 4),
				itemComCarta(cartaRepositorio, "ST04-006", "Sasaki", TipoCarta.PERSONAGEM, RaridadeCarta.C,
						List.of(CorCarta.ROXO), "ST-04", 4),
				itemComCarta(cartaRepositorio, "ST04-008", "Jack", TipoCarta.PERSONAGEM, RaridadeCarta.C,
						List.of(CorCarta.ROXO), "ST-04", 4),
				itemComCarta(cartaRepositorio, "ST04-010", "Who's.Who", TipoCarta.PERSONAGEM, RaridadeCarta.C,
						List.of(CorCarta.ROXO), "ST-04", 4),
				itemComCarta(cartaRepositorio, "ST04-011", "Black Maria", TipoCarta.PERSONAGEM, RaridadeCarta.C,
						List.of(CorCarta.ROXO), "ST-04", 4),
				itemComCarta(cartaRepositorio, "ST04-012", "Page One", TipoCarta.PERSONAGEM, RaridadeCarta.C,
						List.of(CorCarta.ROXO), "ST-04", 4),
				itemComCarta(cartaRepositorio, "ST04-014", "Lead Performer \"Disaster\"", TipoCarta.EVENTO,
						RaridadeCarta.C, List.of(CorCarta.ROXO), "ST-04", 4),
				itemComCarta(cartaRepositorio, "ST04-016", "Blast Breath", TipoCarta.EVENTO, RaridadeCarta.C,
						List.of(CorCarta.ROXO), "ST-04", 4),
				itemComCarta(cartaRepositorio, "ST04-015", "Brachio Bomber", TipoCarta.EVENTO, RaridadeCarta.C,
						List.of(CorCarta.ROXO), "ST-04", 2),
				itemComCarta(cartaRepositorio, "ST04-017", "Onigashima Island", TipoCarta.PALCO, RaridadeCarta.C,
						List.of(CorCarta.ROXO), "ST-04", 4));
		return deckRepositorio.incluir(new Deck(Optional.empty(), nome, Optional.of(lider), composicao,
				Deck.TOTAL_CARTAS_DON)).getIdentificador().orElseThrow().toString();
	}

	private static String garantirDeckRedZoroRush(ICartaRepositorio cartaRepositorio, IDeckRepositorio deckRepositorio) {
		var nome = "Red Zoro Rush (OP-01)";
		var existente = deckRepositorio.buscarPorNome(nome);
		if (existente.isPresent()) {
			return existente.orElseThrow().getIdentificador().orElseThrow().toString();
		}
		var lider = garantirCarta(cartaRepositorio, "OP01-001", "Roronoa Zoro", TipoCarta.LIDER, RaridadeCarta.L,
				List.of(CorCarta.VERMELHO), "OP-01");
		var composicao = List.of(
				itemComCarta(cartaRepositorio, "OP01-016", "Nami", TipoCarta.PERSONAGEM, RaridadeCarta.R,
						List.of(CorCarta.VERMELHO), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-006", "Otama", TipoCarta.PERSONAGEM, RaridadeCarta.UC,
						List.of(CorCarta.VERMELHO), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-025", "Roronoa Zoro", TipoCarta.PERSONAGEM, RaridadeCarta.SR,
						List.of(CorCarta.VERMELHO), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-013", "Sanji", TipoCarta.PERSONAGEM, RaridadeCarta.R,
						List.of(CorCarta.VERMELHO), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-017", "Nico Robin", TipoCarta.PERSONAGEM, RaridadeCarta.R,
						List.of(CorCarta.VERMELHO), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-015", "Tony Tony.Chopper", TipoCarta.PERSONAGEM, RaridadeCarta.UC,
						List.of(CorCarta.VERMELHO), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-022", "Brook", TipoCarta.PERSONAGEM, RaridadeCarta.UC,
						List.of(CorCarta.VERMELHO), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-024", "Monkey.D.Luffy", TipoCarta.PERSONAGEM, RaridadeCarta.SR,
						List.of(CorCarta.VERMELHO), "OP-01", 4),
				itemComCarta(cartaRepositorio, "ST01-006", "Tony Tony.Chopper", TipoCarta.PERSONAGEM, RaridadeCarta.C,
						List.of(CorCarta.VERMELHO), "ST-01", 4),
				itemComCarta(cartaRepositorio, "OP01-029", "Radical Beam!!", TipoCarta.EVENTO, RaridadeCarta.UC,
						List.of(CorCarta.VERMELHO), "OP-01", 4),
				itemComCarta(cartaRepositorio, "ST01-015", "Gum-Gum Jet Pistol", TipoCarta.EVENTO, RaridadeCarta.C,
						List.of(CorCarta.VERMELHO), "ST-01", 4),
				itemComCarta(cartaRepositorio, "OP01-026", "Gum-Gum Fire-Fist Pistol Red Hawk", TipoCarta.EVENTO,
						RaridadeCarta.R, List.of(CorCarta.VERMELHO), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-120", "Shanks", TipoCarta.PERSONAGEM, RaridadeCarta.SEC,
						List.of(CorCarta.VERMELHO), "OP-01", 2));
		return deckRepositorio.incluir(new Deck(Optional.empty(), nome, Optional.of(lider), composicao,
				Deck.TOTAL_CARTAS_DON)).getIdentificador().orElseThrow().toString();
	}

	private static String garantirDeckBlueCrocodileControl(ICartaRepositorio cartaRepositorio,
			IDeckRepositorio deckRepositorio) {
		var nome = "Blue Crocodile Control (OP-01)";
		var existente = deckRepositorio.buscarPorNome(nome);
		if (existente.isPresent()) {
			return existente.orElseThrow().getIdentificador().orElseThrow().toString();
		}
		var lider = garantirCarta(cartaRepositorio, "OP01-062", "Crocodile", TipoCarta.LIDER, RaridadeCarta.L,
				List.of(CorCarta.AZUL, CorCarta.ROXO), "OP-01");
		var composicao = List.of(
				itemComCarta(cartaRepositorio, "OP01-067", "Crocodile", TipoCarta.PERSONAGEM, RaridadeCarta.SR,
						List.of(CorCarta.AZUL), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-070", "Dracule Mihawk", TipoCarta.PERSONAGEM, RaridadeCarta.SR,
						List.of(CorCarta.AZUL), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-073", "Donquixote Doflamingo", TipoCarta.PERSONAGEM,
						RaridadeCarta.R, List.of(CorCarta.AZUL), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-077", "Perona", TipoCarta.PERSONAGEM, RaridadeCarta.UC,
						List.of(CorCarta.AZUL), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-078", "Boa Hancock", TipoCarta.PERSONAGEM, RaridadeCarta.SR,
						List.of(CorCarta.AZUL), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-079", "Ms. All Sunday", TipoCarta.PERSONAGEM, RaridadeCarta.R,
						List.of(CorCarta.AZUL), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-064", "Alvida", TipoCarta.PERSONAGEM, RaridadeCarta.UC,
						List.of(CorCarta.AZUL), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-074", "Bartholomew Kuma", TipoCarta.PERSONAGEM, RaridadeCarta.R,
						List.of(CorCarta.AZUL), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-075", "Pacifista", TipoCarta.PERSONAGEM, RaridadeCarta.C,
						List.of(CorCarta.AZUL), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-086", "Overheat", TipoCarta.EVENTO, RaridadeCarta.R,
						List.of(CorCarta.AZUL), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-088", "Desert Spada", TipoCarta.EVENTO, RaridadeCarta.UC,
						List.of(CorCarta.AZUL), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-087", "Officer Agents", TipoCarta.EVENTO, RaridadeCarta.C,
						List.of(CorCarta.AZUL), "OP-01", 4),
				itemComCarta(cartaRepositorio, "OP01-090", "Baroque Works", TipoCarta.EVENTO, RaridadeCarta.C,
						List.of(CorCarta.AZUL), "OP-01", 2));
		return deckRepositorio.incluir(new Deck(Optional.empty(), nome, Optional.of(lider), composicao,
				Deck.TOTAL_CARTAS_DON)).getIdentificador().orElseThrow().toString();
	}

	private static String garantirDeckYamatoInativo(ICartaRepositorio cartaRepositorio,
			IDeckRepositorio deckRepositorio) {
		var nome = "Yamato Wano (Inativo) (ST-09)";
		var existente = deckRepositorio.buscarPorNome(nome);
		if (existente.isPresent()) {
			return existente.orElseThrow().getIdentificador().orElseThrow().toString();
		}
		var lider = garantirCarta(cartaRepositorio, "ST09-001", "Yamato", TipoCarta.LIDER, RaridadeCarta.L,
				List.of(CorCarta.AMARELO), "ST-09");
		var personagens = List.of("Uzuki Tempura", "Oden", "Kikunojo", "Kozuki Momonosuke", "Shinobu", "Shimotsuki",
				"Portgas.D.Ace", "Marco", "Monkey.D.Luffy", "Yamato", "Fugetsu Omusubi", "Narikabura Arrow",
				"Thunder Bagua");
		var composicao = new ArrayList<ItemComposicaoDeck>();
		for (int i = 0; i < personagens.size(); i++) {
			var codigo = garantirCarta(cartaRepositorio, "ST09-%03d".formatted(i + 2), personagens.get(i),
					i >= 11 ? TipoCarta.EVENTO : TipoCarta.PERSONAGEM, RaridadeCarta.C, List.of(CorCarta.AMARELO),
					"ST-09");
			composicao.add(new ItemComposicaoDeck(codigo, i == personagens.size() - 1 ? 2 : 4));
		}
		return deckRepositorio.incluir(new Deck(Optional.empty(), nome, Optional.of(lider), composicao,
				Deck.TOTAL_CARTAS_DON)).getIdentificador().orElseThrow().toString();
	}

	private static void garantirProdutoDeckOculto(IProdutoRepositorio produtoRepositorio, String deckId) {
		var sku = new Sku("PRD-DECK-ST09-INATIVO");
		if (produtoRepositorio.buscarPorSku(sku).isPresent()) {
			return;
		}
		produtoRepositorio.incluir(Produto.cadastrar(sku, "Starter Deck Yamato (ST-09)", Optional.empty(),
				CategoriaProduto.DECK, Optional.empty(), new ColecaoIdentificador("ST-09"), Optional.empty(),
				Optional.of(new com.cesar.tgchub.tcghub.dominio.adm.deck.DeckIdentificador(deckId)),
				new BigDecimal("120.00"), new BigDecimal("80.00"), 0, Visibilidade.OCULTO,
				new UsuarioIdentificador("a"), Instant.now()));
	}

	private static ItemComposicaoDeck itemComCarta(ICartaRepositorio cartaRepositorio, String codigo, String nome,
			TipoCarta tipo, RaridadeCarta raridade, List<CorCarta> cores, String colecao, int quantidade) {
		return new ItemComposicaoDeck(garantirCarta(cartaRepositorio, codigo, nome, tipo, raridade, cores, colecao),
				quantidade);
	}

	private static CodigoCarta garantirCarta(ICartaRepositorio cartaRepositorio, String codigo, String nome,
			TipoCarta tipo, RaridadeCarta raridade, List<CorCarta> cores, String colecao) {
		var codigoCarta = new CodigoCarta(codigo);
		if (!cartaRepositorio.existePorIdentificador(codigoCarta)) {
			cartaRepositorio.incluir(new Carta(codigoCarta, nome, tipo, raridade, cores,
					new ColecaoIdentificador(colecao), Optional.empty()));
		}
		return codigoCarta;
	}

	private static void migrarESemearDecksFavoritos(IDeckFavoritoRepositorio deckFavoritoRepositorio, String usuario,
			Map<String, String> mapaLegado, List<String> decksIniciais) {
		var usuarioId = new UsuarioIdentificador(usuario);
		var existentes = deckFavoritoRepositorio.listarPorUsuario(usuarioId);
		if (existentes.isEmpty()) {
			for (int i = 0; i < decksIniciais.size(); i++) {
				deckFavoritoRepositorio.incluir(new DeckFavorito(Optional.empty(), usuarioId,
						new DeckIdentificador(decksIniciais.get(i)), i + 1, Instant.now()));
			}
			return;
		}
		for (var favorito : existentes) {
			var novoId = mapaLegado.get(favorito.getDeck().toString());
			if (novoId != null) {
				deckFavoritoRepositorio.excluir(favorito.getIdentificador().orElseThrow());
				var alvo = new DeckIdentificador(novoId);
				if (!deckFavoritoRepositorio.existePorUsuarioEDeck(usuarioId, alvo)) {
					deckFavoritoRepositorio.incluir(new DeckFavorito(Optional.empty(), usuarioId, alvo,
							favorito.getOrdem(), favorito.getAdicionadoEm()));
				}
			}
		}
	}

	private static void criarContaEPerfilSeAusente(IUsuarioContaRepositorio contaRepositorio,
			IPerfilComunitarioRepositorio perfilRepositorio, PasswordEncoder codificadorSenha, String usuario,
			String email, String senha, Autorizacao autorizacao, String apelido, String cidade, String descricao,
			List<CartaIdentificador> cartas) {
		var usuarioId = new UsuarioIdentificador(usuario);
		if (!contaRepositorio.existePorUsuarioIgnoreCase(usuario)) {
			var hash = Objects.requireNonNull(codificadorSenha.encode(senha));
			contaRepositorio.salvar(new UsuarioConta(usuarioId, email, hash, autorizacao, Instant.now()));
		}
		if (!perfilRepositorio.existePorUsuario(usuarioId)) {
			perfilRepositorio.incluir(new PerfilComunitario(Optional.empty(), usuarioId, new Apelido(apelido),
					Optional.of(cidade), Optional.of(descricao), Optional.empty(),
					Optional.of("Trocas presenciais aos fins de semana"), true, cartas));
		}
	}
}

package com.cesar.tgchub.tcghub.ui.backend.comunidade;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
			criarDecksFavoritosIniciaisSeAusentes(deckFavoritoRepositorio, "lucas",
					List.of("ST01", "OP01-ZORO"));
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

	private static void criarDecksFavoritosIniciaisSeAusentes(IDeckFavoritoRepositorio deckFavoritoRepositorio,
			String usuario, List<String> decks) {
		var usuarioId = new UsuarioIdentificador(usuario);
		if (deckFavoritoRepositorio.contarPorUsuario(usuarioId) == 0) {
			for (int i = 0; i < decks.size(); i++) {
				deckFavoritoRepositorio.incluir(new DeckFavorito(Optional.empty(), usuarioId,
						new DeckIdentificador(decks.get(i)), i + 1, Instant.now()));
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

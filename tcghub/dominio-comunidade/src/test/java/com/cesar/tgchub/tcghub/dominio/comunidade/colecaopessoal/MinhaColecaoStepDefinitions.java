package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICatalogoCartaConsulta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.IColecaoPessoalRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICotacaoReferenciaRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaColecaoResumo;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.Before;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class MinhaColecaoStepDefinitions {
	private final Map<ColecaoPessoalIdentificador, ColecaoPessoal> bancoColecoes = new LinkedHashMap<>();
	private final Map<CotacaoReferenciaIdentificador, CotacaoReferencia> bancoCotacoes = new LinkedHashMap<>();
	private final Map<CartaIdentificador, CartaColecaoResumo> catalogoCartas = new LinkedHashMap<>();
	private final Map<String, CartaIdentificador> indiceCartasPorNome = new LinkedHashMap<>();
	private final Map<String, Integer> totaisCatalogadosPorColecao = new LinkedHashMap<>();
	private final Map<String, String> nomesColecoes = new LinkedHashMap<>();
	private final List<String> wishlistSimulada = new ArrayList<>();
	private final AtomicInteger seqColecao = new AtomicInteger(0);
	private final AtomicInteger seqCotacao = new AtomicInteger(0);
	private final AtomicInteger seqCarta = new AtomicInteger(900);

	private ISegurancaServico segurancaServico;
	private IColecaoPessoalRepositorio colecaoRepositorio;
	private ICotacaoReferenciaRepositorio cotacaoRepositorio;
	private ICatalogoCartaConsulta catalogoConsulta;
	private ColecaoPessoalObserver observer;
	private CotacaoReferenciaServico cotacaoServico;
	private ColecaoPessoalServico colecaoServico;

	private String usuarioAtual;
	private boolean adminAtual;
	private String proprietarioColecao;
	private String ultimaColecaoId;
	private CartaIdentificador ultimaCarta;
	private IdiomaCarta ultimoIdioma;
	private CondicaoCarta ultimaCondicao;
	private ProgressoColecao ultimoProgresso;
	private Valuation ultimoValuation;
	private ResumoPublicoColecao ultimoResumoPublico;
	private AvisoPosseColecao ultimoAvisoPosse;
	private Throwable ultimaExcecao;

	@Before
	public void configurarCenario() {
		bancoColecoes.clear();
		bancoCotacoes.clear();
		catalogoCartas.clear();
		indiceCartasPorNome.clear();
		totaisCatalogadosPorColecao.clear();
		nomesColecoes.clear();
		wishlistSimulada.clear();
		seqColecao.set(0);
		seqCotacao.set(0);
		seqCarta.set(900);

		usuarioAtual = "colecionador-1";
		adminAtual = false;
		proprietarioColecao = "colecionador-1";
		ultimaColecaoId = "OP-01";
		ultimaCarta = null;
		ultimoIdioma = null;
		ultimaCondicao = null;
		ultimoProgresso = null;
		ultimoValuation = null;
		ultimoResumoPublico = null;
		ultimoAvisoPosse = null;
		ultimaExcecao = null;

		segurancaServico = mock(ISegurancaServico.class);
		when(segurancaServico.getUsuario()).thenAnswer(inv -> usuarioAtual);
		when(segurancaServico.possuiAutorizacao(Autorizacao.USUARIO.name())).thenReturn(true);
		when(segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenAnswer(inv -> adminAtual);

		colecaoRepositorio = mock(IColecaoPessoalRepositorio.class);
		when(colecaoRepositorio.existePorIdentificador(any(ColecaoPessoalIdentificador.class)))
				.thenAnswer(inv -> bancoColecoes.containsKey(inv.getArgument(0)));
		when(colecaoRepositorio.buscarPorIdentificador(any(ColecaoPessoalIdentificador.class))).thenAnswer(inv -> {
			ColecaoPessoalIdentificador id = inv.getArgument(0);
			var encontrada = bancoColecoes.get(id);
			if (encontrada == null) {
				throw new AgregadoInexistenteExcecao(
						ColecaoPessoalServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(id));
			}
			return encontrada;
		});
		when(colecaoRepositorio.incluir(any(ColecaoPessoal.class))).thenAnswer(inv -> {
			ColecaoPessoal entrada = inv.getArgument(0);
			var id = new ColecaoPessoalIdentificador("CP-" + seqColecao.incrementAndGet());
			var salva = new ColecaoPessoal(Optional.of(id), entrada.getUsuario(), entrada.isResumoPublico(),
					entrada.getItens(), entrada.getCriadoEm(), entrada.getAtualizadoEm());
			bancoColecoes.put(id, salva);
			return salva;
		});
		doAnswer(inv -> {
			ColecaoPessoal alterada = inv.getArgument(0);
			bancoColecoes.put(alterada.getIdentificador().orElseThrow(), alterada);
			return null;
		}).when(colecaoRepositorio).alterar(any(ColecaoPessoal.class));
		doAnswer(inv -> {
			ColecaoPessoalIdentificador id = inv.getArgument(0);
			bancoColecoes.remove(id);
			return null;
		}).when(colecaoRepositorio).excluir(any(ColecaoPessoalIdentificador.class));
		when(colecaoRepositorio.existePorUsuario(any(UsuarioIdentificador.class))).thenAnswer(inv -> {
			UsuarioIdentificador usuario = inv.getArgument(0);
			return bancoColecoes.values().stream().anyMatch(c -> c.getUsuario().equals(usuario));
		});
		when(colecaoRepositorio.buscarPorUsuario(any(UsuarioIdentificador.class))).thenAnswer(inv -> {
			UsuarioIdentificador usuario = inv.getArgument(0);
			return bancoColecoes.values().stream()
					.filter(c -> c.getUsuario().equals(usuario))
					.findFirst()
					.orElseThrow(() -> new AgregadoInexistenteExcecao(
							ColecaoPessoalServico.COLECAO_INEXISTENTE_MODELO.formatted(usuario)));
		});

		cotacaoRepositorio = mock(ICotacaoReferenciaRepositorio.class);
		when(cotacaoRepositorio.existePorIdentificador(any(CotacaoReferenciaIdentificador.class)))
				.thenAnswer(inv -> bancoCotacoes.containsKey(inv.getArgument(0)));
		when(cotacaoRepositorio.buscarPorIdentificador(any(CotacaoReferenciaIdentificador.class))).thenAnswer(inv -> {
			CotacaoReferenciaIdentificador id = inv.getArgument(0);
			var encontrada = bancoCotacoes.get(id);
			if (encontrada == null) {
				throw new AgregadoInexistenteExcecao(
						CotacaoReferenciaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(id));
			}
			return encontrada;
		});
		when(cotacaoRepositorio.incluir(any(CotacaoReferencia.class))).thenAnswer(inv -> {
			CotacaoReferencia entrada = inv.getArgument(0);
			var id = new CotacaoReferenciaIdentificador("COT-" + seqCotacao.incrementAndGet());
			var salva = new CotacaoReferencia(Optional.of(id), entrada.getCarta(), entrada.getIdioma(),
					entrada.getCondicao(), entrada.getValorReferencia(), entrada.getAtualizadoEm());
			bancoCotacoes.put(id, salva);
			return salva;
		});
		doAnswer(inv -> {
			CotacaoReferencia alterada = inv.getArgument(0);
			bancoCotacoes.put(alterada.getIdentificador().orElseThrow(), alterada);
			return null;
		}).when(cotacaoRepositorio).alterar(any(CotacaoReferencia.class));
		doAnswer(inv -> {
			CotacaoReferenciaIdentificador id = inv.getArgument(0);
			bancoCotacoes.remove(id);
			return null;
		}).when(cotacaoRepositorio).excluir(any(CotacaoReferenciaIdentificador.class));
		when(cotacaoRepositorio.existePorChave(any(CartaIdentificador.class), any(IdiomaCarta.class),
				any(CondicaoCarta.class))).thenAnswer(inv -> {
					CartaIdentificador carta = inv.getArgument(0);
					IdiomaCarta idioma = inv.getArgument(1);
					CondicaoCarta condicao = inv.getArgument(2);
					return bancoCotacoes.values().stream()
							.anyMatch(c -> c.getCarta().equals(carta) && c.getIdioma() == idioma
									&& c.getCondicao() == condicao);
				});
		when(cotacaoRepositorio.existePorChave(any(CartaIdentificador.class), any(IdiomaCarta.class),
				any(CondicaoCarta.class), any())).thenAnswer(inv -> {
					CartaIdentificador carta = inv.getArgument(0);
					IdiomaCarta idioma = inv.getArgument(1);
					CondicaoCarta condicao = inv.getArgument(2);
					Optional<CotacaoReferenciaIdentificador> ignorado = inv.getArgument(3);
					return bancoCotacoes.values().stream()
							.anyMatch(c -> c.getCarta().equals(carta) && c.getIdioma() == idioma
									&& c.getCondicao() == condicao
									&& (ignorado.isEmpty() || !c.getIdentificador().equals(ignorado)));
				});
		when(cotacaoRepositorio.buscarPorChave(any(CartaIdentificador.class), any(IdiomaCarta.class),
				any(CondicaoCarta.class))).thenAnswer(inv -> {
					CartaIdentificador carta = inv.getArgument(0);
					IdiomaCarta idioma = inv.getArgument(1);
					CondicaoCarta condicao = inv.getArgument(2);
					return bancoCotacoes.values().stream()
							.filter(c -> c.getCarta().equals(carta) && c.getIdioma() == idioma
									&& c.getCondicao() == condicao)
							.findFirst()
							.orElseThrow(() -> new AgregadoInexistenteExcecao(
									CotacaoReferenciaServico.CHAVE_INEXISTENTE_MODELO.formatted(carta,
											idioma.getRotulo(), condicao.getRotulo())));
				});
		when(cotacaoRepositorio.listarTodas()).thenAnswer(inv -> List.copyOf(bancoCotacoes.values()));

		catalogoConsulta = mock(ICatalogoCartaConsulta.class);
		when(catalogoConsulta.listarCatalogoCartas()).thenAnswer(inv -> List.copyOf(catalogoCartas.values()));
		when(catalogoConsulta.buscarCartaPorIdentificador(any(CartaIdentificador.class)))
				.thenAnswer(inv -> Optional.ofNullable(catalogoCartas.get(inv.getArgument(0))));
		when(catalogoConsulta.contarCartasCatalogadasPorColecao(any(ColecaoIdentificador.class))).thenAnswer(inv -> {
			ColecaoIdentificador col = inv.getArgument(0);
			Integer total = totaisCatalogadosPorColecao.get(col.toString());
			if (total != null) {
				return total;
			}
			return (int) catalogoCartas.values().stream()
					.filter(c -> c.getColecao().equalsIgnoreCase(col.toString()))
					.count();
		});
		when(catalogoConsulta.listarColecoesCatalogadas()).thenAnswer(inv -> totaisCatalogadosPorColecao.entrySet()
				.stream()
				.map(entry -> new ColecaoCatalogoResumo(new ColecaoIdentificador(entry.getKey()),
						nomesColecoes.getOrDefault(entry.getKey(), entry.getKey()), entry.getValue()))
				.toList());

		observer = spy(new ColecaoPessoalObserver());
		cotacaoServico = new CotacaoReferenciaServico(segurancaServico, cotacaoRepositorio, observer);
		colecaoServico = new ColecaoPessoalServico(segurancaServico, colecaoRepositorio, cotacaoRepositorio,
				catalogoConsulta, observer);
	}

	@Dado("que existem coleções e cartas catalogadas com suas cotações de referência aplicáveis")
	public void que_existem_colecoes_e_cartas_catalogadas_com_suas_cotacoes_de_referencia_aplicaveis() {
		registrarColecaoNoCatalogo("OP-01", "Romance Dawn", 154);
		registrarColecaoNoCatalogo("OP-05", "Awakening of the New Era", 119);
		registrarColecaoNoCatalogo("OP-07", "500 Years in the Future", 126);

		registrarCartaNoCatalogo("Monkey.D.Luffy", "OP01-003", "OP-01");
		registrarCartaNoCatalogo("Luffy", "OP01-003", "OP-01");
		registrarCartaNoCatalogo("Zoro", "OP01-001", "OP-01");
		registrarCartaNoCatalogo("Nami", "OP01-016", "OP-01");
		registrarCartaNoCatalogo("Sanji", "OP01-013", "OP-01");
		registrarCartaNoCatalogo("Chopper", "OP01-015", "OP-01");

		registrarCotacaoComoAdmin(new CartaIdentificador("OP01-003"), IdiomaCarta.PORTUGUES, CondicaoCarta.NEAR_MINT,
				new BigDecimal("45.00"));
		registrarCotacaoComoAdmin(new CartaIdentificador("OP01-001"), IdiomaCarta.INGLES, CondicaoCarta.PLAYED,
				new BigDecimal("18.50"));
		registrarCotacaoComoAdmin(new CartaIdentificador("OP01-016"), IdiomaCarta.PORTUGUES, CondicaoCarta.NEAR_MINT,
				new BigDecimal("22.00"));
	}

	@Dado("que sou o usuário {string} autenticado")
	public void que_sou_o_usuario_autenticado(String usuario) {
		this.usuarioAtual = usuario;
		this.proprietarioColecao = usuario;
	}

	@Dado("que existe a carta {string} da coleção {string}")
	public void que_existe_a_carta_da_colecao(String carta, String colecao) {
		this.ultimaColecaoId = colecao;
		registrarColecaoNoCatalogo(colecao, nomesColecoes.getOrDefault(colecao, colecao),
				totaisCatalogadosPorColecao.getOrDefault(colecao, 154));
		var chave = carta.trim().toLowerCase(Locale.ROOT);
		if (!indiceCartasPorNome.containsKey(chave)) {
			var codigo = "OP01-" + seqCarta.incrementAndGet();
			registrarCartaNoCatalogo(carta, codigo, colecao);
		}
	}

	@Quando("eu cadastro {string} exemplares de {string} no idioma {string}, condição {string} e observação {string}")
	public void eu_cadastro_exemplares_de_no_idioma_condicao_e_observacao(String qtd, String carta, String idioma,
			String condicao, String observacao) {
		var cartaId = resolverCarta(carta);
		var idiomaEnum = IdiomaCarta.deTexto(idioma);
		var condicaoEnum = CondicaoCarta.deTexto(condicao);
		this.ultimaCarta = cartaId;
		this.ultimoIdioma = idiomaEnum;
		this.ultimaCondicao = condicaoEnum;
		executarCapturando(() -> colecaoServico.cadastrarOuConsolidarItem(new UsuarioIdentificador(usuarioAtual),
				cartaId, idiomaEnum, condicaoEnum, Integer.parseInt(qtd), Optional.of(observacao)));
	}

	@Entao("o item é registrado na coleção pessoal de {string} com quantidade {string} e observação {string}")
	public void o_item_e_registrado_na_colecao_pessoal_de_com_quantidade_e_observacao(String usuario, String qtd,
			String observacao) {
		assertNull(ultimaExcecao);
		var usuarioId = new UsuarioIdentificador(usuario);
		var colecao = colecaoServico.consultarColecao(usuarioId);
		var itemOpt = colecao.buscarItem(ultimaCarta, ultimoIdioma, ultimaCondicao);
		assertTrue(itemOpt.isPresent());
		assertEquals(Integer.parseInt(qtd), itemOpt.get().getQuantidade());
		assertEquals(Optional.of(observacao), itemOpt.get().getObservacoes());
		verify(observer, atLeastOnce()).aoAlterarAcervo(usuarioId, ultimaCarta);
	}

	@Quando("eu altero a quantidade do item para {string} e a observação para {string}")
	public void eu_altero_a_quantidade_do_item_para_e_a_observacao_para(String qtd, String observacao) {
		executarCapturando(() -> colecaoServico.alterarItem(new UsuarioIdentificador(usuarioAtual), ultimaCarta,
				ultimoIdioma, ultimaCondicao, Integer.parseInt(qtd), Optional.of(observacao)));
	}

	@Entao("o item passa a constar na coleção pessoal com quantidade {string} e observação {string}")
	public void o_item_passa_a_constar_na_colecao_pessoal_com_quantidade_e_observacao(String qtd, String observacao) {
		assertNull(ultimaExcecao);
		var colecao = colecaoServico.consultarColecao(new UsuarioIdentificador(usuarioAtual));
		var itemOpt = colecao.buscarItem(ultimaCarta, ultimoIdioma, ultimaCondicao);
		assertTrue(itemOpt.isPresent());
		assertEquals(Integer.parseInt(qtd), itemOpt.get().getQuantidade());
		assertEquals(Optional.of(observacao), itemOpt.get().getObservacoes());
	}

	@Quando("eu removo o item da minha coleção pessoal")
	public void eu_removo_o_item_da_minha_colecao_pessoal() {
		executarCapturando(() -> colecaoServico.removerItem(new UsuarioIdentificador(usuarioAtual), ultimaCarta,
				ultimoIdioma, ultimaCondicao));
	}

	@Entao("o item deixa de existir na coleção pessoal de {string}")
	public void o_item_deixa_de_existir_na_colecao_pessoal_de(String usuario) {
		assertNull(ultimaExcecao);
		var colecao = colecaoServico.consultarColecao(new UsuarioIdentificador(usuario));
		assertTrue(colecao.buscarItem(ultimaCarta, ultimoIdioma, ultimaCondicao).isEmpty());
	}

	@Quando("eu tento cadastrar {string} exemplares de {string} no idioma {string} e condição {string}")
	public void eu_tento_cadastrar_exemplares_de_no_idioma_e_condicao(String qtd, String carta, String idioma,
			String condicao) {
		cadastrarSemObservacao(qtd, carta, idioma, condicao);
	}

	@Entao("o cadastro é rejeitado porque a quantidade deve ser inteira e positiva")
	public void o_cadastro_e_rejeitado_porque_a_quantidade_deve_ser_inteira_e_positiva() {
		assertInstanceOf(IllegalArgumentException.class, ultimaExcecao);
		assertTrue(ultimaExcecao.getMessage().toLowerCase(Locale.ROOT).contains("positiva"));
	}

	@Dado("que minha coleção pessoal possui {string} exemplares de {string} no idioma {string} e condição {string}")
	public void que_minha_colecao_pessoal_possui_exemplares_de_no_idioma_e_condicao(String qtd, String carta,
			String idioma, String condicao) {
		var cartaId = resolverCarta(carta);
		var idiomaEnum = IdiomaCarta.deTexto(idioma);
		var condicaoEnum = CondicaoCarta.deTexto(condicao);
		this.ultimaCarta = cartaId;
		this.ultimoIdioma = idiomaEnum;
		this.ultimaCondicao = condicaoEnum;
		colecaoServico.cadastrarOuConsolidarItem(new UsuarioIdentificador(usuarioAtual), cartaId, idiomaEnum,
				condicaoEnum, Integer.parseInt(qtd), Optional.empty());
	}

	@Quando("eu altero a quantidade de {string} no idioma {string} e condição {string} para {string}")
	public void eu_altero_a_quantidade_de_no_idioma_e_condicao_para(String carta, String idioma, String condicao,
			String qtd) {
		var cartaId = resolverCarta(carta);
		var idiomaEnum = IdiomaCarta.deTexto(idioma);
		var condicaoEnum = CondicaoCarta.deTexto(condicao);
		this.ultimaCarta = cartaId;
		this.ultimoIdioma = idiomaEnum;
		this.ultimaCondicao = condicaoEnum;
		executarCapturando(() -> colecaoServico.alterarItem(new UsuarioIdentificador(usuarioAtual), cartaId,
				idiomaEnum, condicaoEnum, Integer.parseInt(qtd), Optional.empty()));
	}

	@Entao("o item de {string} no idioma {string} e condição {string} é removido da coleção ativa")
	public void o_item_de_no_idioma_e_condicao_e_removido_da_colecao_ativa(String carta, String idioma,
			String condicao) {
		assertNull(ultimaExcecao);
		var usuarioId = new UsuarioIdentificador(usuarioAtual);
		var cartaId = resolverCarta(carta);
		var colecao = colecaoServico.consultarColecao(usuarioId);
		assertTrue(colecao.buscarItem(cartaId, IdiomaCarta.deTexto(idioma), CondicaoCarta.deTexto(condicao))
				.isEmpty());
		verify(observer, atLeastOnce()).aoAlterarAcervo(usuarioId, cartaId);
	}

	@Dado("que possuo {string} exemplar de {string} no idioma {string} e condição {string}")
	public void que_possuo_exemplar_de_no_idioma_e_condicao(String qtd, String carta, String idioma, String condicao) {
		que_minha_colecao_pessoal_possui_exemplares_de_no_idioma_e_condicao(qtd, carta, idioma, condicao);
	}

	@Quando("eu tento alterar a quantidade de {string} no idioma {string} e condição {string} para {string}")
	public void eu_tento_alterar_a_quantidade_de_no_idioma_e_condicao_para(String carta, String idioma, String condicao,
			String qtd) {
		eu_altero_a_quantidade_de_no_idioma_e_condicao_para(carta, idioma, condicao, qtd);
	}

	@Entao("a alteração é rejeitada porque a quantidade não pode ser negativa")
	public void a_alteracao_e_rejeitada_porque_a_quantidade_nao_pode_ser_negativa() {
		assertInstanceOf(IllegalArgumentException.class, ultimaExcecao);
		assertTrue(ultimaExcecao.getMessage().toLowerCase(Locale.ROOT).contains("negativa"));
	}

	@Quando("eu adiciono mais {string} exemplares de {string} no idioma {string} e condição {string}")
	public void eu_adiciono_mais_exemplares_de_no_idioma_e_condicao(String qtd, String carta, String idioma,
			String condicao) {
		cadastrarSemObservacao(qtd, carta, idioma, condicao);
	}

	@Entao("a coleção pessoal mantém apenas um registro para {string} em {string} e {string} com quantidade consolidada {string}")
	public void a_colecao_pessoal_mantem_apenas_um_registro_para_em_e_com_quantidade_consolidada(String carta,
			String idioma, String condicao, String qtdEsperada) {
		assertNull(ultimaExcecao);
		var cartaId = resolverCarta(carta);
		var idiomaEnum = IdiomaCarta.deTexto(idioma);
		var condicaoEnum = CondicaoCarta.deTexto(condicao);
		var colecao = colecaoServico.consultarColecao(new UsuarioIdentificador(usuarioAtual));
		var correspondentes = colecao.getItens().stream()
				.filter(item -> item.mesmaChave(cartaId, idiomaEnum, condicaoEnum))
				.toList();
		assertEquals(1, correspondentes.size());
		assertEquals(Integer.parseInt(qtdEsperada), correspondentes.get(0).getQuantidade());
	}

	@Quando("eu adiciono {string} exemplar de {string} no idioma {string} e condição {string}")
	public void eu_adiciono_exemplar_de_no_idioma_e_condicao(String qtd, String carta, String idioma,
			String condicao) {
		cadastrarSemObservacao(qtd, carta, idioma, condicao);
	}

	@Entao("a coleção pessoal passa a conter um registro separado para {string} em {string} e {string} com quantidade {string}")
	public void a_colecao_pessoal_passa_a_conter_um_registro_separado_para_em_e_com_quantidade(String carta,
			String idioma, String condicao, String qtdEsperada) {
		assertNull(ultimaExcecao);
		var cartaId = resolverCarta(carta);
		var idiomaEnum = IdiomaCarta.deTexto(idioma);
		var condicaoEnum = CondicaoCarta.deTexto(condicao);
		var colecao = colecaoServico.consultarColecao(new UsuarioIdentificador(usuarioAtual));
		var correspondentes = colecao.getItens().stream()
				.filter(item -> item.mesmaChave(cartaId, idiomaEnum, condicaoEnum))
				.toList();
		assertEquals(1, correspondentes.size());
		assertEquals(Integer.parseInt(qtdEsperada), correspondentes.get(0).getQuantidade());
		long totalRegistrosDaCarta = colecao.getItens().stream()
				.filter(item -> item.getCarta().equals(cartaId))
				.count();
		assertTrue(totalRegistrosDaCarta > 1);
	}

	@Dado("que a coleção {string} possui um total de {string} cartas catalogadas")
	public void que_a_colecao_possui_um_total_de_cartas_catalogadas(String colecao, String total) {
		int totalInt = Integer.parseInt(total);
		this.ultimaColecaoId = colecao;
		registrarColecaoNoCatalogo(colecao, nomesColecoes.getOrDefault(colecao, colecao), totalInt);
		for (int i = 1; i <= totalInt; i++) {
			String nome = "Carta " + i;
			String codigo = colecao.replace("-", "") + "-" + String.format("%03d", i);
			registrarCartaNoCatalogo(nome, codigo, colecao);
		}
	}

	@Quando("eu cadastro {string} exemplares de {string} em {string} e {string}")
	public void eu_cadastro_exemplares_de_em_e(String qtd, String carta, String idioma, String condicao) {
		cadastrarSemObservacao(qtd, carta, idioma, condicao);
	}

	@Quando("cadastro {string} exemplares de {string} em {string} e {string}")
	public void cadastro_exemplares_de_em_e(String qtd, String carta, String idioma, String condicao) {
		cadastrarSemObservacao(qtd, carta, idioma, condicao);
	}

	@Quando("cadastro {string} exemplar de {string} em {string} e {string}")
	public void cadastro_exemplar_de_em_e(String qtd, String carta, String idioma, String condicao) {
		cadastrarSemObservacao(qtd, carta, idioma, condicao);
	}

	@Entao("o progresso calculado da coleção {string} é de {string} cartas distintas de {string}, equivalente a {string} por cento")
	public void o_progresso_calculado_da_colecao_e_de_cartas_distintas_de_equivalente_a_por_cento(String colecao,
			String distintas, String total, String percentual) {
		assertNull(ultimaExcecao);
		ultimoProgresso = colecaoServico.calcularProgresso(new UsuarioIdentificador(usuarioAtual),
				new ColecaoIdentificador(colecao));
		assertEquals(Integer.parseInt(distintas), ultimoProgresso.getCartasDistintasPossuidas());
		assertEquals(Integer.parseInt(total), ultimoProgresso.getTotalCatalogado());
		assertEquals(0, new BigDecimal(percentual).compareTo(ultimoProgresso.getPercentual()));
	}

	@Quando("eu removo o registro de {string} em {string} e {string}")
	public void eu_removo_o_registro_de_em_e(String carta, String idioma, String condicao) {
		var cartaId = resolverCarta(carta);
		var idiomaEnum = IdiomaCarta.deTexto(idioma);
		var condicaoEnum = CondicaoCarta.deTexto(condicao);
		this.ultimaCarta = cartaId;
		this.ultimoIdioma = idiomaEnum;
		this.ultimaCondicao = condicaoEnum;
		executarCapturando(() -> colecaoServico.removerItem(new UsuarioIdentificador(usuarioAtual), cartaId,
				idiomaEnum, condicaoEnum));
	}

	@Entao("o progresso da coleção {string} permanece em {string} por cento porque {string} ainda existe em {string}")
	public void o_progresso_da_colecao_permanece_em_por_cento_porque_ainda_existe_em(String colecao,
			String percentual, String carta, String idioma) {
		assertNull(ultimaExcecao);
		ultimoProgresso = colecaoServico.calcularProgresso(new UsuarioIdentificador(usuarioAtual),
				new ColecaoIdentificador(colecao));
		assertEquals(0, new BigDecimal(percentual).compareTo(ultimoProgresso.getPercentual()));
		var acervo = colecaoServico.consultarColecao(new UsuarioIdentificador(usuarioAtual));
		var cartaId = resolverCarta(carta);
		var idiomaEnum = IdiomaCarta.deTexto(idioma);
		assertTrue(acervo.getItens().stream()
				.anyMatch(item -> item.getCarta().equals(cartaId) && item.getIdioma() == idiomaEnum));
	}

	@Dado("que existe cotação de referência de {string} para {string} em {string} e {string}")
	public void que_existe_cotacao_de_referencia_de_para_em_e(String valor, String carta, String idioma,
			String condicao) {
		var cartaId = resolverCarta(carta);
		var idiomaEnum = IdiomaCarta.deTexto(idioma);
		var condicaoEnum = CondicaoCarta.deTexto(condicao);
		var cotacao = registrarCotacaoComoAdmin(cartaId, idiomaEnum, condicaoEnum, new BigDecimal(valor));
		verify(observer, atLeastOnce()).aoAtualizarCotacao(cotacao);
	}

	@Dado("que não existe cotação de referência cadastrada para {string} em {string} e {string}")
	public void que_nao_existe_cotacao_de_referencia_cadastrada_para_em_e(String carta, String idioma,
			String condicao) {
		var cartaId = resolverCarta(carta);
		var idiomaEnum = IdiomaCarta.deTexto(idioma);
		var condicaoEnum = CondicaoCarta.deTexto(condicao);
		bancoCotacoes.entrySet().removeIf(entry -> {
			var c = entry.getValue();
			return c.getCarta().equals(cartaId) && c.getIdioma() == idiomaEnum && c.getCondicao() == condicaoEnum;
		});
	}

	@Entao("o valuation estimado completo da minha coleção é {string}")
	public void o_valuation_estimado_completo_da_minha_colecao_e(String valorEsperado) {
		assertNull(ultimaExcecao);
		ultimoValuation = colecaoServico.calcularValuation(new UsuarioIdentificador(usuarioAtual));
		assertFalse(ultimoValuation.isParcial());
		assertEquals(0, ultimoValuation.getQuantidadeItensSemCotacao());
		assertTrue(ultimoValuation.getItensSemCotacao().isEmpty());
		assertEquals(0, new BigDecimal(valorEsperado).compareTo(ultimoValuation.getValorEstimado()));
	}

	@Quando("eu cadastro {string} exemplar de {string} em {string} e {string}")
	public void eu_cadastro_exemplar_de_em_e(String qtd, String carta, String idioma, String condicao) {
		cadastrarSemObservacao(qtd, carta, idioma, condicao);
	}

	@Entao("o valuation estimado passa a ser informado como parcial no valor de {string}")
	public void o_valuation_estimado_passa_a_ser_informado_como_parcial_no_valor_de(String valorEsperado) {
		assertNull(ultimaExcecao);
		ultimoValuation = colecaoServico.calcularValuation(new UsuarioIdentificador(usuarioAtual));
		assertTrue(ultimoValuation.isParcial());
		assertTrue(ultimoValuation.getQuantidadeItensSemCotacao() > 0);
		assertEquals(0, new BigDecimal(valorEsperado).compareTo(ultimoValuation.getValorEstimado()));
	}

	@Entao("o sistema informa a ausência de cotação para {string} sem atribuir valor zero como cotação válida")
	public void o_sistema_informa_a_ausencia_de_cotacao_para_sem_atribuir_valor_zero_como_cotacao_valida(
			String carta) {
		var cartaId = resolverCarta(carta);
		assertNotNull(ultimoValuation);
		assertTrue(ultimoValuation.isParcial());
		assertTrue(ultimoValuation.getItensSemCotacao().stream().anyMatch(item -> item.getCarta().equals(cartaId)));
		assertFalse(cotacaoRepositorio.existePorChave(cartaId, ultimoIdioma, ultimaCondicao));
	}

	@Dado("que sou o usuário {string} autenticado com exemplares cadastrados em {string}")
	public void que_sou_o_usuario_autenticado_com_exemplares_cadastrados_em(String usuario, String colecao) {
		this.usuarioAtual = usuario;
		this.proprietarioColecao = usuario;
		this.ultimaColecaoId = colecao;
		registrarColecaoNoCatalogo(colecao, nomesColecoes.getOrDefault(colecao, "Romance Dawn"),
				totaisCatalogadosPorColecao.getOrDefault(colecao, 154));
		var cartaId = resolverCarta("Monkey.D.Luffy");
		registrarCotacaoComoAdmin(cartaId, IdiomaCarta.PORTUGUES, CondicaoCarta.NEAR_MINT, new BigDecimal("50.00"));
		colecaoServico.cadastrarOuConsolidarItem(new UsuarioIdentificador(usuario), cartaId, IdiomaCarta.PORTUGUES,
				CondicaoCarta.NEAR_MINT, 2, Optional.of("Observação privada"));
	}

	@Dado("que outro usuário {string} consulta meu perfil público por padrão")
	public void que_outro_usuario_consulta_meu_perfil_publico_por_padrao(String visitante) {
		consulta_meu_perfil_publico(visitante);
	}

	@Entao("o resumo da coleção de {string} fica oculto para {string}")
	public void o_resumo_da_colecao_de_fica_oculto_para(String dono, String visitante) {
		assertNull(ultimaExcecao);
		assertNotNull(ultimoResumoPublico);
		assertFalse(ultimoResumoPublico.isVisivel());
		assertFalse(ultimoResumoPublico.isResumoPublico());
		assertTrue(ultimoResumoPublico.getProgressos().isEmpty());
		assertEquals(0, BigDecimal.ZERO.compareTo(ultimoResumoPublico.getValuation().getValorEstimado()));
		assertFalse(ultimoResumoPublico.getValuation().isParcial());
		assertTrue(ultimoResumoPublico.getValuation().getItensSemCotacao().isEmpty());
	}

	@Quando("eu ativo a exibição do resumo público da minha coleção")
	public void eu_ativo_a_exibicao_do_resumo_publico_da_minha_colecao() {
		this.usuarioAtual = proprietarioColecao;
		executarCapturando(() -> colecaoServico.alterarVisibilidadeResumo(
				new UsuarioIdentificador(proprietarioColecao), true));
	}

	@Quando("{string} consulta meu perfil público")
	public void consulta_meu_perfil_publico(String visitante) {
		this.usuarioAtual = visitante;
		executarCapturando(() -> ultimoResumoPublico = colecaoServico.consultarResumoPublico(
				new UsuarioIdentificador(visitante), new UsuarioIdentificador(proprietarioColecao)));
	}

	@Entao("{string} visualiza apenas o resumo com progresso e valuation autorizado")
	public void visualiza_apenas_o_resumo_com_progresso_e_valuation_autorizado(String visitante) {
		assertNull(ultimaExcecao);
		assertNotNull(ultimoResumoPublico);
		assertTrue(ultimoResumoPublico.isVisivel());
		assertTrue(ultimoResumoPublico.isResumoPublico());
		assertFalse(ultimoResumoPublico.getProgressos().isEmpty());
		assertTrue(ultimoResumoPublico.getValuation().getValorEstimado().compareTo(BigDecimal.ZERO) > 0);
	}

	@Entao("{string} não tem acesso à listagem integral de cartas nem às observações da coleção de {string}")
	public void nao_tem_acesso_a_listagem_integral_de_cartas_nem_as_observacoes_da_colecao_de(String visitante,
			String dono) {
		assertNotNull(ultimoResumoPublico);
		assertTrue(ultimoResumoPublico.getValuation().getItensSemCotacao().isEmpty());
		this.usuarioAtual = visitante;
		assertThrows(NaoAutorizadoExcecao.class,
				() -> colecaoServico.consultarColecao(new UsuarioIdentificador(dono)));
	}

	@Quando("eu desativo a exibição do resumo público da minha coleção")
	public void eu_desativo_a_exibicao_do_resumo_publico_da_minha_colecao() {
		this.usuarioAtual = proprietarioColecao;
		executarCapturando(() -> colecaoServico.alterarVisibilidadeResumo(
				new UsuarioIdentificador(proprietarioColecao), false));
	}

	@Quando("{string} consulta meu perfil público novamente")
	public void consulta_meu_perfil_publico_novamente(String visitante) {
		consulta_meu_perfil_publico(visitante);
	}

	@Entao("o resumo da coleção volta a ficar oculto para {string}")
	public void o_resumo_da_colecao_volta_a_ficar_oculto_para(String visitante) {
		o_resumo_da_colecao_de_fica_oculto_para(proprietarioColecao, visitante);
	}

	@Dado("que possuo em minha coleção pessoal {string} exemplares de {string} em {string} e {string} e {string} exemplar de {string} em {string} e {string}")
	public void que_possuo_em_minha_colecao_pessoal_exemplares_de_em_e_e_exemplar_de_em_e(String q1, String c1,
			String i1, String cond1, String q2, String c2, String i2, String cond2) {
		var usuarioId = new UsuarioIdentificador(usuarioAtual);
		colecaoServico.cadastrarOuConsolidarItem(usuarioId, resolverCarta(c1), IdiomaCarta.deTexto(i1),
				CondicaoCarta.deTexto(cond1), Integer.parseInt(q1), Optional.empty());
		colecaoServico.cadastrarOuConsolidarItem(usuarioId, resolverCarta(c2), IdiomaCarta.deTexto(i2),
				CondicaoCarta.deTexto(cond2), Integer.parseInt(q2), Optional.empty());
	}

	@Quando("eu adiciono {string} na condição {string} e quantidade {string} à minha wishlist")
	public void eu_adiciono_na_condicao_e_quantidade_a_minha_wishlist(String carta, String condicao, String qtd) {
		CondicaoCarta.deTexto(condicao);
		Validate.positiveQuantityCheck(Integer.parseInt(qtd));
		var cartaId = resolverCarta(carta);
		this.ultimaExcecao = null;
		this.ultimoAvisoPosse = colecaoServico.consultarAvisoPosseWishlist(new UsuarioIdentificador(usuarioAtual),
				cartaId);
		this.wishlistSimulada.add(carta);
	}

	@Entao("o sistema exibe aviso informativo de que já possuo {string} exemplares da carta {string} na minha coleção")
	public void o_sistema_exibe_aviso_informativo_de_que_ja_possuo_exemplares_da_carta_na_minha_colecao(
			String qtdEsperada, String carta) {
		assertNotNull(ultimoAvisoPosse);
		assertEquals(resolverCarta(carta), ultimoAvisoPosse.getCarta());
		assertTrue(ultimoAvisoPosse.isPossuiExemplares());
		assertEquals(Integer.parseInt(qtdEsperada), ultimoAvisoPosse.getQuantidadePossuida());
		assertTrue(ultimoAvisoPosse.getMensagem().isPresent());
		assertTrue(ultimoAvisoPosse.getMensagem().get().contains(qtdEsperada));
	}

	@Entao("o cadastro de {string} na wishlist é concluído com sucesso sem bloqueio")
	public void o_cadastro_de_na_wishlist_e_concluido_com_sucesso_sem_bloqueio(String carta) {
		assertNull(ultimaExcecao);
		assertTrue(wishlistSimulada.contains(carta));
	}

	@Quando("eu adiciono {string} na condição {string} e quantidade {string} à minha wishlist sem possuir exemplares na coleção")
	public void eu_adiciono_na_condicao_e_quantidade_a_minha_wishlist_sem_possuir_exemplares_na_colecao(String carta,
			String condicao, String qtd) {
		eu_adiciono_na_condicao_e_quantidade_a_minha_wishlist(carta, condicao, qtd);
	}

	@Entao("o cadastro de {string} na wishlist é concluído com sucesso sem exibir aviso de posse")
	public void o_cadastro_de_na_wishlist_e_concluido_com_sucesso_sem_exibir_aviso_de_posse(String carta) {
		assertNull(ultimaExcecao);
		assertNotNull(ultimoAvisoPosse);
		assertEquals(resolverCarta(carta), ultimoAvisoPosse.getCarta());
		assertFalse(ultimoAvisoPosse.isPossuiExemplares());
		assertEquals(0, ultimoAvisoPosse.getQuantidadePossuida());
		assertTrue(ultimoAvisoPosse.getMensagem().isEmpty());
		assertTrue(wishlistSimulada.contains(carta));
	}

	private void cadastrarSemObservacao(String qtd, String carta, String idioma, String condicao) {
		var cartaId = resolverCarta(carta);
		var idiomaEnum = IdiomaCarta.deTexto(idioma);
		var condicaoEnum = CondicaoCarta.deTexto(condicao);
		this.ultimaCarta = cartaId;
		this.ultimoIdioma = idiomaEnum;
		this.ultimaCondicao = condicaoEnum;
		executarCapturando(() -> colecaoServico.cadastrarOuConsolidarItem(new UsuarioIdentificador(usuarioAtual),
				cartaId, idiomaEnum, condicaoEnum, Integer.parseInt(qtd), Optional.empty()));
	}

	private CotacaoReferencia registrarCotacaoComoAdmin(CartaIdentificador carta, IdiomaCarta idioma,
			CondicaoCarta condicao, BigDecimal valor) {
		this.adminAtual = true;
		try {
			return cotacaoServico.registrarOuAtualizarCotacao(carta, idioma, condicao, valor);
		} finally {
			this.adminAtual = false;
		}
	}

	private void registrarColecaoNoCatalogo(String codigoColecao, String nome, int totalCatalogado) {
		totaisCatalogadosPorColecao.put(codigoColecao, totalCatalogado);
		nomesColecoes.put(codigoColecao, nome);
	}

	private void registrarCartaNoCatalogo(String nome, String codigo, String colecao) {
		var cartaId = new CartaIdentificador(codigo);
		var resumo = new CartaColecaoResumo(cartaId, nome, colecao);
		catalogoCartas.putIfAbsent(cartaId, resumo);
		indiceCartasPorNome.put(nome.trim().toLowerCase(Locale.ROOT), cartaId);
		indiceCartasPorNome.put(codigo.trim().toLowerCase(Locale.ROOT), cartaId);
	}

	private CartaIdentificador resolverCarta(String nomeOuCodigo) {
		var chave = nomeOuCodigo.trim().toLowerCase(Locale.ROOT);
		var existente = indiceCartasPorNome.get(chave);
		if (existente != null) {
			return existente;
		}
		var codigo = ultimaColecaoId.replace("-", "") + "-" + seqCarta.incrementAndGet();
		registrarCartaNoCatalogo(nomeOuCodigo, codigo, ultimaColecaoId);
		return new CartaIdentificador(codigo);
	}

	private void executarCapturando(Runnable acao) {
		this.ultimaExcecao = null;
		try {
			acao.run();
		} catch (Throwable erro) {
			this.ultimaExcecao = erro;
		}
	}

	private static final class Validate {
		private static void positiveQuantityCheck(int quantidade) {
			if (quantidade <= 0) {
				throw new IllegalArgumentException("A quantidade na wishlist deve ser positiva");
			}
		}
	}
}

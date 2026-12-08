package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.ContextoUsuarioAdm;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.IInteresseReposicaoConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.spi.ICartaRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.spi.IColecaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.deck.spi.IDeckRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.MotivoEsgotamento;
import com.cesar.tgchub.tcghub.dominio.adm.produto.BoosterBoxValidacaoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CartaAvulsaValidacaoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.DeckValidacaoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.produto.OrigemReposicao;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.produto.ProdutoServico;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IHistoricoVendaConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IVitrineLojaSincronizacao;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import io.cucumber.java.Before;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

/**
 * Step Definitions de avise-me.feature (T4 — Thiago Medeiros). Os serviços do
 * Avise-me, as três estratégias de canal e o {@link ProdutoServico} do catálogo
 * são reais: repor e ocultar passam pelo gatilho do catálogo, como na
 * aplicação. Repositórios, caixas de saída e vitrine são dublês em memória.
 */
public final class AviseMeStepDefinitions {
	private static final LocalDate DIA = LocalDate.of(2026, 11, 20);
	private static final Instant INICIO = DIA.atTime(9, 0).toInstant(ZoneOffset.UTC);
	private static final String ADMINISTRADOR = "admin";
	private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

	private final RelogioAjustavel relogio = new RelogioAjustavel(INICIO);
	private final RepositoriosAviseMeEmMemoria repositorios = new RepositoriosAviseMeEmMemoria();
	private final Map<String, Produto> produtosPorNome = new LinkedHashMap<>();
	private final List<String> emailsEnviados = new ArrayList<>();
	private final List<UsuarioIdentificador> pushesEnviados = new ArrayList<>();
	private final Map<Sku, Integer> vitrine = new LinkedHashMap<>();
	private final Map<Sku, List<UsuarioIdentificador>> interessadosWishlist = new LinkedHashMap<>();

	private String usuarioAtual = ADMINISTRADOR;
	private AviseMeServico aviseMeServico;
	private ReposicaoAvisoServico reposicaoServico;
	private NotificacaoServico notificacaoServico;
	private ConversaoAvisoServico conversaoServico;
	private ProdutoServico produtoServico;

	private @Nullable Throwable ultimaExcecao;
	private @Nullable SituacaoAviseMe situacao;
	private @Nullable ResumoNotificacoes resumo;
	private @Nullable TaxaConversao taxa;

	@Before
	public void configurarCenario() {
		ContextoUsuarioAdm.definirAdministrador(true);
		var segurancaServico = mock(ISegurancaServico.class);
		when(segurancaServico.getUsuario()).thenAnswer(inv -> usuarioAtual);
		when(segurancaServico.possuiAutorizacao(Autorizacao.USUARIO.name())).thenReturn(true);
		when(segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name()))
				.thenAnswer(inv -> ContextoUsuarioAdm.ehAdministrador());

		IVitrineLojaSincronizacao vitrineLoja = new IVitrineLojaSincronizacao() {
			@Override
			public void sincronizar(Produto produto) {
				var livres = produto.getVisibilidade() == Visibilidade.OCULTO ? 0
						: Math.max(0, produto.getEstoque() - reposicaoServico.unidadesReservadas(produto.getSku()));
				vitrine.put(produto.getSku(), livres);
			}

			@Override
			public void retirar(Sku sku) {
				vitrine.remove(sku);
			}
		};
		var estrategias = List.of(new PlataformaCanalNotificacaoStrategy(),
				new EmailCanalNotificacaoStrategy((destino, assunto, corpo) -> emailsEnviados.add(destino + "|" + corpo)),
				new PushCanalNotificacaoStrategy((destino, titulo, link) -> pushesEnviados.add(destino)));
		reposicaoServico = new ReposicaoAvisoServico(segurancaServico, repositorios.avisos(), repositorios.lotes(),
				repositorios.notificacoes(), cliente -> new ContatoCliente(cliente, Optional.of(email(cliente))),
				List.copyOf(estrategias), repositorios.produtos(), vitrineLoja, interesseWishlist(), relogio);
		aviseMeServico = new AviseMeServico(segurancaServico, repositorios.avisos(), repositorios.notificacoes(),
				repositorios.produtos(), relogio);
		notificacaoServico = new NotificacaoServico(segurancaServico, repositorios.notificacoes(),
				repositorios.produtos(), vitrineLoja, relogio);
		conversaoServico = new ConversaoAvisoServico(segurancaServico, repositorios.notificacoes(),
				repositorios.avisos());

		var cartas = mock(ICartaRepositorio.class);
		var colecoes = mock(IColecaoRepositorio.class);
		var decks = mock(IDeckRepositorio.class);
		IHistoricoVendaConsulta historicoVenda = sku -> false;
		produtoServico = new ProdutoServico(segurancaServico, repositorios.produtos(),
				List.of(new CartaAvulsaValidacaoStrategy(cartas), new BoosterBoxValidacaoStrategy(colecoes),
						new DeckValidacaoStrategy(decks, cartas)),
				evento -> {
				}, historicoVenda, vitrineLoja, reposicaoServico, relogio);
	}

	/** Wishlist simulada: interessados por SKU. */
	private IInteresseReposicaoConsulta interesseWishlist() {
		return sku -> interessadosWishlist.getOrDefault(sku, List.of());
	}

	// ------------------------------------------------------------------ contexto

	@Dado("que existe o produto disponível para aviso {string} com estoque {string}, visibilidade {string} e Avise-me {string}")
	public void que_existe_o_produto_disponivel_para_aviso(String nome, String estoque, String visibilidade,
			String aviseMe) {
		var numero = produtosPorNome.size() + 1;
		var produto = new Produto(Optional.of(new ProdutoIdentificador("PRD-" + numero)), skuDoNome(nome), nome,
				Optional.empty(), CategoriaProduto.BOOSTER_BOX, Optional.empty(), new ColecaoIdentificador("OP01"),
				Optional.empty(), Optional.empty(), new BigDecimal("599.90"), new BigDecimal("400.00"),
				Integer.parseInt(estoque), Visibilidade.valueOf(visibilidade), "habilitado".equals(aviseMe), List.of(),
				List.of());
		repositorios.produtos().incluir(produto);
		produtosPorNome.put(nome, produto);
	}

	@Dado("que sou o cliente {string} autenticado na loja")
	public void que_sou_o_cliente_autenticado_na_loja(String cliente) {
		usuarioAtual = cliente;
	}

	// ------------------------------------------------------------------ RN001

	@Quando("eu visualizo o produto {string}")
	public void eu_visualizo_o_produto(String produto) {
		situacao = aviseMeServico.situacao(sku(produto));
	}

	@Entao("o botão Avise-me é exibido para o produto {string}")
	public void o_botao_avise_me_e_exibido_para_o_produto(String produto) {
		assertTrue(situacao().exibirBotao());
		assertTrue(aviseMeServico.situacaoPublica(sku(produto)).exibirBotao());
	}

	@Entao("o botão Avise-me não é exibido para o produto {string}")
	public void o_botao_avise_me_nao_e_exibido_para_o_produto(String produto) {
		assertFalse(situacao().exibirBotao());
		assertFalse(aviseMeServico.situacaoPublica(sku(produto)).exibirBotao());
	}

	@Quando("eu tento me inscrever no Avise-me do produto {string}")
	public void eu_tento_me_inscrever_no_avise_me_do_produto(String produto) {
		try {
			aviseMeServico.inscrever(sku(produto));
		} catch (RuntimeException excecao) {
			ultimaExcecao = excecao;
		}
	}

	@Entao("a inscrição no Avise-me é rejeitada porque o produto não está esgotado")
	public void a_inscricao_no_avise_me_e_rejeitada_porque_o_produto_nao_esta_esgotado() {
		var excecao = assertInstanceOf(IllegalArgumentException.class, ultimaExcecao);
		assertEquals(AvisoReposicao.PRODUTO_NAO_ESGOTADO, excecao.getMessage());
		assertEquals(0, repositorios.avisos().contarPorProduto().values().stream().mapToInt(Integer::intValue).sum());
	}

	// ------------------------------------------------------------------ RN002

	@Quando("eu me inscrevo no Avise-me do produto {string}")
	public void eu_me_inscrevo_no_avise_me_do_produto(String produto) {
		var inscricao = aviseMeServico.inscrever(sku(produto));
		assertEquals(1, inscricao.posicao());
	}

	@Entao("o cliente {string} passa a constar na fila de aviso do produto {string} com a data e hora da inscrição")
	public void o_cliente_passa_a_constar_na_fila_com_a_data_e_hora_da_inscricao(String cliente, String produto) {
		var aviso = repositorios.avisos().buscar(new UsuarioIdentificador(cliente), sku(produto)).orElseThrow();
		assertEquals(relogio.instant(), aviso.getInscritoEm());
		assertEquals(List.of(cliente), clientesNaFila(produto));
	}

	@Dado("que o cliente {string} já está inscrito no Avise-me do produto {string}")
	public void que_o_cliente_ja_esta_inscrito_no_avise_me_do_produto(String cliente, String produto) {
		inscreverComo(cliente, produto);
	}

	@Entao("a inscrição no Avise-me é rejeitada porque o cliente já possui aviso para este produto")
	public void a_inscricao_e_rejeitada_porque_o_cliente_ja_possui_aviso() {
		var excecao = assertInstanceOf(IllegalStateException.class, ultimaExcecao);
		assertEquals(AvisoReposicao.JA_INSCRITO, excecao.getMessage());
	}

	@Entao("a fila de aviso do produto {string} continua com {string} inscrição do cliente {string}")
	public void a_fila_continua_com_inscricao_do_cliente(String produto, String quantidade, String cliente) {
		var doCliente = clientesNaFila(produto).stream().filter(cliente::equals).count();
		assertEquals(Long.parseLong(quantidade), doCliente);
	}

	@Quando("eu cancelo minha inscrição no Avise-me do produto {string}")
	public void eu_cancelo_minha_inscricao_no_avise_me_do_produto(String produto) {
		aviseMeServico.cancelar(sku(produto));
	}

	@Entao("o cliente {string} deixa de constar na fila de aviso do produto {string}")
	public void o_cliente_deixa_de_constar_na_fila_de_aviso_do_produto(String cliente, String produto) {
		assertFalse(clientesNaFila(produto).contains(cliente));
		assertFalse(aviseMeServico.inscrito(new UsuarioIdentificador(cliente), sku(produto)));
	}

	// ------------------------------------------------------------------ integração com a Wishlist

	@Quando("eu ligo o alerta de reposição da Wishlist para os produtos {string} e {string}")
	public void eu_ligo_o_alerta_de_reposicao_da_wishlist_para_os_produtos(String primeiro, String segundo) {
		aviseMeServico.sincronizarInteresse(List.of(sku(primeiro), sku(segundo)), true);
	}

	@Quando("eu ligo o alerta de reposição da Wishlist para o produto {string}")
	public void eu_ligo_o_alerta_de_reposicao_da_wishlist_para_o_produto(String produto) {
		assertEquals(List.of(), aviseMeServico.sincronizarInteresse(List.of(sku(produto)), true));
	}

	@Quando("eu desligo o alerta de reposição da Wishlist para o produto {string}")
	public void eu_desligo_o_alerta_de_reposicao_da_wishlist_para_o_produto(String produto) {
		assertEquals(List.of(sku(produto)), aviseMeServico.sincronizarInteresse(List.of(sku(produto)), false));
	}

	@Dado("que os clientes {string} e {string} têm o produto {string} na Wishlist com alerta de reposição")
	public void que_os_clientes_tem_o_produto_na_wishlist_com_alerta(String primeiro, String segundo,
			String produto) {
		interessadosWishlist.put(sku(produto),
				List.of(new UsuarioIdentificador(primeiro), new UsuarioIdentificador(segundo)));
	}

	@Quando("o administrador esgota o produto {string} com o Avise-me {string}")
	public void o_administrador_esgota_o_produto_com_o_avise_me(String produto, String aviseMe) {
		comoAdministrador(() -> produtoServico.esgotar(produtoPorNome(produto).getIdentificador().orElseThrow(),
				Optional.of(MotivoEsgotamento.ESTOQUE_FISICO_ZERADO), "habilitado".equals(aviseMe)));
	}

	@Entao("a fila de aviso do produto {string} tem, em ordem, os clientes {string} e {string}")
	public void a_fila_tem_em_ordem_os_clientes(String produto, String primeiro, String segundo) {
		assertEquals(List.of(primeiro, segundo), clientesNaFila(produto));
	}

	@Entao("o cliente {string} não entra na fila de aviso do produto {string}")
	public void o_cliente_nao_entra_na_fila_de_aviso_do_produto(String cliente, String produto) {
		assertFalse(clientesNaFila(produto).contains(cliente));
	}

	// ------------------------------------------------------------------ RN003

	@Dado("que a fila de aviso do produto {string} possui, em ordem de inscrição, os clientes {string}, {string}, {string} e {string}")
	public void a_fila_possui_quatro_clientes(String produto, String c1, String c2, String c3, String c4) {
		List.of(c1, c2, c3, c4).forEach(cliente -> inscreverComo(cliente, produto));
	}

	@Dado("que a fila de aviso do produto {string} possui, em ordem de inscrição, os clientes {string}, {string} e {string}")
	public void a_fila_possui_tres_clientes(String produto, String c1, String c2, String c3) {
		List.of(c1, c2, c3).forEach(cliente -> inscreverComo(cliente, produto));
	}

	@Dado("que a fila de aviso do produto {string} possui, em ordem de inscrição, os clientes {string} e {string}")
	public void a_fila_possui_dois_clientes(String produto, String c1, String c2) {
		List.of(c1, c2).forEach(cliente -> inscreverComo(cliente, produto));
	}

	@Quando("o administrador repõe {string} unidades do produto {string} disparando o evento EstoqueReposto")
	public void o_administrador_repoe_unidades(String quantidade, String produto) {
		repor(produto, Integer.parseInt(quantidade));
	}

	@Entao("os clientes {string} e {string} são atendidos com {string} unidade cada")
	public void os_clientes_sao_atendidos_com_unidade_cada(String c1, String c2, String unidades) {
		var notificacoes = notificacoesDoUltimoLote();
		assertEquals(List.of(c1, c2), notificacoes.stream().map(n -> n.getCliente().toString()).toList());
		assertEquals(Integer.parseInt(unidades) * 2, reposicaoServico.unidadesReservadas(notificacoes.getFirst()
				.getProduto()));
	}

	@Entao("cada cliente atendido recebe uma notificação na plataforma, por e-mail e por push com o link direto do produto {string}")
	public void cada_cliente_recebe_notificacao_nos_tres_canais(String produto) {
		var link = "/catalogo/" + sku(produto);
		for (var notificacao : notificacoesDoUltimoLote()) {
			assertEquals(link, notificacao.link());
			for (var canal : CanalNotificacao.values()) {
				assertTrue(notificacao.enviadaPor(canal), "faltou o canal " + canal);
			}
			assertEquals(1, notificacoesNaoLidasDe(notificacao.getCliente()));
			var email = email(notificacao.getCliente());
			assertTrue(emailsEnviados.stream().anyMatch(e -> e.startsWith(email + "|") && e.contains(link)));
			assertTrue(pushesEnviados.contains(notificacao.getCliente()));
		}
	}

	@Entao("cada cliente atendido tem {string} unidade do produto {string} reservada por {string} minutos")
	public void cada_cliente_tem_unidade_reservada(String unidades, String produto, String minutos) {
		var notificacoes = notificacoesDoUltimoLote();
		for (var notificacao : notificacoes) {
			var reserva = notificacao.getReserva();
			assertEquals(StatusReserva.ATIVA, reserva.status());
			assertEquals(Duration.ofMinutes(Long.parseLong(minutos)),
					Duration.between(notificacao.getCriadaEm(), reserva.expiraEm()));
		}
		assertEquals(Integer.parseInt(unidades) * notificacoes.size(),
				reposicaoServico.unidadesReservadas(sku(produto)));
	}

	@Entao("os avisos de {string} e {string} são removidos da fila")
	public void os_avisos_sao_removidos_da_fila(String c1, String c2) {
		var sku = produtosPorNome.values().iterator().next().getSku();
		assertFalse(aviseMeServico.inscrito(new UsuarioIdentificador(c1), sku));
		assertFalse(aviseMeServico.inscrito(new UsuarioIdentificador(c2), sku));
	}

	@Entao("os clientes {string} e {string} continuam na fila de aviso do produto {string} na mesma ordem")
	public void os_clientes_continuam_na_fila_na_mesma_ordem(String c1, String c2, String produto) {
		assertEquals(List.of(c1, c2), clientesNaFila(produto));
	}

	@Entao("é gravado um lote de disparo para o produto {string} com quantidade reposta {string}, {string} clientes atendidos e {string} clientes restantes na fila")
	public void e_gravado_um_lote_de_disparo(String produto, String quantidade, String atendidos, String restantes) {
		var lotes = repositorios.lotes().listar(Optional.of(sku(produto)));
		assertEquals(1, lotes.size());
		var lote = lotes.getFirst();
		assertEquals(Integer.parseInt(quantidade), lote.getQuantidadeReposta());
		assertEquals(Integer.parseInt(atendidos), lote.getAtendidos());
		assertEquals(Integer.parseInt(restantes), lote.getRestantesNaFila());
		assertEquals(OrigemReposicao.REPOSICAO, lote.getOrigem());
		assertEquals(relogio.instant(), lote.getDisparadoEm());
	}

	@Entao("a fila de aviso do produto {string} fica vazia")
	public void a_fila_de_aviso_do_produto_fica_vazia(String produto) {
		assertEquals(List.of(), clientesNaFila(produto));
	}

	@Entao("{string} unidades do produto {string} ficam disponíveis para compra livre")
	public void unidades_ficam_disponiveis_para_compra_livre(String unidades, String produto) {
		assertEquals(Integer.parseInt(unidades), vitrine.get(sku(produto)));
		assertEquals(Integer.parseInt(unidades), repositorios.lotes().listar(Optional.of(sku(produto))).getFirst()
				.unidadesLivres());
	}

	@Dado("que o cliente {string} foi atendido na reposição do produto {string} às {string} com {string} unidade reservada")
	public void que_o_cliente_foi_atendido_na_reposicao(String cliente, String produto, String hora,
			String unidades) {
		inscreverComo(cliente, produto);
		relogio.ajustar(horario(hora));
		repor(produto, Integer.parseInt(unidades));
		assertEquals(Integer.parseInt(unidades), reposicaoServico.unidadesReservadas(sku(produto)));
		assertEquals(0, vitrine.get(sku(produto)));
	}

	@Quando("o cliente {string} não conclui a compra até {string}")
	public void o_cliente_nao_conclui_a_compra_ate(String cliente, String hora) {
		relogio.ajustar(horario(hora));
		assertEquals(1, reposicaoServico.expirarReservasVencidas());
	}

	@Entao("a reserva do cliente {string} expira às {string}")
	public void a_reserva_do_cliente_expira_as(String cliente, String hora) {
		var notificacao = notificacoesDe(new UsuarioIdentificador(cliente)).getFirst();
		assertEquals(StatusReserva.EXPIRADA, notificacao.getReserva().status());
		assertEquals(horario(hora), notificacao.getReserva().expiraEm());
	}

	@Entao("a unidade reservada volta ao estoque disponível do produto {string}")
	public void a_unidade_reservada_volta_ao_estoque_disponivel(String produto) {
		assertEquals(0, reposicaoServico.unidadesReservadas(sku(produto)));
		var estoque = repositorios.produtos().buscarPorSku(sku(produto)).orElseThrow().getEstoque();
		assertEquals(estoque, vitrine.get(sku(produto)));
	}

	// ------------------------------------------------------------------ RN004

	@Dado("que o cliente {string} possui {string} notificações não lidas e {string} notificações lidas")
	public void que_o_cliente_possui_notificacoes(String cliente, String naoLidas, String lidas) {
		var dono = new UsuarioIdentificador(cliente);
		var principal = produtosPorNome.values().iterator().next();
		for (var i = 0; i < Integer.parseInt(naoLidas); i++) {
			var produto = i == 0 ? ProdutoAvisavel.de(principal) : produtoAvulso("Carta Extra " + i);
			incluirNotificacao(dono, produto, relogio.instant().plusSeconds(i));
		}
		for (var i = 0; i < Integer.parseInt(lidas); i++) {
			var notificacao = incluirNotificacao(dono, produtoAvulso("Carta Lida " + i),
					relogio.instant().minusSeconds(60L + i));
			repositorios.notificacoes().alterar(notificacao.marcarComoLida());
		}
	}

	@Quando("eu abro o menu da plataforma")
	public void eu_abro_o_menu_da_plataforma() {
		resumo = notificacaoServico.resumo();
	}

	@Entao("o menu exibe {string} notificações não lidas")
	public void o_menu_exibe_notificacoes_nao_lidas(String quantidade) {
		if (resumo == null) {
			resumo = notificacaoServico.resumo();
		}
		assertEquals(Integer.parseInt(quantidade), resumo.naoLidas());
		assertEquals(Integer.parseInt(quantidade), notificacaoServico.resumo().naoLidas());
	}

	@Quando("eu marco a notificação de reposição do produto {string} como lida")
	public void eu_marco_a_notificacao_como_lida(String produto) {
		var lida = notificacaoServico.marcarComoLida(notificacaoNaLista(produto).getIdentificador().orElseThrow());
		assertEquals(SituacaoLeitura.LIDA, lida.getLeitura());
	}

	@Quando("eu dispenso a notificação de reposição do produto {string}")
	public void eu_dispenso_a_notificacao(String produto) {
		notificacaoServico.dispensar(notificacaoNaLista(produto).getIdentificador().orElseThrow());
	}

	@Entao("a notificação de reposição do produto {string} deixa de ser exibida na lista de notificações")
	public void a_notificacao_deixa_de_ser_exibida_na_lista(String produto) {
		assertTrue(notificacaoServico.listar().stream().noneMatch(n -> n.getProduto().equals(sku(produto))));
	}

	// ------------------------------------------------------------------ RN005

	@Quando("o administrador oculta o produto {string}")
	public void o_administrador_oculta_o_produto(String produto) {
		comoAdministrador(() -> produtoServico.ocultar(produtoPorNome(produto).getIdentificador().orElseThrow()));
	}

	@Entao("nenhum e-mail de aviso de reposição é enviado aos clientes {string}, {string} e {string}")
	public void nenhum_email_de_aviso_e_enviado(String c1, String c2, String c3) {
		for (var cliente : List.of(c1, c2, c3)) {
			var usuario = new UsuarioIdentificador(cliente);
			assertTrue(emailsEnviados.stream().noneMatch(e -> e.startsWith(email(usuario) + "|")));
			assertTrue(notificacoesDe(usuario).isEmpty());
		}
		assertTrue(pushesEnviados.isEmpty());
		assertTrue(repositorios.lotes().listar(Optional.empty()).isEmpty());
	}

	// ------------------------------------------------------------------ RN006

	@Dado("que o cliente {string} recebeu a notificação de reposição do produto {string} em {string}")
	public void que_o_cliente_recebeu_a_notificacao_em(String cliente, String produto, String dataHora) {
		inscreverComo(cliente, produto);
		relogio.ajustar(dataHora(dataHora));
		repor(produto, 1);
		assertEquals(dataHora(dataHora), notificacoesDe(new UsuarioIdentificador(cliente)).getFirst().getCriadaEm());
	}

	@Quando("o cliente {string} tem um pedido pago do produto {string} em {string}")
	public void o_cliente_tem_um_pedido_pago_em(String cliente, String produto, String dataHora) {
		conversaoServico.registrarPagamento(new UsuarioIdentificador(cliente), List.of(sku(produto)),
				dataHora(dataHora));
	}

	@Entao("a notificação de reposição do cliente {string} é marcada como convertida")
	public void a_notificacao_e_marcada_como_convertida(String cliente) {
		assertTrue(notificacoesDe(new UsuarioIdentificador(cliente)).getFirst().convertida());
	}

	@Entao("a notificação de reposição do cliente {string} não é marcada como convertida")
	public void a_notificacao_nao_e_marcada_como_convertida(String cliente) {
		assertFalse(notificacoesDe(new UsuarioIdentificador(cliente)).getFirst().convertida());
	}

	@Dado("que foram enviadas {string} notificações de reposição, das quais {string} foram convertidas")
	public void que_foram_enviadas_notificacoes(String enviadas, String convertidas) {
		var produto = ProdutoAvisavel.de(produtosPorNome.values().iterator().next());
		for (var i = 0; i < Integer.parseInt(enviadas); i++) {
			var criada = relogio.instant().minus(Duration.ofHours(i + 1L));
			var notificacao = incluirNotificacao(new UsuarioIdentificador("cliente" + i), produto, criada);
			if (i < Integer.parseInt(convertidas)) {
				repositorios.notificacoes().alterar(notificacao.registrarConversao(criada.plusSeconds(3600)));
			}
		}
	}

	@Quando("eu consulto a taxa de conversão do Avise-me")
	public void eu_consulto_a_taxa_de_conversao_do_avise_me() {
		taxa = conversaoServico.taxa(Optional.empty(), Optional.empty());
	}

	@Entao("a taxa de conversão exibida é {string} por cento")
	public void a_taxa_de_conversao_exibida_e(String percentual) {
		assertEquals(percentual, java.util.Objects.requireNonNull(taxa).percentual().toPlainString());
	}

	// ------------------------------------------------------------------ apoio

	private void inscreverComo(String cliente, String produto) {
		var anterior = usuarioAtual;
		usuarioAtual = cliente;
		try {
			relogio.avancar(Duration.ofMinutes(1));
			aviseMeServico.inscrever(sku(produto));
		} finally {
			usuarioAtual = anterior;
		}
	}

	private void repor(String produto, int quantidade) {
		comoAdministrador(() -> produtoServico.repor(produtoPorNome(produto).getIdentificador().orElseThrow(),
				quantidade));
	}

	private void comoAdministrador(Runnable acao) {
		var anterior = usuarioAtual;
		usuarioAtual = ADMINISTRADOR;
		try {
			acao.run();
		} finally {
			usuarioAtual = anterior;
		}
	}

	private Notificacao incluirNotificacao(UsuarioIdentificador cliente, ProdutoAvisavel produto, Instant criada) {
		var lote = repositorios.lotes().incluir(LoteDisparo.registrar(produto, OrigemReposicao.REPOSICAO, 1, 1, 0,
				criada));
		return repositorios.notificacoes().incluir(Notificacao.criar(cliente, produto,
				lote.getIdentificador().orElseThrow(), criada));
	}

	private Notificacao notificacaoNaLista(String produto) {
		return notificacaoServico.listar().stream().filter(n -> n.getProduto().equals(sku(produto))).findFirst()
				.orElseThrow();
	}

	private List<Notificacao> notificacoesDoUltimoLote() {
		var lote = repositorios.lotes().listar(Optional.empty()).getFirst();
		return repositorios.notificacoes().doLote(lote.getIdentificador().orElseThrow());
	}

	private List<Notificacao> notificacoesDe(UsuarioIdentificador cliente) {
		return repositorios.notificacoes().listarDoCliente(cliente);
	}

	private int notificacoesNaoLidasDe(UsuarioIdentificador cliente) {
		return repositorios.notificacoes().contarNaoLidas(cliente);
	}

	private List<String> clientesNaFila(String produto) {
		return repositorios.avisos().fila(sku(produto), Integer.MAX_VALUE).stream()
				.map(a -> a.getCliente().toString()).toList();
	}

	private Produto produtoPorNome(String nome) {
		return repositorios.produtos().buscarPorSku(sku(nome)).orElseThrow();
	}

	private Sku sku(String nome) {
		return java.util.Objects.requireNonNull(produtosPorNome.get(nome), "produto " + nome).getSku();
	}

	private static Sku skuDoNome(String nome) {
		var semAcento = java.text.Normalizer.normalize(nome, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return new Sku(semAcento.replaceAll("[^A-Za-z0-9]+", "-"));
	}

	private static ProdutoAvisavel produtoAvulso(String nome) {
		return new ProdutoAvisavel(skuDoNome(nome), nome, 0, Visibilidade.ESGOTADO, true);
	}

	private static String email(UsuarioIdentificador cliente) {
		return cliente.toString().toLowerCase(java.util.Locale.ROOT) + "@tcghub.test";
	}

	private static Instant horario(String hora) {
		return DIA.atTime(LocalTime.parse(hora)).toInstant(ZoneOffset.UTC);
	}

	private static Instant dataHora(String texto) {
		return LocalDateTime.parse(texto, DATA_HORA).toInstant(ZoneOffset.UTC);
	}

	private SituacaoAviseMe situacao() {
		return java.util.Objects.requireNonNull(situacao, "o produto não foi visualizado");
	}
}

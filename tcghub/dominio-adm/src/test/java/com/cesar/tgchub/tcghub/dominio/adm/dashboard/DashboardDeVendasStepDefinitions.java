package com.cesar.tgchub.tcghub.dominio.adm.dashboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.ContextoUsuarioAdm;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.CodigoSnapshot;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.ComparacaoSnapshots;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.Metrica;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.SnapshotDashboard;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.SnapshotDashboardServico;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.TabelaDestino;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.TipoDashboard;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.spi.ISnapshotDashboardRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi.IEventoNegocioRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

/**
 * Step Definitions de dashboard-de-vendas.feature (T3 — Thiago Medeiros). Os
 * serviços de domínio e as duas estratégias de granularidade são reais; a
 * projeção de eventos e o banco de snapshots são repositórios em memória.
 */
public final class DashboardDeVendasStepDefinitions {
	private static final Instant AGORA = Instant.parse("2026-11-23T12:00:00Z");
	private static final String ADMINISTRADOR = "admin";
	private static final Periodo PERIODO_ATUAL = periodo("2026-11-16", "2026-11-22");

	private final List<EventoNegocio> eventos = new ArrayList<>();
	private final Map<CodigoSnapshot, SnapshotDashboard> snapshots = new LinkedHashMap<>();
	private final Map<String, ProdutoAnalitico> produtos = new LinkedHashMap<>();
	private final List<String> colecoes = new ArrayList<>();
	private final Map<CategoriaProduto, BigDecimal> receitaPorCategoria = new LinkedHashMap<>();
	private final AtomicInteger sequencia = new AtomicInteger();

	private DashboardVendasServico dashboardServico;
	private SnapshotDashboardServico snapshotServico;

	private @Nullable Throwable ultimaExcecao;
	private @Nullable PainelVendas painelPorDia;
	private @Nullable PainelVendas painelPorSemana;
	private List<PontoPreco> historico = List.of();
	private FiltroDashboard filtroVisualizado = FiltroDashboard.doPeriodo(PERIODO_ATUAL);
	private TipoDashboard tipoVisualizado = TipoDashboard.VENDAS_RECEITA;
	private @Nullable SnapshotDashboard snapshotExportado;
	private @Nullable String hashAntesDaAlteracao;
	private @Nullable ComparacaoSnapshots comparacao;

	@Before
	public void configurarCenario() {
		ContextoUsuarioAdm.definirAdministrador(true);
		var segurancaServico = mock(ISegurancaServico.class);
		when(segurancaServico.getUsuario()).thenReturn(ADMINISTRADOR);
		when(segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name()))
				.thenAnswer(inv -> ContextoUsuarioAdm.ehAdministrador());

		dashboardServico = new DashboardVendasServico(segurancaServico, new EventosEmMemoria(),
				List.of(new PorDiaGranularidadeStrategy(), new PorSemanaGranularidadeStrategy()));
		snapshotServico = new SnapshotDashboardServico(segurancaServico, new SnapshotsEmMemoria(), dashboardServico,
				mock(IProdutoRepositorio.class), Clock.fixed(AGORA, ZoneOffset.UTC));
	}

	// ------------------------------------------------------------------ contexto

	@Dado("que existem as coleções analíticas {string} e {string}")
	public void que_existem_as_colecoes_analiticas_e(String primeira, String segunda) {
		colecoes.addAll(List.of(primeira, segunda));
	}

	@Dado("que existem os produtos analíticos {string} da categoria {string}, {string} da categoria {string} e {string} da categoria {string}")
	public void que_existem_os_produtos_analiticos(String nome1, String categoria1, String nome2, String categoria2,
			String nome3, String categoria3) {
		cadastrarProduto(nome1, categoria1);
		cadastrarProduto(nome2, categoria2);
		cadastrarProduto(nome3, categoria3);
	}

	// ------------------------------------------------------------------ RN009

	@Quando("eu tento abrir o dashboard de vendas")
	public void eu_tento_abrir_o_dashboard_de_vendas() {
		executar(() -> dashboardServico.consultar(FiltroDashboard.doPeriodo(PERIODO_ATUAL), Granularidade.DIA));
	}

	@Entao("o acesso ao dashboard é rejeitado por falta de autorização")
	public void o_acesso_ao_dashboard_e_rejeitado_por_falta_de_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, ultimaExcecao);
	}

	// ------------------------------------------------------------------ RN001

	@Dado("que existem os seguintes eventos de negócio:")
	public void que_existem_os_seguintes_eventos_de_negocio(DataTable tabela) {
		for (var linha : tabela.asMaps()) {
			registrar(TipoEventoNegocio.valueOf(linha.get("tipo")), linha.get("data"), linha.get("pedido"),
					produto("Zoro Líder NM"), 1, linha.get("valor"));
		}
	}

	@Quando("eu consulto o dashboard no período de {string} a {string}")
	public void eu_consulto_o_dashboard_no_periodo_de_a(String inicio, String fim) {
		consultar(FiltroDashboard.doPeriodo(periodo(inicio, fim)));
	}

	@Entao("a receita líquida do período é {string}")
	public void a_receita_liquida_do_periodo_e(String receita) {
		assertEquals(dinheiro(receita), painel().receitaLiquida());
		assertEquals(dinheiro(receita), painelPorSemana().receitaLiquida());
	}

	@Entao("a receita líquida por dia exibe {string} em {string} e {string} em {string}")
	public void a_receita_liquida_por_dia_exibe_em_e_em(String valor1, String data1, String valor2, String data2) {
		assertEquals(dinheiro(valor1), painel().pontoEm(LocalDate.parse(data1)).orElseThrow().receita());
		assertEquals(dinheiro(valor2), painel().pontoEm(LocalDate.parse(data2)).orElseThrow().receita());
		assertEquals(painel().filtro().periodo().dias(), painel().serie().size());
	}

	@Entao("a receita líquida por semana exibe {string} na semana iniciada em {string}")
	public void a_receita_liquida_por_semana_exibe_na_semana_iniciada_em(String valor, String semana) {
		var ponto = painelPorSemana().pontoEm(LocalDate.parse(semana)).orElseThrow();
		assertEquals(dinheiro(valor), ponto.receita());
		assertEquals(1, painelPorSemana().serie().size());
	}

	@Dado("que a receita líquida entre {string} e {string} foi {string}")
	public void que_a_receita_liquida_entre_e_foi(String inicio, String fim, String receita) {
		registrar(TipoEventoNegocio.VENDA, inicio, proximoPedido(), produto("Zoro Líder NM"), 1, receita);
	}

	@Entao("a receita líquida é comparada ao período de {string} a {string}")
	public void a_receita_liquida_e_comparada_ao_periodo_de_a(String inicio, String fim) {
		assertEquals(periodo(inicio, fim), painel().periodoAnterior());
	}

	@Entao("a variação da receita líquida em relação ao período anterior é {string} por cento")
	public void a_variacao_da_receita_liquida_em_relacao_ao_periodo_anterior_e_por_cento(String variacao) {
		assertEquals(Optional.of(dinheiro(variacao)), painel().variacaoReceitaLiquida());
		assertEquals(Optional.of(dinheiro(variacao)), painelPorSemana().variacaoReceitaLiquida());
	}

	// ------------------------------------------------------------------ RN002

	@Dado("que no período de {string} a {string} existem {string} pedidos, {string} eventos de falha de pagamento e {string} evento de reembolso")
	public void que_no_periodo_existem_pedidos_falhas_e_reembolsos(String inicio, String fim, String pedidos,
			String falhas, String reembolsos) {
		var criados = new ArrayList<String>();
		for (var i = 0; i < Integer.parseInt(pedidos); i++) {
			var pedido = proximoPedido();
			criados.add(pedido);
			registrar(TipoEventoNegocio.PEDIDO_CRIADO, inicio, pedido, null, 0, "0.00");
		}
		for (var i = 0; i < Integer.parseInt(falhas); i++) {
			registrar(TipoEventoNegocio.FALHA_PAGAMENTO, fim, criados.get(i), null, 0, "50.00");
		}
		for (var i = 0; i < Integer.parseInt(reembolsos); i++) {
			var pedido = criados.get(criados.size() - 1 - i);
			registrar(TipoEventoNegocio.VENDA, inicio, pedido, produto("Zoro Líder NM"), 1, "50.00");
			registrar(TipoEventoNegocio.REEMBOLSO, fim, pedido, produto("Zoro Líder NM"), 1, "50.00");
		}
	}

	@Dado("que no período de {string} a {string} não existe nenhum pedido")
	public void que_no_periodo_de_a_nao_existe_nenhum_pedido(String inicio, String fim) {
		assertTrue(eventos.stream().noneMatch(e -> periodo(inicio, fim).contem(e.data())));
	}

	@Entao("a taxa de falha exibida é {string} por cento")
	public void a_taxa_de_falha_exibida_e_por_cento(String taxa) {
		assertEquals(dinheiro(taxa), painel().taxaFalha().percentual());
	}

	@Entao("a taxa de reembolso exibida é {string} por cento")
	public void a_taxa_de_reembolso_exibida_e_por_cento(String taxa) {
		assertEquals(dinheiro(taxa), painel().taxaReembolso().percentual());
	}

	// ------------------------------------------------------------------ RN003

	@Dado("que no período anterior o produto {string} vendeu {string} unidades e o produto {string} vendeu {string} unidades")
	public void que_no_periodo_anterior_os_produtos_venderam(String produto1, String unidades1, String produto2,
			String unidades2) {
		var data = PERIODO_ATUAL.anterior().inicio().toString();
		vender(produto1, unidades1, data);
		vender(produto2, unidades2, data);
	}

	@Dado("que no período atual o produto {string} vendeu {string} unidades e o produto {string} vendeu {string} unidades")
	public void que_no_periodo_atual_os_produtos_venderam(String produto1, String unidades1, String produto2,
			String unidades2) {
		var data = PERIODO_ATUAL.inicio().toString();
		vender(produto1, unidades1, data);
		vender(produto2, unidades2, data);
	}

	@Quando("eu consulto o ranking de produtos do período atual")
	public void eu_consulto_o_ranking_de_produtos_do_periodo_atual() {
		consultar(FiltroDashboard.doPeriodo(PERIODO_ATUAL));
	}

	@Entao("o ranking exibe {string} em primeiro lugar com crescimento de {string} por cento")
	public void o_ranking_exibe_em_primeiro_lugar(String produto, String crescimento) {
		verificarRanking(0, produto, crescimento);
	}

	@Entao("o ranking exibe {string} em segundo lugar com crescimento de {string} por cento")
	public void o_ranking_exibe_em_segundo_lugar(String produto, String crescimento) {
		verificarRanking(1, produto, crescimento);
	}

	@Dado("que no período consultado a receita foi {string} em cartas avulsas, {string} em booster boxes e {string} em decks")
	public void que_no_periodo_consultado_a_receita_por_categoria(String cartas, String boosters, String decks) {
		receitaPorCategoria.put(CategoriaProduto.CARTA_AVULSA, dinheiro(cartas));
		receitaPorCategoria.put(CategoriaProduto.BOOSTER_BOX, dinheiro(boosters));
		receitaPorCategoria.put(CategoriaProduto.DECK, dinheiro(decks));
	}

	/**
	 * Distribui a receita de cada categoria entre as coleções até fechar os dois
	 * totais informados, gravando uma venda para cada parte.
	 */
	@Dado("que a coleção {string} vendeu {string} e a coleção {string} vendeu {string}")
	public void que_a_colecao_vendeu_e_a_colecao_vendeu(String colecao1, String valor1, String colecao2,
			String valor2) {
		var restantePorColecao = new LinkedHashMap<String, BigDecimal>();
		restantePorColecao.put(colecao1, dinheiro(valor1));
		restantePorColecao.put(colecao2, dinheiro(valor2));
		for (var categoria : receitaPorCategoria.entrySet()) {
			var restante = categoria.getValue();
			for (var colecao : restantePorColecao.entrySet()) {
				var parte = restante.min(colecao.getValue());
				if (parte.signum() > 0) {
					var base = produtoDaCategoria(categoria.getKey());
					registrar(TipoEventoNegocio.VENDA, PERIODO_ATUAL.inicio().toString(), proximoPedido(),
							new ProdutoAnalitico(base.sku(), base.nome(), Optional.of(colecao.getKey()),
									base.categoria()),
							1, parte.toPlainString());
					restante = restante.subtract(parte);
					colecao.setValue(colecao.getValue().subtract(parte));
				}
			}
			assertEquals(0, restante.signum(), "As receitas por categoria e por coleção devem ter o mesmo total");
		}
	}

	@Entao("as vendas por coleção exibem {string} para {string} e {string} para {string}")
	public void as_vendas_por_colecao_exibem(String valor1, String colecao1, String valor2, String colecao2) {
		assertEquals(dinheiro(valor1), receitaDaColecao(colecao1));
		assertEquals(dinheiro(valor2), receitaDaColecao(colecao2));
	}

	@Entao("a distribuição da receita por categoria exibe {string} por cento em {string}, {string} por cento em {string} e {string} por cento em {string}")
	public void a_distribuicao_da_receita_por_categoria_exibe(String p1, String c1, String p2, String c2, String p3,
			String c3) {
		assertEquals(dinheiro(p1), percentualDaCategoria(c1));
		assertEquals(dinheiro(p2), percentualDaCategoria(c2));
		assertEquals(dinheiro(p3), percentualDaCategoria(c3));
		assertEquals(dinheiro("100.00"), painel().categorias().stream().map(PainelVendas.FatiaCategoria::percentual)
				.reduce(BigDecimal.ZERO, BigDecimal::add));
	}

	// ------------------------------------------------------------------ RN004

	@Dado("que o produto analítico {string} possui eventos de alteração de preço para {string} em {string}, {string} em {string} e {string} em {string}")
	public void que_o_produto_analitico_possui_alteracoes_de_preco(String nome, String preco1, String data1,
			String preco2, String data2, String preco3, String data3) {
		// Gravados fora de ordem para conferir a ordenação por data.
		registrar(TipoEventoNegocio.PRECO_ALTERADO, data3, null, produto(nome), 0, preco3);
		registrar(TipoEventoNegocio.PRECO_ALTERADO, data1, null, produto(nome), 0, preco1);
		registrar(TipoEventoNegocio.PRECO_ALTERADO, data2, null, produto(nome), 0, preco2);
	}

	@Quando("eu consulto o histórico de preço do produto analítico {string}")
	public void eu_consulto_o_historico_de_preco_do_produto_analitico(String nome) {
		executar(() -> historico = dashboardServico.historicoPreco(produto(nome).sku(), Optional.empty()));
	}

	@Entao("o gráfico de oscilação exibe {string} pontos de preço ordenados por data")
	public void o_grafico_de_oscilacao_exibe_pontos_ordenados_por_data(String quantidade) {
		assertNull(ultimaExcecao);
		assertEquals(Integer.parseInt(quantidade), historico.size());
		assertEquals(historico.stream().sorted(Comparator.comparing(PontoPreco::data)).toList(), historico);
	}

	@Entao("o último ponto do gráfico é {string} em {string}")
	public void o_ultimo_ponto_do_grafico_e_em(String preco, String data) {
		assertEquals(new PontoPreco(LocalDate.parse(data), dinheiro(preco)), historico.getLast());
	}

	// ------------------------------------------------------------------ RN005

	@Dado("que existem eventos de negócio de vendas e reembolsos das coleções {string} e {string} em todas as categorias de produto")
	public void que_existem_eventos_de_vendas_e_reembolsos_das_colecoes(String colecao1, String colecao2) {
		var valor = 100;
		for (var colecao : List.of(colecao1, colecao2)) {
			for (var categoria : CategoriaProduto.values()) {
				var base = produtoDaCategoria(categoria);
				var produto = new ProdutoAnalitico(base.sku(), base.nome(), Optional.of(colecao), base.categoria());
				var pedido = proximoPedido();
				registrar(TipoEventoNegocio.VENDA, "2026-11-17", pedido, produto, 3, String.valueOf(valor));
				registrar(TipoEventoNegocio.REEMBOLSO, "2026-11-19", pedido, produto, 1, String.valueOf(valor / 4));
				// Fora do período: não pode entrar em nenhuma métrica.
				registrar(TipoEventoNegocio.VENDA, "2026-11-25", proximoPedido(), produto, 1, "999.00");
				valor += 10;
			}
		}
	}

	@Quando("eu filtro o dashboard pelo período de {string} a {string}, coleção {string}, tipo de evento {string} e categoria {string}")
	public void eu_filtro_o_dashboard_com_filtros_combinados(String inicio, String fim, String colecao, String tipo,
			String categoria) {
		consultar(new FiltroDashboard(periodo(inicio, fim), Optional.of(colecao),
				Optional.of(TipoEventoNegocio.valueOf(tipo)), Optional.of(CategoriaProduto.valueOf(categoria))));
	}

	@Entao("todas as métricas consideram apenas eventos do tipo {string} de produtos {string} da coleção {string} no período informado")
	public void todas_as_metricas_consideram_apenas_os_eventos_filtrados(String tipo, String categoria,
			String colecao) {
		Predicate<EventoNegocio> esperado = e -> painel().filtro().periodo().contem(e.data())
				&& e.tipo() == TipoEventoNegocio.valueOf(tipo)
				&& e.produto().flatMap(ProdutoAnalitico::categoria).equals(Optional.of(CategoriaProduto.valueOf(categoria)))
				&& e.produto().flatMap(ProdutoAnalitico::colecao).equals(Optional.of(colecao));
		verificarMetricasSobre(esperado);
		assertTrue(painel().ranking().stream().allMatch(i -> i.produto().colecao().equals(Optional.of(colecao))
				&& i.produto().categoria().equals(Optional.of(CategoriaProduto.valueOf(categoria)))));
		assertEquals(List.of(colecao), painel().colecoes().stream().map(PainelVendas.VendaPorColecao::colecao).toList());
		assertEquals(1, painel().pedidosPagos());
	}

	@Quando("eu filtro o dashboard apenas pelo período de {string} a {string}")
	public void eu_filtro_o_dashboard_apenas_pelo_periodo(String inicio, String fim) {
		consultar(new FiltroDashboard(periodo(inicio, fim), Optional.of(" "), Optional.empty(), Optional.empty()));
	}

	@Entao("as métricas consideram eventos de todas as coleções, tipos de evento e categorias no período informado")
	public void as_metricas_consideram_eventos_de_todas_as_colecoes() {
		verificarMetricasSobre(e -> painel().filtro().periodo().contem(e.data()));
		assertEquals(colecoes.size(), painel().colecoes().size());
		assertTrue(painel().categorias().stream().allMatch(f -> f.receita().signum() > 0));
	}

	@Quando("eu tento filtrar o dashboard pelo período de {string} a {string}")
	public void eu_tento_filtrar_o_dashboard_pelo_periodo_de_a(String inicio, String fim) {
		executar(() -> dashboardServico.consultar(FiltroDashboard.doPeriodo(periodo(inicio, fim)), Granularidade.DIA));
	}

	@Entao("o filtro é rejeitado porque a data inicial não pode ser posterior à data final")
	public void o_filtro_e_rejeitado_porque_a_data_inicial_e_posterior_a_final() {
		assertInstanceOf(IllegalArgumentException.class, ultimaExcecao);
		assertEquals(Periodo.PERIODO_INVALIDO, ultimaExcecao.getMessage());
	}

	// ------------------------------------------------------------------ RN006

	@Dado("que no período de {string} a {string} a receita foi {string} com {string} pedidos pagos")
	public void que_no_periodo_a_receita_foi_com_pedidos_pagos(String inicio, String fim, String receita,
			String pedidosPagos) {
		var quantidade = Integer.parseInt(pedidosPagos);
		var valor = quantidade == 0 ? BigDecimal.ZERO
				: dinheiro(receita).divide(BigDecimal.valueOf(quantidade), 2, java.math.RoundingMode.HALF_UP);
		for (var i = 0; i < quantidade; i++) {
			registrar(TipoEventoNegocio.VENDA, inicio, proximoPedido(), produto("Booster Box OP-01"), 1,
					valor.toPlainString());
		}
	}

	@Entao("o ticket médio exibido é {string}")
	public void o_ticket_medio_exibido_e(String ticket) {
		assertEquals(dinheiro(ticket), painel().ticketMedio());
	}

	// ------------------------------------------------------------------ RN007

	@Dado("que estou visualizando o dashboard {string} no período de {string} a {string}")
	public void que_estou_visualizando_o_dashboard_no_periodo(String tipo, String inicio, String fim) {
		tipoVisualizado = TipoDashboard.valueOf(tipo);
		filtroVisualizado = FiltroDashboard.doPeriodo(periodo(inicio, fim));
		registrarVendasDeExemplo(inicio);
	}

	@Quando("eu exporto o dashboard como snapshot para a tabela de destino {string}")
	public void eu_exporto_o_dashboard_como_snapshot(String destino) {
		exportar(destino);
	}

	@Entao("é gravado um snapshot do tipo {string} com as métricas exibidas, a tabela de destino {string} e o total de registros exportados")
	public void e_gravado_um_snapshot_com_metricas_destino_e_total(String tipo, String destino) {
		assertNull(ultimaExcecao);
		var snapshot = snapshotExportado();
		assertEquals(TipoDashboard.valueOf(tipo), snapshot.getTipo());
		assertEquals(snapshot, snapshots.get(snapshot.getCodigo()));
		assertEquals(snapshotServico.metricasAtuais(tipoVisualizado, filtroVisualizado, Granularidade.DIA).metricas(),
				snapshot.getMetricas());
		var painel = dashboardServico.consultar(filtroVisualizado, Granularidade.DIA);
		assertEquals(Optional.of(painel.receitaLiquida()), snapshot.metrica("receitaLiquida").map(Metrica::valor));
		assertEquals(new TabelaDestino(destino), snapshot.getDestino());
		assertEquals(painel.totalEventos(), snapshot.getTotalRegistros());
		assertTrue(snapshot.getTotalRegistros() > 0);
	}

	@Entao("o snapshot registra um hash SHA-256 de integridade e a versão do esquema {string}")
	public void o_snapshot_registra_hash_e_versao(String versao) {
		var snapshot = snapshotExportado();
		assertTrue(snapshot.getHash().matches("^[0-9a-f]{64}$"));
		assertEquals(SnapshotDashboard.calcularHash(snapshot.getTipo(), snapshot.getFiltro(),
				snapshot.getGranularidade(), snapshot.getMetricas(), versao), snapshot.getHash());
		assertEquals(versao, snapshot.getVersaoEsquema());
		assertEquals(ADMINISTRADOR, snapshot.getExportadoPor().toString());
	}

	@Dado("que existe o snapshot {string} do tipo {string}")
	public void que_existe_o_snapshot_do_tipo(String codigo, String tipo) {
		gravarSnapshot(codigo, TipoDashboard.valueOf(tipo), List.of(Metrica.de("receitaLiquida", sequencia.get())));
	}

	@Quando("eu tento alterar as métricas do snapshot {string}")
	public void eu_tento_alterar_as_metricas_do_snapshot(String codigo) {
		hashAntesDaAlteracao = snapshots.get(new CodigoSnapshot(codigo)).getHash();
		executar(() -> snapshotServico.alterarMetricas(new CodigoSnapshot(codigo),
				List.of(Metrica.de("receitaLiquida", new BigDecimal("999999.99")))));
	}

	@Entao("a alteração é rejeitada porque o snapshot {string} é imutável")
	public void a_alteracao_e_rejeitada_porque_o_snapshot_e_imutavel(String codigo) {
		assertInstanceOf(IllegalStateException.class, ultimaExcecao);
		assertEquals("o snapshot " + codigo + " é imutável", ultimaExcecao.getMessage());
	}

	@Entao("o hash de integridade do snapshot {string} permanece o mesmo")
	public void o_hash_de_integridade_do_snapshot_permanece_o_mesmo(String codigo) {
		assertEquals(hashAntesDaAlteracao, snapshots.get(new CodigoSnapshot(codigo)).getHash());
	}

	@Dado("que já existe um snapshot exportado com o mesmo hash SHA-256 das métricas atuais")
	public void que_ja_existe_um_snapshot_com_o_mesmo_hash() {
		registrarVendasDeExemplo(PERIODO_ATUAL.inicio().toString());
		exportar("analitico.vendas_receita");
		assertNull(ultimaExcecao);
	}

	@Quando("eu tento exportar o dashboard como snapshot para a tabela de destino {string}")
	public void eu_tento_exportar_o_dashboard_como_snapshot(String destino) {
		snapshotExportado = null;
		exportar(destino);
	}

	@Entao("a exportação é rejeitada porque já existe um snapshot com o mesmo hash de integridade")
	public void a_exportacao_e_rejeitada_por_hash_existente() {
		assertInstanceOf(IllegalStateException.class, ultimaExcecao);
		assertEquals(SnapshotDashboardServico.HASH_EXISTENTE, ultimaExcecao.getMessage());
		assertNull(snapshotExportado);
		assertEquals(1, snapshots.size());
	}

	// ------------------------------------------------------------------ RN008

	@Dado("que existe o snapshot {string} do tipo {string} com receita líquida {string} e ticket médio {string}")
	public void que_existe_o_snapshot_com_receita_e_ticket(String codigo, String tipo, String receita,
			String ticket) {
		gravarSnapshot(codigo, TipoDashboard.valueOf(tipo),
				List.of(Metrica.de("receitaLiquida", dinheiro(receita)), Metrica.de("ticketMedio", dinheiro(ticket))));
	}

	@Quando("eu comparo o snapshot {string} com o snapshot {string}")
	public void eu_comparo_o_snapshot_com_o_snapshot(String primeiro, String segundo) {
		comparar(List.of(primeiro, segundo));
	}

	@Entao("a comparação exibe variação de {string} por cento na receita líquida")
	public void a_comparacao_exibe_variacao_na_receita_liquida(String variacao) {
		assertNull(ultimaExcecao);
		assertEquals(Optional.of(dinheiro(variacao)), comparacao.linha("receitaLiquida").orElseThrow().variacao());
	}

	@Entao("a comparação exibe variação de {string} por cento no ticket médio")
	public void a_comparacao_exibe_variacao_no_ticket_medio(String variacao) {
		assertEquals(Optional.of(dinheiro(variacao)), comparacao.linha("ticketMedio").orElseThrow().variacao());
	}

	@Entao("a comparação é rejeitada porque os snapshots devem ser do mesmo tipo de dashboard")
	public void a_comparacao_e_rejeitada_por_tipos_diferentes() {
		assertInstanceOf(IllegalArgumentException.class, ultimaExcecao);
		assertEquals(SnapshotDashboard.TIPOS_DIFERENTES, ultimaExcecao.getMessage());
		assertNull(comparacao);
	}

	@Dado("que existem os snapshots {string}, {string} e {string} do tipo {string}")
	public void que_existem_os_snapshots_do_tipo(String primeiro, String segundo, String terceiro, String tipo) {
		for (var codigo : List.of(primeiro, segundo, terceiro)) {
			que_existe_o_snapshot_do_tipo(codigo, tipo);
		}
	}

	@Quando("eu tento comparar os snapshots {string}, {string} e {string} ao mesmo tempo")
	public void eu_tento_comparar_tres_snapshots(String primeiro, String segundo, String terceiro) {
		comparar(List.of(primeiro, segundo, terceiro));
	}

	@Entao("a comparação é rejeitada porque devem ser escolhidos exatamente dois snapshots")
	public void a_comparacao_e_rejeitada_por_quantidade() {
		assertInstanceOf(IllegalArgumentException.class, ultimaExcecao);
		assertEquals(SnapshotDashboardServico.QUANTIDADE_INVALIDA, ultimaExcecao.getMessage());
		assertNull(comparacao);
	}

	// ------------------------------------------------------------------ apoio

	private void consultar(FiltroDashboard filtro) {
		executar(() -> {
			painelPorDia = dashboardServico.consultar(filtro, Granularidade.DIA);
			painelPorSemana = dashboardServico.consultar(filtro, Granularidade.SEMANA);
		});
	}

	private void exportar(String destino) {
		executar(() -> snapshotExportado = snapshotServico.exportar(tipoVisualizado, filtroVisualizado,
				Granularidade.DIA, new TabelaDestino(destino)));
	}

	private void comparar(List<String> codigos) {
		comparacao = null;
		executar(() -> comparacao = snapshotServico.comparar(codigos.stream().map(CodigoSnapshot::new).toList()));
	}

	private void executar(Runnable acao) {
		ultimaExcecao = null;
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			ultimaExcecao = excecao;
		}
	}

	private void verificarMetricasSobre(Predicate<EventoNegocio> esperado) {
		assertNull(ultimaExcecao);
		var considerados = eventos.stream().filter(esperado).toList();
		assertFalse(considerados.isEmpty());
		assertEquals(considerados.stream().map(EventoNegocio::efeitoNaReceita).reduce(dinheiro("0"), BigDecimal::add),
				painel().receitaLiquida());
		assertEquals(considerados.stream().mapToLong(EventoNegocio::efeitoNasUnidades).sum(),
				painel().unidadesVendidas());
		assertEquals(considerados.size(), painel().totalEventos());
	}

	private void verificarRanking(int indice, String produto, String crescimento) {
		var item = painel().ranking().get(indice);
		assertEquals(indice + 1, item.posicao());
		assertEquals(produto, item.produto().nome());
		assertEquals(Optional.of(dinheiro(crescimento)), item.crescimento());
		assertEquals(PERIODO_ATUAL.dias(), item.unidadesPorGrupo().size());
	}

	private BigDecimal receitaDaColecao(String colecao) {
		return painel().colecoes().stream().filter(c -> c.colecao().equals(colecao)).findFirst().orElseThrow()
				.receita();
	}

	private BigDecimal percentualDaCategoria(String categoria) {
		return painel().categorias().stream().filter(f -> f.categoria() == CategoriaProduto.valueOf(categoria))
				.findFirst().orElseThrow().percentual();
	}

	private void cadastrarProduto(String nome, String categoria) {
		produtos.put(nome, new ProdutoAnalitico("SKU-" + (produtos.size() + 1), nome,
				Optional.of(colecoes.isEmpty() ? "OP-01" : colecoes.getFirst()),
				Optional.of(CategoriaProduto.valueOf(categoria))));
	}

	private ProdutoAnalitico produto(String nome) {
		return java.util.Objects.requireNonNull(produtos.get(nome), "Produto não cadastrado no contexto: " + nome);
	}

	private ProdutoAnalitico produtoDaCategoria(CategoriaProduto categoria) {
		return produtos.values().stream().filter(p -> p.categoria().equals(Optional.of(categoria))).findFirst()
				.orElseThrow();
	}

	private void vender(String nome, String unidades, String data) {
		var quantidade = Integer.parseInt(unidades);
		registrar(TipoEventoNegocio.VENDA, data, proximoPedido(), produto(nome), quantidade,
				String.valueOf(quantidade * 10));
	}

	private void registrarVendasDeExemplo(String data) {
		registrar(TipoEventoNegocio.VENDA, data, proximoPedido(), produto("Zoro Líder NM"), 2, "60.00");
		registrar(TipoEventoNegocio.VENDA, data, proximoPedido(), produto("Booster Box OP-01"), 1, "420.00");
	}

	private void registrar(TipoEventoNegocio tipo, String data, @Nullable String pedido,
			@Nullable ProdutoAnalitico produto, int quantidade, String valor) {
		eventos.add(new EventoNegocio("TESTE:" + sequencia.incrementAndGet(), tipo, LocalDate.parse(data),
				Optional.ofNullable(pedido), Optional.ofNullable(produto), quantidade, dinheiro(valor)));
	}

	private String proximoPedido() {
		return "PED-%04d".formatted(sequencia.incrementAndGet());
	}

	private void gravarSnapshot(String codigo, TipoDashboard tipo, List<Metrica> metricas) {
		var destino = tipo == TipoDashboard.VENDAS_RECEITA ? "analitico.vendas_receita" : "analitico.catalogo_estoque";
		var snapshot = SnapshotDashboard.exportar(new CodigoSnapshot(codigo), tipo,
				FiltroDashboard.doPeriodo(PERIODO_ATUAL), Granularidade.DIA, metricas, new TabelaDestino(destino), 1,
				new UsuarioIdentificador(ADMINISTRADOR), AGORA);
		snapshots.put(snapshot.getCodigo(), snapshot);
		sequencia.incrementAndGet();
	}

	private PainelVendas painel() {
		assertNull(ultimaExcecao, () -> "Consulta falhou: " + ultimaExcecao);
		return assertNotNullAndGet(painelPorDia);
	}

	private PainelVendas painelPorSemana() {
		return assertNotNullAndGet(painelPorSemana);
	}

	private SnapshotDashboard snapshotExportado() {
		return assertNotNullAndGet(snapshotExportado);
	}

	private static <T> T assertNotNullAndGet(@Nullable T valor) {
		assertNotNull(valor);
		return valor;
	}

	private static Periodo periodo(String inicio, String fim) {
		return new Periodo(LocalDate.parse(inicio), LocalDate.parse(fim));
	}

	private static BigDecimal dinheiro(String valor) {
		return new BigDecimal(valor).setScale(2, java.math.RoundingMode.HALF_UP);
	}

	private final class EventosEmMemoria implements IEventoNegocioRepositorio {
		@Override
		public int incluirNovos(List<EventoNegocio> novos) {
			var origens = eventos.stream().map(EventoNegocio::origem).toList();
			var incluidos = novos.stream().filter(e -> !origens.contains(e.origem())).toList();
			eventos.addAll(incluidos);
			return incluidos.size();
		}

		@Override
		public List<EventoNegocio> listarEntre(LocalDate inicio, LocalDate fim) {
			var periodo = new Periodo(inicio, fim);
			return eventos.stream().filter(e -> periodo.contem(e.data())).toList();
		}

		@Override
		public List<EventoNegocio> listarAlteracoesDePreco(String sku) {
			return eventos.stream().filter(e -> e.ehDoTipo(TipoEventoNegocio.PRECO_ALTERADO))
					.filter(e -> e.produto().map(p -> p.sku().equals(sku)).orElse(false)).toList();
		}

		@Override
		public List<ProdutoAnalitico> listarProdutos() {
			return List.copyOf(produtos.values());
		}
	}

	private final class SnapshotsEmMemoria implements ISnapshotDashboardRepositorio {
		@Override
		public void incluir(SnapshotDashboard snapshot) {
			assertNull(snapshots.putIfAbsent(snapshot.getCodigo(), snapshot));
		}

		@Override
		public Optional<SnapshotDashboard> buscar(CodigoSnapshot codigo) {
			return Optional.ofNullable(snapshots.get(codigo));
		}

		@Override
		public boolean existePorHash(String hash) {
			return snapshots.values().stream().anyMatch(s -> s.getHash().equals(hash));
		}

		@Override
		public List<SnapshotDashboard> listar(Optional<TipoDashboard> tipo) {
			return snapshots.values().stream().filter(s -> tipo.map(s.getTipo()::equals).orElse(true)).toList()
					.reversed();
		}

		@Override
		public CodigoSnapshot proximoCodigo() {
			var numero = snapshots.size() + 1L;
			while (snapshots.containsKey(CodigoSnapshot.sequencial(numero))) {
				numero++;
			}
			return CodigoSnapshot.sequencial(numero);
		}
	}
}

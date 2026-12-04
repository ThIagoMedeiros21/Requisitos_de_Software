package com.cesar.tgchub.tcghub.ui.backend.adm.dashboard;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.DashboardVendasServico;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.FiltroDashboard;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.Granularidade;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.PainelVendas;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.Periodo;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.PontoPreco;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.ProdutoAnalitico;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.SincronizacaoAnaliticaServico;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.TipoEventoNegocio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.CodigoSnapshot;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.ComparacaoSnapshots;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.Metrica;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.SnapshotDashboard;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.SnapshotDashboardServico;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.TabelaDestino;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.TipoDashboard;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;

import dev.sauloaraujo.d5.framework.ui.Backend;

/**
 * BFF do Dashboard de vendas (T3). Antes de cada consulta ou exportação, a
 * projeção analítica é sincronizada com as fontes (decisão D1). As métricas
 * do snapshot são recalculadas no servidor: o cliente só informa os filtros.
 * Valores monetários e percentuais vão como texto com duas casas.
 */
@RestController
@RequestMapping(Backend.PREFIXO + "adm/dashboard")
public class DashboardAdmControlador {
	private static final int DIAS_PADRAO = 30;

	private final DashboardVendasServico dashboardServico;
	private final SnapshotDashboardServico snapshotServico;
	private final SincronizacaoAnaliticaServico sincronizacao;
	private final Clock relogio;

	public DashboardAdmControlador(DashboardVendasServico dashboardServico, SnapshotDashboardServico snapshotServico,
			SincronizacaoAnaliticaServico sincronizacao, Clock relogio) {
		this.dashboardServico = Objects.requireNonNull(dashboardServico);
		this.snapshotServico = Objects.requireNonNull(snapshotServico);
		this.sincronizacao = Objects.requireNonNull(sincronizacao);
		this.relogio = Objects.requireNonNull(relogio);
	}

	// ------------------------------------------------------------------ painel

	@GetMapping("painel")
	public PainelRecurso painel(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate inicio,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate fim,
			@RequestParam(required = false) @Nullable String colecao,
			@RequestParam(required = false) @Nullable TipoEventoNegocio tipoEvento,
			@RequestParam(required = false) @Nullable CategoriaProduto categoria,
			@RequestParam(required = false) @Nullable Granularidade granularidade) {
		sincronizarComoAdministrador();
		var painel = dashboardServico.consultar(filtro(inicio, fim, colecao, tipoEvento, categoria),
				Objects.requireNonNullElse(granularidade, Granularidade.DIA));
		return PainelRecurso.de(painel);
	}

	@GetMapping("preco/{sku}")
	public PrecoRecurso preco(@PathVariable String sku,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate inicio,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate fim,
			@RequestParam(required = false) @Nullable Granularidade granularidade) {
		sincronizarComoAdministrador();
		var periodo = periodo(inicio, fim);
		var pontos = dashboardServico.historicoPreco(sku, Optional.empty());
		var agrupados = dashboardServico.historicoPrecoAgrupado(sku, periodo,
				Objects.requireNonNullElse(granularidade, Granularidade.DIA));
		return new PrecoRecurso(sku, pontos.stream().map(PontoPrecoRecurso::de).toList(),
				agrupados.stream().map(PontoPrecoRecurso::de).toList());
	}

	@GetMapping("opcoes")
	public OpcoesRecurso opcoes() {
		sincronizarComoAdministrador();
		var opcoes = dashboardServico.opcoes();
		return new OpcoesRecurso(opcoes.colecoes(), opcoes.categorias(), opcoes.tiposEvento(),
				opcoes.produtos().stream().map(ProdutoRecurso::de).toList(), List.of(TipoDashboard.values()));
	}

	// ------------------------------------------------------------------ snapshots

	@GetMapping("snapshot/previa")
	public PreviaRecurso previa(@RequestParam TipoDashboard tipo,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate inicio,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate fim,
			@RequestParam(required = false) @Nullable String colecao,
			@RequestParam(required = false) @Nullable TipoEventoNegocio tipoEvento,
			@RequestParam(required = false) @Nullable CategoriaProduto categoria,
			@RequestParam(required = false) @Nullable Granularidade granularidade) {
		sincronizarComoAdministrador();
		var metricas = snapshotServico.metricasAtuais(tipo, filtro(inicio, fim, colecao, tipoEvento, categoria),
				Objects.requireNonNullElse(granularidade, Granularidade.DIA));
		return new PreviaRecurso(metricas.metricas().stream().map(MetricaRecurso::de).toList(),
				metricas.totalRegistros());
	}

	@PostMapping("snapshot/exportar")
	public SnapshotRecurso exportar(@RequestBody ExportacaoRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		sincronizarComoAdministrador();
		var snapshot = snapshotServico.exportar(Objects.requireNonNull(requisicao.tipo(), "Informe o tipo de dashboard"),
				filtro(requisicao.inicio(), requisicao.fim(), requisicao.colecao(), requisicao.tipoEvento(),
						requisicao.categoria()),
				Objects.requireNonNullElse(requisicao.granularidade(), Granularidade.DIA),
				new TabelaDestino(Objects.requireNonNullElse(requisicao.tabelaDestino(), "")));
		return SnapshotRecurso.de(snapshot);
	}

	@GetMapping("snapshot/pesquisa")
	public List<SnapshotRecurso> pesquisarSnapshots(@RequestParam(required = false) @Nullable TipoDashboard tipo) {
		return snapshotServico.listar(Optional.ofNullable(tipo)).stream().map(SnapshotRecurso::de).toList();
	}

	@GetMapping("snapshot/comparacao")
	public ComparacaoRecurso comparar(@RequestParam(required = false) @Nullable List<String> codigos) {
		var lista = Objects.requireNonNullElse(codigos, List.<String>of()).stream().map(CodigoSnapshot::new)
				.toList();
		return ComparacaoRecurso.de(snapshotServico.comparar(lista));
	}

	@GetMapping("snapshot/{codigo}")
	public SnapshotRecurso snapshot(@PathVariable String codigo) {
		return SnapshotRecurso.de(snapshotServico.buscar(new CodigoSnapshot(codigo)));
	}

	// ------------------------------------------------------------------ apoio

	private void sincronizarComoAdministrador() {
		dashboardServico.validarAdministrador();
		sincronizacao.sincronizar();
	}

	private FiltroDashboard filtro(@Nullable LocalDate inicio, @Nullable LocalDate fim, @Nullable String colecao,
			@Nullable TipoEventoNegocio tipoEvento, @Nullable CategoriaProduto categoria) {
		return new FiltroDashboard(periodo(inicio, fim), Optional.ofNullable(colecao), Optional.ofNullable(tipoEvento),
				Optional.ofNullable(categoria));
	}

	/** Sem datas, os últimos 30 dias até hoje (data de São Paulo). */
	private Periodo periodo(@Nullable LocalDate inicio, @Nullable LocalDate fim) {
		var hoje = LocalDate.now(relogio.withZone(SincronizacaoAnaliticaServico.ZONA));
		var ate = Objects.requireNonNullElse(fim, hoje);
		return new Periodo(Objects.requireNonNullElse(inicio, ate.minusDays(DIAS_PADRAO - 1)), ate);
	}

	static String texto(BigDecimal valor) {
		return valor.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
	}

	static @Nullable String texto(Optional<BigDecimal> valor) {
		return valor.map(DashboardAdmControlador::texto).orElse(null);
	}

	// ------------------------------------------------------------------ recursos

	public record ExportacaoRequisicao(@Nullable TipoDashboard tipo, @Nullable LocalDate inicio,
			@Nullable LocalDate fim, @Nullable String colecao, @Nullable TipoEventoNegocio tipoEvento,
			@Nullable CategoriaProduto categoria, @Nullable Granularidade granularidade,
			@Nullable String tabelaDestino) {
	}

	public record TaxaRecurso(long ocorrencias, long total, String percentual) {
		static TaxaRecurso de(PainelVendas.Taxa taxa) {
			return new TaxaRecurso(taxa.ocorrencias(), taxa.total(), texto(taxa.percentual()));
		}
	}

	public record PontoReceitaRecurso(LocalDate grupo, String receita, LocalDate grupoAnterior,
			String receitaAnterior) {
	}

	public record ProdutoRecurso(String sku, String nome, @Nullable String colecao, @Nullable CategoriaProduto categoria) {
		static ProdutoRecurso de(ProdutoAnalitico produto) {
			return new ProdutoRecurso(produto.sku(), produto.nome(), produto.colecao().orElse(null),
					produto.categoria().orElse(null));
		}
	}

	public record ItemRankingRecurso(int posicao, ProdutoRecurso produto, long unidades, long unidadesAnteriores,
			@Nullable String crescimento, String receita, List<Long> unidadesPorGrupo) {
	}

	public record VendaColecaoRecurso(String colecao, String receita) {
	}

	public record FatiaCategoriaRecurso(CategoriaProduto categoria, String receita, String percentual) {
	}

	public record PainelRecurso(LocalDate inicio, LocalDate fim, LocalDate inicioAnterior, LocalDate fimAnterior,
			Granularidade granularidade, String receitaLiquida, String receitaLiquidaAnterior,
			@Nullable String variacaoReceitaLiquida, String ticketMedio, TaxaRecurso taxaFalha,
			TaxaRecurso taxaReembolso, long pedidos, long pedidosPagos, long unidadesVendidas, long totalEventos,
			List<PontoReceitaRecurso> serie, List<ItemRankingRecurso> ranking, List<VendaColecaoRecurso> colecoes,
			List<FatiaCategoriaRecurso> categorias) {
		static PainelRecurso de(PainelVendas painel) {
			var periodo = painel.filtro().periodo();
			return new PainelRecurso(periodo.inicio(), periodo.fim(), painel.periodoAnterior().inicio(),
					painel.periodoAnterior().fim(), painel.granularidade(), texto(painel.receitaLiquida()),
					texto(painel.receitaLiquidaAnterior()), texto(painel.variacaoReceitaLiquida()),
					texto(painel.ticketMedio()), TaxaRecurso.de(painel.taxaFalha()),
					TaxaRecurso.de(painel.taxaReembolso()), painel.pedidos(), painel.pedidosPagos(),
					painel.unidadesVendidas(), painel.totalEventos(),
					painel.serie().stream().map(p -> new PontoReceitaRecurso(p.grupo(), texto(p.receita()),
							p.grupoAnterior(), texto(p.receitaAnterior()))).toList(),
					painel.ranking().stream().map(i -> new ItemRankingRecurso(i.posicao(), ProdutoRecurso.de(i.produto()),
							i.unidades(), i.unidadesAnteriores(), texto(i.crescimento()), texto(i.receita()),
							i.unidadesPorGrupo())).toList(),
					painel.colecoes().stream().map(c -> new VendaColecaoRecurso(c.colecao(), texto(c.receita())))
							.toList(),
					painel.categorias().stream().map(
							f -> new FatiaCategoriaRecurso(f.categoria(), texto(f.receita()), texto(f.percentual())))
							.toList());
		}
	}

	public record PontoPrecoRecurso(LocalDate data, String preco) {
		static PontoPrecoRecurso de(PontoPreco ponto) {
			return new PontoPrecoRecurso(ponto.data(), texto(ponto.preco()));
		}
	}

	public record PrecoRecurso(String sku, List<PontoPrecoRecurso> pontos, List<PontoPrecoRecurso> agrupados) {
	}

	public record OpcoesRecurso(List<String> colecoes, List<CategoriaProduto> categorias,
			List<TipoEventoNegocio> tiposEvento, List<ProdutoRecurso> produtos, List<TipoDashboard> tiposDashboard) {
	}

	public record MetricaRecurso(String nome, String valor) {
		static MetricaRecurso de(Metrica metrica) {
			return new MetricaRecurso(metrica.nome(), texto(metrica.valor()));
		}
	}

	public record PreviaRecurso(List<MetricaRecurso> metricas, long totalRegistros) {
	}

	public record SnapshotRecurso(String codigo, TipoDashboard tipo, LocalDate inicio, LocalDate fim,
			@Nullable String colecao, @Nullable TipoEventoNegocio tipoEvento, @Nullable CategoriaProduto categoria,
			Granularidade granularidade, String tabelaDestino, long totalRegistros, String hash, String versaoEsquema,
			Instant exportadoEm, String exportadoPor, List<MetricaRecurso> metricas) {
		static SnapshotRecurso de(SnapshotDashboard snapshot) {
			var filtro = snapshot.getFiltro();
			return new SnapshotRecurso(snapshot.getCodigo().toString(), snapshot.getTipo(), filtro.periodo().inicio(),
					filtro.periodo().fim(), filtro.colecao().orElse(null), filtro.tipoEvento().orElse(null),
					filtro.categoria().orElse(null), snapshot.getGranularidade(), snapshot.getDestino().nome(),
					snapshot.getTotalRegistros(), snapshot.getHash(), snapshot.getVersaoEsquema(),
					snapshot.getExportadoEm(), snapshot.getExportadoPor().toString(),
					snapshot.getMetricas().stream().map(MetricaRecurso::de).toList());
		}
	}

	public record LinhaComparacaoRecurso(String metrica, String valorPrimeiro, String valorSegundo,
			@Nullable String variacao) {
	}

	public record ComparacaoRecurso(SnapshotRecurso primeiro, SnapshotRecurso segundo,
			List<LinhaComparacaoRecurso> linhas) {
		static ComparacaoRecurso de(ComparacaoSnapshots comparacao) {
			return new ComparacaoRecurso(SnapshotRecurso.de(comparacao.primeiro()),
					SnapshotRecurso.de(comparacao.segundo()),
					comparacao.linhas().stream().map(l -> new LinhaComparacaoRecurso(l.metrica(),
							texto(l.valorPrimeiro()), texto(l.valorSegundo()), texto(l.variacao()))).toList());
		}
	}
}

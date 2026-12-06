package com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.DashboardVendasServico;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.FiltroDashboard;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.Granularidade;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.spi.ISnapshotDashboardRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.FiltroProdutoCatalogo;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Exportação (RN007), consulta e comparação (RN008) de snapshots do
 * dashboard. As métricas são sempre recalculadas aqui a partir dos filtros: o
 * cliente não informa valores. Restrito ao administrador (RN009).
 */
public final class SnapshotDashboardServico {
	public static final String HASH_EXISTENTE = "já existe um snapshot com o mesmo hash de integridade";
	public static final String QUANTIDADE_INVALIDA = "devem ser escolhidos exatamente dois snapshots";
	public static final String INEXISTENTE_MODELO = "Não existe snapshot com o código %s";
	public static final int LIMITE_ESTOQUE_BAIXO = 4;

	private final ISegurancaServico segurancaServico;
	private final ISnapshotDashboardRepositorio repositorio;
	private final DashboardVendasServico dashboardServico;
	private final IProdutoRepositorio produtoRepositorio;
	private final Clock relogio;

	public SnapshotDashboardServico(ISegurancaServico segurancaServico, ISnapshotDashboardRepositorio repositorio,
			DashboardVendasServico dashboardServico, IProdutoRepositorio produtoRepositorio, Clock relogio) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.dashboardServico = Objects.requireNonNull(dashboardServico);
		this.produtoRepositorio = Objects.requireNonNull(produtoRepositorio);
		this.relogio = Objects.requireNonNull(relogio);
	}

	/** Métricas que seriam exportadas agora, com o total de registros (prévia do modal). */
	public MetricasExportaveis metricasAtuais(TipoDashboard tipo, FiltroDashboard filtro, Granularidade granularidade) {
		Objects.requireNonNull(tipo);
		Objects.requireNonNull(filtro);
		Objects.requireNonNull(granularidade);
		dashboardServico.validarAdministrador();
		return tipo == TipoDashboard.VENDAS_RECEITA ? metricasDeVendas(filtro, granularidade)
				: metricasDoCatalogo(filtro);
	}

	/** RN007: grava o snapshot; um hash já existente é rejeitado. */
	public SnapshotDashboard exportar(TipoDashboard tipo, FiltroDashboard filtro, Granularidade granularidade,
			TabelaDestino destino) {
		Objects.requireNonNull(destino);
		var atuais = metricasAtuais(tipo, filtro, granularidade);
		var hash = SnapshotDashboard.calcularHash(tipo, filtro, granularidade, atuais.metricas(),
				SnapshotDashboard.VERSAO_ESQUEMA);
		Validate.validState(!repositorio.existePorHash(hash), HASH_EXISTENTE);
		var snapshot = SnapshotDashboard.exportar(repositorio.proximoCodigo(), tipo, filtro, granularidade,
				atuais.metricas(), destino, atuais.totalRegistros(),
				new UsuarioIdentificador(segurancaServico.getUsuario()), relogio.instant());
		repositorio.incluir(snapshot);
		return snapshot;
	}

	/** RN007: a tentativa de alterar é sempre rejeitada pelo agregado. */
	public SnapshotDashboard alterarMetricas(CodigoSnapshot codigo, List<Metrica> metricas) {
		return buscar(codigo).alterarMetricas(metricas);
	}

	public SnapshotDashboard buscar(CodigoSnapshot codigo) {
		Objects.requireNonNull(codigo);
		dashboardServico.validarAdministrador();
		return repositorio.buscar(codigo).orElseThrow(
				() -> new IllegalArgumentException(INEXISTENTE_MODELO.formatted(codigo)));
	}

	public List<SnapshotDashboard> listar(Optional<TipoDashboard> tipo) {
		Objects.requireNonNull(tipo);
		dashboardServico.validarAdministrador();
		return repositorio.listar(tipo);
	}

	/** RN008: exatamente dois snapshots distintos e do mesmo tipo. */
	public ComparacaoSnapshots comparar(List<CodigoSnapshot> codigos) {
		Objects.requireNonNull(codigos);
		dashboardServico.validarAdministrador();
		Validate.isTrue(codigos.size() == 2 && !codigos.get(0).equals(codigos.get(1)), QUANTIDADE_INVALIDA);
		return buscar(codigos.get(0)).compararCom(buscar(codigos.get(1)));
	}

	private MetricasExportaveis metricasDeVendas(FiltroDashboard filtro, Granularidade granularidade) {
		var painel = dashboardServico.consultar(filtro, granularidade);
		var metricas = new ArrayList<Metrica>();
		metricas.add(Metrica.de("receitaLiquida", painel.receitaLiquida()));
		metricas.add(Metrica.de("receitaLiquidaAnterior", painel.receitaLiquidaAnterior()));
		painel.variacaoReceitaLiquida().ifPresent(v -> metricas.add(Metrica.de("variacaoReceitaLiquida", v)));
		metricas.add(Metrica.de("ticketMedio", painel.ticketMedio()));
		metricas.add(Metrica.de("taxaFalha", painel.taxaFalha().percentual()));
		metricas.add(Metrica.de("taxaReembolso", painel.taxaReembolso().percentual()));
		metricas.add(Metrica.de("pedidos", painel.pedidos()));
		metricas.add(Metrica.de("pedidosPagos", painel.pedidosPagos()));
		metricas.add(Metrica.de("unidadesVendidas", painel.unidadesVendidas()));
		return new MetricasExportaveis(metricas, painel.totalEventos());
	}

	/** Indicadores do catálogo (T1), restritos à coleção e à categoria do filtro. */
	private MetricasExportaveis metricasDoCatalogo(FiltroDashboard filtro) {
		var produtos = produtoRepositorio.listar(new FiltroProdutoCatalogo(Optional.empty(), filtro.categoria(),
				filtro.colecao().map(ColecaoIdentificador::new), Optional.empty()));
		var valorEmEstoque = produtos.stream().map(Produto::valorEmEstoque).reduce(BigDecimal.ZERO, BigDecimal::add);
		var metricas = List.of(Metrica.de("totalCadastrado", produtos.size()),
				Metrica.de("valorEmEstoque", valorEmEstoque),
				Metrica.de("estoqueBaixo",
						produtos.stream().filter(p -> p.getEstoque() >= 1 && p.getEstoque() <= LIMITE_ESTOQUE_BAIXO)
								.count()),
				Metrica.de("esgotados", produtos.stream().filter(p -> p.getVisibilidade() == Visibilidade.ESGOTADO)
						.count()),
				Metrica.de("ocultos",
						produtos.stream().filter(p -> p.getVisibilidade() == Visibilidade.OCULTO).count()));
		return new MetricasExportaveis(metricas, produtos.size());
	}

	/** Métricas calculadas e quantos registros (eventos ou produtos) entraram nelas. */
	public record MetricasExportaveis(List<Metrica> metricas, long totalRegistros) {
		public MetricasExportaveis {
			metricas = List.copyOf(metricas);
		}
	}
}

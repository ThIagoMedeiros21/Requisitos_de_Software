package com.cesar.tgchub.tcghub.dominio.adm.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.PainelVendas.FatiaCategoria;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.PainelVendas.ItemRanking;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.PainelVendas.PontoReceita;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.PainelVendas.Taxa;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.PainelVendas.VendaPorColecao;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi.IEventoNegocioRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/**
 * Dashboard de vendas (F004) e contexto do padrão Strategy: a
 * {@link IGranularidadeTemporalStrategy} é escolhida pela
 * {@link Granularidade}, sem {@code switch}, e define os grupos da série da
 * receita (RN001), das unidades do ranking (RN003) e do preço (RN004). Restrito
 * ao administrador (RN009).
 */
public final class DashboardVendasServico {
	public static final String ESTRATEGIA_AUSENTE_MODELO = "Não há estratégia para a granularidade %s";
	public static final String ESTRATEGIA_DUPLICADA_MODELO = "Há mais de uma estratégia para a granularidade %s";
	public static final String NAO_AUTORIZADO = "Somente o administrador acessa o dashboard de vendas";

	private final ISegurancaServico segurancaServico;
	private final IEventoNegocioRepositorio repositorio;
	private final Map<Granularidade, IGranularidadeTemporalStrategy> estrategias;

	public DashboardVendasServico(ISegurancaServico segurancaServico, IEventoNegocioRepositorio repositorio,
			List<IGranularidadeTemporalStrategy> estrategias) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.repositorio = Objects.requireNonNull(repositorio);
		var mapa = new EnumMap<Granularidade, IGranularidadeTemporalStrategy>(Granularidade.class);
		for (var estrategia : Objects.requireNonNull(estrategias)) {
			Validate.isTrue(mapa.put(estrategia.tipo(), estrategia) == null, ESTRATEGIA_DUPLICADA_MODELO,
					estrategia.tipo());
		}
		for (var granularidade : Granularidade.values()) {
			Validate.isTrue(mapa.containsKey(granularidade), ESTRATEGIA_AUSENTE_MODELO, granularidade);
		}
		this.estrategias = mapa;
	}

	public DashboardAutorizacoes criarAutorizacoes() {
		return DashboardAutorizacoes
				.paraAdministrador(segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name()));
	}

	/** RN009: só o administrador consulta o dashboard, exporta e compara snapshots. */
	public void validarAdministrador() {
		if (!criarAutorizacoes().buscar()) {
			throw new NaoAutorizadoExcecao(NAO_AUTORIZADO);
		}
	}

	public IGranularidadeTemporalStrategy estrategia(Granularidade granularidade) {
		return Objects.requireNonNull(estrategias.get(Objects.requireNonNull(granularidade)));
	}

	/** RN001 a RN003, RN005 e RN006. */
	public PainelVendas consultar(FiltroDashboard filtro, Granularidade granularidade) {
		Objects.requireNonNull(filtro);
		validarAdministrador();
		var estrategia = estrategia(granularidade);
		var periodo = filtro.periodo();
		var anterior = periodo.anterior();

		var todosDoIntervalo = repositorio.listarEntre(anterior.inicio(), periodo.fim());
		var atuais = todosDoIntervalo.stream().filter(filtro::aceita).toList();
		var anteriores = todosDoIntervalo.stream().filter(filtro.doPeriodoAnterior()::aceita).toList();

		var receita = receitaLiquida(atuais);
		var receitaAnterior = receitaLiquida(anteriores);

		// RN002: a base das taxas são os pedidos criados no período, com qualquer filtro de produto.
		var pedidos = todosDoIntervalo.stream()
				.filter(e -> e.ehDoTipo(TipoEventoNegocio.PEDIDO_CRIADO) && periodo.contem(e.data()))
				.map(e -> e.pedido().orElse(e.origem())).distinct().count();
		var falhas = atuais.stream().filter(e -> e.ehDoTipo(TipoEventoNegocio.FALHA_PAGAMENTO)).count();
		var reembolsados = pedidosDistintos(atuais, TipoEventoNegocio.REEMBOLSO);
		var pagos = pedidosDistintos(atuais, TipoEventoNegocio.VENDA);

		// RN006: receita líquida ÷ pedidos pagos.
		var ticket = pagos == 0 ? Percentual.ZERO
				: receita.divide(BigDecimal.valueOf(pagos), 2, java.math.RoundingMode.HALF_UP);
		var unidades = atuais.stream().mapToLong(EventoNegocio::efeitoNasUnidades).sum();

		return new PainelVendas(filtro, anterior, granularidade, receita, receitaAnterior,
				Percentual.variacao(receitaAnterior, receita), ticket, Taxa.de(falhas, pedidos),
				Taxa.de(reembolsados, pedidos), pedidos, pagos, unidades, atuais.size(),
				serie(estrategia, periodo, atuais, anteriores), ranking(estrategia, periodo, atuais, anteriores),
				colecoes(atuais), categorias(atuais));
	}

	/**
	 * RN004: um ponto por alteração de preço, ordenado por data; com período,
	 * só as alterações dele.
	 */
	public List<PontoPreco> historicoPreco(String sku, Optional<Periodo> periodo) {
		Objects.requireNonNull(sku);
		Objects.requireNonNull(periodo);
		validarAdministrador();
		return alteracoesDePreco(sku).stream()
				.filter(ponto -> periodo.map(p -> p.contem(ponto.data())).orElse(true)).toList();
	}

	/** RN004: no agrupamento, cada grupo mostra o último preço vigente nele. */
	public List<PontoPreco> historicoPrecoAgrupado(String sku, Periodo periodo, Granularidade granularidade) {
		Objects.requireNonNull(sku);
		Objects.requireNonNull(periodo);
		validarAdministrador();
		var estrategia = estrategia(granularidade);
		var alteracoes = alteracoesDePreco(sku);
		return estrategia.grupos(periodo).stream().flatMap(grupo -> {
			var ultimoDiaDoGrupo = ultimoDia(estrategia, grupo, periodo);
			return alteracoes.stream().filter(p -> !p.data().isAfter(ultimoDiaDoGrupo))
					.reduce((primeiro, segundo) -> segundo).map(p -> new PontoPreco(grupo, p.preco())).stream();
		}).toList();
	}

	/** Coleções, categorias, tipos de evento e produtos para os filtros (RN005). */
	public OpcoesDashboard opcoes() {
		validarAdministrador();
		var produtos = repositorio.listarProdutos().stream()
				.sorted(Comparator.comparing(ProdutoAnalitico::nome)).toList();
		var colecoes = produtos.stream().flatMap(p -> p.colecao().stream()).distinct().sorted().toList();
		return new OpcoesDashboard(colecoes, List.of(CategoriaProduto.values()), List.of(TipoEventoNegocio.values()),
				produtos);
	}

	// ------------------------------------------------------------------ cálculos

	private static BigDecimal receitaLiquida(List<EventoNegocio> eventos) {
		return eventos.stream().map(EventoNegocio::efeitoNaReceita).reduce(Percentual.ZERO, BigDecimal::add);
	}

	private static long pedidosDistintos(List<EventoNegocio> eventos, TipoEventoNegocio tipo) {
		return eventos.stream().filter(e -> e.ehDoTipo(tipo)).map(e -> e.pedido().orElse(e.origem())).distinct()
				.count();
	}

	private static LocalDate ultimoDia(IGranularidadeTemporalStrategy estrategia, LocalDate grupo, Periodo periodo) {
		var grupos = estrategia.grupos(periodo);
		var indice = grupos.indexOf(grupo);
		var fimDoGrupo = indice + 1 < grupos.size() ? grupos.get(indice + 1).minusDays(1) : periodo.fim();
		return fimDoGrupo.isAfter(periodo.fim()) ? periodo.fim() : fimDoGrupo;
	}

	private List<PontoPreco> alteracoesDePreco(String sku) {
		return repositorio.listarAlteracoesDePreco(sku).stream()
				.filter(e -> e.ehDoTipo(TipoEventoNegocio.PRECO_ALTERADO))
				.sorted(Comparator.comparing(EventoNegocio::data).thenComparing(EventoNegocio::origem))
				.map(e -> new PontoPreco(e.data(), e.valor())).toList();
	}

	/** RN001: receita líquida por grupo, com a do grupo correspondente no período anterior. */
	private static List<PontoReceita> serie(IGranularidadeTemporalStrategy estrategia, Periodo periodo,
			List<EventoNegocio> atuais, List<EventoNegocio> anteriores) {
		var porGrupo = somarPorGrupo(estrategia, atuais);
		var porGrupoAnterior = somarPorGrupo(estrategia, anteriores);
		return estrategia.grupos(periodo).stream().map(grupo -> {
			var grupoAnterior = estrategia.grupoAnterior(grupo, periodo);
			return new PontoReceita(grupo, porGrupo.getOrDefault(grupo, Percentual.ZERO), grupoAnterior,
					porGrupoAnterior.getOrDefault(grupoAnterior, Percentual.ZERO));
		}).toList();
	}

	private static Map<LocalDate, BigDecimal> somarPorGrupo(IGranularidadeTemporalStrategy estrategia,
			List<EventoNegocio> eventos) {
		return eventos.stream().collect(Collectors.groupingBy(e -> estrategia.grupo(e.data()),
				Collectors.reducing(Percentual.ZERO, EventoNegocio::efeitoNaReceita, BigDecimal::add)));
	}

	/**
	 * RN003: produtos do período ordenados por unidades líquidas (desempate pelo
	 * nome), com o crescimento em relação ao período anterior.
	 */
	private static List<ItemRanking> ranking(IGranularidadeTemporalStrategy estrategia, Periodo periodo,
			List<EventoNegocio> atuais, List<EventoNegocio> anteriores) {
		var vendidos = atuais.stream().filter(e -> e.tipo().sinalNaReceita() != 0 && e.produto().isPresent())
				.collect(Collectors.groupingBy(e -> e.produto().get().sku(), LinkedHashMap::new,
						Collectors.toList()));
		var unidadesAnteriores = anteriores.stream()
				.filter(e -> e.tipo().sinalNaReceita() != 0 && e.produto().isPresent())
				.collect(Collectors.groupingBy(e -> e.produto().get().sku(),
						Collectors.summingLong(EventoNegocio::efeitoNasUnidades)));
		var grupos = estrategia.grupos(periodo);

		var ordenados = vendidos.entrySet().stream()
				.sorted(Comparator
						.comparingLong((Map.Entry<String, List<EventoNegocio>> e) -> unidades(e.getValue()))
						.reversed()
						.thenComparing(e -> e.getValue().getFirst().produto().get().nome()))
				.toList();
		var itens = new java.util.ArrayList<ItemRanking>();
		for (var entrada : ordenados) {
			var eventos = entrada.getValue();
			var unidades = unidades(eventos);
			var anterioresDoProduto = unidadesAnteriores.getOrDefault(entrada.getKey(), 0L);
			var porGrupo = eventos.stream().collect(Collectors.groupingBy(e -> estrategia.grupo(e.data()),
					TreeMap::new, Collectors.summingLong(EventoNegocio::efeitoNasUnidades)));
			itens.add(new ItemRanking(itens.size() + 1, eventos.getLast().produto().get(), unidades,
					anterioresDoProduto,
					Percentual.variacao(BigDecimal.valueOf(anterioresDoProduto), BigDecimal.valueOf(unidades)),
					receitaLiquida(eventos), grupos.stream().map(g -> porGrupo.getOrDefault(g, 0L)).toList()));
		}
		return List.copyOf(itens);
	}

	private static long unidades(List<EventoNegocio> eventos) {
		return eventos.stream().mapToLong(EventoNegocio::efeitoNasUnidades).sum();
	}

	/** RN003: receita líquida por coleção, da maior para a menor. */
	private static List<VendaPorColecao> colecoes(List<EventoNegocio> atuais) {
		return atuais.stream().filter(e -> e.tipo().sinalNaReceita() != 0)
				.filter(e -> e.produto().flatMap(ProdutoAnalitico::colecao).isPresent())
				.collect(Collectors.groupingBy(e -> e.produto().get().colecao().get(), TreeMap::new,
						Collectors.reducing(Percentual.ZERO, EventoNegocio::efeitoNaReceita, BigDecimal::add)))
				.entrySet().stream().map(e -> new VendaPorColecao(e.getKey(), e.getValue()))
				.sorted(Comparator.comparing(VendaPorColecao::receita).reversed()).toList();
	}

	/**
	 * RN003: participação de cada categoria na receita, somando 100%. A sobra do
	 * arredondamento vai para a maior fatia; sem receita positiva, tudo é zero.
	 */
	private static List<FatiaCategoria> categorias(List<EventoNegocio> atuais) {
		var porCategoria = atuais.stream().filter(e -> e.tipo().sinalNaReceita() != 0)
				.filter(e -> e.produto().flatMap(ProdutoAnalitico::categoria).isPresent())
				.collect(Collectors.groupingBy(e -> e.produto().get().categoria().get(),
						() -> new EnumMap<>(CategoriaProduto.class),
						Collectors.reducing(Percentual.ZERO, EventoNegocio::efeitoNaReceita, BigDecimal::add)));
		var total = porCategoria.values().stream().reduce(Percentual.ZERO, BigDecimal::add);
		Function<CategoriaProduto, BigDecimal> receita = c -> porCategoria.getOrDefault(c, Percentual.ZERO);
		if (total.signum() <= 0) {
			return java.util.Arrays.stream(CategoriaProduto.values())
					.map(c -> new FatiaCategoria(c, receita.apply(c), Percentual.ZERO)).toList();
		}
		var percentuais = new EnumMap<CategoriaProduto, BigDecimal>(CategoriaProduto.class);
		for (var categoria : CategoriaProduto.values()) {
			percentuais.put(categoria, Percentual.razao(receita.apply(categoria), total));
		}
		var sobra = BigDecimal.valueOf(100).setScale(2)
				.subtract(percentuais.values().stream().reduce(Percentual.ZERO, BigDecimal::add));
		if (sobra.signum() != 0) {
			var maior = percentuais.entrySet().stream().max(Map.Entry.comparingByValue()).orElseThrow().getKey();
			percentuais.merge(maior, sobra, BigDecimal::add);
		}
		return java.util.Arrays.stream(CategoriaProduto.values())
				.map(c -> new FatiaCategoria(c, receita.apply(c), percentuais.getOrDefault(c, Percentual.ZERO))).toList();
	}

	/** Opções dos filtros do dashboard (RN005). */
	public record OpcoesDashboard(List<String> colecoes, List<CategoriaProduto> categorias,
			List<TipoEventoNegocio> tiposEvento, List<ProdutoAnalitico> produtos) {
		public OpcoesDashboard {
			colecoes = List.copyOf(colecoes);
			categorias = List.copyOf(categorias);
			tiposEvento = List.copyOf(tiposEvento);
			produtos = List.copyOf(produtos);
		}
	}
}

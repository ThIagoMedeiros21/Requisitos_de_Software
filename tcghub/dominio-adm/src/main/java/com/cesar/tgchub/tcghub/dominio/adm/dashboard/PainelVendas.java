package com.cesar.tgchub.tcghub.dominio.adm.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** Resultado do dashboard de vendas para um filtro e uma granularidade (RN001–RN003, RN005, RN006). */
public record PainelVendas(FiltroDashboard filtro, Periodo periodoAnterior, Granularidade granularidade,
		BigDecimal receitaLiquida, BigDecimal receitaLiquidaAnterior, Optional<BigDecimal> variacaoReceitaLiquida,
		BigDecimal ticketMedio, Taxa taxaFalha, Taxa taxaReembolso, long pedidos, long pedidosPagos,
		long unidadesVendidas, long totalEventos, List<PontoReceita> serie, List<ItemRanking> ranking,
		List<VendaPorColecao> colecoes, List<FatiaCategoria> categorias) implements IObjetoValor {
	public PainelVendas {
		Objects.requireNonNull(filtro);
		Objects.requireNonNull(periodoAnterior);
		Objects.requireNonNull(granularidade);
		Objects.requireNonNull(receitaLiquida);
		Objects.requireNonNull(receitaLiquidaAnterior);
		Objects.requireNonNull(variacaoReceitaLiquida);
		Objects.requireNonNull(ticketMedio);
		Objects.requireNonNull(taxaFalha);
		Objects.requireNonNull(taxaReembolso);
		serie = List.copyOf(serie);
		ranking = List.copyOf(ranking);
		colecoes = List.copyOf(colecoes);
		categorias = List.copyOf(categorias);
	}

	/** Receita líquida de um grupo da série (RN001). */
	public Optional<PontoReceita> pontoEm(LocalDate grupo) {
		return serie.stream().filter(p -> p.grupo().equals(grupo)).findFirst();
	}

	/** Receita líquida de um grupo e do grupo correspondente no período anterior. */
	public record PontoReceita(LocalDate grupo, BigDecimal receita, LocalDate grupoAnterior,
			BigDecimal receitaAnterior) implements IObjetoValor {
	}

	/** RN002: ocorrências sobre o total de pedidos, em porcentagem. */
	public record Taxa(long ocorrencias, long total, BigDecimal percentual) implements IObjetoValor {
		public static Taxa de(long ocorrencias, long total) {
			return new Taxa(ocorrencias, total, Percentual.razao(ocorrencias, total));
		}
	}

	/**
	 * RN003: posição no ranking, unidades no período e no anterior, crescimento
	 * (vazio sem venda anterior) e as unidades por grupo da granularidade.
	 */
	public record ItemRanking(int posicao, ProdutoAnalitico produto, long unidades, long unidadesAnteriores,
			Optional<BigDecimal> crescimento, BigDecimal receita, List<Long> unidadesPorGrupo)
			implements IObjetoValor {
		public ItemRanking {
			unidadesPorGrupo = List.copyOf(unidadesPorGrupo);
		}
	}

	/** RN003: receita líquida da coleção. */
	public record VendaPorColecao(String colecao, BigDecimal receita) implements IObjetoValor {
	}

	/** RN003: receita da categoria e a sua participação na receita, somando 100%. */
	public record FatiaCategoria(CategoriaProduto categoria, BigDecimal receita, BigDecimal percentual)
			implements IObjetoValor {
	}
}

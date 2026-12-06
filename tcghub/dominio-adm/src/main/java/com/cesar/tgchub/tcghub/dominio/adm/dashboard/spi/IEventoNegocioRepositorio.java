package com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi;

import java.time.LocalDate;
import java.util.List;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.EventoNegocio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.ProdutoAnalitico;

/**
 * Projeção analítica dos eventos de negócio. Só inclui e lê: não há alteração
 * nem exclusão, porque os eventos são fatos derivados das fontes.
 */
public interface IEventoNegocioRepositorio {
	/** Inclui os eventos cuja origem ainda não existe e devolve quantos foram gravados. */
	int incluirNovos(List<EventoNegocio> eventos);

	/** Eventos com data no intervalo fechado [inicio, fim]. */
	List<EventoNegocio> listarEntre(LocalDate inicio, LocalDate fim);

	/** RN004: alterações de preço do produto, de qualquer data. */
	List<EventoNegocio> listarAlteracoesDePreco(String sku);

	/** Produtos que aparecem em algum evento, para as opções dos filtros. */
	List<ProdutoAnalitico> listarProdutos();
}

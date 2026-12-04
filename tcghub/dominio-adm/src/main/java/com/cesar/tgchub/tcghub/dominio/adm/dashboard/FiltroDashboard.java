package com.cesar.tgchub.tcghub.dominio.adm.dashboard;

import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * RN005: período obrigatório e filtros opcionais combinados. Um filtro não
 * informado não restringe o resultado.
 */
public record FiltroDashboard(Periodo periodo, Optional<String> colecao, Optional<TipoEventoNegocio> tipoEvento,
		Optional<CategoriaProduto> categoria) implements IObjetoValor {
	public FiltroDashboard {
		Objects.requireNonNull(periodo, "O período do dashboard é obrigatório");
		colecao = Objects.requireNonNull(colecao).map(String::trim).filter(c -> !c.isEmpty());
		Objects.requireNonNull(tipoEvento);
		Objects.requireNonNull(categoria);
	}

	public static FiltroDashboard doPeriodo(Periodo periodo) {
		return new FiltroDashboard(periodo, Optional.empty(), Optional.empty(), Optional.empty());
	}

	/** O mesmo filtro aplicado ao período anterior de mesma duração (RN001, RN003). */
	public FiltroDashboard doPeriodoAnterior() {
		return new FiltroDashboard(periodo.anterior(), colecao, tipoEvento, categoria);
	}

	/** Filtros de tipo, coleção e categoria, sem o período. */
	public boolean aceitaSemPeriodo(EventoNegocio evento) {
		Objects.requireNonNull(evento);
		var produto = evento.produto();
		return tipoEvento.map(evento.tipo()::equals).orElse(true)
				&& colecao.map(c -> produto.flatMap(ProdutoAnalitico::colecao).map(c::equals).orElse(false))
						.orElse(true)
				&& categoria.map(c -> produto.flatMap(ProdutoAnalitico::categoria).map(c::equals).orElse(false))
						.orElse(true);
	}

	public boolean aceita(EventoNegocio evento) {
		return periodo.contem(evento.data()) && aceitaSemPeriodo(evento);
	}
}

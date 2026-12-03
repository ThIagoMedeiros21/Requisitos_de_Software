package com.cesar.tgchub.tcghub.ui.backend.loja.recomendacao;

import java.util.List;
import java.util.Objects;

import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.OpcoesFiltroRecomendacao;

public record OpcoesFiltroRecurso(List<String> colecoes, List<String> cores, List<String> raridades,
		List<String> tipos) {

	public static OpcoesFiltroRecurso de(OpcoesFiltroRecomendacao opcoes) {
		Objects.requireNonNull(opcoes, "As opções de filtro são obrigatórias");
		return new OpcoesFiltroRecurso(opcoes.getColecoes(), opcoes.getCores(), opcoes.getRaridades(),
				opcoes.getTipos());
	}
}

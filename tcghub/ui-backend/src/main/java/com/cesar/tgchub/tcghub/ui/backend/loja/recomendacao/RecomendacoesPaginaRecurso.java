package com.cesar.tgchub.tcghub.ui.backend.loja.recomendacao;

import java.math.BigDecimal;
import java.util.List;

public record RecomendacoesPaginaRecurso(String fonte, BigDecimal pesoHistorico, BigDecimal pesoPreferencias,
		InsightsRecurso insights, PreferenciasUsuarioRecurso preferencias,
		List<RecomendacaoItemRecurso> recomendacoes, OpcoesFiltroRecurso opcoesFiltro) {
}

package com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot;

/** Tipo do dashboard exportado (RN007); só snapshots do mesmo tipo são comparados (RN008). */
public enum TipoDashboard {
	/** Receita, ticket e taxas do dashboard de vendas. */
	VENDAS_RECEITA,
	/** Indicadores do catálogo e do estoque (T1). */
	CATALOGO_ESTOQUE
}

package com.cesar.tgchub.tcghub.ui.backend.loja.recomendacao;

import java.math.BigDecimal;

import org.jspecify.annotations.Nullable;

public record InsightsRecurso(@Nullable String colecaoFavorita, @Nullable String categoriaMaisComprada,
		@Nullable String faixaPrecoPreferida, @Nullable BigDecimal precoMedioHistorico) {
}

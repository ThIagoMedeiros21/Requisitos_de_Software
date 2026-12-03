package com.cesar.tgchub.tcghub.ui.backend.loja.recomendacao;

import java.math.BigDecimal;
import java.util.List;

import org.jspecify.annotations.Nullable;

public record PreferenciasUsuarioRequisicao(@Nullable List<String> colecoes, @Nullable List<String> cores,
		@Nullable List<String> tipos, @Nullable List<String> raridades, @Nullable BigDecimal precoMinimo,
		@Nullable BigDecimal precoMaximo) {
}

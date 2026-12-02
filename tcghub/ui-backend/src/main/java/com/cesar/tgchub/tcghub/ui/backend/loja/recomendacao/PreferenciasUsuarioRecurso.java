package com.cesar.tgchub.tcghub.ui.backend.loja.recomendacao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.PreferenciasUsuarioProjecao;

public record PreferenciasUsuarioRecurso(boolean cadastradas, List<String> colecoes, List<String> cores,
		List<String> tipos, List<String> raridades, @Nullable BigDecimal precoMinimo,
		@Nullable BigDecimal precoMaximo) {

	public static PreferenciasUsuarioRecurso de(PreferenciasUsuarioProjecao projecao) {
		Objects.requireNonNull(projecao, "A projeção de preferências é obrigatória");
		return new PreferenciasUsuarioRecurso(projecao.isCadastradas(), projecao.getColecoes(), projecao.getCores(),
				projecao.getTipos(), projecao.getRaridades(), projecao.getPrecoMinimo(), projecao.getPrecoMaximo());
	}
}

package com.cesar.tgchub.tcghub.aplicacao.adm.catalogo;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Cartões do topo da gestão do catálogo (T-P01 e T-P02): total cadastrado,
 * valor em estoque (preço × quantidade), produtos com estoque baixo (1 a 4
 * unidades), esgotados e ocultos.
 */
public record IndicadoresCatalogoProjecao(long totalCadastrado, BigDecimal valorEmEstoque, long estoqueBaixo,
		long esgotados, long ocultos) {
	public static final int LIMITE_ESTOQUE_BAIXO = 4;

	public IndicadoresCatalogoProjecao {
		Objects.requireNonNull(valorEmEstoque);
	}
}

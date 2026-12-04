package com.cesar.tgchub.tcghub.dominio.adm.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** RN004: preço vigente de um produto numa data (ou no fim de um grupo da granularidade). */
public record PontoPreco(LocalDate data, BigDecimal preco) implements IObjetoValor {
	public PontoPreco {
		Objects.requireNonNull(data);
		preco = Percentual.dinheiro(preco);
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.carteira;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** Lançamento da carteira do vendedor, sempre ligado a um pedido. */
public record LancamentoCarteira(TipoLancamentoCarteira tipo, BigDecimal valor, String pedido,
		Instant ocorridoEm) implements IObjetoValor {
	public LancamentoCarteira {
		Objects.requireNonNull(tipo, "O tipo do lançamento é obrigatório");
		valor = Objects.requireNonNull(valor, "O valor do lançamento é obrigatório").setScale(2,
				RoundingMode.HALF_UP);
		Validate.isTrue(valor.signum() > 0, "O valor do lançamento deve ser maior que zero");
		Validate.notBlank(pedido, "O pedido do lançamento é obrigatório");
		Objects.requireNonNull(ocorridoEm, "A data do lançamento é obrigatória");
	}

	/** Efeito do lançamento no saldo: positivo no crédito, negativo no débito. */
	public BigDecimal efeito() {
		return tipo == TipoLancamentoCarteira.CREDITO_ENTREGA ? valor : valor.negate();
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** RN006: convertidas ÷ enviadas, em porcentagem com duas casas; sem envios, 0.00. */
public record TaxaConversao(long enviadas, long convertidas) implements IObjetoValor {
	public TaxaConversao {
		Validate.isTrue(enviadas >= 0 && convertidas >= 0, "As contagens de conversão não podem ser negativas");
		Validate.isTrue(convertidas <= enviadas, "Não há mais conversões do que notificações enviadas");
	}

	public BigDecimal percentual() {
		if (enviadas == 0) {
			return BigDecimal.ZERO.setScale(2);
		}
		return BigDecimal.valueOf(convertidas).multiply(BigDecimal.valueOf(100))
				.divide(BigDecimal.valueOf(enviadas), 2, RoundingMode.HALF_UP);
	}
}

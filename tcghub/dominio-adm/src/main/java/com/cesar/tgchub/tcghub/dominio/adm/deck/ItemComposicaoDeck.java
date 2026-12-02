package com.cesar.tgchub.tcghub.dominio.adm.deck;

import java.util.Objects;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** Uma linha do deck principal: a carta e quantas cópias dela o deck leva. */
public record ItemComposicaoDeck(CodigoCarta carta, int quantidade) implements IObjetoValor {
	public ItemComposicaoDeck {
		Objects.requireNonNull(carta, "A carta do item de composição é obrigatória");
		Validate.isTrue(quantidade > 0, "A quantidade de cópias da carta %s deve ser maior que zero", carta);
	}
}

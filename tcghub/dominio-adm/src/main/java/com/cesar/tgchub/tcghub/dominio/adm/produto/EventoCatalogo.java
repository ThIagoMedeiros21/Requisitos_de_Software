package com.cesar.tgchub.tcghub.dominio.adm.produto;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Evento de domínio devolvido pelo agregado {@link Produto} e entregue pelo
 * serviço, por chamada direta, à SPI {@code IEventoCatalogoRegistro}. Não há
 * lista de assinantes: o padrão Observer é exclusivo de outro integrante.
 */
public record EventoCatalogo(TipoEventoCatalogo tipo, Sku sku, Map<String, String> dados, Instant data)
		implements IObjetoValor {
	public EventoCatalogo {
		Objects.requireNonNull(tipo, "O tipo do evento é obrigatório");
		Objects.requireNonNull(sku, "O SKU do produto do evento é obrigatório");
		dados = Collections.unmodifiableMap(new LinkedHashMap<>(Objects.requireNonNull(dados)));
		Objects.requireNonNull(data, "A data do evento é obrigatória");
	}
}

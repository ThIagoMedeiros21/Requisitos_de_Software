package com.cesar.tgchub.tcghub.dominio.adm.dashboard;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Evento de negócio da projeção analítica (F004). É um fato derivado das
 * fontes (T1, T2 e loja), identificado pela origem (exemplo:
 * {@code EPA:15:PRD-OP01-001}); nunca é editado nem apagado.
 */
public record EventoNegocio(String origem, TipoEventoNegocio tipo, LocalDate data, Optional<String> pedido,
		Optional<ProdutoAnalitico> produto, int quantidade, BigDecimal valor) implements IObjetoValor {
	public static final int TAMANHO_ORIGEM = 120;

	public EventoNegocio {
		Objects.requireNonNull(origem, "A origem do evento é obrigatória");
		Validate.notBlank(origem, "A origem do evento é obrigatória");
		Validate.isTrue(origem.length() <= TAMANHO_ORIGEM, "A origem do evento não pode ter mais de %d caracteres",
				TAMANHO_ORIGEM);
		Objects.requireNonNull(tipo, "O tipo do evento é obrigatório");
		Objects.requireNonNull(data, "A data do evento é obrigatória");
		Objects.requireNonNull(pedido);
		Objects.requireNonNull(produto);
		Validate.isTrue(quantidade >= 0, "A quantidade do evento não pode ser negativa");
		Objects.requireNonNull(valor, "O valor do evento é obrigatório");
		Validate.isTrue(valor.signum() >= 0, "O valor do evento não pode ser negativo");
		valor = valor.setScale(2, RoundingMode.HALF_UP);
	}

	/** RN001: + venda, − reembolso e transação revogada, 0 nos demais. */
	public BigDecimal efeitoNaReceita() {
		return valor.multiply(BigDecimal.valueOf(tipo.sinalNaReceita()));
	}

	/** RN003: unidades vendidas menos unidades devolvidas. */
	public long efeitoNasUnidades() {
		return (long) quantidade * tipo.sinalNaReceita();
	}

	public boolean ehDoTipo(TipoEventoNegocio outro) {
		return tipo == outro;
	}
}

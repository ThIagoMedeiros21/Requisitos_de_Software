package com.cesar.tgchub.tcghub.dominio.adm.produto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** Registro de uma alteração de preço, com o administrador responsável e a data (RN003). */
public record HistoricoPreco(BigDecimal precoAnterior, BigDecimal precoNovo, UsuarioIdentificador administrador,
		Instant data) implements IObjetoValor {
	public HistoricoPreco {
		Objects.requireNonNull(precoAnterior, "O preço anterior é obrigatório");
		Objects.requireNonNull(precoNovo, "O novo preço é obrigatório");
		Objects.requireNonNull(administrador, "O administrador responsável é obrigatório");
		Objects.requireNonNull(data, "A data da alteração é obrigatória");
		precoAnterior = Produto.normalizarValor(precoAnterior);
		precoNovo = Produto.normalizarValor(precoNovo);
	}
}

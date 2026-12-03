package com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

public final class RecomendacaoConsulta extends Consulta<RecomendacaoOrdenacao> {
	private final Optional<String> colecao;
	private final Optional<String> cor;
	private final Optional<String> raridade;
	private final Optional<String> tipo;
	private final Optional<BigDecimal> precoMinimo;
	private final Optional<BigDecimal> precoMaximo;

	public RecomendacaoConsulta(Optional<RecomendacaoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> colecao,
			Optional<String> cor, Optional<String> raridade, Optional<String> tipo,
			Optional<BigDecimal> precoMinimo, Optional<BigDecimal> precoMaximo) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.colecao = normalizarTextoOpcional(colecao, "coleção");
		this.cor = normalizarTextoOpcional(cor, "cor");
		this.raridade = normalizarTextoOpcional(raridade, "raridade");
		this.tipo = normalizarTextoOpcional(tipo, "tipo");
		this.precoMinimo = Objects.requireNonNull(precoMinimo, "O filtro de preço mínimo não pode ser nulo");
		this.precoMaximo = Objects.requireNonNull(precoMaximo, "O filtro de preço máximo não pode ser nulo");
		this.precoMinimo.ifPresent(
				min -> Validate.isTrue(min.compareTo(BigDecimal.ZERO) >= 0, "O preço mínimo não pode ser negativo"));
		this.precoMaximo.ifPresent(
				max -> Validate.isTrue(max.compareTo(BigDecimal.ZERO) >= 0, "O preço máximo não pode ser negativo"));
		if (this.precoMinimo.isPresent() && this.precoMaximo.isPresent()) {
			Validate.isTrue(this.precoMinimo.get().compareTo(this.precoMaximo.get()) <= 0,
					"O preço mínimo não pode ser maior que o preço máximo");
		}
	}

	public static RecomendacaoConsulta vazia() {
		return new RecomendacaoConsulta(Optional.of(RecomendacaoOrdenacao.RELEVANCIA), Optional.of(false),
				Optional.of(0), Optional.of(TAMANHO_PAGINA_MAXIMO), Optional.empty(), Optional.empty(),
				Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
	}

	private static Optional<String> normalizarTextoOpcional(Optional<String> valor, String campo) {
		Objects.requireNonNull(valor, "O filtro de " + campo + " não pode ser nulo");
		return valor.map(String::trim).filter(s -> !s.isEmpty());
	}

	public Optional<String> getColecao() {
		return colecao;
	}

	public Optional<String> getCor() {
		return cor;
	}

	public Optional<String> getRaridade() {
		return raridade;
	}

	public Optional<String> getTipo() {
		return tipo;
	}

	public Optional<BigDecimal> getPrecoMinimo() {
		return precoMinimo;
	}

	public Optional<BigDecimal> getPrecoMaximo() {
		return precoMaximo;
	}
}

package com.cesar.tgchub.tcghub.dominio.loja.catalogo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class FiltroCatalogoLoja implements IObjetoValor {
	private static final Map<String, String> ALIASES_COR = Map.ofEntries(
			Map.entry("vermelho", "red"),
			Map.entry("red", "red"),
			Map.entry("azul", "blue"),
			Map.entry("blue", "blue"),
			Map.entry("verde", "green"),
			Map.entry("green", "green"),
			Map.entry("roxo", "purple"),
			Map.entry("purple", "purple"),
			Map.entry("preto", "black"),
			Map.entry("black", "black"),
			Map.entry("amarelo", "yellow"),
			Map.entry("yellow", "yellow"));

	private final Optional<String> termo;
	private final Optional<String> colecao;
	private final Optional<String> cor;
	private final Optional<String> raridade;
	private final Optional<String> tipo;
	private final Optional<BigDecimal> precoMinimo;
	private final Optional<BigDecimal> precoMaximo;

	public FiltroCatalogoLoja(Optional<String> termo, Optional<String> colecao, Optional<String> cor,
			Optional<String> raridade, Optional<String> tipo, Optional<BigDecimal> precoMinimo,
			Optional<BigDecimal> precoMaximo) {
		this.termo = normalizarTextoOpcional(Objects.requireNonNull(termo, "O termo não pode ser nulo"));
		this.colecao = normalizarTextoOpcional(Objects.requireNonNull(colecao, "A coleção não pode ser nula"));
		this.cor = normalizarTextoOpcional(Objects.requireNonNull(cor, "A cor não pode ser nula"));
		this.raridade = normalizarTextoOpcional(Objects.requireNonNull(raridade, "A raridade não pode ser nula"));
		this.tipo = normalizarTextoOpcional(Objects.requireNonNull(tipo, "O tipo não pode ser nulo"));
		Objects.requireNonNull(precoMinimo, "O preço mínimo não pode ser nulo");
		Objects.requireNonNull(precoMaximo, "O preço máximo não pode ser nulo");
		this.precoMinimo = precoMinimo.map(v -> {
			Validate.isTrue(v.compareTo(BigDecimal.ZERO) >= 0, "O preço mínimo não pode ser negativo");
			return v.setScale(2, RoundingMode.HALF_UP);
		});
		this.precoMaximo = precoMaximo.map(v -> {
			Validate.isTrue(v.compareTo(BigDecimal.ZERO) >= 0, "O preço máximo não pode ser negativo");
			return v.setScale(2, RoundingMode.HALF_UP);
		});
		if (this.precoMinimo.isPresent() && this.precoMaximo.isPresent()) {
			Validate.isTrue(this.precoMinimo.get().compareTo(this.precoMaximo.get()) <= 0,
					"O preço mínimo não pode ser maior que o preço máximo");
		}
	}

	public static FiltroCatalogoLoja vazio() {
		return new FiltroCatalogoLoja(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
				Optional.empty(), Optional.empty(), Optional.empty());
	}

	public static String normalizarCor(String valor) {
		Objects.requireNonNull(valor, "A cor não pode ser nula");
		var chave = valor.trim().toLowerCase(Locale.ROOT);
		return ALIASES_COR.getOrDefault(chave, chave);
	}

	private static Optional<String> normalizarTextoOpcional(Optional<String> entrada) {
		return entrada.map(String::trim).filter(v -> !v.isEmpty());
	}

	public Optional<String> getTermo() {
		return termo;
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

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (FiltroCatalogoLoja) objeto;
		return termo.equals(outro.termo) && colecao.equals(outro.colecao) && cor.equals(outro.cor)
				&& raridade.equals(outro.raridade) && tipo.equals(outro.tipo)
				&& precoMinimo.equals(outro.precoMinimo) && precoMaximo.equals(outro.precoMaximo);
	}

	@Override
	public int hashCode() {
		return Objects.hash(termo, colecao, cor, raridade, tipo, precoMinimo, precoMaximo);
	}
}

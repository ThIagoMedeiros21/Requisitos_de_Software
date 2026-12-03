package com.cesar.tgchub.tcghub.dominio.loja.recomendacao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class FaixaPreco implements IObjetoValor {
	private final BigDecimal minimo;
	private final BigDecimal maximo;

	public FaixaPreco(BigDecimal minimo, BigDecimal maximo) {
		Objects.requireNonNull(minimo, "O preço mínimo é obrigatório");
		Objects.requireNonNull(maximo, "O preço máximo é obrigatório");
		Validate.isTrue(minimo.compareTo(BigDecimal.ZERO) >= 0, "O preço mínimo não pode ser negativo");
		Validate.isTrue(maximo.compareTo(BigDecimal.ZERO) >= 0, "O preço máximo não pode ser negativo");
		Validate.isTrue(minimo.compareTo(maximo) <= 0, "O preço mínimo não pode ser maior que o preço máximo");
		this.minimo = minimo.setScale(2, RoundingMode.HALF_UP);
		this.maximo = maximo.setScale(2, RoundingMode.HALF_UP);
	}

	public static Optional<FaixaPreco> deOpcionais(@Nullable BigDecimal precoMinimo,
			@Nullable BigDecimal precoMaximo) {
		if (precoMinimo == null && precoMaximo == null) {
			return Optional.empty();
		}
		if (precoMinimo == null || precoMaximo == null) {
			throw new IllegalArgumentException("A faixa de preço exige mínimo e máximo informados em conjunto");
		}
		return Optional.of(new FaixaPreco(precoMinimo, precoMaximo));
	}

	public boolean contem(BigDecimal preco) {
		Objects.requireNonNull(preco, "O preço é obrigatório");
		return preco.compareTo(minimo) >= 0 && preco.compareTo(maximo) <= 0;
	}

	public BigDecimal getMinimo() {
		return minimo;
	}

	public BigDecimal getMaximo() {
		return maximo;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (FaixaPreco) objeto;
		return minimo.equals(outro.minimo) && maximo.equals(outro.maximo);
	}

	@Override
	public int hashCode() {
		return Objects.hash(minimo, maximo);
	}
}

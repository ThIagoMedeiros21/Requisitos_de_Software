package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class ProgressoColecao implements IObjetoValor {
	private final ColecaoIdentificador colecao;
	private final String nomeColecao;
	private final int cartasDistintasPossuidas;
	private final int totalCatalogado;
	private final BigDecimal percentual;

	public ProgressoColecao(ColecaoIdentificador colecao, String nomeColecao, int cartasDistintasPossuidas,
			int totalCatalogado, BigDecimal percentual) {
		this.colecao = Objects.requireNonNull(colecao, "O identificador da coleção é obrigatório");
		this.nomeColecao = Validate.notBlank(nomeColecao, "O nome da coleção é obrigatório").trim();
		Validate.isTrue(cartasDistintasPossuidas >= 0,
				"A quantidade de cartas distintas possuídas não pode ser negativa");
		Validate.isTrue(totalCatalogado >= 0, "O total catalogado da coleção não pode ser negativo");
		Objects.requireNonNull(percentual, "O percentual de progresso é obrigatório");
		Validate.isTrue(percentual.compareTo(BigDecimal.ZERO) >= 0,
				"O percentual de progresso não pode ser negativo");

		this.cartasDistintasPossuidas = cartasDistintasPossuidas;
		this.totalCatalogado = totalCatalogado;
		this.percentual = percentual.setScale(1, RoundingMode.HALF_UP);
	}

	public static ProgressoColecao calcular(ColecaoIdentificador colecao, String nomeColecao,
			int cartasDistintasPossuidas, int totalCatalogado) {
		Objects.requireNonNull(colecao);
		Validate.notBlank(nomeColecao, "O nome da coleção é obrigatório");
		Validate.isTrue(cartasDistintasPossuidas >= 0,
				"A quantidade de cartas distintas possuídas não pode ser negativa");
		Validate.isTrue(totalCatalogado >= 0, "O total catalogado da coleção não pode ser negativo");

		BigDecimal percentualCalculado;
		if (totalCatalogado == 0) {
			percentualCalculado = BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP);
		} else {
			percentualCalculado = BigDecimal.valueOf(cartasDistintasPossuidas).multiply(BigDecimal.valueOf(100))
					.divide(BigDecimal.valueOf(totalCatalogado), 1, RoundingMode.HALF_UP);
		}
		return new ProgressoColecao(colecao, nomeColecao, cartasDistintasPossuidas, totalCatalogado,
				percentualCalculado);
	}

	public ColecaoIdentificador getColecao() {
		return colecao;
	}

	public String getNomeColecao() {
		return nomeColecao;
	}

	public int getCartasDistintasPossuidas() {
		return cartasDistintasPossuidas;
	}

	public int getTotalCatalogado() {
		return totalCatalogado;
	}

	public BigDecimal getPercentual() {
		return percentual;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (ProgressoColecao) objeto;
		return cartasDistintasPossuidas == outro.cartasDistintasPossuidas && totalCatalogado == outro.totalCatalogado
				&& colecao.equals(outro.colecao) && nomeColecao.equals(outro.nomeColecao)
				&& percentual.compareTo(outro.percentual) == 0;
	}

	@Override
	public int hashCode() {
		return Objects.hash(colecao, nomeColecao, cartasDistintasPossuidas, totalCatalogado,
				percentual.stripTrailingZeros());
	}
}

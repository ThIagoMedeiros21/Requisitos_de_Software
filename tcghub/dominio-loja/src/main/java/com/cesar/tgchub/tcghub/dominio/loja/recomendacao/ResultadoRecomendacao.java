package com.cesar.tgchub.tcghub.dominio.loja.recomendacao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class ResultadoRecomendacao implements IObjetoValor {
	private final String fonte;
	private final List<Recomendacao> itens;
	private final Optional<String> colecaoFavorita;
	private final Optional<String> categoriaMaisComprada;
	private final Optional<BigDecimal> precoMedioHistorico;

	public ResultadoRecomendacao(String fonte, List<Recomendacao> itens, Optional<String> colecaoFavorita,
			Optional<String> categoriaMaisComprada, Optional<BigDecimal> precoMedioHistorico) {
		Objects.requireNonNull(fonte, "A fonte do resultado é obrigatória");
		var fonteLimpa = fonte.trim();
		Validate.notBlank(fonteLimpa, "A fonte do resultado é obrigatória");
		this.fonte = fonteLimpa;
		Objects.requireNonNull(itens, "A lista de recomendações não pode ser nula");
		this.itens = List.copyOf(itens);
		this.colecaoFavorita = Objects.requireNonNull(colecaoFavorita, "A coleção favorita não pode ser nula")
				.map(String::trim).filter(s -> !s.isEmpty());
		this.categoriaMaisComprada = Objects
				.requireNonNull(categoriaMaisComprada, "A categoria mais comprada não pode ser nula")
				.map(String::trim).filter(s -> !s.isEmpty());
		this.precoMedioHistorico = Objects
				.requireNonNull(precoMedioHistorico, "O preço médio histórico não pode ser nulo").map(p -> {
					Validate.isTrue(p.compareTo(BigDecimal.ZERO) >= 0, "O preço médio histórico não pode ser negativo");
					return p.setScale(2, RoundingMode.HALF_UP);
				});
	}

	public String getFonte() {
		return fonte;
	}

	public List<Recomendacao> getItens() {
		return itens;
	}

	public Optional<String> getColecaoFavorita() {
		return colecaoFavorita;
	}

	public Optional<String> getCategoriaMaisComprada() {
		return categoriaMaisComprada;
	}

	public Optional<BigDecimal> getPrecoMedioHistorico() {
		return precoMedioHistorico;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (ResultadoRecomendacao) objeto;
		return fonte.equals(outro.fonte) && itens.equals(outro.itens)
				&& colecaoFavorita.equals(outro.colecaoFavorita)
				&& categoriaMaisComprada.equals(outro.categoriaMaisComprada)
				&& precoMedioHistorico.equals(outro.precoMedioHistorico);
	}

	@Override
	public int hashCode() {
		return Objects.hash(fonte, itens, colecaoFavorita, categoriaMaisComprada, precoMedioHistorico);
	}
}

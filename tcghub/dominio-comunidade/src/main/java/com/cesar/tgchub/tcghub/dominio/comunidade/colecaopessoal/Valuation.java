package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class Valuation implements IObjetoValor {
	private final BigDecimal valorEstimado;
	private final boolean parcial;
	private final int quantidadeItensSemCotacao;
	private final List<ItemColecaoPessoal> itensSemCotacao;

	public Valuation(BigDecimal valorEstimado, boolean parcial, List<ItemColecaoPessoal> itensSemCotacao) {
		this(valorEstimado, parcial, Objects.requireNonNull(itensSemCotacao).size(), itensSemCotacao);
	}

	public Valuation(BigDecimal valorEstimado, boolean parcial, int quantidadeItensSemCotacao,
			List<ItemColecaoPessoal> itensSemCotacao) {
		Objects.requireNonNull(valorEstimado, "O valor estimado é obrigatório");
		Validate.isTrue(valorEstimado.compareTo(BigDecimal.ZERO) >= 0, "O valor estimado não pode ser negativo");
		Validate.isTrue(quantidadeItensSemCotacao >= 0,
				"A quantidade de itens sem cotação não pode ser negativa");
		Objects.requireNonNull(itensSemCotacao, "A lista de itens sem cotação não pode ser nula");
		Validate.isTrue(!parcial || quantidadeItensSemCotacao > 0,
				"Valuation parcial deve possuir ao menos um item sem cotação");
		Validate.isTrue(parcial || quantidadeItensSemCotacao == 0,
				"Valuation completo não pode possuir itens sem cotação");

		this.valorEstimado = valorEstimado.setScale(2, RoundingMode.HALF_UP);
		this.parcial = parcial;
		this.quantidadeItensSemCotacao = quantidadeItensSemCotacao;
		this.itensSemCotacao = List.copyOf(itensSemCotacao);
	}

	public static Valuation vazio() {
		return new Valuation(BigDecimal.ZERO, false, 0, List.of());
	}

	public Valuation semDetalhesItens() {
		return new Valuation(valorEstimado, parcial, quantidadeItensSemCotacao, List.of());
	}

	public BigDecimal getValorEstimado() {
		return valorEstimado;
	}

	public boolean isParcial() {
		return parcial;
	}

	public int getQuantidadeItensSemCotacao() {
		return quantidadeItensSemCotacao;
	}

	public List<ItemColecaoPessoal> getItensSemCotacao() {
		return itensSemCotacao;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (Valuation) objeto;
		return parcial == outro.parcial && quantidadeItensSemCotacao == outro.quantidadeItensSemCotacao
				&& valorEstimado.compareTo(outro.valorEstimado) == 0
				&& itensSemCotacao.equals(outro.itensSemCotacao);
	}

	@Override
	public int hashCode() {
		return Objects.hash(valorEstimado.stripTrailingZeros(), parcial, quantidadeItensSemCotacao, itensSemCotacao);
	}
}

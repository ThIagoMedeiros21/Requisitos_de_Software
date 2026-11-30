package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal;

import java.util.List;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class ResumoPublicoColecao implements IObjetoValor {
	private final boolean visivel;
	private final boolean resumoPublico;
	private final List<ProgressoColecao> progressos;
	private final Valuation valuation;

	public ResumoPublicoColecao(boolean visivel, boolean resumoPublico, List<ProgressoColecao> progressos,
			Valuation valuation) {
		Objects.requireNonNull(progressos, "A lista de progressos não pode ser nula");
		Objects.requireNonNull(valuation, "O valuation não pode ser nulo");

		this.visivel = visivel;
		this.resumoPublico = resumoPublico;
		if (!visivel) {
			this.progressos = List.of();
			this.valuation = Valuation.vazio();
		} else {
			this.progressos = List.copyOf(progressos);
			this.valuation = valuation.semDetalhesItens();
		}
	}

	public static ResumoPublicoColecao oculto() {
		return new ResumoPublicoColecao(false, false, List.of(), Valuation.vazio());
	}

	public boolean isVisivel() {
		return visivel;
	}

	public boolean isResumoPublico() {
		return resumoPublico;
	}

	public List<ProgressoColecao> getProgressos() {
		return progressos;
	}

	public Valuation getValuation() {
		return valuation;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (ResumoPublicoColecao) objeto;
		return visivel == outro.visivel && resumoPublico == outro.resumoPublico
				&& progressos.equals(outro.progressos) && valuation.equals(outro.valuation);
	}

	@Override
	public int hashCode() {
		return Objects.hash(visivel, resumoPublico, progressos, valuation);
	}
}

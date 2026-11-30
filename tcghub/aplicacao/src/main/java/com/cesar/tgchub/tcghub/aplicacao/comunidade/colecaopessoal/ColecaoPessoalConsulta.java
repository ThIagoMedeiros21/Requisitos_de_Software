package com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

public final class ColecaoPessoalConsulta extends Consulta<ColecaoPessoalOrdenacao> {
	private final Optional<String> usuario;
	private final Optional<Boolean> resumoPublico;
	private final Optional<String> proprietarioVisivel;

	public ColecaoPessoalConsulta(Optional<ColecaoPessoalOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> usuario,
			Optional<Boolean> resumoPublico) {
		this(ordenacao, descendente, indicePagina, tamanhoPagina, usuario, resumoPublico, Optional.empty());
	}

	private ColecaoPessoalConsulta(Optional<ColecaoPessoalOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> usuario,
			Optional<Boolean> resumoPublico, Optional<String> proprietarioVisivel) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.usuario = Objects.requireNonNull(usuario, "O filtro de usuário não pode ser nulo");
		this.resumoPublico = Objects.requireNonNull(resumoPublico,
				"O filtro de visibilidade do resumo não pode ser nulo");
		this.proprietarioVisivel = Objects.requireNonNull(proprietarioVisivel,
				"O filtro de proprietário visível não pode ser nulo");
	}

	public Optional<String> getUsuario() {
		return usuario;
	}

	public Optional<Boolean> getResumoPublico() {
		return resumoPublico;
	}

	public Optional<String> getProprietarioVisivel() {
		return proprietarioVisivel;
	}

	public ColecaoPessoalConsulta comProprietarioVisivel(String proprietarioVisivel) {
		Objects.requireNonNull(proprietarioVisivel, "O proprietário visível não pode ser nulo");
		return new ColecaoPessoalConsulta(getOrdenacao(), Optional.of(isDescendente()),
				Optional.of(getIndicePagina()), Optional.of(getTamanhoPagina()), usuario, resumoPublico,
				Optional.of(proprietarioVisivel));
	}

	public ColecaoPessoalConsulta semRestricaoVisibilidade() {
		if (proprietarioVisivel.isEmpty()) {
			return this;
		}
		return new ColecaoPessoalConsulta(getOrdenacao(), Optional.of(isDescendente()),
				Optional.of(getIndicePagina()), Optional.of(getTamanhoPagina()), usuario, resumoPublico,
				Optional.empty());
	}
}

package com.cesar.tgchub.tcghub.aplicacao.loja.compra;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

public final class PedidoConsulta extends Consulta<PedidoOrdenacao> {
	private final Optional<String> status;
	private final Optional<String> termo;
	private final Optional<String> compradorVisivel;

	public PedidoConsulta(Optional<PedidoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> status,
			Optional<String> termo) {
		this(ordenacao, descendente, indicePagina, tamanhoPagina, status, termo, Optional.empty());
	}

	private PedidoConsulta(Optional<PedidoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> status,
			Optional<String> termo, Optional<String> compradorVisivel) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.status = Objects.requireNonNull(status, "O filtro de status não pode ser nulo");
		this.termo = Objects.requireNonNull(termo, "O filtro de termo não pode ser nulo");
		this.compradorVisivel = Objects.requireNonNull(compradorVisivel,
				"O filtro de comprador visível não pode ser nulo");
	}

	public Optional<String> getStatus() {
		return status;
	}

	public Optional<String> getTermo() {
		return termo;
	}

	public Optional<String> getCompradorVisivel() {
		return compradorVisivel;
	}

	public PedidoConsulta comCompradorVisivel(String compradorVisivel) {
		Objects.requireNonNull(compradorVisivel, "O comprador visível não pode ser nulo");
		return new PedidoConsulta(getOrdenacao(), Optional.of(isDescendente()), Optional.of(getIndicePagina()),
				Optional.of(getTamanhoPagina()), status, termo, Optional.of(compradorVisivel));
	}

	public PedidoConsulta semRestricaoVisibilidade() {
		if (compradorVisivel.isEmpty()) {
			return this;
		}
		return new PedidoConsulta(getOrdenacao(), Optional.of(isDescendente()), Optional.of(getIndicePagina()),
				Optional.of(getTamanhoPagina()), status, termo, Optional.empty());
	}
}

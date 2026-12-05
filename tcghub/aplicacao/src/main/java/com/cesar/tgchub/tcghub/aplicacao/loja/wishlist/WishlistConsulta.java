package com.cesar.tgchub.tcghub.aplicacao.loja.wishlist;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

public final class WishlistConsulta extends Consulta<WishlistOrdenacao> {
	private final Optional<String> disponibilidade;
	private final Optional<String> termo;

	public WishlistConsulta(Optional<WishlistOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> disponibilidade,
			Optional<String> termo) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.disponibilidade = normalizarTextoOpcional(disponibilidade, "disponibilidade");
		this.termo = normalizarTextoOpcional(termo, "termo");
	}

	public static WishlistConsulta vazia() {
		return new WishlistConsulta(Optional.of(WishlistOrdenacao.ADICIONADO_EM), Optional.of(false), Optional.of(0),
				Optional.of(TAMANHO_PAGINA_MAXIMO), Optional.empty(), Optional.empty());
	}

	private static Optional<String> normalizarTextoOpcional(Optional<String> valor, String campo) {
		Objects.requireNonNull(valor, "O filtro de " + campo + " não pode ser nulo");
		return valor.map(String::trim).filter(s -> !s.isEmpty());
	}

	public Optional<String> getDisponibilidade() {
		return disponibilidade;
	}

	public Optional<String> getTermo() {
		return termo;
	}
}

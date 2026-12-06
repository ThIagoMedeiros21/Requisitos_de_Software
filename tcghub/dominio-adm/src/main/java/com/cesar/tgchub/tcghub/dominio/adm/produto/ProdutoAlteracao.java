package com.cesar.tgchub.tcghub.dominio.adm.produto;

import java.util.List;
import java.util.Objects;

/** Resultado de um comportamento do {@link Produto}: o novo estado e os eventos que ele gerou. */
public record ProdutoAlteracao(Produto produto, List<EventoCatalogo> eventos, boolean alterado) {
	public ProdutoAlteracao {
		Objects.requireNonNull(produto);
		eventos = List.copyOf(Objects.requireNonNull(eventos));
	}

	static ProdutoAlteracao semMudanca(Produto produto) {
		return new ProdutoAlteracao(produto, List.of(), false);
	}

	static ProdutoAlteracao de(Produto produto, List<EventoCatalogo> eventos) {
		return new ProdutoAlteracao(produto, eventos, true);
	}
}

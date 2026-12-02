package com.cesar.tgchub.tcghub.aplicacao.adm.catalogo;

import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/** Busca por código ou nome e filtros de coleção, categoria e visibilidade, com paginação. */
public final class ProdutoCatalogoConsulta extends Consulta<ProdutoCatalogoOrdenacao> {
	private final Optional<String> termo;
	private final Optional<String> colecao;
	private final Optional<CategoriaProduto> categoria;
	private final Optional<Visibilidade> visibilidade;

	public ProdutoCatalogoConsulta(Optional<ProdutoCatalogoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> termo,
			Optional<String> colecao, Optional<CategoriaProduto> categoria, Optional<Visibilidade> visibilidade) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.termo = Objects.requireNonNull(termo).map(String::trim).filter(t -> !t.isEmpty());
		this.colecao = Objects.requireNonNull(colecao).map(String::trim).filter(c -> !c.isEmpty());
		this.categoria = Objects.requireNonNull(categoria);
		this.visibilidade = Objects.requireNonNull(visibilidade);
	}

	public Optional<String> getTermo() {
		return termo;
	}

	public Optional<String> getColecao() {
		return colecao;
	}

	public Optional<CategoriaProduto> getCategoria() {
		return categoria;
	}

	public Optional<Visibilidade> getVisibilidade() {
		return visibilidade;
	}
}

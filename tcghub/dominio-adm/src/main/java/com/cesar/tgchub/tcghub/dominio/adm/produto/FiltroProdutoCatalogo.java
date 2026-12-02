package com.cesar.tgchub.tcghub.dominio.adm.produto;

import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;

/** Filtros combináveis da listagem de produtos do catálogo. */
public record FiltroProdutoCatalogo(Optional<String> termo, Optional<CategoriaProduto> categoria,
		Optional<ColecaoIdentificador> colecao, Optional<Visibilidade> visibilidade) {
	public FiltroProdutoCatalogo {
		termo = Objects.requireNonNull(termo).map(String::trim).filter(t -> !t.isEmpty());
		Objects.requireNonNull(categoria);
		Objects.requireNonNull(colecao);
		Objects.requireNonNull(visibilidade);
	}

	public static FiltroProdutoCatalogo semFiltros() {
		return new FiltroProdutoCatalogo(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
	}

	public boolean aceita(Produto produto) {
		Objects.requireNonNull(produto);
		return categoria.map(produto.getCategoria()::equals).orElse(true)
				&& colecao.map(produto.getColecao()::equals).orElse(true)
				&& visibilidade.map(produto.getVisibilidade()::equals).orElse(true)
				&& termo.map(produto::correspondeAoTermo).orElse(true);
	}
}

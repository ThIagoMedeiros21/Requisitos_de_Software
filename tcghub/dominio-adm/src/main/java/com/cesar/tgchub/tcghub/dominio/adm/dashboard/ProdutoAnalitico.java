package com.cesar.tgchub.tcghub.dominio.adm.dashboard;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Produto como ele era quando o evento aconteceu: a coleção e a categoria
 * ficam congeladas no evento. Sem produto no catálogo, ficam vazias.
 */
public record ProdutoAnalitico(String sku, String nome, Optional<String> colecao,
		Optional<CategoriaProduto> categoria) implements IObjetoValor {
	public ProdutoAnalitico {
		Objects.requireNonNull(sku, "O SKU do produto analítico é obrigatório");
		Objects.requireNonNull(nome, "O nome do produto analítico é obrigatório");
		Validate.notBlank(sku, "O SKU do produto analítico é obrigatório");
		Validate.notBlank(nome, "O nome do produto analítico é obrigatório");
		Objects.requireNonNull(colecao);
		Objects.requireNonNull(categoria);
	}
}

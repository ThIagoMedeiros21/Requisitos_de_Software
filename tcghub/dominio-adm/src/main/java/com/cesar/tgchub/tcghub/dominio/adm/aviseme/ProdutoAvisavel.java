package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.util.Objects;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * O que o Avise-me precisa saber do produto do catálogo (T1): SKU, nome,
 * estoque, visibilidade e se o Avise-me foi habilitado ao esgotar.
 */
public record ProdutoAvisavel(Sku sku, String nome, int estoque, Visibilidade visibilidade, boolean aviseMeHabilitado)
		implements IObjetoValor {
	public ProdutoAvisavel {
		Objects.requireNonNull(sku, "O SKU do produto é obrigatório");
		Validate.notBlank(nome, "O nome do produto é obrigatório");
		Validate.isTrue(estoque >= 0, "O estoque não pode ser negativo");
		Objects.requireNonNull(visibilidade, "A visibilidade do produto é obrigatória");
	}

	public static ProdutoAvisavel de(Produto produto) {
		Objects.requireNonNull(produto);
		return new ProdutoAvisavel(produto.getSku(), produto.getNome(), produto.getEstoque(),
				produto.getVisibilidade(), produto.isAviseMeHabilitado());
	}

	/** RN001: só produto Esgotado (estoque zero) com o Avise-me habilitado recebe avisos. */
	public boolean aceitaAviso() {
		return estoque == 0 && visibilidade == Visibilidade.ESGOTADO && aviseMeHabilitado;
	}

	/** Link direto do produto na loja (a rota da vitrine usa o SKU). */
	public String link() {
		return Notificacao.linkDoProduto(sku);
	}
}

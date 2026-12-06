package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.util.Objects;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** Produto com fila de aviso, para o painel do administrador (RN003, RN007). */
public record FilaProduto(ProdutoAvisavel produto, int inscritos) implements IObjetoValor {
	public FilaProduto {
		Objects.requireNonNull(produto);
	}
}

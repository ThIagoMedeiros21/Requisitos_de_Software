package com.cesar.tgchub.tcghub.dominio.adm.produto;

/** Eventos de domínio do catálogo, consumidos depois pelo Dashboard (T3) e pelo Avise-me (T4). */
public enum TipoEventoCatalogo {
	PRECO_ALTERADO("PrecoAlterado"), PRODUTO_ESGOTADO("ProdutoEsgotado"), ESTOQUE_REPOSTO("EstoqueReposto");

	private final String nome;

	TipoEventoCatalogo(String nome) {
		this.nome = nome;
	}

	public String getNome() {
		return nome;
	}
}

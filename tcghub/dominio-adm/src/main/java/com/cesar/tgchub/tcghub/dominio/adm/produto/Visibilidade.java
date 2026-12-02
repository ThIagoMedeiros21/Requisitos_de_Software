package com.cesar.tgchub.tcghub.dominio.adm.produto;

/**
 * Visibilidade do produto na vitrine (RN005): ATIVO está à venda, ESGOTADO
 * aparece sem estoque e OCULTO fica fora da vitrine.
 */
public enum Visibilidade {
	ATIVO, ESGOTADO, OCULTO;

	/** Ajusta a visibilidade ao estoque: ATIVO sem estoque vira ESGOTADO e ESGOTADO com estoque volta a ATIVO. */
	public Visibilidade ajustadaAoEstoque(int estoque) {
		if (this == ATIVO && estoque == 0) {
			return ESGOTADO;
		}
		if (this == ESGOTADO && estoque > 0) {
			return ATIVO;
		}
		return this;
	}
}

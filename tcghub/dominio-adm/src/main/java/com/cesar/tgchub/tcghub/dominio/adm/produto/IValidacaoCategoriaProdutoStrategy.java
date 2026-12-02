package com.cesar.tgchub.tcghub.dominio.adm.produto;

import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;

/**
 * Padrão GoF Strategy (trava do AGENTS.md, dono: Thiago Medeiros). Cada
 * categoria de produto tem a sua regra de vínculo e validação: carta avulsa
 * exige carta com código único (RN001), booster box exige coleção e deck exige
 * deck com composição válida (RN002). O {@link ProdutoServico} escolhe a
 * estratégia pela categoria, sem switch, e uma categoria nova é só uma nova
 * implementação desta interface.
 */
public interface IValidacaoCategoriaProdutoStrategy {
	CategoriaProduto categoria();

	/** Verifica os vínculos obrigatórios e proibidos da categoria. */
	void validar(NovoProduto dados);

	/** Coleção a que o produto pertence, derivada do vínculo da categoria. */
	ColecaoIdentificador colecaoDoProduto(NovoProduto dados);

	/** SKU sugerido quando o administrador não informa um. */
	Sku sugerirSku(NovoProduto dados);
}

package com.cesar.tgchub.tcghub.dominio.adm.produto.spi;

import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.produto.OrigemReposicao;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;

/**
 * Contrato explícito entre o catálogo (T1) e o Avise-me (T4, F005). O catálogo
 * chama este gatilho diretamente, com uma única implementação injetada: não há
 * lista de assinantes, porque o padrão Observer é exclusivo de outro
 * integrante. A interface fica no pacote do catálogo para que ele não dependa
 * do pacote do Avise-me.
 */
public interface IAvisoReposicaoGatilho {
	/** Gatilho que não faz nada, para quem usa o catálogo sem o Avise-me. */
	IAvisoReposicaoGatilho NENHUM = new IAvisoReposicaoGatilho() {
		@Override
		public void aoReporEstoque(Produto produto, int quantidade, OrigemReposicao origem) {
			// sem Avise-me
		}

		@Override
		public void aoOcultarProduto(Produto produto) {
			// sem Avise-me
		}
	};

	/** RN003: evento EstoqueReposto; a fila do produto é atendida até a quantidade reposta. */
	void aoReporEstoque(Produto produto, int quantidade, OrigemReposicao origem);

	/** RN005: o produto saiu da vitrine (ocultado ou excluído); os avisos são apagados sem envio. */
	void aoOcultarProduto(Produto produto);

	/**
	 * Integração com a Wishlist: o produto foi gravado e sincronizado com a vitrine. Se ele acabou de passar a
	 * aceitar aviso (esgotado com o Avise-me habilitado), quem tem a carta na Wishlist com alerta de reposição entra
	 * na fila. {@code antes} é vazio no cadastro.
	 */
	default void aoAtualizarProduto(Optional<Produto> antes, Produto depois) {
		// sem Avise-me
	}
}

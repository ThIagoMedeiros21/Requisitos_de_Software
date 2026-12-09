package com.cesar.tgchub.tcghub.ui.backend.adm.aviseme;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.cesar.tgchub.tcghub.aplicacao.loja.wishlist.ItemWishlistEnriquecidoProjecao;
import com.cesar.tgchub.tcghub.aplicacao.loja.wishlist.WishlistResumoProjecao;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.AviseMeServico;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.ItemWishlist;

/**
 * Ponte da Wishlist (Ricardo Freitas) para o Avise-me (Thiago Medeiros), por contrato explícito e sem Observer.
 *
 * <p>
 * O alerta de reposição de um item da Wishlist acompanha uma carta numa condição. Os produtos da loja daquela carta e
 * condição têm o SKU do catálogo como identificador, e é neles que o cliente entra ou sai da fila do Avise-me. Uma
 * falha aqui é registrada e não desfaz a alteração da Wishlist.
 * </p>
 */
@Component
public class AviseMeWishlistIntegracao {
	private static final Logger LOG = LoggerFactory.getLogger(AviseMeWishlistIntegracao.class);

	private final AviseMeServico aviseMeServico;
	private final IProdutoLojaRepositorio produtoLojaRepositorio;

	public AviseMeWishlistIntegracao(AviseMeServico aviseMeServico, IProdutoLojaRepositorio produtoLojaRepositorio) {
		this.aviseMeServico = Objects.requireNonNull(aviseMeServico);
		this.produtoLojaRepositorio = Objects.requireNonNull(produtoLojaRepositorio);
	}

	/** Item incluído: com o alerta de reposição ligado, inscreve o cliente nos produtos esgotados da carta. */
	public void itemIncluido(String cartaId, String condicao, boolean alertaReposicaoAtivo) {
		if (alertaReposicaoAtivo) {
			sincronizar(cartaId, condicao, true);
		}
	}

	/** Item alterado: ligar o alerta inscreve; desligar um alerta que estava ligado cancela. */
	public void itemAlterado(Optional<ItemWishlistEnriquecidoProjecao> antes,
			Optional<ItemWishlistEnriquecidoProjecao> depois) {
		Objects.requireNonNull(antes);
		Objects.requireNonNull(depois);
		if (depois.isEmpty()) {
			return;
		}
		var item = depois.get();
		if (item.isAlertaEstoqueAtivo()) {
			sincronizar(item.getCartaId(), item.getCondicaoDesejada(), true);
		} else if (antes.map(ItemWishlistEnriquecidoProjecao::isAlertaEstoqueAtivo).orElse(false)) {
			sincronizar(item.getCartaId(), item.getCondicaoDesejada(), false);
		}
	}

	/** Item excluído com o alerta de reposição ligado: cancela a inscrição no Avise-me. */
	public void itemExcluido(Optional<ItemWishlistEnriquecidoProjecao> antes) {
		Objects.requireNonNull(antes);
		antes.filter(ItemWishlistEnriquecidoProjecao::isAlertaEstoqueAtivo)
				.ifPresent(item -> sincronizar(item.getCartaId(), item.getCondicaoDesejada(), false));
	}

	public static Optional<ItemWishlistEnriquecidoProjecao> item(WishlistResumoProjecao visao, String itemId) {
		Objects.requireNonNull(visao);
		var procurado = Objects.requireNonNull(itemId).trim();
		return visao.getItens().stream().filter(item -> procurado.equals(item.getItemWishlistId())).findFirst();
	}

	List<Sku> produtosDaCarta(String cartaId, String condicao) {
		var chave = ItemWishlist.normalizarChaveCondicao(condicao);
		return produtoLojaRepositorio.listarPorCarta(new CartaIdentificador(cartaId)).stream()
				.filter(produto -> produto.getCondicao().map(ItemWishlist::normalizarChaveCondicao).map(chave::equals)
						.orElse(false))
				.flatMap(produto -> produto.getIdentificador().stream())
				.map(identificador -> new Sku(identificador.toString()))
				.toList();
	}

	private void sincronizar(String cartaId, String condicao, boolean interessado) {
		try {
			var skus = produtosDaCarta(cartaId, condicao);
			if (!skus.isEmpty()) {
				aviseMeServico.sincronizarInteresse(skus, interessado);
			}
		} catch (RuntimeException excecao) {
			LOG.warn("Avise-me não sincronizado com a Wishlist (carta {}, condição {}): {}", cartaId, condicao,
					excecao.getMessage());
		}
	}
}

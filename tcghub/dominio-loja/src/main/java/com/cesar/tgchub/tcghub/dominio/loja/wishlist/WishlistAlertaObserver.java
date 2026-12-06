package com.cesar.tgchub.tcghub.dominio.loja.wishlist;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoEventoObserver;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.spi.IWishlistAlertaObserver;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.spi.IWishlistRepositorio;

public class WishlistAlertaObserver implements IPedidoEventoObserver, IWishlistAlertaObserver {
	private final IWishlistRepositorio wishlistRepositorio;
	private final IProdutoLojaRepositorio produtoRepositorio;
	private final IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio;
	private final Clock relogio;

	public WishlistAlertaObserver(IWishlistRepositorio wishlistRepositorio, IProdutoLojaRepositorio produtoRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio) {
		this(wishlistRepositorio, produtoRepositorio, disponibilidadeRepositorio, Clock.systemUTC());
	}

	public WishlistAlertaObserver(IWishlistRepositorio wishlistRepositorio, IProdutoLojaRepositorio produtoRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio, Clock relogio) {
		this.wishlistRepositorio = Objects.requireNonNull(wishlistRepositorio,
				"O repositório de wishlist é obrigatório");
		this.produtoRepositorio = Objects.requireNonNull(produtoRepositorio, "O repositório de produtos é obrigatório");
		this.disponibilidadeRepositorio = Objects.requireNonNull(disponibilidadeRepositorio,
				"O repositório de disponibilidade é obrigatório");
		this.relogio = Objects.requireNonNull(relogio, "O relógio é obrigatório");
	}

	@Override
	public void aoCriarPedido(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
		// ReservaPresente já é criada atomicamente por PresenteServico.comprarPresente
	}

	@Override
	public void aoAprovarPagamento(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
		if (!wishlistRepositorio.existePorPedidoPresente(pedido)) {
			return;
		}
		var wishlist = wishlistRepositorio.buscarPorPedidoPresente(pedido);
		var atualizada = wishlist.efetivarReservaPresente(pedido, relogio.instant());
		if (!atualizada.equals(wishlist)) {
			wishlistRepositorio.alterar(atualizada);
		}
	}

	@Override
	public void aoCancelarOuExpirarPedido(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
		if (!wishlistRepositorio.existePorPedidoPresente(pedido)) {
			return;
		}
		var wishlist = wishlistRepositorio.buscarPorPedidoPresente(pedido);
		var atualizada = wishlist.liberarReservaPresente(pedido, relogio.instant());
		if (!atualizada.equals(wishlist)) {
			wishlistRepositorio.alterar(atualizada);
		}
	}

	@Override
	public void aoReembolsarPedido(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
		if (!wishlistRepositorio.existePorPedidoPresente(pedido)) {
			return;
		}
		var wishlist = wishlistRepositorio.buscarPorPedidoPresente(pedido);
		var atualizada = wishlist.liberarReservaPresente(pedido, relogio.instant());
		if (!atualizada.equals(wishlist)) {
			wishlistRepositorio.alterar(atualizada);
		}
	}

	@Override
	public void aoAlterarPrecoProduto(ProdutoIdentificador produtoId, BigDecimal novoPreco) {
		Objects.requireNonNull(produtoId, "O identificador do produto é obrigatório");
		Objects.requireNonNull(novoPreco, "O novo preço é obrigatório");
		if (!produtoRepositorio.existePorIdentificador(produtoId)) {
			return;
		}
		var produto = produtoRepositorio.buscarPorIdentificador(produtoId);
		if (!produto.pertenceCarta() || produto.getCondicao().isEmpty()) {
			return;
		}
		var carta = produto.getCarta().orElseThrow();
		var condicao = produto.getCondicao().orElseThrow();
		var agora = relogio.instant();
		for (var wishlist : wishlistRepositorio.listarTodas()) {
			var atualizada = wishlist;
			for (var item : wishlist.getItens()) {
				if (item.mesmaChave(carta, condicao)) {
					atualizada = avaliarItemNaWishlist(atualizada, item.getIdentificador(), produtoRepositorio,
							disponibilidadeRepositorio, true, false, agora);
				}
			}
			if (!atualizada.equals(wishlist)) {
				wishlistRepositorio.alterar(atualizada);
			}
		}
	}

	@Override
	public void aoAlterarDisponibilidadeProduto(ProdutoIdentificador produtoId, int estoqueDisponivel) {
		Objects.requireNonNull(produtoId, "O identificador do produto é obrigatório");
		if (!produtoRepositorio.existePorIdentificador(produtoId)) {
			return;
		}
		var produto = produtoRepositorio.buscarPorIdentificador(produtoId);
		if (!produto.pertenceCarta() || produto.getCondicao().isEmpty()) {
			return;
		}
		var carta = produto.getCarta().orElseThrow();
		var condicao = produto.getCondicao().orElseThrow();
		var agora = relogio.instant();
		for (var wishlist : wishlistRepositorio.listarTodas()) {
			var atualizada = wishlist;
			for (var item : wishlist.getItens()) {
				if (item.mesmaChave(carta, condicao)) {
					atualizada = avaliarItemNaWishlist(atualizada, item.getIdentificador(), produtoRepositorio,
							disponibilidadeRepositorio, true, true, agora);
				}
			}
			if (!atualizada.equals(wishlist)) {
				wishlistRepositorio.alterar(atualizada);
			}
		}
	}

	static Wishlist avaliarWishlistCompleta(Wishlist wishlist, IProdutoLojaRepositorio produtoRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio, Instant agora) {
		var atualizada = wishlist;
		for (var item : wishlist.getItens()) {
			atualizada = avaliarItemNaWishlist(atualizada, item.getIdentificador(), produtoRepositorio,
					disponibilidadeRepositorio, true, true, agora);
		}
		return atualizada;
	}

	static Wishlist avaliarItemNaWishlist(Wishlist wishlist, ItemWishlistIdentificador itemId,
			IProdutoLojaRepositorio produtoRepositorio, IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio,
			boolean avaliarPreco, boolean avaliarEstoque, Instant agora) {
		var item = wishlist.obterItem(itemId);
		var variantesDisponiveis = listarVariantesCompativeis(item, produtoRepositorio, disponibilidadeRepositorio);
		boolean disponivelAgora = !variantesDisponiveis.isEmpty();
		Optional<BigDecimal> menorPrecoOpt = variantesDisponiveis.stream()
				.map(ProdutoLoja::getPrecoAtual)
				.min(Comparator.naturalOrder());

		boolean novoEstoqueAtendido = item.isEstoqueCondicaoAtendida();
		Optional<NotificacaoWishlist> notifEstoque = Optional.empty();
		if (avaliarEstoque) {
			if (item.isAlertaEstoqueAtivo()) {
				if (!item.isEstoqueCondicaoAtendida() && disponivelAgora) {
					novoEstoqueAtendido = true;
					notifEstoque = Optional.of(new NotificacaoWishlist(NotificacaoWishlistIdentificador.novo(),
							TipoNotificacaoWishlist.ESTOQUE,
							"Carta %s (%s) voltou ao estoque disponível.".formatted(item.getCarta(),
									item.getCondicaoDesejada()),
							agora, Optional.empty()));
				} else if (item.isEstoqueCondicaoAtendida() && !disponivelAgora) {
					novoEstoqueAtendido = false;
				}
			} else {
				novoEstoqueAtendido = false;
			}
		}

		boolean novoPrecoAtendido = item.isPrecoCondicaoAtendida();
		Optional<NotificacaoWishlist> notifPreco = Optional.empty();
		if (avaliarPreco) {
			boolean condicaoPrecoAgora = item.getPrecoAlvo().isPresent() && menorPrecoOpt.isPresent()
					&& menorPrecoOpt.get().compareTo(item.getPrecoAlvo().get()) <= 0;
			if (item.isAlertaPrecoAtivo()) {
				if (!item.isPrecoCondicaoAtendida() && condicaoPrecoAgora) {
					novoPrecoAtendido = true;
					var menorPreco = menorPrecoOpt.orElseThrow();
					var meta = item.getPrecoAlvo().orElseThrow();
					notifPreco = Optional.of(new NotificacaoWishlist(NotificacaoWishlistIdentificador.novo(),
							TipoNotificacaoWishlist.PRECO,
							"Carta %s (%s) atingiu o menor preço compatível de R$ %s (meta R$ %s).".formatted(
									item.getCarta(), item.getCondicaoDesejada(), menorPreco.toPlainString(),
									meta.toPlainString()),
							agora, Optional.empty()));
				} else if (item.isPrecoCondicaoAtendida() && !condicaoPrecoAgora) {
					novoPrecoAtendido = false;
				}
			} else {
				novoPrecoAtendido = false;
			}
		}

		var atualizada = wishlist;
		if (notifEstoque.isPresent()) {
			atualizada = atualizada.atualizarEstadoMonitoramento(itemId, notifEstoque, item.isPrecoCondicaoAtendida(),
					novoEstoqueAtendido, agora);
		}
		return atualizada.atualizarEstadoMonitoramento(itemId, notifPreco, novoPrecoAtendido, novoEstoqueAtendido,
				agora);
	}

	static List<ProdutoLoja> listarVariantesCompativeis(ItemWishlist item, IProdutoLojaRepositorio produtoRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio) {
		return produtoRepositorio.listarPorCarta(item.getCarta()).stream()
				.filter(ProdutoLoja::isAtivo)
				.filter(ProdutoLoja::pertenceCarta)
				.filter(p -> item.correspondeCondicao(p.getCondicao()))
				.filter(p -> {
					var idOpt = p.getIdentificador();
					if (idOpt.isEmpty()) {
						return false;
					}
					var id = idOpt.get();
					return disponibilidadeRepositorio.existePorProduto(id)
							&& disponibilidadeRepositorio.buscarPorProduto(id).quantidadeDisponivel() > 0;
				})
				.sorted(Comparator.comparing(ProdutoLoja::getPrecoAtual)
						.thenComparing(p -> p.getIdentificador().map(Object::toString).orElse("")))
				.toList();
	}
}

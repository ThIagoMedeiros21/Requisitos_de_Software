package com.cesar.tgchub.tcghub.aplicacao.loja.wishlist;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.aplicacao.loja.wishlist.spi.IWishlistAplicacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.IColecaoPessoalRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.spi.IEnderecoClienteRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.ItemWishlist;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.ItemWishlistIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.NotificacaoWishlistIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.Wishlist;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.WishlistAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.WishlistIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.WishlistServico;

import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

public final class WishlistAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<WishlistIdentificador, Wishlist, WishlistAutorizacoes, WishlistResumoProjecao, WishlistConsulta> {
	private final WishlistServico wishlistServico;
	private final IProdutoLojaRepositorio produtoRepositorio;
	private final IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio;
	private final IEnderecoClienteRepositorio enderecoRepositorio;
	private final IColecaoPessoalRepositorio colecaoRepositorio;
	private final ISegurancaServico segurancaServico;

	public WishlistAplicacaoServico(IWishlistAplicacaoRepositorio aplicacaoRepositorio, WishlistServico wishlistServico,
			IProdutoLojaRepositorio produtoRepositorio, IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio,
			IEnderecoClienteRepositorio enderecoRepositorio, IColecaoPessoalRepositorio colecaoRepositorio,
			ISegurancaServico segurancaServico) {
		super(aplicacaoRepositorio, wishlistServico);
		this.wishlistServico = Objects.requireNonNull(wishlistServico, "O serviço de wishlist é obrigatório");
		this.produtoRepositorio = Objects.requireNonNull(produtoRepositorio, "O repositório de produtos é obrigatório");
		this.disponibilidadeRepositorio = Objects.requireNonNull(disponibilidadeRepositorio,
				"O repositório de disponibilidade é obrigatório");
		this.enderecoRepositorio = Objects.requireNonNull(enderecoRepositorio,
				"O repositório de endereços é obrigatório");
		this.colecaoRepositorio = Objects.requireNonNull(colecaoRepositorio,
				"O repositório de coleção pessoal é obrigatório");
		this.segurancaServico = Objects.requireNonNull(segurancaServico, "O serviço de segurança é obrigatório");
	}

	public WishlistResumoProjecao consultarVisaoProprietario() {
		var usuario = usuarioAutenticado();
		var wishlist = wishlistServico.consultarOuCriar(usuario);
		return enriquecerVisaoProprietario(wishlist);
	}

	public WishlistResumoProjecao consultarVisaoPublica(String tokenPublico) {
		Objects.requireNonNull(tokenPublico, "O token público é obrigatório");
		var wishlist = wishlistServico.consultarPorToken(tokenPublico);
		return enriquecerVisaoPublica(wishlist);
	}

	public WishlistResumoProjecao incluirItem(CartaIdentificador carta, String condicaoDesejada, int quantidadeDesejada,
			Optional<BigDecimal> precoAlvo, boolean alertaPrecoAtivo, boolean alertaEstoqueAtivo) {
		var usuario = usuarioAutenticado();
		var atualizada = wishlistServico.adicionarItem(usuario, carta, condicaoDesejada, quantidadeDesejada, precoAlvo,
				alertaPrecoAtivo, alertaEstoqueAtivo);
		return enriquecerVisaoProprietario(atualizada);
	}

	public WishlistResumoProjecao editarItem(ItemWishlistIdentificador itemId, int quantidadeDesejada,
			Optional<BigDecimal> precoAlvo, boolean alertaPrecoAtivo, boolean alertaEstoqueAtivo) {
		var usuario = usuarioAutenticado();
		var atualizada = wishlistServico.editarItem(usuario, itemId, quantidadeDesejada, precoAlvo, alertaPrecoAtivo,
				alertaEstoqueAtivo);
		return enriquecerVisaoProprietario(atualizada);
	}

	public WishlistResumoProjecao removerItem(ItemWishlistIdentificador itemId) {
		var usuario = usuarioAutenticado();
		var atualizada = wishlistServico.removerItem(usuario, itemId);
		return enriquecerVisaoProprietario(atualizada);
	}

	public WishlistResumoProjecao habilitarCompartilhamento() {
		var atualizada = wishlistServico.habilitarCompartilhamento(usuarioAutenticado());
		return enriquecerVisaoProprietario(atualizada);
	}

	public WishlistResumoProjecao rotacionarToken() {
		var atualizada = wishlistServico.rotacionarToken(usuarioAutenticado());
		return enriquecerVisaoProprietario(atualizada);
	}

	public WishlistResumoProjecao desabilitarCompartilhamento() {
		var atualizada = wishlistServico.desabilitarCompartilhamento(usuarioAutenticado());
		return enriquecerVisaoProprietario(atualizada);
	}

	public WishlistResumoProjecao verificarAlertas() {
		var atualizada = wishlistServico.verificarAlertasUsuario(usuarioAutenticado());
		return enriquecerVisaoProprietario(atualizada);
	}

	public WishlistResumoProjecao marcarNotificacaoComoLida(NotificacaoWishlistIdentificador notificacaoId) {
		var atualizada = wishlistServico.marcarNotificacaoComoLida(usuarioAutenticado(), notificacaoId);
		return enriquecerVisaoProprietario(atualizada);
	}

	public WishlistResumoProjecao enriquecerVisaoProprietario(Wishlist wishlist) {
		Objects.requireNonNull(wishlist, "A wishlist é obrigatória");
		return enriquecer(wishlist, true);
	}

	public WishlistResumoProjecao enriquecerVisaoPublica(Wishlist wishlist) {
		Objects.requireNonNull(wishlist, "A wishlist é obrigatória");
		return enriquecer(wishlist, false);
	}

	private WishlistResumoProjecao enriquecer(Wishlist wishlist, boolean visaoProprietario) {
		boolean possuiEndereco = !enderecoRepositorio.listarPorUsuario(wishlist.getUsuario()).isEmpty();
		Optional<ColecaoPessoal> colecaoOpt = visaoProprietario && colecaoRepositorio.existePorUsuario(wishlist.getUsuario())
				? Optional.of(colecaoRepositorio.buscarPorUsuario(wishlist.getUsuario()))
				: Optional.empty();

		var itensEnriquecidos = new ArrayList<ItemWishlistEnriquecidoProjecao>(wishlist.getItens().size());
		int totalAlertasAtivos = 0;
		int totalNotificacoesNaoLidas = 0;

		for (var item : wishlist.getItens()) {
			if (visaoProprietario) {
				if (item.isAlertaPrecoAtivo() || item.isAlertaEstoqueAtivo()) {
					totalAlertasAtivos++;
				}
				totalNotificacoesNaoLidas += (int) item.getNotificacoes().stream()
						.filter(n -> !n.isLida())
						.count();
			}
			itensEnriquecidos.add(enriquecerItem(item, colecaoOpt, visaoProprietario));
		}

		return new WishlistResumoProjecao(wishlist.getIdentificador().map(Object::toString).orElse(null),
				wishlist.getUsuario().toString(), wishlist.isPublica(), wishlist.getTokenPublico().orElse(null),
				possuiEndereco, itensEnriquecidos.size(), totalAlertasAtivos, totalNotificacoesNaoLidas,
				itensEnriquecidos);
	}

	private ItemWishlistEnriquecidoProjecao enriquecerItem(ItemWishlist item, Optional<ColecaoPessoal> colecaoOpt,
			boolean visaoProprietario) {
		var variantes = listarVariantesCompativeis(item);
		boolean disponivel = !variantes.isEmpty();
		BigDecimal menorPreco = disponivel ? variantes.get(0).getPrecoAtual() : null;
		String produtoSugerido = disponivel ? variantes.get(0).getProdutoId() : null;

		int quantidadePossuida = 0;
		String avisoPosse = null;
		if (visaoProprietario && colecaoOpt.isPresent()) {
			quantidadePossuida = colecaoOpt.get().contarExemplares(item.getCarta());
			if (quantidadePossuida > 0) {
				avisoPosse = "Você já possui %d %s desta carta na sua coleção pessoal".formatted(quantidadePossuida,
						quantidadePossuida == 1 ? "exemplar" : "exemplares");
			}
		}

		List<WishlistNotificacaoProjecao> notificacoes = visaoProprietario
				? item.getNotificacoes().stream()
						.map(n -> new WishlistNotificacaoProjecao(n.getIdentificador().toString(), n.getTipo(),
								n.getMensagem(), n.getCriadoEm(), n.getLidaEm().orElse(null)))
						.toList()
				: List.of();

		return new ItemWishlistEnriquecidoProjecao(item.getIdentificador().toString(), item.getCarta().toString(),
				item.getCondicaoDesejada(), item.getQuantidadeDesejada(), item.quantidadeReservada(),
				item.quantidadeAdquirida(), item.quantidadeRestante(),
				visaoProprietario ? item.getPrecoAlvo().orElse(null) : null,
				visaoProprietario && item.isAlertaPrecoAtivo(), visaoProprietario && item.isAlertaEstoqueAtivo(),
				visaoProprietario && item.isPrecoCondicaoAtendida(),
				visaoProprietario && item.isEstoqueCondicaoAtendida(), disponivel, menorPreco, variantes.size(),
				produtoSugerido, quantidadePossuida, avisoPosse, variantes, notificacoes, item.getCriadoEm(),
				item.getAtualizadoEm());
	}

	private List<VarianteCompativelProjecao> listarVariantesCompativeis(ItemWishlist item) {
		var lista = new ArrayList<VarianteCompativelProjecao>();
		for (var produto : produtoRepositorio.listarPorCarta(item.getCarta())) {
			if (!produto.isAtivo() || !produto.pertenceCarta() || !item.correspondeCondicao(produto.getCondicao())) {
				continue;
			}
			var pidOpt = produto.getIdentificador();
			if (pidOpt.isEmpty()) {
				continue;
			}
			var pid = pidOpt.get();
			if (!disponibilidadeRepositorio.existePorProduto(pid)) {
				continue;
			}
			int disponivel = disponibilidadeRepositorio.buscarPorProduto(pid).quantidadeDisponivel();
			if (disponivel <= 0) {
				continue;
			}
			lista.add(new VarianteCompativelProjecao(pid.toString(), produto.getNome(),
					produto.getCondicao().orElse(item.getCondicaoDesejada()), produto.getPrecoAtual(), disponivel));
		}
		lista.sort(Comparator.comparing(VarianteCompativelProjecao::getPrecoAtual)
				.thenComparing(VarianteCompativelProjecao::getProdutoId));
		return List.copyOf(lista);
	}

	private UsuarioIdentificador usuarioAutenticado() {
		return new UsuarioIdentificador(segurancaServico.getUsuario());
	}
}

package com.cesar.tgchub.tcghub.dominio.loja.wishlist;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.IColecaoPessoalRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.spi.IWishlistRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public final class WishlistServico
		extends AgregadoServicoAbstrato<WishlistIdentificador, Wishlist, WishlistAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe wishlist com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma wishlist com o identificador %s";
	public static final String USUARIO_PROPRIO_OBRIGATORIO = "Apenas o proprietário pode gerenciar ou acessar sua wishlist privada";

	private static final SecureRandom GERADOR_ALEATORIO = new SecureRandom();

	private final IWishlistRepositorio wishlistRepositorio;
	private final IProdutoLojaRepositorio produtoRepositorio;
	private final IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio;
	private final IColecaoPessoalRepositorio colecaoPessoalRepositorio;
	private final Clock relogio;
	private final Supplier<String> geradorToken;

	public WishlistServico(ISegurancaServico segurancaServico, IWishlistRepositorio wishlistRepositorio,
			IProdutoLojaRepositorio produtoRepositorio, IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio,
			IColecaoPessoalRepositorio colecaoPessoalRepositorio, Clock relogio) {
		this(segurancaServico, wishlistRepositorio, produtoRepositorio, disponibilidadeRepositorio,
				colecaoPessoalRepositorio, relogio, WishlistServico::gerarTokenSeguro);
	}

	private WishlistServico(ISegurancaServico segurancaServico, IWishlistRepositorio wishlistRepositorio,
			IProdutoLojaRepositorio produtoRepositorio, IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio,
			IColecaoPessoalRepositorio colecaoPessoalRepositorio, Clock relogio, Supplier<String> geradorToken) {
		super(segurancaServico, wishlistRepositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.wishlistRepositorio = Objects.requireNonNull(wishlistRepositorio,
				"O repositório de wishlist é obrigatório");
		this.produtoRepositorio = Objects.requireNonNull(produtoRepositorio, "O repositório de produtos é obrigatório");
		this.disponibilidadeRepositorio = Objects.requireNonNull(disponibilidadeRepositorio,
				"O repositório de disponibilidade é obrigatório");
		this.colecaoPessoalRepositorio = Objects.requireNonNull(colecaoPessoalRepositorio,
				"O repositório de coleção pessoal é obrigatório");
		this.relogio = Objects.requireNonNull(relogio, "O relógio é obrigatório");
		this.geradorToken = Objects.requireNonNull(geradorToken, "O gerador de token é obrigatório");
	}

	static WishlistServico comGeradorToken(ISegurancaServico segurancaServico, IWishlistRepositorio wishlistRepositorio,
			IProdutoLojaRepositorio produtoRepositorio, IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio,
			IColecaoPessoalRepositorio colecaoPessoalRepositorio, Clock relogio, Supplier<String> geradorToken) {
		return new WishlistServico(segurancaServico, wishlistRepositorio, produtoRepositorio, disponibilidadeRepositorio,
				colecaoPessoalRepositorio, relogio, geradorToken);
	}

	@Override
	public WishlistAutorizacoes criarAutorizacoes(Optional<WishlistIdentificador> identificador) {
		Objects.requireNonNull(identificador, "O identificador opcional não pode ser nulo");
		var ehAdmin = getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		var ehUsuario = getSegurancaServico().possuiAutorizacao(Autorizacao.USUARIO.name());
		var possuiPapel = ehAdmin || ehUsuario;
		if (identificador.isEmpty() || !wishlistRepositorio.existePorIdentificador(identificador.get())) {
			return new WishlistAutorizacoes(possuiPapel, possuiPapel, possuiPapel, possuiPapel);
		}
		var wishlist = wishlistRepositorio.buscarPorIdentificador(identificador.get());
		var ehProprietario = possuiPapel
				&& (ehAdmin || getSegurancaServico().getUsuario().equals(wishlist.getUsuario().toString()));
		var podeBuscar = ehProprietario || wishlist.isPublica();
		return new WishlistAutorizacoes(possuiPapel, podeBuscar, ehProprietario, ehProprietario);
	}

	public Wishlist consultarOuCriar(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), WishlistAutorizacoes::getBuscar);
		return obterOuCriarInterno(usuario);
	}

	public Wishlist consultarPorToken(String tokenPublico) {
		Objects.requireNonNull(tokenPublico, "O token público é obrigatório");
		var tokenLimpo = tokenPublico.trim();
		Validate.notBlank(tokenLimpo, "O token público é obrigatório");
		if (!wishlistRepositorio.existePorToken(tokenLimpo)) {
			throw new AgregadoInexistenteExcecao("Wishlist pública não encontrada ou compartilhamento revogado");
		}
		var wishlist = wishlistRepositorio.buscarPorToken(tokenLimpo);
		if (!wishlist.isPublica()) {
			throw new AgregadoInexistenteExcecao("Wishlist pública não encontrada ou compartilhamento revogado");
		}
		return wishlist;
	}

	public Wishlist adicionarItem(UsuarioIdentificador usuario, CartaIdentificador carta, String condicaoDesejada,
			int quantidadeDesejada, Optional<BigDecimal> precoAlvo, boolean alertaPrecoAtivo,
			boolean alertaEstoqueAtivo) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(carta, "A carta é obrigatória");
		Objects.requireNonNull(condicaoDesejada, "A condição desejada é obrigatória");
		Objects.requireNonNull(precoAlvo, "O preço-alvo opcional não pode ser nulo");
		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), WishlistAutorizacoes::getAlterar);

		var wishlist = obterOuCriarInterno(usuario);
		var atualizada = wishlist.adicionarItem(carta, condicaoDesejada, quantidadeDesejada, precoAlvo, alertaPrecoAtivo,
				alertaEstoqueAtivo, relogio.instant());
		wishlistRepositorio.alterar(atualizada);
		return atualizada;
	}

	public Wishlist editarItem(UsuarioIdentificador usuario, ItemWishlistIdentificador itemId, int quantidadeDesejada,
			Optional<BigDecimal> precoAlvo, boolean alertaPrecoAtivo, boolean alertaEstoqueAtivo) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(itemId, "O identificador do item é obrigatório");
		Objects.requireNonNull(precoAlvo, "O preço-alvo opcional não pode ser nulo");
		exigirProprietario(usuario);

		var wishlist = obterOuCriarInterno(usuario);
		validarAutorizacao(wishlist.getIdentificador(), WishlistAutorizacoes::getAlterar);
		var atualizada = wishlist.editarItem(itemId, quantidadeDesejada, precoAlvo, alertaPrecoAtivo,
				alertaEstoqueAtivo, relogio.instant());
		wishlistRepositorio.alterar(atualizada);
		return atualizada;
	}

	public Wishlist removerItem(UsuarioIdentificador usuario, ItemWishlistIdentificador itemId) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(itemId, "O identificador do item é obrigatório");
		exigirProprietario(usuario);

		var wishlist = obterOuCriarInterno(usuario);
		validarAutorizacao(wishlist.getIdentificador(), WishlistAutorizacoes::getExcluir);
		var atualizada = wishlist.removerItem(itemId, relogio.instant());
		wishlistRepositorio.alterar(atualizada);
		return atualizada;
	}

	public Wishlist habilitarCompartilhamento(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), WishlistAutorizacoes::getAlterar);

		var wishlist = obterOuCriarInterno(usuario);
		if (wishlist.isPublica() && wishlist.getTokenPublico().isPresent()) {
			return wishlist;
		}
		var atualizada = wishlist.habilitarCompartilhamento(gerarTokenUnico(), relogio.instant());
		wishlistRepositorio.alterar(atualizada);
		return atualizada;
	}

	public Wishlist rotacionarToken(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), WishlistAutorizacoes::getAlterar);

		var wishlist = obterOuCriarInterno(usuario);
		var atualizada = wishlist.rotacionarToken(gerarTokenUnico(), relogio.instant());
		wishlistRepositorio.alterar(atualizada);
		return atualizada;
	}

	public Wishlist desabilitarCompartilhamento(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), WishlistAutorizacoes::getAlterar);

		var wishlist = obterOuCriarInterno(usuario);
		var atualizada = wishlist.desabilitarCompartilhamento(relogio.instant());
		if (!atualizada.equals(wishlist)) {
			wishlistRepositorio.alterar(atualizada);
		}
		return atualizada;
	}

	public Wishlist marcarNotificacaoComoLida(UsuarioIdentificador usuario,
			NotificacaoWishlistIdentificador notificacaoId) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(notificacaoId, "O identificador da notificação é obrigatório");
		exigirProprietario(usuario);

		var wishlist = obterOuCriarInterno(usuario);
		validarAutorizacao(wishlist.getIdentificador(), WishlistAutorizacoes::getAlterar);
		var atualizada = wishlist.marcarNotificacaoComoLida(notificacaoId, relogio.instant());
		if (!atualizada.equals(wishlist)) {
			wishlistRepositorio.alterar(atualizada);
		}
		return atualizada;
	}

	public int consultarQuantidadePossuida(UsuarioIdentificador usuario, CartaIdentificador carta) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(carta, "A carta é obrigatória");
		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), WishlistAutorizacoes::getBuscar);
		if (!colecaoPessoalRepositorio.existePorUsuario(usuario)) {
			return 0;
		}
		return colecaoPessoalRepositorio.buscarPorUsuario(usuario).contarExemplares(carta);
	}

	public List<ProdutoLoja> listarVariantesCompativeisDisponiveis(CartaIdentificador carta, String condicaoDesejada) {
		Objects.requireNonNull(carta, "A carta é obrigatória");
		Objects.requireNonNull(condicaoDesejada, "A condição desejada é obrigatória");
		var chaveDesejada = ItemWishlist.normalizarChaveCondicao(condicaoDesejada);
		return produtoRepositorio.listarPorCarta(carta).stream()
				.filter(ProdutoLoja::isAtivo)
				.filter(ProdutoLoja::pertenceCarta)
				.filter(p -> p.getCondicao().map(ItemWishlist::normalizarChaveCondicao).map(chaveDesejada::equals)
						.orElse(false))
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

	public Wishlist verificarAlertasUsuario(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), WishlistAutorizacoes::getAlterar);

		var wishlist = obterOuCriarInterno(usuario);
		var atualizada = WishlistAlertaObserver.avaliarWishlistCompleta(wishlist, produtoRepositorio,
				disponibilidadeRepositorio, relogio.instant());
		if (!atualizada.equals(wishlist)) {
			wishlistRepositorio.alterar(atualizada);
		}
		return atualizada;
	}

	public void verificarAlertas() {
		var ehAdmin = getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		var agora = relogio.instant();
		if (ehAdmin) {
			for (var wishlist : wishlistRepositorio.listarTodas()) {
				var atualizada = WishlistAlertaObserver.avaliarWishlistCompleta(wishlist, produtoRepositorio,
						disponibilidadeRepositorio, agora);
				if (!atualizada.equals(wishlist)) {
					wishlistRepositorio.alterar(atualizada);
				}
			}
			return;
		}
		validarAutorizacao(Optional.empty(), WishlistAutorizacoes::getAlterar);
		var usuario = new UsuarioIdentificador(getSegurancaServico().getUsuario());
		if (!wishlistRepositorio.existePorUsuario(usuario)) {
			return;
		}
		var wishlist = wishlistRepositorio.buscarPorUsuario(usuario);
		var atualizada = WishlistAlertaObserver.avaliarWishlistCompleta(wishlist, produtoRepositorio,
				disponibilidadeRepositorio, agora);
		if (!atualizada.equals(wishlist)) {
			wishlistRepositorio.alterar(atualizada);
		}
	}

	public void verificarAlertaPreco(ItemWishlistIdentificador itemId) {
		avaliarItemIndividual(itemId, true, false);
	}

	public void verificarAlertaEstoque(ItemWishlistIdentificador itemId) {
		avaliarItemIndividual(itemId, false, true);
	}

	private void avaliarItemIndividual(ItemWishlistIdentificador itemId, boolean avaliarPreco,
			boolean avaliarEstoque) {
		Objects.requireNonNull(itemId, "O identificador do item é obrigatório");
		for (var wishlist : wishlistRepositorio.listarTodas()) {
			if (wishlist.buscarItemPorId(itemId).isPresent()) {
				exigirProprietario(wishlist.getUsuario());
				validarAutorizacao(wishlist.getIdentificador(), WishlistAutorizacoes::getAlterar);
				var atualizada = WishlistAlertaObserver.avaliarItemNaWishlist(wishlist, itemId, produtoRepositorio,
						disponibilidadeRepositorio, avaliarPreco, avaliarEstoque, relogio.instant());
				if (!atualizada.equals(wishlist)) {
					wishlistRepositorio.alterar(atualizada);
				}
				return;
			}
		}
		throw new AgregadoInexistenteExcecao("Item não encontrado em nenhuma wishlist: " + itemId);
	}

	private Wishlist obterOuCriarInterno(UsuarioIdentificador usuario) {
		if (wishlistRepositorio.existePorUsuario(usuario)) {
			return wishlistRepositorio.buscarPorUsuario(usuario);
		}
		var nova = Wishlist.nova(usuario, relogio.instant());
		return wishlistRepositorio.incluir(nova);
	}

	private String gerarTokenUnico() {
		for (int tentativa = 0; tentativa < 10; tentativa++) {
			var candidato = geradorToken.get();
			if (!wishlistRepositorio.existePorToken(candidato)) {
				return candidato;
			}
		}
		return gerarTokenSeguro();
	}

	private static String gerarTokenSeguro() {
		byte[] bytes = new byte[24];
		GERADOR_ALEATORIO.nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	private void exigirProprietario(UsuarioIdentificador usuario) {
		if (!getSegurancaServico().getUsuario().equals(usuario.toString())
				&& !getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())) {
			throw new NaoAutorizadoExcecao(USUARIO_PROPRIO_OBRIGATORIO);
		}
	}
}

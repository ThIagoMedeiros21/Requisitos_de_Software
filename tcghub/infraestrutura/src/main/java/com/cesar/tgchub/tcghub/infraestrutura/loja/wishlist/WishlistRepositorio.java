package com.cesar.tgchub.tcghub.infraestrutura.loja.wishlist;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.jspecify.annotations.Nullable;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.ItemWishlist;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.ItemWishlistIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.NotificacaoWishlist;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.NotificacaoWishlistIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.ReservaPresente;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.Wishlist;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.WishlistIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.WishlistServico;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.spi.IWishlistRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class WishlistRepositorio
		extends AgregadoRepositorioAbstrato<WishlistIdentificador, Wishlist, Long, WishlistJpa>
		implements IWishlistRepositorio {
	private final IWishlistRepositorioJpa repositorioJpa;
	private final @Nullable TransactionTemplate transactionTemplate;

	public WishlistRepositorio(IWishlistRepositorioJpa repositorioJpa) {
		super(repositorioJpa, WishlistServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transactionTemplate = null;
	}

	public WishlistRepositorio(IWishlistRepositorioJpa repositorioJpa, PlatformTransactionManager transactionManager) {
		super(repositorioJpa, WishlistServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transactionTemplate = new TransactionTemplate(Objects.requireNonNull(transactionManager));
	}

	@Override
	public Wishlist incluir(Wishlist agregado) {
		Objects.requireNonNull(agregado);
		if (transactionTemplate != null) {
			return Objects.requireNonNull(transactionTemplate.execute(status -> incluirInterno(agregado)));
		}
		return incluirInterno(agregado);
	}

	@Override
	public void alterar(Wishlist agregado) {
		Objects.requireNonNull(agregado);
		if (transactionTemplate != null) {
			transactionTemplate.executeWithoutResult(status -> super.alterar(agregado));
			return;
		}
		super.alterar(agregado);
	}

	@Override
	public void excluir(WishlistIdentificador identificador) {
		Objects.requireNonNull(identificador);
		if (transactionTemplate != null) {
			transactionTemplate.executeWithoutResult(status -> super.excluir(identificador));
			return;
		}
		super.excluir(identificador);
	}

	@Override
	public boolean existePorIdentificador(WishlistIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return repositorioJpa.existsByCodigo(identificador.toString());
	}

	@Override
	public Wishlist buscarPorIdentificador(WishlistIdentificador identificador) {
		Objects.requireNonNull(identificador);
		if (transactionTemplate != null) {
			return Objects.requireNonNull(transactionTemplate.execute(status -> buscarInterno(identificador)));
		}
		return buscarInterno(identificador);
	}

	@Override
	public boolean existePorUsuario(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario);
		return repositorioJpa.existsByUsuario(usuario.toString());
	}

	@Override
	public Wishlist buscarPorUsuario(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario);
		if (transactionTemplate != null) {
			return Objects.requireNonNull(transactionTemplate.execute(status -> buscarPorUsuarioInterno(usuario)));
		}
		return buscarPorUsuarioInterno(usuario);
	}

	@Override
	public boolean existePorToken(String tokenPublico) {
		Objects.requireNonNull(tokenPublico);
		return repositorioJpa.existsByTokenPublico(tokenPublico);
	}

	@Override
	public Wishlist buscarPorToken(String tokenPublico) {
		Objects.requireNonNull(tokenPublico);
		if (transactionTemplate != null) {
			return Objects.requireNonNull(transactionTemplate.execute(status -> buscarPorTokenInterno(tokenPublico)));
		}
		return buscarPorTokenInterno(tokenPublico);
	}

	@Override
	public List<Wishlist> listarTodas() {
		if (transactionTemplate != null) {
			return Objects.requireNonNull(transactionTemplate.execute(status -> listarTodasInterno()));
		}
		return listarTodasInterno();
	}

	@Override
	public boolean existePorPedidoPresente(PedidoIdentificador pedidoId) {
		Objects.requireNonNull(pedidoId);
		return repositorioJpa.existsByPedidoPresente(pedidoId.toString());
	}

	@Override
	public Wishlist buscarPorPedidoPresente(PedidoIdentificador pedidoId) {
		Objects.requireNonNull(pedidoId);
		if (transactionTemplate != null) {
			return Objects
					.requireNonNull(transactionTemplate.execute(status -> buscarPorPedidoPresenteInterno(pedidoId)));
		}
		return buscarPorPedidoPresenteInterno(pedidoId);
	}

	private Wishlist incluirInterno(Wishlist agregado) {
		if (agregado.getIdentificador().isPresent()) {
			var salvo = repositorioJpa.saveAndFlush(paraJpa(agregado));
			return paraAgregado(salvo);
		}
		var codigoTemporario = "TMP-" + UUID.randomUUID();
		var entidade = construirNovoJpa(agregado, codigoTemporario);
		var salvo = repositorioJpa.saveAndFlush(entidade);
		long base = 1000L + Objects.requireNonNull(salvo.getIdentificador());
		var codigo = "WIS-" + base;
		while (repositorioJpa.existsByCodigo(codigo)) {
			base++;
			codigo = "WIS-" + base;
		}
		salvo.atualizarCodigo(codigo);
		return paraAgregado(repositorioJpa.saveAndFlush(salvo));
	}

	private Wishlist buscarInterno(WishlistIdentificador identificador) {
		return repositorioJpa.findByCodigo(identificador.toString()).map(this::paraAgregado)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						WishlistServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	private Wishlist buscarPorUsuarioInterno(UsuarioIdentificador usuario) {
		return repositorioJpa.findByUsuario(usuario.toString()).map(this::paraAgregado)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						"Não existe wishlist para o usuário %s".formatted(usuario)));
	}

	private Wishlist buscarPorTokenInterno(String tokenPublico) {
		return repositorioJpa.findByTokenPublico(tokenPublico).map(this::paraAgregado)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						"Wishlist pública não encontrada ou compartilhamento revogado"));
	}

	private List<Wishlist> listarTodasInterno() {
		return repositorioJpa.findAll().stream()
				.map(this::paraAgregado)
				.toList();
	}

	private Wishlist buscarPorPedidoPresenteInterno(PedidoIdentificador pedidoId) {
		return repositorioJpa.findByPedidoPresente(pedidoId.toString()).map(this::paraAgregado)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						"Não existe wishlist vinculada ao pedido de presente %s".formatted(pedidoId)));
	}

	@Override
	protected WishlistJpa paraJpa(Wishlist agregado) {
		Objects.requireNonNull(agregado);

		var codigo = agregado.getIdentificador().map(Object::toString).orElse(null);
		if (codigo != null && repositorioJpa.existsByCodigo(codigo)) {
			var existente = repositorioJpa.findByCodigo(codigo).orElseThrow(
					() -> new AgregadoInexistenteExcecao(
							WishlistServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(codigo)));
			for (var itemJpa : existente.getItens()) {
				itemJpa.getReservas().clear();
				itemJpa.getNotificacoes().clear();
			}
			existente.getItens().clear();
			repositorioJpa.flush();
			existente.atualizarDados(agregado);
			return existente;
		}

		var codigoFinal = Objects.requireNonNullElseGet(codigo, () -> "TMP-" + UUID.randomUUID());
		return construirNovoJpa(agregado, codigoFinal);
	}

	private WishlistJpa construirNovoJpa(Wishlist agregado, String codigo) {
		var entidade = new WishlistJpa(null, codigo, agregado.getUsuario().toString(), agregado.isPublica(),
				agregado.getTokenPublico().orElse(null), agregado.getCriadoEm(), agregado.getAtualizadoEm());
		entidade.substituirFilhos(agregado.getItens());
		return entidade;
	}

	@Override
	protected Wishlist paraAgregado(WishlistJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var identificador = new WishlistIdentificador(agregadoJpa.getCodigo());
		var usuario = new UsuarioIdentificador(agregadoJpa.getUsuario());
		var tokenPublico = Optional.ofNullable(agregadoJpa.getTokenPublico());

		var itens = agregadoJpa.getItens().stream()
				.map(WishlistRepositorio::paraItemDominio)
				.toList();

		return new Wishlist(Optional.of(identificador), usuario, agregadoJpa.isPublica(), tokenPublico, itens,
				agregadoJpa.getCriadoEm(), agregadoJpa.getAtualizadoEm());
	}

	private static ItemWishlist paraItemDominio(ItemWishlistJpa itemJpa) {
		var reservas = itemJpa.getReservas().stream()
				.map(r -> new ReservaPresente(new PedidoIdentificador(r.getPedido()),
						new ProdutoIdentificador(r.getProduto()), r.getQuantidade(), r.getStatus(), r.getCriadoEm(),
						r.getAtualizadoEm()))
				.toList();
		var notificacoes = itemJpa.getNotificacoes().stream()
				.map(n -> new NotificacaoWishlist(new NotificacaoWishlistIdentificador(n.getCodigo()), n.getTipo(),
						n.getMensagem(), n.getCriadoEm(), Optional.ofNullable(n.getLidaEm())))
				.toList();
		return new ItemWishlist(new ItemWishlistIdentificador(itemJpa.getCodigo()),
				new CartaIdentificador(itemJpa.getCarta()), itemJpa.getCondicaoDesejada(),
				itemJpa.getQuantidadeDesejada(), Optional.ofNullable(itemJpa.getPrecoAlvo()),
				itemJpa.isAlertaPrecoAtivo(), itemJpa.isAlertaEstoqueAtivo(), itemJpa.isPrecoCondicaoAtendida(),
				itemJpa.isEstoqueCondicaoAtendida(), reservas, notificacoes, itemJpa.getCriadoEm(),
				itemJpa.getAtualizadoEm());
	}

	@Override
	protected Long paraIdentificadorJpa(WishlistIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return repositorioJpa.findByCodigo(identificador.toString())
				.map(WishlistJpa::getIdentificador)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						WishlistServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}
}

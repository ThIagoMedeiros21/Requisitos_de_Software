package com.cesar.tgchub.tcghub.dominio.loja.wishlist;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class Wishlist implements IAgregado<WishlistIdentificador> {
	public static final int TAMANHO_TOKEN_PUBLICO = 120;

	private final Optional<WishlistIdentificador> identificador;
	private final UsuarioIdentificador usuario;
	private final boolean publica;
	private final Optional<String> tokenPublico;
	private final List<ItemWishlist> itens;
	private final Instant criadoEm;
	private final Instant atualizadoEm;

	public Wishlist(Optional<WishlistIdentificador> identificador, UsuarioIdentificador usuario, boolean publica,
			Optional<String> tokenPublico, List<ItemWishlist> itens, Instant criadoEm, Instant atualizadoEm) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador opcional não pode ser nulo");
		this.usuario = Objects.requireNonNull(usuario, "O usuário proprietário da wishlist é obrigatório");
		this.publica = publica;
		this.tokenPublico = validarToken(publica, tokenPublico);
		Objects.requireNonNull(itens, "A lista de itens da wishlist não pode ser nula");
		validarUnicidadeItens(itens);
		this.itens = List.copyOf(itens);
		this.criadoEm = Objects.requireNonNull(criadoEm, "A data de criação da wishlist é obrigatória");
		this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "A data de atualização da wishlist é obrigatória");
	}

	public static Wishlist nova(UsuarioIdentificador usuario, Instant momento) {
		Objects.requireNonNull(usuario, "O usuário proprietário da wishlist é obrigatório");
		Objects.requireNonNull(momento, "O momento da criação é obrigatório");
		return new Wishlist(Optional.empty(), usuario, false, Optional.empty(), List.of(), momento, momento);
	}

	private static Optional<String> validarToken(boolean publica, Optional<String> tokenPublico) {
		Objects.requireNonNull(tokenPublico, "O token público opcional não pode ser nulo");
		var tokenLimpo = tokenPublico.map(String::trim).filter(v -> !v.isEmpty());
		if (publica) {
			Validate.isTrue(tokenLimpo.isPresent(), "A wishlist pública exige um token público válido");
			Validate.isTrue(tokenLimpo.get().length() <= TAMANHO_TOKEN_PUBLICO,
					"O token público deve ter no máximo %d caracteres", TAMANHO_TOKEN_PUBLICO);
		} else {
			Validate.isTrue(tokenLimpo.isEmpty(), "A wishlist privada não deve possuir token público ativo");
		}
		return tokenLimpo;
	}

	private static void validarUnicidadeItens(List<ItemWishlist> itens) {
		Set<ItemWishlistIdentificador> ids = new HashSet<>();
		Set<String> chaves = new HashSet<>();
		for (var item : itens) {
			Objects.requireNonNull(item, "O item da wishlist não pode ser nulo");
			Validate.isTrue(ids.add(item.getIdentificador()),
					"Já existe item com o identificador %s na wishlist", item.getIdentificador());
			var chave = item.getCarta() + "::" + ItemWishlist.normalizarChaveCondicao(item.getCondicaoDesejada());
			Validate.isTrue(chaves.add(chave),
					"A carta %s na condição %s já está cadastrada na wishlist", item.getCarta(),
					item.getCondicaoDesejada());
		}
	}

	public Wishlist adicionarItem(CartaIdentificador carta, String condicaoDesejada, int quantidadeDesejada,
			Optional<BigDecimal> precoAlvo, boolean alertaPrecoAtivo, boolean alertaEstoqueAtivo, Instant momento) {
		Objects.requireNonNull(carta, "A carta é obrigatória");
		Objects.requireNonNull(condicaoDesejada, "A condição desejada é obrigatória");
		Objects.requireNonNull(precoAlvo, "O preço-alvo opcional não pode ser nulo");
		Objects.requireNonNull(momento, "O momento da inclusão é obrigatório");

		var condicaoNormalizada = ItemWishlist.normalizarCondicao(condicaoDesejada);
		boolean duplicado = itens.stream().anyMatch(item -> item.mesmaChave(carta, condicaoNormalizada));
		Validate.isTrue(!duplicado, "A carta %s na condição %s já existe na wishlist", carta, condicaoNormalizada);

		var novoItem = new ItemWishlist(ItemWishlistIdentificador.novo(), carta, condicaoNormalizada, quantidadeDesejada,
				precoAlvo, alertaPrecoAtivo, alertaEstoqueAtivo, false, false, List.of(), List.of(), momento, momento);
		var novosItens = new ArrayList<>(itens);
		novosItens.add(novoItem);
		return new Wishlist(identificador, usuario, publica, tokenPublico, novosItens, criadoEm, momento);
	}

	public Wishlist editarItem(ItemWishlistIdentificador itemId, int quantidadeDesejada, Optional<BigDecimal> precoAlvo,
			boolean alertaPrecoAtivo, boolean alertaEstoqueAtivo, Instant momento) {
		Objects.requireNonNull(itemId, "O identificador do item é obrigatório");
		Objects.requireNonNull(precoAlvo, "O preço-alvo opcional não pode ser nulo");
		Objects.requireNonNull(momento, "O momento da edição é obrigatório");
		int indice = indiceItem(itemId);
		if (indice < 0) {
			throw new AgregadoInexistenteExcecao("Item não encontrado na wishlist: " + itemId);
		}
		var novosItens = new ArrayList<>(itens);
		novosItens.set(indice, itens.get(indice).editar(quantidadeDesejada, precoAlvo, alertaPrecoAtivo,
				alertaEstoqueAtivo, momento));
		return new Wishlist(identificador, usuario, publica, tokenPublico, novosItens, criadoEm, momento);
	}

	public Wishlist removerItem(ItemWishlistIdentificador itemId, Instant momento) {
		Objects.requireNonNull(itemId, "O identificador do item é obrigatório");
		Objects.requireNonNull(momento, "O momento da remoção é obrigatório");
		int indice = indiceItem(itemId);
		if (indice < 0) {
			throw new AgregadoInexistenteExcecao("Item não encontrado na wishlist: " + itemId);
		}
		var novosItens = new ArrayList<>(itens);
		novosItens.remove(indice);
		return new Wishlist(identificador, usuario, publica, tokenPublico, novosItens, criadoEm, momento);
	}

	public Wishlist habilitarCompartilhamento(String tokenPublico, Instant momento) {
		Objects.requireNonNull(tokenPublico, "O token público é obrigatório");
		Objects.requireNonNull(momento, "O momento da habilitação é obrigatório");
		if (publica && this.tokenPublico.isPresent()) {
			return this;
		}
		var tokenLimpo = tokenPublico.trim();
		Validate.notBlank(tokenLimpo, "O token público é obrigatório");
		return new Wishlist(identificador, usuario, true, Optional.of(tokenLimpo), itens, criadoEm, momento);
	}

	public Wishlist rotacionarToken(String novoTokenPublico, Instant momento) {
		Objects.requireNonNull(novoTokenPublico, "O novo token público é obrigatório");
		Objects.requireNonNull(momento, "O momento da rotação é obrigatório");
		var tokenLimpo = novoTokenPublico.trim();
		Validate.notBlank(tokenLimpo, "O novo token público é obrigatório");
		return new Wishlist(identificador, usuario, true, Optional.of(tokenLimpo), itens, criadoEm, momento);
	}

	public Wishlist desabilitarCompartilhamento(Instant momento) {
		Objects.requireNonNull(momento, "O momento da desabilitação é obrigatório");
		if (!publica && tokenPublico.isEmpty()) {
			return this;
		}
		return new Wishlist(identificador, usuario, false, Optional.empty(), itens, criadoEm, momento);
	}

	public Wishlist registrarReservaPresente(ItemWishlistIdentificador itemId, ReservaPresente reserva, Instant momento) {
		Objects.requireNonNull(itemId, "O identificador do item é obrigatório");
		Objects.requireNonNull(reserva, "A reserva de presente é obrigatória");
		Objects.requireNonNull(momento, "O momento do registro é obrigatório");
		int indice = indiceItem(itemId);
		if (indice < 0) {
			throw new AgregadoInexistenteExcecao("Item não encontrado na wishlist: " + itemId);
		}
		var novosItens = new ArrayList<>(itens);
		novosItens.set(indice, itens.get(indice).registrarReserva(reserva, momento));
		return new Wishlist(identificador, usuario, publica, tokenPublico, novosItens, criadoEm, momento);
	}

	public Wishlist efetivarReservaPresente(PedidoIdentificador pedidoId, Instant momento) {
		Objects.requireNonNull(pedidoId, "O identificador do pedido é obrigatório");
		Objects.requireNonNull(momento, "O momento da efetivação é obrigatório");
		boolean alterado = false;
		var novosItens = new ArrayList<ItemWishlist>(itens.size());
		for (var item : itens) {
			var atualizado = item.efetivarReserva(pedidoId, momento);
			if (!atualizado.equals(item)) {
				alterado = true;
			}
			novosItens.add(atualizado);
		}
		if (!alterado) {
			return this;
		}
		return new Wishlist(identificador, usuario, publica, tokenPublico, novosItens, criadoEm, momento);
	}

	public Wishlist liberarReservaPresente(PedidoIdentificador pedidoId, Instant momento) {
		Objects.requireNonNull(pedidoId, "O identificador do pedido é obrigatório");
		Objects.requireNonNull(momento, "O momento da liberação é obrigatório");
		boolean alterado = false;
		var novosItens = new ArrayList<ItemWishlist>(itens.size());
		for (var item : itens) {
			var atualizado = item.liberarReserva(pedidoId, momento);
			if (!atualizado.equals(item)) {
				alterado = true;
			}
			novosItens.add(atualizado);
		}
		if (!alterado) {
			return this;
		}
		return new Wishlist(identificador, usuario, publica, tokenPublico, novosItens, criadoEm, momento);
	}

	public Wishlist registrarNotificacao(ItemWishlistIdentificador itemId, NotificacaoWishlist notificacao,
			boolean precoCondicaoAtendida, boolean estoqueCondicaoAtendida, Instant momento) {
		Objects.requireNonNull(notificacao, "A notificação é obrigatória");
		return atualizarEstadoMonitoramento(itemId, Optional.of(notificacao), precoCondicaoAtendida,
				estoqueCondicaoAtendida, momento);
	}

	public Wishlist atualizarEstadoMonitoramento(ItemWishlistIdentificador itemId,
			Optional<NotificacaoWishlist> notificacao, boolean precoCondicaoAtendida, boolean estoqueCondicaoAtendida,
			Instant momento) {
		Objects.requireNonNull(itemId, "O identificador do item é obrigatório");
		Objects.requireNonNull(notificacao, "A notificação opcional não pode ser nula");
		Objects.requireNonNull(momento, "O momento da atualização é obrigatório");
		int indice = indiceItem(itemId);
		if (indice < 0) {
			throw new AgregadoInexistenteExcecao("Item não encontrado na wishlist: " + itemId);
		}
		var existente = itens.get(indice);
		var atualizado = existente.atualizarAlertas(notificacao, precoCondicaoAtendida, estoqueCondicaoAtendida,
				momento);
		if (atualizado.equals(existente)) {
			return this;
		}
		var novosItens = new ArrayList<>(itens);
		novosItens.set(indice, atualizado);
		return new Wishlist(identificador, usuario, publica, tokenPublico, novosItens, criadoEm, momento);
	}

	public Wishlist marcarNotificacaoComoLida(NotificacaoWishlistIdentificador notificacaoId, Instant momento) {
		Objects.requireNonNull(notificacaoId, "O identificador da notificação é obrigatório");
		Objects.requireNonNull(momento, "O momento da leitura é obrigatório");
		boolean encontrada = false;
		boolean alterada = false;
		var novosItens = new ArrayList<ItemWishlist>(itens.size());
		for (var item : itens) {
			if (item.contemNotificacao(notificacaoId)) {
				encontrada = true;
				var atualizado = item.marcarNotificacaoComoLida(notificacaoId, momento);
				if (!atualizado.equals(item)) {
					alterada = true;
				}
				novosItens.add(atualizado);
			} else {
				novosItens.add(item);
			}
		}
		if (!encontrada) {
			throw new AgregadoInexistenteExcecao("Notificação não encontrada na wishlist: " + notificacaoId);
		}
		if (!alterada) {
			return this;
		}
		return new Wishlist(identificador, usuario, publica, tokenPublico, novosItens, criadoEm, momento);
	}

	public Optional<ItemWishlist> buscarItemPorId(ItemWishlistIdentificador itemId) {
		Objects.requireNonNull(itemId, "O identificador do item é obrigatório");
		return itens.stream().filter(i -> i.getIdentificador().equals(itemId)).findFirst();
	}

	public ItemWishlist obterItem(ItemWishlistIdentificador itemId) {
		return buscarItemPorId(itemId)
				.orElseThrow(() -> new AgregadoInexistenteExcecao("Item não encontrado na wishlist: " + itemId));
	}

	public boolean contemPedidoPresente(PedidoIdentificador pedidoId) {
		Objects.requireNonNull(pedidoId, "O identificador do pedido é obrigatório");
		return itens.stream().anyMatch(item -> item.contemPedidoPresente(pedidoId));
	}

	private int indiceItem(ItemWishlistIdentificador itemId) {
		for (int i = 0; i < itens.size(); i++) {
			if (itens.get(i).getIdentificador().equals(itemId)) {
				return i;
			}
		}
		return -1;
	}

	@Override
	public Optional<WishlistIdentificador> getIdentificador() {
		return identificador;
	}

	public UsuarioIdentificador getUsuario() {
		return usuario;
	}

	public boolean isPublica() {
		return publica;
	}

	public Optional<String> getTokenPublico() {
		return tokenPublico;
	}

	public List<ItemWishlist> getItens() {
		return itens;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (Wishlist) objeto;
		return publica == outro.publica && identificador.equals(outro.identificador) && usuario.equals(outro.usuario)
				&& tokenPublico.equals(outro.tokenPublico) && itens.equals(outro.itens)
				&& criadoEm.equals(outro.criadoEm) && atualizadoEm.equals(outro.atualizadoEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, usuario, publica, tokenPublico, itens, criadoEm, atualizadoEm);
	}
}

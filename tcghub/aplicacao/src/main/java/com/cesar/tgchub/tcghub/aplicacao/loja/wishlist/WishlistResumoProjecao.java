package com.cesar.tgchub.tcghub.aplicacao.loja.wishlist;

import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.wishlist.Wishlist;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

public final class WishlistResumoProjecao implements IProjecao<Wishlist> {
	private final @Nullable String wishlistId;
	private final String usuario;
	private final boolean publica;
	private final @Nullable String tokenPublico;
	private final boolean possuiEnderecoEntrega;
	private final int totalItens;
	private final int totalAlertasAtivos;
	private final int totalNotificacoesNaoLidas;
	private final List<ItemWishlistEnriquecidoProjecao> itens;

	public WishlistResumoProjecao(@Nullable String wishlistId, String usuario, boolean publica,
			@Nullable String tokenPublico, boolean possuiEnderecoEntrega, int totalItens, int totalAlertasAtivos,
			int totalNotificacoesNaoLidas, List<ItemWishlistEnriquecidoProjecao> itens) {
		this.wishlistId = wishlistId;
		this.usuario = Validate.notBlank(Objects.requireNonNull(usuario, "O usuário é obrigatório").trim());
		this.publica = publica;
		this.tokenPublico = tokenPublico;
		this.possuiEnderecoEntrega = possuiEnderecoEntrega;
		Validate.isTrue(totalItens >= 0, "O total de itens não pode ser negativo");
		Validate.isTrue(totalAlertasAtivos >= 0, "O total de alertas ativos não pode ser negativo");
		Validate.isTrue(totalNotificacoesNaoLidas >= 0, "O total de notificações não lidas não pode ser negativo");
		this.totalItens = totalItens;
		this.totalAlertasAtivos = totalAlertasAtivos;
		this.totalNotificacoesNaoLidas = totalNotificacoesNaoLidas;
		this.itens = List.copyOf(Objects.requireNonNull(itens, "Os itens não podem ser nulos"));
	}

	public @Nullable String getWishlistId() {
		return wishlistId;
	}

	public String getUsuario() {
		return usuario;
	}

	public boolean isPublica() {
		return publica;
	}

	public @Nullable String getTokenPublico() {
		return tokenPublico;
	}

	public boolean isPossuiEnderecoEntrega() {
		return possuiEnderecoEntrega;
	}

	public int getTotalItens() {
		return totalItens;
	}

	public int getTotalAlertasAtivos() {
		return totalAlertasAtivos;
	}

	public int getTotalNotificacoesNaoLidas() {
		return totalNotificacoesNaoLidas;
	}

	public List<ItemWishlistEnriquecidoProjecao> getItens() {
		return itens;
	}
}

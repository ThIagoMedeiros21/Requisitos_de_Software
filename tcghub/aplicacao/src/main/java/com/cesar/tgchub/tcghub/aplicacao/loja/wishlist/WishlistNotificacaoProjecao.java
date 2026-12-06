package com.cesar.tgchub.tcghub.aplicacao.loja.wishlist;

import java.time.Instant;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.wishlist.TipoNotificacaoWishlist;

public final class WishlistNotificacaoProjecao {
	private final String notificacaoId;
	private final TipoNotificacaoWishlist tipo;
	private final String mensagem;
	private final Instant criadoEm;
	private final @Nullable Instant lidaEm;

	public WishlistNotificacaoProjecao(String notificacaoId, TipoNotificacaoWishlist tipo, String mensagem,
			Instant criadoEm, @Nullable Instant lidaEm) {
		this.notificacaoId = Validate
				.notBlank(Objects.requireNonNull(notificacaoId, "O notificacaoId é obrigatório").trim());
		this.tipo = Objects.requireNonNull(tipo, "O tipo da notificação é obrigatório");
		this.mensagem = Validate.notBlank(Objects.requireNonNull(mensagem, "A mensagem é obrigatória").trim());
		this.criadoEm = Objects.requireNonNull(criadoEm, "A data de criação é obrigatória");
		this.lidaEm = lidaEm;
	}

	public String getNotificacaoId() {
		return notificacaoId;
	}

	public TipoNotificacaoWishlist getTipo() {
		return tipo;
	}

	public String getMensagem() {
		return mensagem;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public @Nullable Instant getLidaEm() {
		return lidaEm;
	}
}

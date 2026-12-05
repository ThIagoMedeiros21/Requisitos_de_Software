package com.cesar.tgchub.tcghub.dominio.loja.wishlist;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class NotificacaoWishlist implements IObjetoValor {
	public static final int TAMANHO_MENSAGEM = 400;

	private final NotificacaoWishlistIdentificador identificador;
	private final TipoNotificacaoWishlist tipo;
	private final String mensagem;
	private final Instant criadoEm;
	private final Optional<Instant> lidaEm;

	public NotificacaoWishlist(NotificacaoWishlistIdentificador identificador, TipoNotificacaoWishlist tipo,
			String mensagem, Instant criadoEm, Optional<Instant> lidaEm) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador da notificação é obrigatório");
		this.tipo = Objects.requireNonNull(tipo, "O tipo da notificação é obrigatório");
		Objects.requireNonNull(mensagem, "A mensagem da notificação é obrigatória");
		var mensagemLimpa = mensagem.trim();
		Validate.notBlank(mensagemLimpa, "A mensagem da notificação é obrigatória");
		Validate.isTrue(mensagemLimpa.length() <= TAMANHO_MENSAGEM,
				"A mensagem da notificação deve ter no máximo %d caracteres", TAMANHO_MENSAGEM);
		this.mensagem = mensagemLimpa;
		this.criadoEm = Objects.requireNonNull(criadoEm, "A data de criação da notificação é obrigatória");
		this.lidaEm = Objects.requireNonNull(lidaEm, "A data de leitura opcional não pode ser nula");
	}

	public NotificacaoWishlist marcarComoLida(Instant momento) {
		Objects.requireNonNull(momento, "O momento da leitura é obrigatório");
		if (lidaEm.isPresent()) {
			return this;
		}
		return new NotificacaoWishlist(identificador, tipo, mensagem, criadoEm, Optional.of(momento));
	}

	public boolean isLida() {
		return lidaEm.isPresent();
	}

	public NotificacaoWishlistIdentificador getIdentificador() {
		return identificador;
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

	public Optional<Instant> getLidaEm() {
		return lidaEm;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (NotificacaoWishlist) objeto;
		return identificador.equals(outro.identificador) && tipo == outro.tipo && mensagem.equals(outro.mensagem)
				&& criadoEm.equals(outro.criadoEm) && lidaEm.equals(outro.lidaEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, tipo, mensagem, criadoEm, lidaEm);
	}
}

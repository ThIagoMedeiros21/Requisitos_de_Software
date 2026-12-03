package com.cesar.tgchub.tcghub.dominio.loja.recomendacao;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class CartaPopular implements IAgregado<CartaPopularIdentificador> {
	private final Optional<CartaPopularIdentificador> identificador;
	private final CartaIdentificador carta;
	private final int posicao;
	private final boolean ativo;
	private final Instant atualizadoEm;

	public CartaPopular(Optional<CartaPopularIdentificador> identificador, CartaIdentificador carta, int posicao,
			boolean ativo, Instant atualizadoEm) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador não pode ser nulo");
		this.carta = Objects.requireNonNull(carta, "O identificador da carta é obrigatório");
		Validate.isTrue(posicao >= 1, "A posição da carta popular deve ser um inteiro positivo");
		this.posicao = posicao;
		this.ativo = ativo;
		this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "A data de atualização é obrigatória");
	}

	public CartaPopular ativar(Instant agora) {
		Objects.requireNonNull(agora, "O instante atual é obrigatório");
		return new CartaPopular(identificador, carta, posicao, true, agora);
	}

	public CartaPopular desativar(Instant agora) {
		Objects.requireNonNull(agora, "O instante atual é obrigatório");
		return new CartaPopular(identificador, carta, posicao, false, agora);
	}

	public CartaPopular alterarPosicao(int novaPosicao, Instant agora) {
		Objects.requireNonNull(agora, "O instante atual é obrigatório");
		return new CartaPopular(identificador, carta, novaPosicao, ativo, agora);
	}

	@Override
	public Optional<CartaPopularIdentificador> getIdentificador() {
		return identificador;
	}

	public CartaIdentificador getCarta() {
		return carta;
	}

	public int getPosicao() {
		return posicao;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (CartaPopular) objeto;
		return posicao == outro.posicao && ativo == outro.ativo && identificador.equals(outro.identificador)
				&& carta.equals(outro.carta) && atualizadoEm.equals(outro.atualizadoEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, carta, posicao, ativo, atualizadoEm);
	}
}

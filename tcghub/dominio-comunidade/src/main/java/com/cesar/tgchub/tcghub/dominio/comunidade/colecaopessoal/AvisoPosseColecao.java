package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class AvisoPosseColecao implements IObjetoValor {
	private final CartaIdentificador carta;
	private final int quantidadePossuida;
	private final boolean possuiExemplares;
	private final Optional<String> mensagem;

	public AvisoPosseColecao(CartaIdentificador carta, int quantidadePossuida, boolean possuiExemplares,
			Optional<String> mensagem) {
		this.carta = Objects.requireNonNull(carta, "A carta é obrigatória");
		Validate.isTrue(quantidadePossuida >= 0, "A quantidade possuída não pode ser negativa");
		Validate.isTrue(possuiExemplares == (quantidadePossuida > 0),
				"O indicador de posse deve refletir a quantidade possuída");
		this.quantidadePossuida = quantidadePossuida;
		this.possuiExemplares = possuiExemplares;
		this.mensagem = Objects.requireNonNull(mensagem, "A mensagem não pode ser nula")
				.map(String::trim)
				.filter(texto -> !texto.isEmpty());
	}

	public CartaIdentificador getCarta() {
		return carta;
	}

	public int getQuantidadePossuida() {
		return quantidadePossuida;
	}

	public boolean isPossuiExemplares() {
		return possuiExemplares;
	}

	public Optional<String> getMensagem() {
		return mensagem;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (AvisoPosseColecao) objeto;
		return quantidadePossuida == outro.quantidadePossuida && possuiExemplares == outro.possuiExemplares
				&& carta.equals(outro.carta) && mensagem.equals(outro.mensagem);
	}

	@Override
	public int hashCode() {
		return Objects.hash(carta, quantidadePossuida, possuiExemplares, mensagem);
	}
}

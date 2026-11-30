package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class ItemColecaoPessoal implements IObjetoValor {
	public static final int TAMANHO_OBSERVACOES = 500;
	public static final String QUANTIDADE_POSITIVA_MENSAGEM = "A quantidade deve ser inteira e positiva";

	private final CartaIdentificador carta;
	private final IdiomaCarta idioma;
	private final CondicaoCarta condicao;
	private final int quantidade;
	private final Optional<String> observacoes;
	private final Instant criadoEm;
	private final Instant atualizadoEm;

	public ItemColecaoPessoal(CartaIdentificador carta, IdiomaCarta idioma, CondicaoCarta condicao, int quantidade,
			Optional<String> observacoes, Instant criadoEm, Instant atualizadoEm) {
		this.carta = Objects.requireNonNull(carta, "A carta do item é obrigatória");
		this.idioma = Objects.requireNonNull(idioma, "O idioma do item é obrigatório");
		this.condicao = Objects.requireNonNull(condicao, "A condição de conservação do item é obrigatória");
		Validate.isTrue(quantidade >= 1, QUANTIDADE_POSITIVA_MENSAGEM);
		this.quantidade = quantidade;
		this.observacoes = normalizarObservacoes(Objects.requireNonNull(observacoes,
				"As observações do item não podem ser nulas"));
		this.criadoEm = Objects.requireNonNull(criadoEm, "A data de criação do item é obrigatória");
		this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "A data de atualização do item é obrigatória");
	}

	private static Optional<String> normalizarObservacoes(Optional<String> observacoes) {
		var limpo = observacoes.map(String::trim).filter(texto -> !texto.isEmpty());
		limpo.ifPresent(texto -> Validate.isTrue(texto.length() <= TAMANHO_OBSERVACOES,
				"As observações devem ter no máximo %d caracteres", TAMANHO_OBSERVACOES));
		return limpo;
	}

	public CartaIdentificador getCarta() {
		return carta;
	}

	public IdiomaCarta getIdioma() {
		return idioma;
	}

	public CondicaoCarta getCondicao() {
		return condicao;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public Optional<String> getObservacoes() {
		return observacoes;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}

	public boolean mesmaChave(CartaIdentificador carta, IdiomaCarta idioma, CondicaoCarta condicao) {
		Objects.requireNonNull(carta);
		Objects.requireNonNull(idioma);
		Objects.requireNonNull(condicao);
		return this.carta.equals(carta) && this.idioma == idioma && this.condicao == condicao;
	}

	public ItemColecaoPessoal consolidar(int quantidadeAdicional, Optional<String> novasObservacoes, Instant momento) {
		Objects.requireNonNull(novasObservacoes);
		Objects.requireNonNull(momento);
		Validate.isTrue(quantidadeAdicional >= 1, QUANTIDADE_POSITIVA_MENSAGEM);
		Validate.isTrue(quantidade <= Integer.MAX_VALUE - quantidadeAdicional,
				"A quantidade total excede o limite permitido");
		var observacoesNormalizadas = normalizarObservacoes(novasObservacoes);
		var observacoesFinais = observacoesNormalizadas.isPresent() ? observacoesNormalizadas : this.observacoes;
		return new ItemColecaoPessoal(carta, idioma, condicao, quantidade + quantidadeAdicional,
				observacoesFinais, criadoEm, momento);
	}

	public ItemColecaoPessoal alterar(int novaQuantidade, Optional<String> novasObservacoes, Instant momento) {
		Objects.requireNonNull(novasObservacoes);
		Objects.requireNonNull(momento);
		Validate.isTrue(novaQuantidade >= 1, QUANTIDADE_POSITIVA_MENSAGEM);
		return new ItemColecaoPessoal(carta, idioma, condicao, novaQuantidade, novasObservacoes, criadoEm, momento);
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (ItemColecaoPessoal) objeto;
		return quantidade == outro.quantidade && carta.equals(outro.carta) && idioma == outro.idioma
				&& condicao == outro.condicao && observacoes.equals(outro.observacoes)
				&& criadoEm.equals(outro.criadoEm) && atualizadoEm.equals(outro.atualizadoEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(carta, idioma, condicao, quantidade, observacoes, criadoEm, atualizadoEm);
	}
}

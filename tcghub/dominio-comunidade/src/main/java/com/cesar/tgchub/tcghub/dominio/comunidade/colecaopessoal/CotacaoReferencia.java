package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class CotacaoReferencia implements IAgregado<CotacaoReferenciaIdentificador> {
	public static final String VALOR_POSITIVO_MENSAGEM = "O valor de referência deve ser positivo";

	private final Optional<CotacaoReferenciaIdentificador> identificador;
	private final CartaIdentificador carta;
	private final IdiomaCarta idioma;
	private final CondicaoCarta condicao;
	private final BigDecimal valorReferencia;
	private final Instant atualizadoEm;

	public CotacaoReferencia(Optional<CotacaoReferenciaIdentificador> identificador, CartaIdentificador carta,
			IdiomaCarta idioma, CondicaoCarta condicao, BigDecimal valorReferencia, Instant atualizadoEm) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador não pode ser nulo");
		this.carta = Objects.requireNonNull(carta, "A carta da cotação é obrigatória");
		this.idioma = Objects.requireNonNull(idioma, "O idioma da cotação é obrigatório");
		this.condicao = Objects.requireNonNull(condicao, "A condição de conservação da cotação é obrigatória");
		Objects.requireNonNull(valorReferencia, "O valor de referência é obrigatório");
		var valorArredondado = valorReferencia.setScale(2, RoundingMode.HALF_UP);
		Validate.isTrue(valorArredondado.compareTo(BigDecimal.ZERO) > 0, VALOR_POSITIVO_MENSAGEM);
		this.valorReferencia = valorArredondado;
		this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "A data de atualização é obrigatória");
	}

	@Override
	public Optional<CotacaoReferenciaIdentificador> getIdentificador() {
		return identificador;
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

	public BigDecimal getValorReferencia() {
		return valorReferencia;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}

	public CotacaoReferencia atualizarValor(BigDecimal novoValor, Instant momento) {
		Objects.requireNonNull(novoValor, "O novo valor de referência é obrigatório");
		Objects.requireNonNull(momento, "O momento da atualização é obrigatório");
		var novoValorArredondado = novoValor.setScale(2, RoundingMode.HALF_UP);
		Validate.isTrue(novoValorArredondado.compareTo(BigDecimal.ZERO) > 0, VALOR_POSITIVO_MENSAGEM);
		return new CotacaoReferencia(identificador, carta, idioma, condicao, novoValorArredondado, momento);
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (CotacaoReferencia) objeto;
		return identificador.equals(outro.identificador) && carta.equals(outro.carta) && idioma == outro.idioma
				&& condicao == outro.condicao && valorReferencia.compareTo(outro.valorReferencia) == 0
				&& atualizadoEm.equals(outro.atualizadoEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, carta, idioma, condicao, valorReferencia.stripTrailingZeros(),
				atualizadoEm);
	}
}

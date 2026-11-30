package com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CondicaoCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CotacaoReferencia;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CotacaoReferenciaIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.IdiomaCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

public final class CotacaoReferenciaProjecao implements IProjecao<CotacaoReferencia> {
	private final CotacaoReferenciaIdentificador identificador;
	private final CartaIdentificador carta;
	private final IdiomaCarta idioma;
	private final CondicaoCarta condicao;
	private final BigDecimal valorReferencia;
	private final Instant atualizadoEm;

	public CotacaoReferenciaProjecao(CotacaoReferenciaIdentificador identificador, CartaIdentificador carta,
			IdiomaCarta idioma, CondicaoCarta condicao, BigDecimal valorReferencia, Instant atualizadoEm) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador da cotação é obrigatório");
		this.carta = Objects.requireNonNull(carta, "A carta da cotação é obrigatória");
		this.idioma = Objects.requireNonNull(idioma, "O idioma da cotação é obrigatório");
		this.condicao = Objects.requireNonNull(condicao, "A condição de conservação é obrigatória");
		this.valorReferencia = Objects.requireNonNull(valorReferencia, "O valor de referência é obrigatório");
		Validate.isTrue(valorReferencia.compareTo(BigDecimal.ZERO) > 0, CotacaoReferencia.VALOR_POSITIVO_MENSAGEM);
		this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "A data de atualização é obrigatória");
	}

	public CotacaoReferenciaProjecao(Long identificador, String carta, IdiomaCarta idioma, CondicaoCarta condicao,
			BigDecimal valorReferencia, Instant atualizadoEm) {
		this(new CotacaoReferenciaIdentificador(Objects.requireNonNull(identificador).toString()),
				new CartaIdentificador(carta), idioma, condicao, valorReferencia, atualizadoEm);
	}

	public CotacaoReferenciaIdentificador getIdentificador() {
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
}

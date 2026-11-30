package com.cesar.tgchub.tcghub.infraestrutura.comunidade.colecaopessoal;

import java.math.BigDecimal;
import java.time.Instant;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CondicaoCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CotacaoReferencia;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.IdiomaCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "COT_COTACAO_REFERENCIA", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "COT_CARTA_ID", "COT_IDIOMA", "COT_CONDICAO" }) })
public class CotacaoReferenciaJpa implements IAgregadoJpa<CotacaoReferencia> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "COT_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "COT_CARTA_ID", nullable = false)
	@NotNull
	@Size(max = CartaIdentificador.TAMANHO)
	private String carta;

	@Enumerated(EnumType.STRING)
	@Column(name = "COT_IDIOMA", nullable = false, length = 50)
	@NotNull
	private IdiomaCarta idioma;

	@Enumerated(EnumType.STRING)
	@Column(name = "COT_CONDICAO", nullable = false, length = 50)
	@NotNull
	private CondicaoCarta condicao;

	@Column(name = "COT_VALOR_REFERENCIA", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal valorReferencia;

	@Column(name = "COT_ATUALIZADO_EM", nullable = false)
	@NotNull
	private Instant atualizadoEm;

	protected CotacaoReferenciaJpa() {
	}

	public CotacaoReferenciaJpa(@Nullable Long identificador, String carta, IdiomaCarta idioma, CondicaoCarta condicao,
			BigDecimal valorReferencia, Instant atualizadoEm) {
		this.identificador = identificador;
		this.carta = carta;
		this.idioma = idioma;
		this.condicao = condicao;
		this.valorReferencia = valorReferencia;
		this.atualizadoEm = atualizadoEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getCarta() {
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

	public void atualizarDados(BigDecimal valorReferencia, Instant atualizadoEm) {
		this.valorReferencia = valorReferencia;
		this.atualizadoEm = atualizadoEm;
	}
}

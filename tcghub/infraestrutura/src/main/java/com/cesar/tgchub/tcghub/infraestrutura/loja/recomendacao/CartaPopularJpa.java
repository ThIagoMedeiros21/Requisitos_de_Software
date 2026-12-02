package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import java.time.Instant;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.CartaPopular;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "CPO_CARTA_POPULAR")
public class CartaPopularJpa implements IAgregadoJpa<CartaPopular> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CPO_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "CPO_CARTA_ID", unique = true, nullable = false, length = CartaIdentificador.TAMANHO)
	@NotNull
	@Size(max = CartaIdentificador.TAMANHO)
	private String carta;

	@Column(name = "CPO_POSICAO", unique = true, nullable = false)
	private int posicao;

	@Column(name = "CPO_ATIVO", nullable = false)
	private boolean ativo;

	@Column(name = "CPO_ATUALIZADO_EM", nullable = false)
	@NotNull
	private Instant atualizadoEm;

	protected CartaPopularJpa() {
	}

	public CartaPopularJpa(@Nullable Long identificador, String carta, int posicao, boolean ativo,
			Instant atualizadoEm) {
		this.identificador = identificador;
		this.carta = carta;
		this.posicao = posicao;
		this.ativo = ativo;
		this.atualizadoEm = atualizadoEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getCarta() {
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

	public void atualizar(String carta, int posicao, boolean ativo, Instant atualizadoEm) {
		this.carta = carta;
		this.posicao = posicao;
		this.ativo = ativo;
		this.atualizadoEm = atualizadoEm;
	}
}

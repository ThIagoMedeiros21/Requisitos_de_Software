package com.cesar.tgchub.tcghub.aplicacao.loja.wishlist;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

public final class ItemWishlistEnriquecidoProjecao {
	private final String itemWishlistId;
	private final String cartaId;
	private final String condicaoDesejada;
	private final int quantidadeDesejada;
	private final int quantidadeReservada;
	private final int quantidadeAdquirida;
	private final int quantidadeRestante;
	private final @Nullable BigDecimal precoAlvo;
	private final boolean alertaPrecoAtivo;
	private final boolean alertaEstoqueAtivo;
	private final boolean precoCondicaoAtendida;
	private final boolean estoqueCondicaoAtendida;
	private final boolean disponivel;
	private final @Nullable BigDecimal menorPrecoCompativel;
	private final int quantidadeLojasDisponiveis;
	private final @Nullable String produtoSugeridoId;
	private final int quantidadePossuidaColecao;
	private final @Nullable String avisoPosseColecao;
	private final List<VarianteCompativelProjecao> variantesCompativeis;
	private final List<WishlistNotificacaoProjecao> notificacoes;
	private final Instant criadoEm;
	private final Instant atualizadoEm;

	public ItemWishlistEnriquecidoProjecao(String itemWishlistId, String cartaId, String condicaoDesejada,
			int quantidadeDesejada, int quantidadeReservada, int quantidadeAdquirida, int quantidadeRestante,
			@Nullable BigDecimal precoAlvo, boolean alertaPrecoAtivo, boolean alertaEstoqueAtivo,
			boolean precoCondicaoAtendida, boolean estoqueCondicaoAtendida, boolean disponivel,
			@Nullable BigDecimal menorPrecoCompativel, int quantidadeLojasDisponiveis,
			@Nullable String produtoSugeridoId, int quantidadePossuidaColecao, @Nullable String avisoPosseColecao,
			List<VarianteCompativelProjecao> variantesCompativeis, List<WishlistNotificacaoProjecao> notificacoes,
			Instant criadoEm, Instant atualizadoEm) {
		this.itemWishlistId = Validate
				.notBlank(Objects.requireNonNull(itemWishlistId, "O itemWishlistId é obrigatório").trim());
		this.cartaId = Validate.notBlank(Objects.requireNonNull(cartaId, "O cartaId é obrigatório").trim());
		this.condicaoDesejada = Validate
				.notBlank(Objects.requireNonNull(condicaoDesejada, "A condição desejada é obrigatória").trim());
		Validate.isTrue(quantidadeDesejada >= 1, "A quantidade desejada deve ser positiva");
		Validate.isTrue(quantidadeReservada >= 0, "A quantidade reservada não pode ser negativa");
		Validate.isTrue(quantidadeAdquirida >= 0, "A quantidade adquirida não pode ser negativa");
		Validate.isTrue(quantidadeRestante >= 0, "A quantidade restante não pode ser negativa");
		Validate.isTrue(quantidadeLojasDisponiveis >= 0, "A quantidade de lojas disponíveis não pode ser negativa");
		Validate.isTrue(quantidadePossuidaColecao >= 0, "A quantidade possuída não pode ser negativa");
		this.quantidadeDesejada = quantidadeDesejada;
		this.quantidadeReservada = quantidadeReservada;
		this.quantidadeAdquirida = quantidadeAdquirida;
		this.quantidadeRestante = quantidadeRestante;
		this.precoAlvo = precoAlvo != null ? precoAlvo.setScale(2, RoundingMode.HALF_UP) : null;
		this.alertaPrecoAtivo = alertaPrecoAtivo;
		this.alertaEstoqueAtivo = alertaEstoqueAtivo;
		this.precoCondicaoAtendida = precoCondicaoAtendida;
		this.estoqueCondicaoAtendida = estoqueCondicaoAtendida;
		this.disponivel = disponivel;
		this.menorPrecoCompativel = menorPrecoCompativel != null
				? menorPrecoCompativel.setScale(2, RoundingMode.HALF_UP)
				: null;
		this.quantidadeLojasDisponiveis = quantidadeLojasDisponiveis;
		this.produtoSugeridoId = produtoSugeridoId;
		this.quantidadePossuidaColecao = quantidadePossuidaColecao;
		this.avisoPosseColecao = avisoPosseColecao;
		this.variantesCompativeis = List
				.copyOf(Objects.requireNonNull(variantesCompativeis, "As variantes não podem ser nulas"));
		this.notificacoes = List.copyOf(Objects.requireNonNull(notificacoes, "As notificações não podem ser nulas"));
		this.criadoEm = Objects.requireNonNull(criadoEm, "A data de criação é obrigatória");
		this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "A data de atualização é obrigatória");
	}

	public String getItemWishlistId() {
		return itemWishlistId;
	}

	public String getCartaId() {
		return cartaId;
	}

	public String getCondicaoDesejada() {
		return condicaoDesejada;
	}

	public int getQuantidadeDesejada() {
		return quantidadeDesejada;
	}

	public int getQuantidadeReservada() {
		return quantidadeReservada;
	}

	public int getQuantidadeAdquirida() {
		return quantidadeAdquirida;
	}

	public int getQuantidadeRestante() {
		return quantidadeRestante;
	}

	public @Nullable BigDecimal getPrecoAlvo() {
		return precoAlvo;
	}

	public boolean isAlertaPrecoAtivo() {
		return alertaPrecoAtivo;
	}

	public boolean isAlertaEstoqueAtivo() {
		return alertaEstoqueAtivo;
	}

	public boolean isPrecoCondicaoAtendida() {
		return precoCondicaoAtendida;
	}

	public boolean isEstoqueCondicaoAtendida() {
		return estoqueCondicaoAtendida;
	}

	public boolean isDisponivel() {
		return disponivel;
	}

	public @Nullable BigDecimal getMenorPrecoCompativel() {
		return menorPrecoCompativel;
	}

	public int getQuantidadeLojasDisponiveis() {
		return quantidadeLojasDisponiveis;
	}

	public @Nullable String getProdutoSugeridoId() {
		return produtoSugeridoId;
	}

	public int getQuantidadePossuidaColecao() {
		return quantidadePossuidaColecao;
	}

	public @Nullable String getAvisoPosseColecao() {
		return avisoPosseColecao;
	}

	public List<VarianteCompativelProjecao> getVariantesCompativeis() {
		return variantesCompativeis;
	}

	public List<WishlistNotificacaoProjecao> getNotificacoes() {
		return notificacoes;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}
}

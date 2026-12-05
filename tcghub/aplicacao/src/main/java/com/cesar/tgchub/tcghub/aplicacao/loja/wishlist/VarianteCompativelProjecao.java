package com.cesar.tgchub.tcghub.aplicacao.loja.wishlist;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

public final class VarianteCompativelProjecao {
	private final String produtoId;
	private final String nome;
	private final String condicao;
	private final BigDecimal precoAtual;
	private final int quantidadeDisponivel;

	public VarianteCompativelProjecao(String produtoId, String nome, String condicao, BigDecimal precoAtual,
			int quantidadeDisponivel) {
		this.produtoId = Validate.notBlank(Objects.requireNonNull(produtoId, "O produtoId é obrigatório").trim());
		this.nome = Validate.notBlank(Objects.requireNonNull(nome, "O nome é obrigatório").trim());
		this.condicao = Validate.notBlank(Objects.requireNonNull(condicao, "A condição é obrigatória").trim());
		Objects.requireNonNull(precoAtual, "O preço atual é obrigatório");
		Validate.isTrue(precoAtual.compareTo(BigDecimal.ZERO) >= 0, "O preço atual não pode ser negativo");
		this.precoAtual = precoAtual.setScale(2, RoundingMode.HALF_UP);
		Validate.isTrue(quantidadeDisponivel >= 0, "A quantidade disponível não pode ser negativa");
		this.quantidadeDisponivel = quantidadeDisponivel;
	}

	public String getProdutoId() {
		return produtoId;
	}

	public String getNome() {
		return nome;
	}

	public String getCondicao() {
		return condicao;
	}

	public BigDecimal getPrecoAtual() {
		return precoAtual;
	}

	public int getQuantidadeDisponivel() {
		return quantidadeDisponivel;
	}
}

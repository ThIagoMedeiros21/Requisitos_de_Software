package com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.CartaPopular;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.RecomendacaoServico;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

public final class RecomendacaoResumoProjecao implements IProjecao<CartaPopular> {
	private final String produtoId;
	private final String cartaId;
	private final @Nullable String colecaoId;
	private final String nome;
	private final @Nullable String condicao;
	private final @Nullable String cor;
	private final @Nullable String raridade;
	private final @Nullable String tipoCarta;
	private final BigDecimal precoAtual;
	private final int quantidadeDisponivel;
	private final @Nullable BigDecimal pontuacao;
	private final @Nullable BigDecimal pontuacaoHistorico;
	private final @Nullable BigDecimal pontuacaoPreferencias;
	private final boolean jaComprada;
	private final String fonte;
	private final String motivo;
	private final List<String> criteriosAtendidos;
	private final @Nullable Integer posicaoPopular;

	public RecomendacaoResumoProjecao(String produtoId, String cartaId, @Nullable String colecaoId, String nome,
			@Nullable String condicao, @Nullable String cor, @Nullable String raridade, @Nullable String tipoCarta,
			BigDecimal precoAtual, int quantidadeDisponivel, @Nullable BigDecimal pontuacao,
			@Nullable BigDecimal pontuacaoHistorico, @Nullable BigDecimal pontuacaoPreferencias, boolean jaComprada,
			String fonte, String motivo, List<String> criteriosAtendidos, @Nullable Integer posicaoPopular) {
		this.produtoId = Validate.notBlank(Objects.requireNonNull(produtoId, "O produtoId é obrigatório").trim());
		this.cartaId = Validate.notBlank(Objects.requireNonNull(cartaId, "O cartaId é obrigatório").trim());
		this.colecaoId = colecaoId;
		this.nome = Validate.notBlank(Objects.requireNonNull(nome, "O nome é obrigatório").trim());
		this.condicao = condicao;
		this.cor = cor;
		this.raridade = raridade;
		this.tipoCarta = tipoCarta;
		Objects.requireNonNull(precoAtual, "O preço atual é obrigatório");
		Validate.isTrue(precoAtual.compareTo(BigDecimal.ZERO) >= 0, "O preço atual não pode ser negativo");
		this.precoAtual = precoAtual.setScale(2, RoundingMode.HALF_UP);
		Validate.isTrue(quantidadeDisponivel >= 0, "A quantidade disponível não pode ser negativa");
		this.quantidadeDisponivel = quantidadeDisponivel;
		this.pontuacao = normalizarPontuacaoOpcional(pontuacao);
		this.pontuacaoHistorico = normalizarPontuacaoOpcional(pontuacaoHistorico);
		this.pontuacaoPreferencias = normalizarPontuacaoOpcional(pontuacaoPreferencias);
		this.jaComprada = jaComprada;
		this.fonte = Validate.notBlank(Objects.requireNonNull(fonte, "A fonte é obrigatória").trim());
		this.motivo = Validate.notBlank(Objects.requireNonNull(motivo, "O motivo é obrigatório").trim());
		this.criteriosAtendidos = List
				.copyOf(Objects.requireNonNull(criteriosAtendidos, "Os critérios atendidos não podem ser nulos"));
		this.posicaoPopular = posicaoPopular;
	}

	public RecomendacaoResumoProjecao(String produtoId, String cartaId, @Nullable String colecaoId, String nome,
			@Nullable String condicao, @Nullable String cor, @Nullable String raridade, @Nullable String tipoCarta,
			BigDecimal precoAtual, int quantidadeDisponivel, int posicaoPopular) {
		this(produtoId, cartaId, colecaoId, nome, condicao, cor, raridade, tipoCarta, precoAtual, quantidadeDisponivel,
				null, null, null, false, RecomendacaoServico.FONTE_POPULARES,
				"Carta popular em destaque (#%d).".formatted(posicaoPopular), List.of("Populares #" + posicaoPopular),
				posicaoPopular);
	}

	private static @Nullable BigDecimal normalizarPontuacaoOpcional(@Nullable BigDecimal valor) {
		if (valor == null) {
			return null;
		}
		Validate.isTrue(valor.compareTo(BigDecimal.ZERO) >= 0 && valor.compareTo(BigDecimal.ONE) <= 0,
				"A pontuação deve estar entre 0.00 e 1.00");
		return valor.setScale(2, RoundingMode.HALF_UP);
	}

	public String getProdutoId() {
		return produtoId;
	}

	public String getCartaId() {
		return cartaId;
	}

	public @Nullable String getColecaoId() {
		return colecaoId;
	}

	public String getNome() {
		return nome;
	}

	public @Nullable String getCondicao() {
		return condicao;
	}

	public @Nullable String getCor() {
		return cor;
	}

	public @Nullable String getRaridade() {
		return raridade;
	}

	public @Nullable String getTipoCarta() {
		return tipoCarta;
	}

	public BigDecimal getPrecoAtual() {
		return precoAtual;
	}

	public int getQuantidadeDisponivel() {
		return quantidadeDisponivel;
	}

	public @Nullable BigDecimal getPontuacao() {
		return pontuacao;
	}

	public @Nullable BigDecimal getPontuacaoHistorico() {
		return pontuacaoHistorico;
	}

	public @Nullable BigDecimal getPontuacaoPreferencias() {
		return pontuacaoPreferencias;
	}

	public boolean isJaComprada() {
		return jaComprada;
	}

	public String getFonte() {
		return fonte;
	}

	public String getMotivo() {
		return motivo;
	}

	public List<String> getCriteriosAtendidos() {
		return criteriosAtendidos;
	}

	public @Nullable Integer getPosicaoPopular() {
		return posicaoPopular;
	}
}

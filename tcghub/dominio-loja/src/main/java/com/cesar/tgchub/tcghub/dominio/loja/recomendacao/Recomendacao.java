package com.cesar.tgchub.tcghub.dominio.loja.recomendacao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class Recomendacao implements IObjetoValor {
	private final CartaIdentificador carta;
	private final ProdutoIdentificador produto;
	private final @Nullable BigDecimal pontuacao;
	private final @Nullable BigDecimal pontuacaoHistorico;
	private final @Nullable BigDecimal pontuacaoPreferencias;
	private final boolean jaComprada;
	private final String fonte;
	private final String motivo;
	private final List<String> criteriosAtendidos;

	public Recomendacao(CartaIdentificador carta, ProdutoIdentificador produto, @Nullable BigDecimal pontuacao,
			@Nullable BigDecimal pontuacaoHistorico, @Nullable BigDecimal pontuacaoPreferencias, boolean jaComprada,
			String fonte, String motivo) {
		this(carta, produto, pontuacao, pontuacaoHistorico, pontuacaoPreferencias, jaComprada, fonte, motivo,
				List.of());
	}

	public Recomendacao(CartaIdentificador carta, ProdutoIdentificador produto, @Nullable BigDecimal pontuacao,
			@Nullable BigDecimal pontuacaoHistorico, @Nullable BigDecimal pontuacaoPreferencias, boolean jaComprada,
			String fonte, String motivo, List<String> criteriosAtendidos) {
		this.carta = Objects.requireNonNull(carta, "O identificador da carta é obrigatório");
		this.produto = Objects.requireNonNull(produto, "O identificador do produto é obrigatório");
		this.pontuacao = normalizarPontuacaoOpcional(pontuacao, "A pontuação");
		this.pontuacaoHistorico = normalizarPontuacaoOpcional(pontuacaoHistorico, "A pontuação de histórico");
		this.pontuacaoPreferencias = normalizarPontuacaoOpcional(pontuacaoPreferencias, "A pontuação de preferências");
		this.jaComprada = jaComprada;
		Objects.requireNonNull(fonte, "A fonte da recomendação é obrigatória");
		var fonteLimpa = fonte.trim();
		Validate.notBlank(fonteLimpa, "A fonte da recomendação é obrigatória");
		this.fonte = fonteLimpa;
		Objects.requireNonNull(motivo, "O motivo da recomendação é obrigatório");
		var motivoLimpo = motivo.trim();
		Validate.notBlank(motivoLimpo, "O motivo da recomendação é obrigatório");
		this.motivo = motivoLimpo;
		Objects.requireNonNull(criteriosAtendidos, "A lista de critérios atendidos não pode ser nula");
		this.criteriosAtendidos = List.copyOf(criteriosAtendidos);
	}

	private static @Nullable BigDecimal normalizarPontuacaoOpcional(@Nullable BigDecimal valor, String campo) {
		if (valor == null) {
			return null;
		}
		Validate.isTrue(valor.compareTo(BigDecimal.ZERO) >= 0 && valor.compareTo(BigDecimal.ONE) <= 0,
				"%s deve estar entre 0.00 e 1.00", campo);
		return valor.setScale(2, RoundingMode.HALF_UP);
	}

	public CartaIdentificador getCarta() {
		return carta;
	}

	public ProdutoIdentificador getProduto() {
		return produto;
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

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (Recomendacao) objeto;
		return jaComprada == outro.jaComprada && carta.equals(outro.carta) && produto.equals(outro.produto)
				&& Objects.equals(pontuacao, outro.pontuacao)
				&& Objects.equals(pontuacaoHistorico, outro.pontuacaoHistorico)
				&& Objects.equals(pontuacaoPreferencias, outro.pontuacaoPreferencias) && fonte.equals(outro.fonte)
				&& motivo.equals(outro.motivo) && criteriosAtendidos.equals(outro.criteriosAtendidos);
	}

	@Override
	public int hashCode() {
		return Objects.hash(carta, produto, pontuacao, pontuacaoHistorico, pontuacaoPreferencias, jaComprada, fonte,
				motivo, criteriosAtendidos);
	}
}

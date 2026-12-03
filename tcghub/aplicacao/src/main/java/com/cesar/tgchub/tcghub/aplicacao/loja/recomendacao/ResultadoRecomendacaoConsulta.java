package com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

public final class ResultadoRecomendacaoConsulta {
	private final String fonte;
	private final BigDecimal pesoHistorico;
	private final BigDecimal pesoPreferencias;
	private final @Nullable String colecaoFavorita;
	private final @Nullable String categoriaMaisComprada;
	private final @Nullable String faixaPrecoPreferida;
	private final @Nullable BigDecimal precoMedioHistorico;
	private final PreferenciasUsuarioProjecao preferencias;
	private final List<RecomendacaoResumoProjecao> recomendacoes;
	private final OpcoesFiltroRecomendacao opcoesFiltro;

	public ResultadoRecomendacaoConsulta(String fonte, BigDecimal pesoHistorico, BigDecimal pesoPreferencias,
			@Nullable String colecaoFavorita, @Nullable String categoriaMaisComprada,
			@Nullable String faixaPrecoPreferida, @Nullable BigDecimal precoMedioHistorico,
			PreferenciasUsuarioProjecao preferencias, List<RecomendacaoResumoProjecao> recomendacoes,
			OpcoesFiltroRecomendacao opcoesFiltro) {
		this.fonte = Validate.notBlank(Objects.requireNonNull(fonte, "A fonte é obrigatória").trim());
		this.pesoHistorico = Objects.requireNonNull(pesoHistorico, "O peso do histórico é obrigatório").setScale(2,
				RoundingMode.HALF_UP);
		this.pesoPreferencias = Objects.requireNonNull(pesoPreferencias, "O peso das preferências é obrigatório")
				.setScale(2, RoundingMode.HALF_UP);
		this.colecaoFavorita = colecaoFavorita;
		this.categoriaMaisComprada = categoriaMaisComprada;
		this.faixaPrecoPreferida = faixaPrecoPreferida;
		this.precoMedioHistorico = precoMedioHistorico == null ? null
				: precoMedioHistorico.setScale(2, RoundingMode.HALF_UP);
		this.preferencias = Objects.requireNonNull(preferencias, "As preferências são obrigatórias");
		this.recomendacoes = List
				.copyOf(Objects.requireNonNull(recomendacoes, "A lista de recomendações não pode ser nula"));
		this.opcoesFiltro = Objects.requireNonNull(opcoesFiltro, "As opções de filtro são obrigatórias");
	}

	public String getFonte() {
		return fonte;
	}

	public BigDecimal getPesoHistorico() {
		return pesoHistorico;
	}

	public BigDecimal getPesoPreferencias() {
		return pesoPreferencias;
	}

	public @Nullable String getColecaoFavorita() {
		return colecaoFavorita;
	}

	public @Nullable String getCategoriaMaisComprada() {
		return categoriaMaisComprada;
	}

	public @Nullable String getFaixaPrecoPreferida() {
		return faixaPrecoPreferida;
	}

	public @Nullable BigDecimal getPrecoMedioHistorico() {
		return precoMedioHistorico;
	}

	public PreferenciasUsuarioProjecao getPreferencias() {
		return preferencias;
	}

	public List<RecomendacaoResumoProjecao> getRecomendacoes() {
		return recomendacoes;
	}

	public OpcoesFiltroRecomendacao getOpcoesFiltro() {
		return opcoesFiltro;
	}
}

package com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PreferenciasUsuario;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

public final class PreferenciasUsuarioProjecao implements IProjecao<PreferenciasUsuario> {
	private final boolean cadastradas;
	private final List<String> colecoes;
	private final List<String> cores;
	private final List<String> tipos;
	private final List<String> raridades;
	private final @Nullable BigDecimal precoMinimo;
	private final @Nullable BigDecimal precoMaximo;

	public PreferenciasUsuarioProjecao(boolean cadastradas, List<String> colecoes, List<String> cores,
			List<String> tipos, List<String> raridades, @Nullable BigDecimal precoMinimo,
			@Nullable BigDecimal precoMaximo) {
		this.cadastradas = cadastradas;
		this.colecoes = List.copyOf(Objects.requireNonNull(colecoes, "As coleções não podem ser nulas"));
		this.cores = List.copyOf(Objects.requireNonNull(cores, "As cores não podem ser nulas"));
		this.tipos = List.copyOf(Objects.requireNonNull(tipos, "Os tipos não podem ser nulos"));
		this.raridades = List.copyOf(Objects.requireNonNull(raridades, "As raridades não podem ser nulas"));
		this.precoMinimo = precoMinimo == null ? null : precoMinimo.setScale(2, RoundingMode.HALF_UP);
		this.precoMaximo = precoMaximo == null ? null : precoMaximo.setScale(2, RoundingMode.HALF_UP);
	}

	public static PreferenciasUsuarioProjecao de(PreferenciasUsuario preferencias) {
		Objects.requireNonNull(preferencias, "As preferências são obrigatórias");
		var faixa = preferencias.getFaixaPreco();
		return new PreferenciasUsuarioProjecao(preferencias.getIdentificador().isPresent(),
				preferencias.getColecoes().stream().map(Object::toString).toList(),
				preferencias.getCores().stream().map(Object::toString).toList(),
				preferencias.getTipos().stream().map(Object::toString).toList(),
				preferencias.getRaridades().stream().map(Object::toString).toList(),
				faixa.map(f -> f.getMinimo()).orElse(null),
				faixa.map(f -> f.getMaximo()).orElse(null));
	}

	public static PreferenciasUsuarioProjecao vazia() {
		return new PreferenciasUsuarioProjecao(false, List.of(), List.of(), List.of(), List.of(), null, null);
	}

	public boolean isCadastradas() {
		return cadastradas;
	}

	public List<String> getColecoes() {
		return colecoes;
	}

	public List<String> getCores() {
		return cores;
	}

	public List<String> getTipos() {
		return tipos;
	}

	public List<String> getRaridades() {
		return raridades;
	}

	public @Nullable BigDecimal getPrecoMinimo() {
		return precoMinimo;
	}

	public @Nullable BigDecimal getPrecoMaximo() {
		return precoMaximo;
	}
}

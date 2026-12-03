package com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao;

import java.util.List;
import java.util.Objects;

public final class OpcoesFiltroRecomendacao {
	private final List<String> colecoes;
	private final List<String> cores;
	private final List<String> raridades;
	private final List<String> tipos;

	public OpcoesFiltroRecomendacao(List<String> colecoes, List<String> cores, List<String> raridades,
			List<String> tipos) {
		this.colecoes = List.copyOf(Objects.requireNonNull(colecoes, "As coleções não podem ser nulas"));
		this.cores = List.copyOf(Objects.requireNonNull(cores, "As cores não podem ser nulas"));
		this.raridades = List.copyOf(Objects.requireNonNull(raridades, "As raridades não podem ser nulas"));
		this.tipos = List.copyOf(Objects.requireNonNull(tipos, "Os tipos não podem ser nulos"));
	}

	public static OpcoesFiltroRecomendacao vazias() {
		return new OpcoesFiltroRecomendacao(List.of(), List.of(), List.of(), List.of());
	}

	public List<String> getColecoes() {
		return colecoes;
	}

	public List<String> getCores() {
		return cores;
	}

	public List<String> getRaridades() {
		return raridades;
	}

	public List<String> getTipos() {
		return tipos;
	}
}

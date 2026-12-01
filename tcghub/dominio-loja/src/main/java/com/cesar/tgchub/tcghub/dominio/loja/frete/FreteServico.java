package com.cesar.tgchub.tcghub.dominio.loja.frete;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.loja.frete.spi.IRegraTarifaFreteRepositorio;

public final class FreteServico {
	public static final String SEM_TARIFA_DISPONIVEL_MENSAGEM = "Não existe tarifa disponível para o CEP e peso informados";

	private final IRegraTarifaFreteRepositorio repositorio;

	public FreteServico(IRegraTarifaFreteRepositorio repositorio) {
		this.repositorio = Objects.requireNonNull(repositorio, "O repositório de tarifas de frete é obrigatório");
	}

	public TarifaFrete calcular(String cep, int pesoGramas, ModalidadeFrete modalidade) {
		RegraTarifaFrete.normalizarCepDigitos(cep, "O CEP de destino é obrigatório");
		Validate.isTrue(pesoGramas > 0, "O peso total para cálculo do frete deve ser positivo");
		Objects.requireNonNull(modalidade, "A modalidade de frete é obrigatória");

		return repositorio.listarAtivas().stream()
				.filter(regra -> regra.aplicaPara(cep, pesoGramas, modalidade))
				.min(Comparator.comparingInt(RegraTarifaFrete::getPesoMaximoGramas)
						.thenComparing(RegraTarifaFrete::getValor))
				.map(RegraTarifaFrete::paraTarifaFrete)
				.orElseThrow(() -> new IllegalArgumentException(SEM_TARIFA_DISPONIVEL_MENSAGEM));
	}

	public List<TarifaFrete> simularOpcoes(String cep, int pesoGramas) {
		RegraTarifaFrete.normalizarCepDigitos(cep, "O CEP de destino é obrigatório");
		Validate.isTrue(pesoGramas > 0, "O peso total para cálculo do frete deve ser positivo");

		var ativas = repositorio.listarAtivas();
		var opcoes = new ArrayList<TarifaFrete>();
		for (var modalidade : ModalidadeFrete.values()) {
			ativas.stream()
					.filter(regra -> regra.aplicaPara(cep, pesoGramas, modalidade))
					.min(Comparator.comparingInt(RegraTarifaFrete::getPesoMaximoGramas)
							.thenComparing(RegraTarifaFrete::getValor))
					.map(RegraTarifaFrete::paraTarifaFrete)
					.ifPresent(opcoes::add);
		}
		Validate.isTrue(!opcoes.isEmpty(), SEM_TARIFA_DISPONIVEL_MENSAGEM);
		return List.copyOf(opcoes);
	}
}

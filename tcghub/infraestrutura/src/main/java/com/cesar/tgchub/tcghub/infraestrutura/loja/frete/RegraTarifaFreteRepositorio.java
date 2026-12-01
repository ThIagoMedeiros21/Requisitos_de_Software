package com.cesar.tgchub.tcghub.infraestrutura.loja.frete;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.loja.frete.RegraTarifaFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.RegraTarifaFreteIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.frete.spi.IRegraTarifaFreteRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class RegraTarifaFreteRepositorio extends
		AgregadoRepositorioAbstrato<RegraTarifaFreteIdentificador, RegraTarifaFrete, Long, RegraTarifaFreteJpa>
		implements IRegraTarifaFreteRepositorio {
	private static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe tarifa de frete com o identificador %s";

	private final IRegraTarifaFreteRepositorioJpa repositorioJpa;

	public RegraTarifaFreteRepositorio(IRegraTarifaFreteRepositorioJpa repositorioJpa) {
		super(repositorioJpa, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected RegraTarifaFreteJpa paraJpa(RegraTarifaFrete agregado) {
		Objects.requireNonNull(agregado);

		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		if (identificador != null) {
			var existente = repositorioJpa.findById(identificador).orElseThrow(
					() -> new AgregadoInexistenteExcecao(
							IDENTIFICADOR_INEXISTENTE_MODELO.formatted(agregado.getIdentificador().orElseThrow())));
			existente.atualizar(agregado.getCepInicio(), agregado.getCepFim(), agregado.getPesoMaximoGramas(),
					agregado.getModalidade(), agregado.getValor(), agregado.getPrazoDias(), agregado.isAtiva());
			return existente;
		}
		return new RegraTarifaFreteJpa(null, agregado.getCepInicio(), agregado.getCepFim(),
				agregado.getPesoMaximoGramas(), agregado.getModalidade(), agregado.getValor(), agregado.getPrazoDias(),
				agregado.isAtiva());
	}

	@Override
	protected RegraTarifaFrete paraAgregado(RegraTarifaFreteJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var identificador = new RegraTarifaFreteIdentificador(
				Objects.requireNonNull(agregadoJpa.getIdentificador()).toString());
		return new RegraTarifaFrete(Optional.of(identificador), agregadoJpa.getCepInicio(), agregadoJpa.getCepFim(),
				agregadoJpa.getPesoMaximoGramas(), agregadoJpa.getModalidade(), agregadoJpa.getValor(),
				agregadoJpa.getPrazoDias(), agregadoJpa.isAtiva());
	}

	@Override
	protected Long paraIdentificadorJpa(RegraTarifaFreteIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).orElseThrow(
				() -> new AgregadoInexistenteExcecao(IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	private static Optional<Long> converter(RegraTarifaFreteIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(RegraTarifaFreteIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public List<RegraTarifaFrete> listarAtivas() {
		return repositorioJpa.findByAtivaTrueOrderByPesoMaximoGramasAscValorAsc().stream()
				.map(this::paraAgregado)
				.toList();
	}
}

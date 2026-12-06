package com.cesar.tgchub.tcghub.infraestrutura.adm.dashboard;

import java.time.Instant;
import java.util.Objects;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.FonteSincronizacao;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi.IMarcaSincronizacaoRepositorio;

/** Marca d'água em SAN_MARCA_SINCRONIZACAO; nunca volta para trás. */
public class MarcaSincronizacaoRepositorio implements IMarcaSincronizacaoRepositorio {
	private final IMarcaSincronizacaoRepositorioJpa repositorioJpa;

	public MarcaSincronizacaoRepositorio(IMarcaSincronizacaoRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	public long ultimoId(FonteSincronizacao fonte) {
		return repositorioJpa.findById(Objects.requireNonNull(fonte)).map(MarcaSincronizacaoJpa::getUltimoId)
				.orElse(0L);
	}

	@Override
	public void registrar(FonteSincronizacao fonte, long ultimoId, Instant atualizadoEm) {
		var marca = repositorioJpa.findById(fonte).orElseGet(() -> new MarcaSincronizacaoJpa(fonte, 0, atualizadoEm));
		marca.avancar(ultimoId, atualizadoEm);
		repositorioJpa.save(marca);
	}
}

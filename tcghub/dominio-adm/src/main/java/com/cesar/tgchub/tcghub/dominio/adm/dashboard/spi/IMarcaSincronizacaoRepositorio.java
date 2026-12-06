package com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi;

import java.time.Instant;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.FonteSincronizacao;

/** Marca d'água da sincronização: o último identificador convertido de cada fonte. */
public interface IMarcaSincronizacaoRepositorio {
	/** Zero quando a fonte nunca foi lida. */
	long ultimoId(FonteSincronizacao fonte);

	void registrar(FonteSincronizacao fonte, long ultimoId, Instant atualizadoEm);
}

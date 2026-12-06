package com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi;

import java.util.List;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.aviseme.LoteDisparo;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.LoteDisparoId;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;

/** Lotes de disparo (RN003). Só inclui e lê: o lote é imutável também na persistência. */
public interface ILoteDisparoRepositorio {
	LoteDisparo incluir(LoteDisparo lote);

	Optional<LoteDisparo> buscar(LoteDisparoId identificador);

	/** Mais recentes primeiro; sem produto, todos. */
	List<LoteDisparo> listar(Optional<Sku> produto);
}

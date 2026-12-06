package com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi;

import java.util.List;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.FonteSincronizacao;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.RegistroFonte;

/**
 * Leitura das fontes da projeção analítica: pedidos e eventos do pedido (T2),
 * tentativas recusadas da loja e histórico de preço (T1). É só leitura e é
 * puxada pelo dashboard: nenhuma fonte conhece a projeção (sem Observer).
 */
public interface IFonteEventoNegocio {
	/** Registros da fonte com identificador maior que {@code ultimoId}, em ordem crescente. */
	List<RegistroFonte> ler(FonteSincronizacao fonte, long ultimoId, int limite);
}

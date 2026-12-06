package com.cesar.tgchub.tcghub.dominio.adm.produto.spi;

import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;

/**
 * Leva o estado do catálogo administrativo (fonte da verdade de preço, estoque
 * e visibilidade) para a vitrine da loja. Implementada em infraestrutura, para
 * que o dominio-adm não dependa do dominio-loja.
 */
public interface IVitrineLojaSincronizacao {
	void sincronizar(Produto produto);

	/** O produto saiu do catálogo: a vitrine deixa de vendê-lo. */
	void retirar(Sku sku);
}

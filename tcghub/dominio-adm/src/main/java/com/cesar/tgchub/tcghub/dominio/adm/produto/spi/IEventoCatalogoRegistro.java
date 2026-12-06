package com.cesar.tgchub.tcghub.dominio.adm.produto.spi;

import com.cesar.tgchub.tcghub.dominio.adm.produto.EventoCatalogo;

/**
 * Destino único dos eventos do catálogo (PrecoAlterado, ProdutoEsgotado e
 * EstoqueReposto). É um contrato explícito chamado diretamente pelos serviços,
 * sem lista de assinantes.
 */
public interface IEventoCatalogoRegistro {
	void registrar(EventoCatalogo evento);
}

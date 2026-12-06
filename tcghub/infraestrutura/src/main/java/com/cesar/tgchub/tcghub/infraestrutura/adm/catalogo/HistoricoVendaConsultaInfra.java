package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.util.Objects;

import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IHistoricoVendaConsulta;

/** RN005: o produto já foi vendido se o SKU aparece em algum item de pedido da loja. */
public class HistoricoVendaConsultaInfra implements IHistoricoVendaConsulta {
	private final IProdutoCatalogoRepositorioJpa repositorioJpa;

	public HistoricoVendaConsultaInfra(IProdutoCatalogoRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	public boolean produtoJaVendido(Sku sku) {
		Objects.requireNonNull(sku);
		return repositorioJpa.constaEmItemDePedido(sku.toString());
	}
}

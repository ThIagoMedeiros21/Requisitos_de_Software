package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IEventoCatalogoRepositorioJpa extends JpaRepository<EventoCatalogoJpa, Long> {
	List<EventoCatalogoJpa> findByProdutoSkuOrderByDataAscIdentificadorAsc(String produtoSku);
}

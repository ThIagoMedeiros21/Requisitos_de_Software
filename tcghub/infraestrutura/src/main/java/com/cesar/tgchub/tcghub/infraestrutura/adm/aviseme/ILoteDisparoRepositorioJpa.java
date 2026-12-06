package com.cesar.tgchub.tcghub.infraestrutura.adm.aviseme;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ILoteDisparoRepositorioJpa extends JpaRepository<LoteDisparoJpa, Long> {
	List<LoteDisparoJpa> findAllByOrderByDisparadoEmDescIdentificadorDesc();

	List<LoteDisparoJpa> findByProdutoSkuOrderByDisparadoEmDescIdentificadorDesc(String sku);
}

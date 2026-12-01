package com.cesar.tgchub.tcghub.infraestrutura.loja.catalogo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IProdutoLojaRepositorioJpa extends JpaRepository<ProdutoLojaJpa, Long> {
	boolean existsByCodigo(String codigo);

	Optional<ProdutoLojaJpa> findByCodigo(String codigo);

	List<ProdutoLojaJpa> findByAtivoTrueOrderByCodigoAsc();

	List<ProdutoLojaJpa> findByCartaAndAtivoTrueOrderByCodigoAsc(String carta);
}

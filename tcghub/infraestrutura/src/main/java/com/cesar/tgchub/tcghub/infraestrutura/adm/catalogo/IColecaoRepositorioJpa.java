package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IColecaoRepositorioJpa extends JpaRepository<ColecaoJpa, Long> {
	boolean existsByCodigo(String codigo);

	Optional<ColecaoJpa> findByCodigo(String codigo);

	List<ColecaoJpa> findAllByOrderByCodigoAsc();
}

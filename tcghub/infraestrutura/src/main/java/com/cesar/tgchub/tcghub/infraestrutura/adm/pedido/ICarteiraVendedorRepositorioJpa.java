package com.cesar.tgchub.tcghub.infraestrutura.adm.pedido;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ICarteiraVendedorRepositorioJpa extends JpaRepository<CarteiraVendedorJpa, Long> {
	boolean existsByCodigo(String codigo);

	Optional<CarteiraVendedorJpa> findByCodigo(String codigo);
}

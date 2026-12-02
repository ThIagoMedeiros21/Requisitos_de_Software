package com.cesar.tgchub.tcghub.infraestrutura.adm.pedido;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface IPedidoAdmRepositorioJpa extends JpaRepository<PedidoAdmJpa, Long> {
	boolean existsByNumero(String numero);

	Optional<PedidoAdmJpa> findByNumero(String numero);

	@Query("select p.identificador from PedidoAdmJpa p where p.numero = :numero")
	Optional<Long> buscarIdentificadorPorNumero(String numero);
}

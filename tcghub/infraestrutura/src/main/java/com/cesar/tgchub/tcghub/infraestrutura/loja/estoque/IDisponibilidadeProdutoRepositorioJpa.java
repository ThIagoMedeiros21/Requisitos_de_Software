package com.cesar.tgchub.tcghub.infraestrutura.loja.estoque;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IDisponibilidadeProdutoRepositorioJpa extends JpaRepository<DisponibilidadeProdutoJpa, Long> {
	boolean existsByProduto(String produto);

	Optional<DisponibilidadeProdutoJpa> findByProduto(String produto);
}

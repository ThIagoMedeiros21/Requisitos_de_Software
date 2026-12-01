package com.cesar.tgchub.tcghub.infraestrutura.loja.carrinho;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ICarrinhoRepositorioJpa extends JpaRepository<CarrinhoJpa, Long> {
	boolean existsByUsuario(String usuario);

	Optional<CarrinhoJpa> findByUsuario(String usuario);
}

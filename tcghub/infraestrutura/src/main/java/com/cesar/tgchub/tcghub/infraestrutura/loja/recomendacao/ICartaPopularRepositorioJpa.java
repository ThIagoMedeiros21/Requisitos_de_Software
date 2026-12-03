package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ICartaPopularRepositorioJpa extends JpaRepository<CartaPopularJpa, Long> {
	List<CartaPopularJpa> findByAtivoTrueOrderByPosicaoAsc();

	boolean existsByCarta(String carta);
}

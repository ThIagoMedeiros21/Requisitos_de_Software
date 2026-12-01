package com.cesar.tgchub.tcghub.infraestrutura.loja.frete;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IRegraTarifaFreteRepositorioJpa extends JpaRepository<RegraTarifaFreteJpa, Long> {
	List<RegraTarifaFreteJpa> findByAtivaTrueOrderByPesoMaximoGramasAscValorAsc();
}

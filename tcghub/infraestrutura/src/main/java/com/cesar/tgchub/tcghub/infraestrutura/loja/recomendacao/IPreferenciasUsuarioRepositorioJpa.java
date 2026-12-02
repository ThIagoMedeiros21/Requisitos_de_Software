package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IPreferenciasUsuarioRepositorioJpa extends JpaRepository<PreferenciasUsuarioJpa, Long> {
	boolean existsByUsuario(String usuario);

	Optional<PreferenciasUsuarioJpa> findByUsuario(String usuario);
}

package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ICartaRepositorioJpa extends JpaRepository<CartaJpa, Long> {
	boolean existsByCodigo(String codigo);

	Optional<CartaJpa> findByCodigo(String codigo);

	boolean existsByColecaoCodigo(String codigo);

	@Query("""
			select c
			  from CartaJpa c
			 where lower(c.codigo) like :termo escape '\\'
			    or lower(c.nome) like :termo escape '\\'
			 order by c.codigo
			""")
	List<CartaJpa> pesquisar(String termo);
}

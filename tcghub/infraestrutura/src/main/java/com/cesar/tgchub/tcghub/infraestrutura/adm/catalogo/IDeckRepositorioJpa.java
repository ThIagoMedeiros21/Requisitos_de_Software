package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface IDeckRepositorioJpa extends JpaRepository<DeckJpa, Long> {
	Optional<DeckJpa> findByNomeIgnoreCase(String nome);

	List<DeckJpa> findAllByOrderByNomeAsc();

	@Query("""
			select count(d) > 0
			  from DeckJpa d
			 where lower(d.nome) = lower(:nome)
			   and (:identificadorIgnorado is null or d.identificador <> :identificadorIgnorado)
			""")
	boolean existePorNome(String nome, @Nullable Long identificadorIgnorado);
}

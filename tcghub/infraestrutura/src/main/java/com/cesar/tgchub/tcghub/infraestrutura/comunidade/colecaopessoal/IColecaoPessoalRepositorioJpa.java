package com.cesar.tgchub.tcghub.infraestrutura.comunidade.colecaopessoal;

import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal.ColecaoPessoalProjecao;

public interface IColecaoPessoalRepositorioJpa extends JpaRepository<ColecaoPessoalJpa, Long> {
	boolean existsByUsuario(String usuario);

	Optional<ColecaoPessoalJpa> findByUsuario(String usuario);

	@Query("""
			select new com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal.ColecaoPessoalProjecao(
			       c.identificador, c.usuario, c.resumoPublico, size(c.itens), c.criadoEm, c.atualizadoEm)
			  from ColecaoPessoalJpa c
			 where (:usuario is null or lower(c.usuario) like :usuario escape '\\')
			   and (:resumoPublico is null or c.resumoPublico = :resumoPublico)
			   and (:proprietarioVisivel is null or c.resumoPublico = true or c.usuario = :proprietarioVisivel)
			""")
	Page<ColecaoPessoalProjecao> pesquisar(@Nullable String usuario, @Nullable Boolean resumoPublico,
			@Nullable String proprietarioVisivel, Pageable pageable);
}

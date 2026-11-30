package com.cesar.tgchub.tcghub.infraestrutura.comunidade.colecaopessoal;

import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CondicaoCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.IdiomaCarta;

public interface ICotacaoReferenciaRepositorioJpa extends JpaRepository<CotacaoReferenciaJpa, Long> {
	boolean existsByCartaAndIdiomaAndCondicao(String carta, IdiomaCarta idioma, CondicaoCarta condicao);

	@Query("""
			select count(c) > 0
			  from CotacaoReferenciaJpa c
			 where c.carta = :carta
			   and c.idioma = :idioma
			   and c.condicao = :condicao
			   and (:identificadorIgnorado is null or c.identificador <> :identificadorIgnorado)
			""")
	boolean existePorChaveIgnorandoIdentificador(String carta, IdiomaCarta idioma, CondicaoCarta condicao,
			@Nullable Long identificadorIgnorado);

	Optional<CotacaoReferenciaJpa> findByCartaAndIdiomaAndCondicao(String carta, IdiomaCarta idioma,
			CondicaoCarta condicao);

	List<CotacaoReferenciaJpa> findAllByOrderByCartaAscIdiomaAscCondicaoAsc();
}

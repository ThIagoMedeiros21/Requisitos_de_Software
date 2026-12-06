package com.cesar.tgchub.tcghub.infraestrutura.adm.aviseme;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface IAvisoReposicaoRepositorioJpa extends JpaRepository<AvisoReposicaoJpa, Long> {
	boolean existsByClienteAndProdutoSku(String cliente, String sku);

	Optional<AvisoReposicaoJpa> findByClienteAndProdutoSku(String cliente, String sku);

	/** Fila em ordem de atendimento (RN003): inscrição e, no empate, ordem de gravação. */
	List<AvisoReposicaoJpa> findByProdutoSkuOrderByInscritoEmAscIdentificadorAsc(String sku, Limit limite);

	long countByProdutoSku(String sku);

	@Query("select a.produto.sku, count(a) from AvisoReposicaoJpa a group by a.produto.sku order by a.produto.sku")
	List<Object[]> contarPorProduto();

	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("delete from AvisoReposicaoJpa a where a.identificador = :identificador")
	int excluirPorIdentificador(long identificador);

	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("""
			delete from AvisoReposicaoJpa a
			 where a.produto.identificador = (select p.identificador from ProdutoCatalogoJpa p where p.sku = :sku)
			""")
	int excluirPorSku(String sku);
}

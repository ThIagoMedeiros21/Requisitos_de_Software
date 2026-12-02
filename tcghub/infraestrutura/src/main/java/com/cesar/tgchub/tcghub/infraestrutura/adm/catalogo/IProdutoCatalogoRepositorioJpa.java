package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.math.BigDecimal;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.cesar.tgchub.tcghub.aplicacao.adm.catalogo.ProdutoCatalogoProjecao;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;

public interface IProdutoCatalogoRepositorioJpa extends JpaRepository<ProdutoCatalogoJpa, Long> {
	Optional<ProdutoCatalogoJpa> findBySku(String sku);

	boolean existsByColecaoCodigo(String codigo);

	long countByVisibilidade(Visibilidade visibilidade);

	@Query("""
			select count(p)
			  from ProdutoCatalogoJpa p
			 where p.estoque between :minimo and :maximo
			   and p.visibilidade <> com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade.OCULTO
			""")
	long contarComEstoqueEntre(int minimo, int maximo);

	@Query("select coalesce(sum(p.preco * p.estoque), 0) from ProdutoCatalogoJpa p")
	BigDecimal somarValorEmEstoque();

	@Query("""
			select count(p) > 0
			  from ProdutoCatalogoJpa p
			 where p.sku = :sku
			   and (:identificadorIgnorado is null or p.identificador <> :identificadorIgnorado)
			""")
	boolean existePorSku(String sku, @Nullable Long identificadorIgnorado);

	/** RN005: o SKU do catálogo é o código do produto nos itens de pedido da loja (IPE_PRODUTO_ID). */
	@Query("select count(i) > 0 from ItemPedidoJpa i where i.produto = :sku")
	boolean constaEmItemDePedido(String sku);

	@Query(value = """
			select new com.cesar.tgchub.tcghub.aplicacao.adm.catalogo.ProdutoCatalogoProjecao(
			       p.identificador, p.sku, p.nome, p.categoria, c.codigo, c.nome, ca.codigo, p.acabamento,
			       p.preco, p.precoMinimo, p.estoque, p.visibilidade, p.aviseMeHabilitado,
			       (select count(h) from HistoricoPrecoJpa h where h.produto = p),
			       (select count(a) from AjusteEstoqueJpa a where a.produto = p))
			  from ProdutoCatalogoJpa p
			  join p.colecao c
			  left join p.carta ca
			 where (:termo is null
			        or lower(p.nome) like :termo escape '\\'
			        or lower(p.sku) like :termo escape '\\'
			        or lower(ca.codigo) like :termo escape '\\')
			   and (:colecao is null or c.codigo = :colecao)
			   and (:categoria is null or p.categoria = :categoria)
			   and (:visibilidade is null or p.visibilidade = :visibilidade)
			""", countQuery = """
			select count(p)
			  from ProdutoCatalogoJpa p
			  join p.colecao c
			  left join p.carta ca
			 where (:termo is null
			        or lower(p.nome) like :termo escape '\\'
			        or lower(p.sku) like :termo escape '\\'
			        or lower(ca.codigo) like :termo escape '\\')
			   and (:colecao is null or c.codigo = :colecao)
			   and (:categoria is null or p.categoria = :categoria)
			   and (:visibilidade is null or p.visibilidade = :visibilidade)
			""")
	Page<ProdutoCatalogoProjecao> pesquisar(@Nullable String termo, @Nullable String colecao,
			@Nullable CategoriaProduto categoria, @Nullable Visibilidade visibilidade, Pageable pageable);
}

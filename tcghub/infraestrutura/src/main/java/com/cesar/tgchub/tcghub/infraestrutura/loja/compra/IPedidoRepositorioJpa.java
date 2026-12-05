package com.cesar.tgchub.tcghub.infraestrutura.loja.compra;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.cesar.tgchub.tcghub.aplicacao.loja.compra.PedidoProjecao;

public interface IPedidoRepositorioJpa extends JpaRepository<PedidoJpa, Long> {
	boolean existsByCodigo(String codigo);

	Optional<PedidoJpa> findByCodigo(String codigo);

	List<PedidoJpa> findByCompradorOrderByCriadoEmDesc(String comprador);

	List<PedidoJpa> findByStatusAndExpiraEmBefore(String status, Instant agora);

	@Query("""
			select i
			  from ItemPedidoJpa i
			 where i.pedido.codigo = :pedidoCodigo
			 order by i.indice asc
			""")
	List<ItemPedidoJpa> listarItensPorPedidoCodigo(String pedidoCodigo);

	@Query("""
			select new com.cesar.tgchub.tcghub.aplicacao.loja.compra.PedidoProjecao(
			       p.codigo, p.comprador, p.destinatario, p.tipo, p.status, p.metodoPagamentoAtual,
			       p.subtotalProdutos, p.valorFrete, p.valorDesconto, p.valorTotal,
			       p.freteModalidade, p.fretePrazoDias,
			       coalesce(e.status, 'AGUARDANDO_PAGAMENTO'), e.codigoRastreio,
			       size(p.itens), p.criadoEm, p.expiraEm, p.pagoEm)
			  from PedidoJpa p
			  left join p.envio e
			 where (:compradorVisivel is null or p.comprador = :compradorVisivel)
			   and (:status is null or upper(p.status) = :status)
			   and (:termo is null
			        or lower(p.codigo) like :termo escape '\\'
			        or lower(p.comprador) like :termo escape '\\'
			        or lower(coalesce(e.codigoRastreio, '')) like :termo escape '\\')
			""")
	Page<PedidoProjecao> pesquisar(@Nullable String compradorVisivel, @Nullable String status, @Nullable String termo,
			Pageable pageable);
}

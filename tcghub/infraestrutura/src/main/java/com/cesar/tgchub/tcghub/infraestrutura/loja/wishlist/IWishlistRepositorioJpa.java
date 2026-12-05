package com.cesar.tgchub.tcghub.infraestrutura.loja.wishlist;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface IWishlistRepositorioJpa extends JpaRepository<WishlistJpa, Long> {
	boolean existsByCodigo(String codigo);

	Optional<WishlistJpa> findByCodigo(String codigo);

	boolean existsByUsuario(String usuario);

	Optional<WishlistJpa> findByUsuario(String usuario);

	boolean existsByTokenPublico(String tokenPublico);

	Optional<WishlistJpa> findByTokenPublico(String tokenPublico);

	@Query("""
			select count(w) > 0
			  from WishlistJpa w
			  join w.itens i
			  join i.reservas r
			 where r.pedido = :pedidoCodigo
			""")
	boolean existsByPedidoPresente(String pedidoCodigo);

	@Query("""
			select distinct w
			  from WishlistJpa w
			  join w.itens i
			  join i.reservas r
			 where r.pedido = :pedidoCodigo
			""")
	Optional<WishlistJpa> findByPedidoPresente(String pedidoCodigo);
}

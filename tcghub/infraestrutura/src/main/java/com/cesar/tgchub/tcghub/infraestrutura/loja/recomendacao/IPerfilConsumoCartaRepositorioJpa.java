package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IPerfilConsumoCartaRepositorioJpa extends JpaRepository<PerfilConsumoCartaJpa, Long> {
	List<PerfilConsumoCartaJpa> findByUsuarioOrderByAtualizadoEmDesc(String usuario);

	boolean existsByUsuarioAndPedidoAndCarta(String usuario, String pedido, String carta);

	Optional<PerfilConsumoCartaJpa> findByUsuarioAndPedidoAndCarta(String usuario, String pedido, String carta);
}

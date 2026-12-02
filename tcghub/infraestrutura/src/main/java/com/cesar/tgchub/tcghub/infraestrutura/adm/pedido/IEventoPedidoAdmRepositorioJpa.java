package com.cesar.tgchub.tcghub.infraestrutura.adm.pedido;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface IEventoPedidoAdmRepositorioJpa extends JpaRepository<EventoPedidoAdmJpa, Long> {
	@Query("select count(e) > 0 from EventoPedidoAdmJpa e where e.pedido.numero = :numero and e.tipo = :tipo")
	boolean existePorPedidoETipo(String numero, String tipo);

	@Query("select e from EventoPedidoAdmJpa e where e.pedido.numero = :numero order by e.data asc")
	List<EventoPedidoAdmJpa> listarPorPedido(String numero);
}

package com.cesar.tgchub.tcghub.dominio.adm.pedido.spi;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.cesar.tgchub.tcghub.dominio.adm.pedido.ClientePedido;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.NumeroPedido;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.ResumoPedidoLoja;

/**
 * Leitura dos dados do pedido que pertencem à loja (decisão D2). Mantém o
 * dominio-adm sem dependência do dominio-loja: a implementação fica em
 * infraestrutura.
 */
public interface IPedidoLojaConsulta {
	/** RN001: cliente, itens, valores e endereço de entrega do pedido. */
	Optional<ResumoPedidoLoja> consultar(NumeroPedido numero);

	/** RN002: cliente de cada pedido da listagem. */
	Map<NumeroPedido, ClientePedido> clientes(Collection<NumeroPedido> numeros);

	/** RN002: pedidos cujo cliente tem o termo no nome ou no e-mail, sem diferenciar maiúsculas. */
	Set<NumeroPedido> buscarPorCliente(String termo);

	/** Números de todos os pedidos da loja, para a carga retroativa da visão administrativa. */
	List<NumeroPedido> listarNumeros();
}

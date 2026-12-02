package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.util.Optional;

/**
 * Strategy da T2 (AGENTS.md §5): cancelamento, reembolso e estorno devolvem a
 * custódia e o estoque, mas diferem na pré-condição (RN005, RN006), nos status
 * finais do pedido e do pagamento e no evento disparado. O contexto é
 * {@link EncerramentoFinanceiroPedidoServico}, que escolhe a estratégia pelo
 * tipo, sem switch.
 */
public interface IEncerramentoFinanceiroPedidoStrategy {
	TipoEncerramentoFinanceiro tipo();

	/** Rejeita o encerramento se o pedido não puder ser encerrado desta forma. */
	void validar(PedidoAdm pedido, Optional<String> motivo);

	StatusPedidoAdm statusFinal();

	StatusPagamentoAdm statusPagamentoFinal(PedidoAdm pedido);

	Optional<TipoEventoPedidoAdm> evento();
}

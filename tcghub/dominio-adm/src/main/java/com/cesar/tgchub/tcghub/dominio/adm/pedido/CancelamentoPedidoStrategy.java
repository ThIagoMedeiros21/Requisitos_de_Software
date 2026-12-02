package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

/**
 * Cancelamento (RN006, RN007): só antes do envio. Pedido CRIADO é cancelado sem
 * custódia; pedido PAGO tem a custódia devolvida e o pagamento reembolsado.
 * Pedido ENVIADO ou ENTREGUE só pode ser reembolsado (decisão D6).
 */
public final class CancelamentoPedidoStrategy implements IEncerramentoFinanceiroPedidoStrategy {
	public static final String ENTREGUE_SO_REEMBOLSA = "Pedido entregue só pode ser reembolsado";
	public static final String ENVIADO_SO_REEMBOLSA = "Pedido enviado só pode ser reembolsado";

	@Override
	public TipoEncerramentoFinanceiro tipo() {
		return TipoEncerramentoFinanceiro.CANCELAMENTO;
	}

	@Override
	public void validar(PedidoAdm pedido, Optional<String> motivo) {
		Objects.requireNonNull(pedido);
		Objects.requireNonNull(motivo);
		RegrasEncerramento.exigirNaoEncerrado(pedido);
		Validate.validState(pedido.getStatus() != StatusPedidoAdm.ENTREGUE, ENTREGUE_SO_REEMBOLSA);
		Validate.validState(pedido.getStatus() != StatusPedidoAdm.ENVIADO, ENVIADO_SO_REEMBOLSA);
	}

	@Override
	public StatusPedidoAdm statusFinal() {
		return StatusPedidoAdm.CANCELADO;
	}

	@Override
	public StatusPagamentoAdm statusPagamentoFinal(PedidoAdm pedido) {
		return pedido.getStatus().pagoNoFluxo() ? StatusPagamentoAdm.REEMBOLSADO : StatusPagamentoAdm.PENDENTE;
	}

	@Override
	public Optional<TipoEventoPedidoAdm> evento() {
		return Optional.of(TipoEventoPedidoAdm.PEDIDO_CANCELADO);
	}
}

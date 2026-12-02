package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

/**
 * Estorno (RN005): o meio de pagamento revogou a transação de um pedido PAGO,
 * ENVIADO ou ENTREGUE. O pedido passa a ESTORNADO, o pagamento a REVOGADO e o
 * evento TransacaoRevogada é disparado. Executado pelo sistema, sem
 * administrador (RN009).
 */
public final class EstornoPedidoStrategy implements IEncerramentoFinanceiroPedidoStrategy {
	public static final String APENAS_PAGO_ESTORNA = "Apenas pedidos pagos podem ser estornados";

	@Override
	public TipoEncerramentoFinanceiro tipo() {
		return TipoEncerramentoFinanceiro.ESTORNO;
	}

	@Override
	public void validar(PedidoAdm pedido, Optional<String> motivo) {
		Objects.requireNonNull(pedido);
		Objects.requireNonNull(motivo);
		RegrasEncerramento.exigirNaoEncerrado(pedido);
		Validate.validState(pedido.getStatus().pagoNoFluxo(), APENAS_PAGO_ESTORNA);
	}

	@Override
	public StatusPedidoAdm statusFinal() {
		return StatusPedidoAdm.ESTORNADO;
	}

	@Override
	public StatusPagamentoAdm statusPagamentoFinal(PedidoAdm pedido) {
		return StatusPagamentoAdm.REVOGADO;
	}

	@Override
	public Optional<TipoEventoPedidoAdm> evento() {
		return Optional.of(TipoEventoPedidoAdm.TRANSACAO_REVOGADA);
	}
}

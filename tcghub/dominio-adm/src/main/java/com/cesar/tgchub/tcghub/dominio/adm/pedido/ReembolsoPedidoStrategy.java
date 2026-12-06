package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

/**
 * Reembolso (RN005, RN006): pedido PAGO, ENVIADO ou ENTREGUE, com motivo. O
 * pedido e o pagamento passam a REEMBOLSADO e o evento PedidoReembolsado é
 * disparado. Um pedido já reembolsado não é reembolsado de novo.
 */
public final class ReembolsoPedidoStrategy implements IEncerramentoFinanceiroPedidoStrategy {
	public static final String MOTIVO_OBRIGATORIO = "O motivo do reembolso é obrigatório";
	public static final String APENAS_PAGO_REEMBOLSA = "Apenas pedidos pagos podem ser reembolsados";

	@Override
	public TipoEncerramentoFinanceiro tipo() {
		return TipoEncerramentoFinanceiro.REEMBOLSO;
	}

	@Override
	public void validar(PedidoAdm pedido, Optional<String> motivo) {
		Objects.requireNonNull(pedido);
		RegrasEncerramento.exigirNaoEncerrado(pedido);
		Validate.validState(pedido.getStatus().pagoNoFluxo(), APENAS_PAGO_REEMBOLSA);
		Validate.isTrue(Objects.requireNonNull(motivo).filter(m -> !m.isBlank()).isPresent(), MOTIVO_OBRIGATORIO);
	}

	@Override
	public StatusPedidoAdm statusFinal() {
		return StatusPedidoAdm.REEMBOLSADO;
	}

	@Override
	public StatusPagamentoAdm statusPagamentoFinal(PedidoAdm pedido) {
		return StatusPagamentoAdm.REEMBOLSADO;
	}

	@Override
	public Optional<TipoEventoPedidoAdm> evento() {
		return Optional.of(TipoEventoPedidoAdm.PEDIDO_REEMBOLSADO);
	}
}

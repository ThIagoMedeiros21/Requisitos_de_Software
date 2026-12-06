package com.cesar.tgchub.tcghub.dominio.adm.pedido.spi;

import com.cesar.tgchub.tcghub.dominio.adm.pedido.EventoRastreio;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.NumeroPedido;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.TipoEncerramentoFinanceiro;

/**
 * Leva à loja as decisões do administrador (decisão D1), para o cliente
 * acompanhar o pedido. A implementação fica em infraestrutura e não altera o
 * domínio da loja.
 */
public interface IPedidoLojaSincronizacao {
	void postarEnvio(NumeroPedido numero, String codigoRastreio);

	/** Evento de rastreio depois da postagem: o envio da loja passa a "em trânsito". */
	void registrarTransito(NumeroPedido numero, EventoRastreio evento);

	void marcarEntregue(NumeroPedido numero);

	/** Encerramento financeiro; {@code estavaPago} indica se havia pagamento a devolver. */
	void encerrar(NumeroPedido numero, TipoEncerramentoFinanceiro tipo, boolean estavaPago);
}

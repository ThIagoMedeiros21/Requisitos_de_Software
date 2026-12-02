package com.cesar.tgchub.tcghub.infraestrutura.loja.compra;

import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.pedido.EncerramentoFinanceiroPedidoServico;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.NumeroPedido;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.PedidoAdmServico;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.TipoEncerramentoFinanceiro;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoEventoObserver;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;

/**
 * Ponte da T2 (decisão D1) entre o ciclo de vida do pedido da loja e a visão
 * administrativa do pedido. O assunto observado é de Ricardo Freitas (Observer
 * exclusivo dele); do lado do adm não há assinantes: a ponte chama
 * explicitamente {@link PedidoAdmServico} e
 * {@link EncerramentoFinanceiroPedidoServico}, cujas operações de sistema são
 * idempotentes. Um pedido que o próprio administrador já encerrou é ignorado.
 */
public class PedidoAdmPedidoObserver implements IPedidoEventoObserver {
	private final IPedidoRepositorio pedidoRepositorio;
	private final PedidoAdmServico pedidoAdmServico;
	private final EncerramentoFinanceiroPedidoServico encerramentoServico;

	public PedidoAdmPedidoObserver(IPedidoRepositorio pedidoRepositorio, PedidoAdmServico pedidoAdmServico,
			EncerramentoFinanceiroPedidoServico encerramentoServico) {
		this.pedidoRepositorio = Objects.requireNonNull(pedidoRepositorio);
		this.pedidoAdmServico = Objects.requireNonNull(pedidoAdmServico);
		this.encerramentoServico = Objects.requireNonNull(encerramentoServico);
	}

	@Override
	public void aoCriarPedido(PedidoIdentificador pedido) {
		registrar(pedido);
	}

	@Override
	public void aoAprovarPagamento(PedidoIdentificador pedido) {
		registrar(pedido).ifPresent(pedidoAdmServico::aprovarPagamento);
	}

	@Override
	public void aoCancelarOuExpirarPedido(PedidoIdentificador pedido) {
		registrar(pedido).ifPresent(numero -> encerramentoServico.sincronizarEncerramentoDaLoja(numero,
				TipoEncerramentoFinanceiro.CANCELAMENTO, Optional.empty()));
	}

	@Override
	public void aoReembolsarPedido(PedidoIdentificador pedido) {
		registrar(pedido).ifPresent(numero -> encerramentoServico.sincronizarEncerramentoDaLoja(numero,
				TipoEncerramentoFinanceiro.REEMBOLSO, Optional.of(EncerramentoFinanceiroPedidoServico.MOTIVO_LOJA)));
	}

	/** Garante a visão administrativa do pedido; pedidos com código fora do padrão PED-n são ignorados. */
	private Optional<NumeroPedido> registrar(PedidoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		if (!NumeroPedido.ehNumero(identificador.toString())) {
			return Optional.empty();
		}
		var numero = new NumeroPedido(identificador.toString());
		var pedido = pedidoRepositorio.buscarPorIdentificador(identificador);
		pedidoAdmServico.registrarCriacao(numero, pedido.getComprador(), pedido.getMetodoPagamentoAtual().name(),
				pedido.getValorTotal(), pedido.getCriadoEm());
		return Optional.of(numero);
	}
}

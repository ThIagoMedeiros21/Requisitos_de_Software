package com.cesar.tgchub.tcghub.infraestrutura.adm.pedido;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Objects;
import java.util.function.UnaryOperator;

import org.springframework.beans.factory.ObjectProvider;

import com.cesar.tgchub.tcghub.dominio.adm.pedido.EventoRastreio;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.NumeroPedido;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.TipoEncerramentoFinanceiro;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoLojaSincronizacao;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Envio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.EventoPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoEventoObserver;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusEnvio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;

/**
 * Leva à loja as decisões do administrador (decisão D1), usando a API pública
 * do pedido da loja sem alterá-la. A autorização já foi verificada no adm.
 * A loja não tem cancelamento de pedido pago nem transação revogada: nesses
 * casos o pedido da loja é reembolsado, e o status exato fica no adm. O assunto
 * do Observer da loja é obtido de forma tardia para evitar o ciclo de beans
 * com a ponte loja → adm.
 */
public class PedidoLojaSincronizacaoInfra implements IPedidoLojaSincronizacao {
	private final IPedidoRepositorio pedidoRepositorio;
	private final ObjectProvider<PedidoEventoObserver> pedidoEventoObserver;
	private final Clock relogio;

	public PedidoLojaSincronizacaoInfra(IPedidoRepositorio pedidoRepositorio,
			ObjectProvider<PedidoEventoObserver> pedidoEventoObserver, Clock relogio) {
		this.pedidoRepositorio = Objects.requireNonNull(pedidoRepositorio);
		this.pedidoEventoObserver = Objects.requireNonNull(pedidoEventoObserver);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public void postarEnvio(NumeroPedido numero, String codigoRastreio) {
		Objects.requireNonNull(codigoRastreio);
		alterarSePago(numero, pedido -> pedido.postarEnvio(codigoRastreio, relogio.instant()));
	}

	/**
	 * O pedido da loja não tem transição para "em trânsito": o envio é refeito
	 * com o status EM_TRANSITO, pelos construtores públicos, e o evento de
	 * rastreio entra no histórico que o cliente vê. Só vale para envio já
	 * postado ou em trânsito.
	 */
	@Override
	public void registrarTransito(NumeroPedido numero, EventoRastreio evento) {
		Objects.requireNonNull(evento);
		alterarSePago(numero, pedido -> {
			var envio = pedido.getEnvio();
			if (envio.getStatus() != StatusEnvio.POSTADO && envio.getStatus() != StatusEnvio.EM_TRANSITO) {
				return pedido;
			}
			var emTransito = new Envio(StatusEnvio.EM_TRANSITO, envio.getCodigoRastreio(), envio.getPostadoEm(),
					envio.getEntregueEm());
			var eventos = new ArrayList<>(pedido.getEventos());
			eventos.add(new EventoPedido("ENVIO_EM_TRANSITO", "%s — %s.".formatted(evento.descricao(), evento.local()),
					evento.ocorridoEm()));
			return new Pedido(pedido.getIdentificador(), pedido.getComprador(), pedido.getDestinatario(),
					pedido.getItens(), pedido.getEnderecoEntrega(), pedido.getFrete(), emTransito,
					pedido.getTentativas(), pedido.getTentativaVigente(), eventos, pedido.getConciliacoes(),
					pedido.getTipo(), pedido.getStatus(), pedido.getMetodoPagamentoAtual(),
					pedido.getSubtotalProdutos(), pedido.getValorFrete(), pedido.getValorDesconto(),
					pedido.getValorTotal(), pedido.getCriadoEm(), pedido.getExpiraEm(), pedido.getPagoEm());
		});
	}

	@Override
	public void marcarEntregue(NumeroPedido numero) {
		alterarSePago(numero, pedido -> pedido.marcarEntregue(relogio.instant()));
	}

	@Override
	public void encerrar(NumeroPedido numero, TipoEncerramentoFinanceiro tipo, boolean estavaPago) {
		Objects.requireNonNull(tipo);
		var identificador = new PedidoIdentificador(numero.toString());
		if (!pedidoRepositorio.existePorIdentificador(identificador)) {
			return;
		}
		var pedido = pedidoRepositorio.buscarPorIdentificador(identificador);
		if (pedido.getStatus() == StatusPedido.PAGO) {
			pedidoRepositorio.alterar(pedido.reembolsar(relogio.instant()));
			pedidoEventoObserver.getObject().notificarPedidoReembolsado(identificador);
		} else if (pedido.getStatus() == StatusPedido.PENDENTE) {
			pedidoRepositorio.alterar(pedido.cancelar(relogio.instant()));
			pedidoEventoObserver.getObject().notificarPedidoCanceladoOuExpirado(identificador);
		}
	}

	private void alterarSePago(NumeroPedido numero, UnaryOperator<Pedido> comportamento) {
		var identificador = new PedidoIdentificador(Objects.requireNonNull(numero).toString());
		if (!pedidoRepositorio.existePorIdentificador(identificador)) {
			return;
		}
		var pedido = pedidoRepositorio.buscarPorIdentificador(identificador);
		if (pedido.getStatus() == StatusPedido.PAGO) {
			pedidoRepositorio.alterar(comportamento.apply(pedido));
		}
	}
}

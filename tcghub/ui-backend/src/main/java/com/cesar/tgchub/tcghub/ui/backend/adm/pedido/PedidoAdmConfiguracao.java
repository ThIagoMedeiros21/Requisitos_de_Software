package com.cesar.tgchub.tcghub.ui.backend.adm.pedido;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cesar.tgchub.tcghub.dominio.adm.carteira.CarteiraVendedorServico;
import com.cesar.tgchub.tcghub.dominio.adm.carteira.spi.ICarteiraVendedorRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.CancelamentoPedidoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.EncerramentoFinanceiroPedidoServico;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.EstornoPedidoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.IEncerramentoFinanceiroPedidoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.PedidoAdmServico;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.ReembolsoPedidoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.TipoEncerramentoFinanceiro;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IEventoPedidoAdmRegistro;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoAdmRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoLojaConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoLojaSincronizacao;
import com.cesar.tgchub.tcghub.dominio.adm.produto.MovimentacaoEstoqueServico;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Configuração da Gestão de pedidos (T2, Thiago Medeiros): as três estratégias
 * de encerramento financeiro (Strategy), a carteira do vendedor, o serviço de
 * encerramento e a carga retroativa dos pedidos que a loja já tinha antes da
 * ponte loja → adm existir.
 */
@Configuration
public class PedidoAdmConfiguracao {
	private static final Logger LOG = LoggerFactory.getLogger(PedidoAdmConfiguracao.class);

	@Bean
	CancelamentoPedidoStrategy cancelamentoPedidoStrategy() {
		return new CancelamentoPedidoStrategy();
	}

	@Bean
	ReembolsoPedidoStrategy reembolsoPedidoStrategy() {
		return new ReembolsoPedidoStrategy();
	}

	@Bean
	EstornoPedidoStrategy estornoPedidoStrategy() {
		return new EstornoPedidoStrategy();
	}

	@Bean
	CarteiraVendedorServico carteiraVendedorServico(ICarteiraVendedorRepositorio repositorio) {
		return new CarteiraVendedorServico(repositorio);
	}

	@Bean
	EncerramentoFinanceiroPedidoServico encerramentoFinanceiroPedidoServico(ISegurancaServico segurancaServico,
			IPedidoAdmRepositorio repositorio, List<IEncerramentoFinanceiroPedidoStrategy> estrategias,
			IPedidoLojaConsulta lojaConsulta, IPedidoLojaSincronizacao lojaSincronizacao,
			IEventoPedidoAdmRegistro eventoRegistro, CarteiraVendedorServico carteiraServico,
			MovimentacaoEstoqueServico movimentacaoEstoque, Clock relogio) {
		return new EncerramentoFinanceiroPedidoServico(segurancaServico, repositorio, estrategias, lojaConsulta,
				lojaSincronizacao, eventoRegistro, carteiraServico, movimentacaoEstoque, relogio);
	}

	/**
	 * Carga retroativa (decisão D1): cada pedido da loja ganha a sua visão
	 * administrativa. Pendente vira CRIADO, pago vira PAGO e cancelado vira
	 * CANCELADO. Um pedido já reembolsado na loja fica de fora, porque o seu
	 * estoque já voltou e o encerramento no adm o devolveria de novo.
	 */
	@Bean
	ApplicationListener<ApplicationReadyEvent> inicializadorPedidosAdm(IPedidoLojaConsulta lojaConsulta,
			IPedidoRepositorio pedidoLojaRepositorio, PedidoAdmServico pedidoAdmServico,
			EncerramentoFinanceiroPedidoServico encerramentoServico) {
		return evento -> {
			for (var numero : lojaConsulta.listarNumeros()) {
				try {
					var pedidoLoja = pedidoLojaRepositorio.buscarPorIdentificador(
							new PedidoIdentificador(numero.toString()));
					var status = pedidoLoja.getStatus();
					if (status == StatusPedido.REEMBOLSADO) {
						continue;
					}
					pedidoAdmServico.registrarCriacao(numero, pedidoLoja.getComprador(),
							pedidoLoja.getMetodoPagamentoAtual().name(), pedidoLoja.getValorTotal(),
							pedidoLoja.getCriadoEm());
					if (status == StatusPedido.PAGO) {
						pedidoAdmServico.aprovarPagamento(numero);
					} else if (status == StatusPedido.CANCELADO) {
						encerramentoServico.sincronizarEncerramentoDaLoja(numero,
								TipoEncerramentoFinanceiro.CANCELAMENTO, Optional.empty());
					}
				} catch (RuntimeException excecao) {
					LOG.warn("Pedido {} não entrou na gestão de pedidos: {}", numero, excecao.getMessage());
				}
			}
		};
	}
}

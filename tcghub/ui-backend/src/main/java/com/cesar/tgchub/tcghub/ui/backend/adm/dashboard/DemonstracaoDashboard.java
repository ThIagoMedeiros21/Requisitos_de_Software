package com.cesar.tgchub.tcghub.ui.backend.adm.dashboard;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.EventoNegocio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.ProdutoAnalitico;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.SincronizacaoAnaliticaServico;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.TipoEventoNegocio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.FiltroProdutoCatalogo;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;

/**
 * Semente de demonstração do dashboard (decisão D6): oito semanas de eventos
 * só na projeção analítica, com origem {@code DEMO:} e pedidos {@code DEMO-*},
 * sobre os produtos reais do catálogo. Nada é criado na loja. Cada dia usa
 * uma semente fixa, então reiniciar a aplicação não duplica nem muda os dados.
 */
final class DemonstracaoDashboard {
	static final int DIAS = 56;

	private DemonstracaoDashboard() {
	}

	static List<EventoNegocio> gerar(IProdutoRepositorio repositorio, Clock relogio) {
		var produtos = repositorio.listar(FiltroProdutoCatalogo.semFiltros()).stream()
				.filter(p -> p.getPreco().signum() > 0).toList();
		if (produtos.isEmpty()) {
			return List.of();
		}
		var hoje = LocalDate.now(relogio.withZone(SincronizacaoAnaliticaServico.ZONA));
		var eventos = new ArrayList<EventoNegocio>();
		for (var dia = hoje.minusDays(DIAS - 1); !dia.isAfter(hoje); dia = dia.plusDays(1)) {
			gerarDia(dia, hoje, produtos, eventos);
		}
		gerarPrecos(hoje, produtos, eventos);
		return eventos;
	}

	private static void gerarDia(LocalDate dia, LocalDate hoje, List<Produto> produtos, List<EventoNegocio> eventos) {
		var aleatorio = new Random(dia.toEpochDay());
		var semana = (int) (DIAS - java.time.temporal.ChronoUnit.DAYS.between(dia, hoje)) / 7;
		var fimDeSemana = dia.getDayOfWeek().getValue() >= 6;
		var pedidos = 2 + aleatorio.nextInt(4) + semana / 2 + (fimDeSemana ? 2 : 0);
		var prefixo = "DEMO:" + dia.toEpochDay() + ":";
		var sequencia = 0;
		for (var p = 0; p < pedidos; p++) {
			var pedido = "DEMO-%d-%02d".formatted(dia.toEpochDay(), p);
			eventos.add(evento(prefixo + sequencia++, TipoEventoNegocio.PEDIDO_CRIADO, dia, pedido, null, 0,
					BigDecimal.ZERO));
			var sorteio = aleatorio.nextInt(100);
			if (sorteio < 9) {
				eventos.add(evento(prefixo + sequencia++, TipoEventoNegocio.FALHA_PAGAMENTO, dia, pedido, null, 0,
						new BigDecimal(40 + aleatorio.nextInt(400))));
				continue;
			}
			if (sorteio < 13) {
				continue; // pedido abandonado, nem pago nem recusado
			}
			var itens = 1 + aleatorio.nextInt(2);
			var devolucao = aleatorio.nextInt(100);
			for (var i = 0; i < itens; i++) {
				var produto = produtos.get(aleatorio.nextInt(produtos.size()));
				var quantidade = 1 + aleatorio.nextInt(produto.getPreco().compareTo(new BigDecimal("200")) > 0 ? 1 : 3);
				var valor = produto.getPreco().multiply(BigDecimal.valueOf(quantidade));
				eventos.add(evento(prefixo + sequencia++, TipoEventoNegocio.VENDA, dia, pedido, produto, quantidade,
						valor));
				var dataDevolucao = dia.plusDays(1 + aleatorio.nextInt(3));
				if (devolucao < 6 && !dataDevolucao.isAfter(hoje)) {
					eventos.add(evento(prefixo + sequencia++, TipoEventoNegocio.REEMBOLSO, dataDevolucao, pedido,
							produto, quantidade, valor));
				} else if (devolucao == 6 && !dataDevolucao.isAfter(hoje)) {
					eventos.add(evento(prefixo + sequencia++, TipoEventoNegocio.TRANSACAO_REVOGADA, dataDevolucao,
							pedido, produto, quantidade, valor));
				}
			}
		}
	}

	/** Três alterações de preço nos quatro primeiros produtos, terminando no preço atual do catálogo. */
	private static void gerarPrecos(LocalDate hoje, List<Produto> produtos, List<EventoNegocio> eventos) {
		var aleatorio = new Random(hoje.withDayOfMonth(1).toEpochDay());
		for (var indice = 0; indice < Math.min(4, produtos.size()); indice++) {
			var produto = produtos.get(indice);
			for (var alteracao = 0; alteracao < 3; alteracao++) {
				var dia = hoje.minusDays(DIAS - 1 - (alteracao * 18L) - indice);
				var fator = alteracao == 2 ? BigDecimal.ONE
						: BigDecimal.valueOf(85 + aleatorio.nextInt(31)).movePointLeft(2);
				var preco = produto.getPreco().multiply(fator).setScale(2, RoundingMode.HALF_UP);
				eventos.add(evento("DEMO:PRECO:" + produto.getSku() + ":" + alteracao, TipoEventoNegocio.PRECO_ALTERADO,
						dia, null, produto, 0, preco));
			}
		}
	}

	private static EventoNegocio evento(String origem, TipoEventoNegocio tipo, LocalDate data,
			@org.jspecify.annotations.Nullable String pedido, @org.jspecify.annotations.Nullable Produto produto,
			int quantidade, BigDecimal valor) {
		var analitico = Optional.ofNullable(produto).map(p -> new ProdutoAnalitico(p.getSku().toString(), p.getNome(),
				Optional.of(p.getColecao().toString()), Optional.of(p.getCategoria())));
		return new EventoNegocio(origem, tipo, data, Optional.ofNullable(pedido), analitico, quantidade, valor);
	}
}

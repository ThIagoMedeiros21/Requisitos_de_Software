package com.cesar.tgchub.tcghub.dominio.adm.dashboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.RegistroFonte.ItemVendido;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.CodigoSnapshot;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.Metrica;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.SnapshotDashboard;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.TabelaDestino;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.TipoDashboard;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi.IEventoNegocioRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi.IFonteEventoNegocio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi.IMarcaSincronizacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.TipoEventoPedidoAdm;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;

/** Projeção analítica (D1, D2) e integridade do snapshot (RN007). */
class SincronizacaoAnaliticaServicoTest {
	private static final Instant DIA_16_NO_BRASIL = Instant.parse("2026-11-17T01:30:00Z");

	@Test
	void descontoEhRateadoEntreOsItensSemPerderCentavos() {
		var itens = List.of(new ItemVendido("A", "A", 1, new BigDecimal("100.00")),
				new ItemVendido("B", "B", 2, new BigDecimal("50.00")),
				new ItemVendido("C", "C", 1, new BigDecimal("50.00")));
		var valores = SincronizacaoAnaliticaServico.ratearDesconto(itens, new BigDecimal("10.00"));
		assertEquals(List.of(new BigDecimal("95.00"), new BigDecimal("47.50"), new BigDecimal("47.50")), valores);

		var semDesconto = SincronizacaoAnaliticaServico.ratearDesconto(itens, BigDecimal.ZERO);
		assertEquals(new BigDecimal("200.00"), semDesconto.stream().reduce(BigDecimal.ZERO, BigDecimal::add));
	}

	@Test
	void converteAsFontesUmaVezSoERespeitaAMarcaDagua() {
		var fonte = new FonteFalsa();
		fonte.registros.get(FonteSincronizacao.PEDIDO_CRIADO)
				.add(new RegistroFonte.PedidoCriado(1, "PED-1001", DIA_16_NO_BRASIL));
		fonte.registros.get(FonteSincronizacao.EVENTO_PEDIDO).addAll(List.of(
				new RegistroFonte.EventoPedido(1, TipoEventoPedidoAdm.PEDIDO_PAGO, "PED-1001",
						new BigDecimal("118.00"), DIA_16_NO_BRASIL,
						List.of(new ItemVendido("PRD-1", "Zoro", 2, new BigDecimal("60.00")),
								new ItemVendido("PRD-2", "Booster", 1, new BigDecimal("40.00"))),
						new BigDecimal("5.00")),
				new RegistroFonte.EventoPedido(2, TipoEventoPedidoAdm.PEDIDO_ENTREGUE, "PED-1001",
						new BigDecimal("118.00"), DIA_16_NO_BRASIL, List.of(), BigDecimal.ZERO),
				new RegistroFonte.EventoPedido(3, TipoEventoPedidoAdm.PEDIDO_CANCELADO, "PED-1002", BigDecimal.ZERO,
						DIA_16_NO_BRASIL, List.of(), BigDecimal.ZERO),
				new RegistroFonte.EventoPedido(4, TipoEventoPedidoAdm.PEDIDO_CANCELADO, "PED-1003",
						new BigDecimal("30.00"), DIA_16_NO_BRASIL, List.of(), BigDecimal.ZERO)));
		fonte.registros.get(FonteSincronizacao.FALHA_PAGAMENTO)
				.add(new RegistroFonte.FalhaPagamento(7, Optional.of("PED-1004"), new BigDecimal("70.00"),
						DIA_16_NO_BRASIL));
		fonte.registros.get(FonteSincronizacao.ALTERACAO_PRECO)
				.add(new RegistroFonte.AlteracaoPreco(3, "PRD-1", "Zoro", new BigDecimal("31.00"), DIA_16_NO_BRASIL));

		var gravados = new ArrayList<EventoNegocio>();
		var repositorio = mock(IEventoNegocioRepositorio.class);
		when(repositorio.incluirNovos(any())).thenAnswer(inv -> {
			List<EventoNegocio> novos = inv.getArgument(0);
			var origens = gravados.stream().map(EventoNegocio::origem).toList();
			var incluidos = novos.stream().filter(e -> !origens.contains(e.origem())).toList();
			gravados.addAll(incluidos);
			return incluidos.size();
		});
		var marcas = new MarcasEmMemoria();
		var servico = new SincronizacaoAnaliticaServico(fonte, marcas, repositorio, mock(IProdutoRepositorio.class),
				Clock.fixed(DIA_16_NO_BRASIL, ZoneOffset.UTC));

		assertEquals(6, servico.sincronizar());
		assertEquals(0, servico.sincronizar(), "A segunda sincronização não grava nada");
		assertEquals(3, marcas.ultimos.get(FonteSincronizacao.ALTERACAO_PRECO));
		assertEquals(4, marcas.ultimos.get(FonteSincronizacao.EVENTO_PEDIDO));

		var tipos = gravados.stream().map(EventoNegocio::tipo).toList();
		assertEquals(List.of(TipoEventoNegocio.PEDIDO_CRIADO, TipoEventoNegocio.VENDA, TipoEventoNegocio.VENDA,
				TipoEventoNegocio.REEMBOLSO, TipoEventoNegocio.FALHA_PAGAMENTO, TipoEventoNegocio.PRECO_ALTERADO),
				tipos);
		// Data local de São Paulo: 01:30 UTC do dia 17 ainda é dia 16 no Brasil.
		assertTrue(gravados.stream().allMatch(e -> e.data().equals(LocalDate.parse("2026-11-16"))));
		// D2: 100,00 de produtos com 5,00 de desconto (frete fora): 57,00 + 38,00.
		var vendas = gravados.stream().filter(e -> e.ehDoTipo(TipoEventoNegocio.VENDA)).toList();
		assertEquals(List.of(new BigDecimal("57.00"), new BigDecimal("38.00")),
				vendas.stream().map(EventoNegocio::valor).toList());
		assertEquals(List.of(2, 1), vendas.stream().map(EventoNegocio::quantidade).toList());
		// Sem produto no catálogo, coleção e categoria ficam vazias e o nome do item é mantido.
		assertEquals(Optional.empty(), vendas.getFirst().produto().orElseThrow().colecao());
		assertEquals("Zoro", vendas.getFirst().produto().orElseThrow().nome());
	}

	@Test
	void snapshotComHashAdulteradoNaoEReconstituido() {
		var filtro = FiltroDashboard.doPeriodo(new Periodo(LocalDate.parse("2026-11-16"), LocalDate.parse("2026-11-22")));
		var original = SnapshotDashboard.exportar(new CodigoSnapshot("SNAP-001"), TipoDashboard.VENDAS_RECEITA, filtro,
				Granularidade.DIA, List.of(Metrica.de("receitaLiquida", new BigDecimal("1200.00"))),
				new TabelaDestino("analitico.vendas_receita"), 6, new UsuarioIdentificador("admin"),
				DIA_16_NO_BRASIL);
		assertThrows(IllegalStateException.class,
				() -> new SnapshotDashboard(original.getCodigo(), original.getTipo(), original.getFiltro(),
						original.getGranularidade(), List.of(Metrica.de("receitaLiquida", new BigDecimal("9999.00"))),
						original.getDestino(), original.getTotalRegistros(), original.getHash(),
						original.getVersaoEsquema(), original.getExportadoEm(), original.getExportadoPor()));
		assertThrows(IllegalArgumentException.class, () -> new TabelaDestino("public.vendas"));
	}

	private static final class FonteFalsa implements IFonteEventoNegocio {
		private final EnumMap<FonteSincronizacao, List<RegistroFonte>> registros = new EnumMap<>(
				FonteSincronizacao.class);

		private FonteFalsa() {
			for (var fonte : FonteSincronizacao.values()) {
				registros.put(fonte, new ArrayList<>());
			}
		}

		@Override
		public List<RegistroFonte> ler(FonteSincronizacao fonte, long ultimoId, int limite) {
			return registros.get(fonte).stream().filter(r -> r.id() > ultimoId).limit(limite).toList();
		}
	}

	private static final class MarcasEmMemoria implements IMarcaSincronizacaoRepositorio {
		private final EnumMap<FonteSincronizacao, Long> ultimos = new EnumMap<>(FonteSincronizacao.class);

		@Override
		public long ultimoId(FonteSincronizacao fonte) {
			return ultimos.getOrDefault(fonte, 0L);
		}

		@Override
		public void registrar(FonteSincronizacao fonte, long ultimoId, Instant atualizadoEm) {
			ultimos.put(fonte, ultimoId);
		}
	}
}

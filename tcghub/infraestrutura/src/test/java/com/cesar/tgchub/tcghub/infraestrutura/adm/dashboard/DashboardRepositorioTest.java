package com.cesar.tgchub.tcghub.infraestrutura.adm.dashboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.PlatformTransactionManager;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.EventoNegocio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.FiltroDashboard;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.FonteSincronizacao;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.Granularidade;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.Periodo;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.ProdutoAnalitico;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.SincronizacaoAnaliticaServico;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.TipoEventoNegocio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.CodigoSnapshot;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.Metrica;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.SnapshotDashboard;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.TabelaDestino;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.TipoDashboard;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.ClientePedido;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.NumeroPedido;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.PedidoAdm;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.ResumoPedidoLoja;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.TipoEventoPedidoAdm;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoLojaConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.adm.pedido.EventoPedidoAdmRegistroInfra;
import com.cesar.tgchub.tcghub.infraestrutura.adm.pedido.IEventoPedidoAdmRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.adm.pedido.IPedidoAdmRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.adm.pedido.PedidoAdmRepositorio;

import jakarta.persistence.EntityManager;

/** Persistência da projeção analítica e dos snapshots do dashboard (F004). */
@DataJpaTest
class DashboardRepositorioTest {
	private static final Instant PAGO_EM = Instant.parse("2026-11-17T15:00:00Z");
	private static final Periodo PERIODO = new Periodo(LocalDate.parse("2026-11-16"), LocalDate.parse("2026-11-22"));

	@Autowired
	private IEventoNegocioRepositorioJpa eventoJpa;
	@Autowired
	private IMarcaSincronizacaoRepositorioJpa marcaJpa;
	@Autowired
	private ISnapshotDashboardRepositorioJpa snapshotJpa;
	@Autowired
	private IPedidoAdmRepositorioJpa pedidoJpa;
	@Autowired
	private IEventoPedidoAdmRepositorioJpa eventoPedidoJpa;
	@Autowired
	private EntityManager entityManager;
	@Autowired
	private PlatformTransactionManager transactionManager;

	private EventoNegocioRepositorio eventos;
	private MarcaSincronizacaoRepositorio marcas;
	private SnapshotDashboardRepositorio snapshots;

	@BeforeEach
	void configurar() {
		eventos = new EventoNegocioRepositorio(eventoJpa, transactionManager);
		marcas = new MarcaSincronizacaoRepositorio(marcaJpa);
		snapshots = new SnapshotDashboardRepositorio(snapshotJpa, transactionManager);
	}

	private static EventoNegocio venda(String origem, String data, String valor) {
		return new EventoNegocio(origem, TipoEventoNegocio.VENDA, LocalDate.parse(data), Optional.of("PED-1"),
				Optional.of(new ProdutoAnalitico("PRD-OP01-001", "Zoro Líder NM", Optional.of("OP-01"),
						Optional.of(CategoriaProduto.CARTA_AVULSA))),
				1, new BigDecimal(valor));
	}

	@Test
	void eventosSaoIncluidosUmaVezPorOrigemELidosPorPeriodo() {
		assertEquals(2, eventos.incluirNovos(List.of(venda("T:1", "2026-11-16", "10.00"),
				venda("T:2", "2026-11-25", "20.00"))));
		assertEquals(1, eventos.incluirNovos(List.of(venda("T:1", "2026-11-16", "10.00"),
				venda("T:3", "2026-11-22", "30.00"))));

		var doPeriodo = eventos.listarEntre(PERIODO.inicio(), PERIODO.fim());
		assertEquals(List.of("T:1", "T:3"), doPeriodo.stream().map(EventoNegocio::origem).toList());
		assertEquals(venda("T:1", "2026-11-16", "10.00"), doPeriodo.getFirst());
		assertEquals(1, eventos.listarProdutos().size());
		assertEquals(Optional.of("OP-01"), eventos.listarProdutos().getFirst().colecao());
	}

	@Test
	void marcaDaguaNuncaVoltaParaTras() {
		assertEquals(0, marcas.ultimoId(FonteSincronizacao.EVENTO_PEDIDO));
		marcas.registrar(FonteSincronizacao.EVENTO_PEDIDO, 15, PAGO_EM);
		marcas.registrar(FonteSincronizacao.EVENTO_PEDIDO, 9, PAGO_EM);
		assertEquals(15, marcas.ultimoId(FonteSincronizacao.EVENTO_PEDIDO));
	}

	@Test
	void snapshotEhGravadoComMetricasEOHashConfere() {
		var primeiro = snapshots.proximoCodigo();
		assertEquals(new CodigoSnapshot("SNAP-001"), primeiro);
		var snapshot = SnapshotDashboard.exportar(primeiro, TipoDashboard.VENDAS_RECEITA,
				new FiltroDashboard(PERIODO, Optional.of("OP-01"), Optional.empty(), Optional.empty()),
				Granularidade.SEMANA,
				List.of(Metrica.de("receitaLiquida", new BigDecimal("1200.00")),
						Metrica.de("ticketMedio", new BigDecimal("150.00"))),
				new TabelaDestino("analitico.vendas_receita"), 6, new UsuarioIdentificador("admin"), PAGO_EM);
		snapshots.incluir(snapshot);
		entityManager.clear();

		var lido = snapshots.buscar(primeiro).orElseThrow();
		assertEquals(snapshot.getHash(), lido.getHash());
		assertEquals(snapshot.getMetricas(), lido.getMetricas());
		assertEquals(snapshot.getFiltro(), lido.getFiltro());
		assertTrue(snapshots.existePorHash(snapshot.getHash()));
		assertFalse(snapshots.existePorHash("0".repeat(64)));
		assertEquals(new CodigoSnapshot("SNAP-002"), snapshots.proximoCodigo());
		assertEquals(1, snapshots.listar(Optional.of(TipoDashboard.VENDAS_RECEITA)).size());
		assertEquals(0, snapshots.listar(Optional.of(TipoDashboard.CATALOGO_ESTOQUE)).size());
	}

	@Test
	void sincronizacaoLePedidosEEventosDaGestaoDePedidos() {
		var numero = new NumeroPedido("PED-9301");
		var pedidos = new PedidoAdmRepositorio(pedidoJpa, transactionManager);
		pedidos.incluir(PedidoAdm.criar(numero, new UsuarioIdentificador("nami"), "PIX", new BigDecimal("75.00"),
				PAGO_EM.minusSeconds(600)));
		var pago = pedidos.buscarPorIdentificador(numero).aprovarPagamento(PAGO_EM);
		pedidos.alterar(pago);
		new EventoPedidoAdmRegistroInfra(eventoPedidoJpa, pedidoJpa)
				.registrar(pago.evento(TipoEventoPedidoAdm.PEDIDO_PAGO, PAGO_EM));

		var loja = mock(IPedidoLojaConsulta.class);
		when(loja.consultar(any())).thenReturn(Optional.of(new ResumoPedidoLoja(numero,
				new ClientePedido("Nami", "nami@tcghub.test"),
				List.of(new ResumoPedidoLoja.Item("PRD-OP01-001", "Zoro Líder NM", 2, new BigDecimal("30.00"))),
				new BigDecimal("60.00"), new BigDecimal("18.00"), new BigDecimal("3.00"), new BigDecimal("75.00"),
				new ResumoPedidoLoja.Endereco("Rua A", "10", Optional.empty(), "Centro", "Recife", "PE",
						"50000-000"))));
		var produtos = mock(IProdutoRepositorio.class);
		var servico = new SincronizacaoAnaliticaServico(new FonteEventoNegocioInfra(entityManager, loja), marcas,
				eventos, produtos, Clock.fixed(PAGO_EM, ZoneOffset.UTC));

		assertEquals(2, servico.sincronizar());
		assertEquals(0, servico.sincronizar());

		var gravados = eventos.listarEntre(PERIODO.inicio(), PERIODO.fim());
		assertEquals(List.of(TipoEventoNegocio.PEDIDO_CRIADO, TipoEventoNegocio.VENDA),
				gravados.stream().map(EventoNegocio::tipo).toList());
		var venda = gravados.get(1);
		// D2: 60,00 de produtos menos 3,00 de desconto; o frete de 18,00 fica fora.
		assertEquals(new BigDecimal("57.00"), venda.valor());
		assertEquals(2, venda.quantidade());
		assertEquals(LocalDate.parse("2026-11-17"), venda.data());
	}
}

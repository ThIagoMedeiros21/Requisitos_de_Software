package com.cesar.tgchub.tcghub.infraestrutura.adm.pedido;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.PlatformTransactionManager;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.carteira.CarteiraVendedor;
import com.cesar.tgchub.tcghub.dominio.adm.carteira.CodigoCarteira;
import com.cesar.tgchub.tcghub.dominio.adm.carteira.TipoLancamentoCarteira;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.ComprovanteEntrega;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.Despacho;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.EventoRastreio;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.NumeroPedido;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.PedidoAdm;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.ReembolsoPedidoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.StatusCustodia;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.StatusPagamentoAdm;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.StatusPedidoAdm;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.TipoEncerramentoFinanceiro;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.TipoEventoPedidoAdm;

@DataJpaTest
class PedidoAdmRepositorioTest {
	private static final Instant CRIADO_EM = Instant.parse("2026-11-20T10:00:00Z");
	private static final NumeroPedido NUMERO = new NumeroPedido("PED-9001");

	@Autowired
	private IPedidoAdmRepositorioJpa pedidoJpa;
	@Autowired
	private ICarteiraVendedorRepositorioJpa carteiraJpa;
	@Autowired
	private IEventoPedidoAdmRepositorioJpa eventoJpa;
	@Autowired
	private PlatformTransactionManager transactionManager;

	private PedidoAdmRepositorio pedidos;
	private CarteiraVendedorRepositorio carteiras;
	private EventoPedidoAdmRegistroInfra eventos;

	@BeforeEach
	void configurar() {
		pedidos = new PedidoAdmRepositorio(pedidoJpa, transactionManager);
		carteiras = new CarteiraVendedorRepositorio(carteiraJpa, transactionManager);
		eventos = new EventoPedidoAdmRegistroInfra(eventoJpa, pedidoJpa);
	}

	private PedidoAdm novoPedido(NumeroPedido numero, Instant criadoEm) {
		return pedidos.incluir(PedidoAdm.criar(numero, new UsuarioIdentificador("nami"), "PIX",
				new BigDecimal("68.00"), criadoEm));
	}

	@Test
	void gravaOCicloCompletoDoPedidoComRastreioComprovanteEEncerramento() {
		novoPedido(NUMERO, CRIADO_EM);
		var pago = pedidos.buscarPorIdentificador(NUMERO).aprovarPagamento(CRIADO_EM.plusSeconds(600));
		pedidos.alterar(pago);
		var enviado = pago.despachar(new Despacho("Correios", "BR123456789BR", LocalDate.parse("2026-11-21"),
				LocalDate.parse("2026-11-28")));
		pedidos.alterar(enviado);
		pedidos.alterar(pedidos.buscarPorIdentificador(NUMERO)
				.registrarRastreio(new EventoRastreio("Objeto postado", "Recife - PE", Instant.parse("2026-11-21T09:00:00Z"))));
		pedidos.alterar(pedidos.buscarPorIdentificador(NUMERO)
				.registrarRastreio(new EventoRastreio("Objeto em trânsito", "Curitiba - PR",
						Instant.parse("2026-11-23T09:00:00Z"))));
		pedidos.alterar(pedidos.buscarPorIdentificador(NUMERO).confirmarEntrega(
				new ComprovanteEntrega("Nami", Instant.parse("2026-11-28T14:30:00Z"), "data:image/png;base64,AAAA")));

		var entregue = pedidos.buscarPorIdentificador(NUMERO);
		assertEquals(StatusPedidoAdm.ENTREGUE, entregue.getStatus());
		assertEquals(StatusCustodia.LIBERADA, entregue.getCustodia().orElseThrow().status());
		assertEquals(List.of("Objeto postado", "Objeto em trânsito"),
				entregue.getRastreio().stream().map(EventoRastreio::descricao).toList());
		assertEquals("BR123456789BR", entregue.getDespacho().orElseThrow().codigoRastreio());
		assertEquals("Nami", entregue.getComprovante().orElseThrow().recebedor());

		var resultado = entregue.encerrar(new ReembolsoPedidoStrategy(), Optional.of("Produto com defeito"),
				Optional.of(new UsuarioIdentificador("a")), Instant.parse("2026-11-30T10:00:00Z"));
		pedidos.alterar(resultado.pedido());
		var reembolsado = pedidos.buscarPorIdentificador(NUMERO);
		assertEquals(StatusPedidoAdm.REEMBOLSADO, reembolsado.getStatus());
		assertEquals(StatusPagamentoAdm.REEMBOLSADO, reembolsado.getStatusPagamento());
		assertEquals(StatusCustodia.DEVOLVIDA, reembolsado.getCustodia().orElseThrow().status());
		var encerramento = reembolsado.getEncerramento().orElseThrow();
		assertEquals(TipoEncerramentoFinanceiro.REEMBOLSO, encerramento.tipo());
		assertEquals(Optional.of("Produto com defeito"), encerramento.motivo());
		assertEquals(2, reembolsado.getRastreio().size());
	}

	@Test
	void listaPorPeriodoDeCriacaoEIdentificaPorNumero() {
		novoPedido(new NumeroPedido("PED-9101"), Instant.parse("2026-11-01T12:00:00Z"));
		novoPedido(new NumeroPedido("PED-9102"), Instant.parse("2026-11-15T12:00:00Z"));

		var noPeriodo = pedidos.listarCriadosEntre(Optional.of(Instant.parse("2026-11-10T00:00:00Z")),
				Optional.of(Instant.parse("2026-11-21T00:00:00Z")));
		assertEquals(List.of("PED-9102"), noPeriodo.stream().map(p -> p.getNumero().toString())
				.filter(n -> n.startsWith("PED-91")).toList());
		assertTrue(pedidos.existePorIdentificador(new NumeroPedido("PED-9101")));
		assertFalse(pedidos.existePorIdentificador(new NumeroPedido("PED-9999")));
	}

	@Test
	void carteiraAcumulaLancamentosSemDuplicarPorPedido() {
		var carteira = carteiras.incluir(CarteiraVendedor.abrir(CodigoCarteira.PRINCIPAL)
				.creditarEntrega("PED-9201", new BigDecimal("68.00"), CRIADO_EM));
		carteiras.alterar(carteira.creditarEntrega("PED-9201", new BigDecimal("68.00"), CRIADO_EM)
				.debitarReembolso("PED-9201", new BigDecimal("68.00"), CRIADO_EM.plusSeconds(60)));

		var lida = carteiras.buscarPorIdentificador(CodigoCarteira.PRINCIPAL);
		assertEquals(new BigDecimal("0.00"), lida.getSaldo());
		assertEquals(List.of(TipoLancamentoCarteira.CREDITO_ENTREGA, TipoLancamentoCarteira.DEBITO_REEMBOLSO),
				lida.getLancamentos().stream().map(l -> l.tipo()).toList());
	}

	@Test
	void registraCadaEventoNoMaximoUmaVezPorPedido() {
		var pedido = novoPedido(new NumeroPedido("PED-9301"), CRIADO_EM);
		var evento = pedido.evento(TipoEventoPedidoAdm.PEDIDO_PAGO, CRIADO_EM);
		eventos.registrar(evento);
		eventos.registrar(evento);

		var gravados = eventoJpa.listarPorPedido("PED-9301");
		assertEquals(1, gravados.size());
		assertEquals("PedidoPago", gravados.get(0).getTipo());
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.carteira.CarteiraVendedorServico;
import com.cesar.tgchub.tcghub.dominio.adm.carteira.spi.ICarteiraVendedorRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IEventoPedidoAdmRegistro;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoAdmRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoLojaConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoLojaSincronizacao;
import com.cesar.tgchub.tcghub.dominio.adm.produto.MovimentacaoEstoqueServico;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Conformidade com a trava GoF do AGENTS.md para a T2 (Strategy de Thiago, sem Observer). */
class ConformidadeStrategyPedidoTest {
	private static final Path FONTES_PEDIDO = Path.of("src/main/java/com/cesar/tgchub/tcghub/dominio/adm/pedido");

	private static List<IEncerramentoFinanceiroPedidoStrategy> estrategias() {
		return List.of(new CancelamentoPedidoStrategy(), new ReembolsoPedidoStrategy(), new EstornoPedidoStrategy());
	}

	private static EncerramentoFinanceiroPedidoServico servico(List<IEncerramentoFinanceiroPedidoStrategy> lista) {
		return new EncerramentoFinanceiroPedidoServico(mock(ISegurancaServico.class), mock(IPedidoAdmRepositorio.class),
				lista, mock(IPedidoLojaConsulta.class), mock(IPedidoLojaSincronizacao.class),
				mock(IEventoPedidoAdmRegistro.class), new CarteiraVendedorServico(mock(ICarteiraVendedorRepositorio.class)),
				mock(MovimentacaoEstoqueServico.class), Clock.systemUTC());
	}

	@Test
	void cadaTipoDeEncerramentoTemExatamenteUmaEstrategia() {
		var tipos = estrategias().stream().map(IEncerramentoFinanceiroPedidoStrategy::tipo)
				.collect(Collectors.toCollection(() -> EnumSet.noneOf(TipoEncerramentoFinanceiro.class)));
		assertEquals(EnumSet.allOf(TipoEncerramentoFinanceiro.class), tipos);
		assertEquals(TipoEncerramentoFinanceiro.values().length, estrategias().size());
	}

	@Test
	void servicoRejeitaDuasEstrategiasParaOMesmoTipo() {
		var duplicadas = List.<IEncerramentoFinanceiroPedidoStrategy>of(new ReembolsoPedidoStrategy(),
				new ReembolsoPedidoStrategy());
		assertThrows(IllegalArgumentException.class, () -> servico(duplicadas));
	}

	@Test
	void tipoSemEstrategiaERejeitado() {
		var servico = servico(estrategias().subList(0, 2));
		var erro = assertThrows(IllegalArgumentException.class,
				() -> servico.estrategiaPara(TipoEncerramentoFinanceiro.ESTORNO));
		assertEquals(EncerramentoFinanceiroPedidoServico.TIPO_SEM_ESTRATEGIA_MODELO
				.formatted(TipoEncerramentoFinanceiro.ESTORNO), erro.getMessage());
	}

	@Test
	void asEstrategiasVariamStatusFinalPagamentoEEvento() {
		var pago = PedidoAdm.criar(new NumeroPedido("PED-1"), new UsuarioIdentificador("nami"), "PIX",
				new BigDecimal("68.00"), Instant.parse("2026-11-20T10:00:00Z"))
				.aprovarPagamento(Instant.parse("2026-11-20T10:10:00Z"));
		var finais = estrategias().stream()
				.map(e -> e.statusFinal() + "/" + e.statusPagamentoFinal(pago) + "/" + e.evento().orElseThrow())
				.toList();
		assertEquals(List.of("CANCELADO/REEMBOLSADO/PEDIDO_CANCELADO", "REEMBOLSADO/REEMBOLSADO/PEDIDO_REEMBOLSADO",
				"ESTORNADO/REVOGADO/TRANSACAO_REVOGADA"), finais);
		estrategias().forEach(e -> {
			var resultado = pago.encerrar(e, Optional.of("teste"), Optional.empty(), Instant.parse("2026-11-21T10:00:00Z"));
			assertEquals(StatusCustodia.DEVOLVIDA, resultado.pedido().getCustodia().orElseThrow().status());
		});
	}

	@Test
	void contextoNaoDecidePorTipoComSwitchOuIf() throws IOException {
		var fonte = Files.readString(FONTES_PEDIDO.resolve("EncerramentoFinanceiroPedidoServico.java"));
		assertFalse(fonte.matches("(?s).*\\bswitch\\s*\\(.*"), "O contexto não pode usar switch");
		assertFalse(fonte.matches("(?s).*(==|!=)\\s*TipoEncerramentoFinanceiro\\..*"),
				"O contexto não pode comparar o tipo de encerramento");
		assertFalse(fonte.matches("(?s).*TipoEncerramentoFinanceiro\\.\\w+\\s*(==|!=|\\?).*"),
				"O contexto não pode comparar o tipo de encerramento");
	}
}

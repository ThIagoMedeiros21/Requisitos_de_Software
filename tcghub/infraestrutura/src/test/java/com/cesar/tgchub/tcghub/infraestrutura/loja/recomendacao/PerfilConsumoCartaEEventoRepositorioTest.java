package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.ClassMode;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.TipoProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.compra.EnderecoEntrega;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ItemPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.MetodoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.TentativaPagamentoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.TarifaFrete;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.EventoPerfilRecomendacaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PerfilConsumoCartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.RecomendacaoPerfilObserver;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.TipoEventoPerfilRecomendacao;
import com.cesar.tgchub.tcghub.infraestrutura.loja.catalogo.IProdutoLojaRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.loja.catalogo.ProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.loja.compra.IPedidoRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.loja.compra.PedidoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

@DataJpaTest
@DirtiesContext(classMode = ClassMode.AFTER_CLASS)
class PerfilConsumoCartaEEventoRepositorioTest {
	@Autowired
	private IPerfilConsumoCartaRepositorioJpa perfilRepositorioJpa;

	@Autowired
	private IEventoPerfilRecomendacaoRepositorioJpa eventoRepositorioJpa;

	@Autowired
	private IPedidoRepositorioJpa pedidoRepositorioJpa;

	@Autowired
	private IProdutoLojaRepositorioJpa produtoRepositorioJpa;

	@Autowired
	private PlatformTransactionManager transactionManager;

	private PerfilConsumoCartaRepositorio perfilRepositorio;
	private EventoPerfilRecomendacaoRepositorio eventoRepositorio;
	private PedidoRepositorio pedidoRepositorio;
	private ProdutoLojaRepositorio produtoRepositorio;

	@BeforeEach
	void configurar() {
		perfilRepositorio = new PerfilConsumoCartaRepositorio(perfilRepositorioJpa);
		eventoRepositorio = new EventoPerfilRecomendacaoRepositorio(eventoRepositorioJpa);
		pedidoRepositorio = new PedidoRepositorio(pedidoRepositorioJpa, transactionManager);
		produtoRepositorio = new ProdutoLojaRepositorio(produtoRepositorioJpa, transactionManager);
	}

	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	void integraObserverComConsolidacaoMultiVarianteEIdempotenciaEmPagamentoEReembolso() {
		var t0 = Instant.parse("2026-12-01T10:00:00Z");
		var prodNm = new ProdutoIdentificador("PRD-OBS-003-NM");
		var prodPl = new ProdutoIdentificador("PRD-OBS-003-PL");
		var prodBox = new ProdutoIdentificador("PRD-OBS-BOX-01");
		var cartaId = new CartaIdentificador("OP01-003");
		var comprador = new UsuarioIdentificador("comprador_r3_obs");

		if (produtoRepositorio.existePorIdentificador(prodNm)) {
			produtoRepositorio.excluir(prodNm);
		}
		if (produtoRepositorio.existePorIdentificador(prodPl)) {
			produtoRepositorio.excluir(prodPl);
		}
		if (produtoRepositorio.existePorIdentificador(prodBox)) {
			produtoRepositorio.excluir(prodBox);
		}

		produtoRepositorio.incluir(new ProdutoLoja(Optional.of(prodNm), Optional.of(cartaId),
				Optional.of(new ColecaoIdentificador("OP-01")), "Luffy (Near Mint)", TipoProdutoLoja.CARTA_AVULSA,
				Optional.of("Near Mint"), Optional.of("Vermelho"), Optional.of("L"), Optional.of("Leader"),
				new BigDecimal("45.00"), 10, true));
		produtoRepositorio.incluir(new ProdutoLoja(Optional.of(prodPl), Optional.of(cartaId),
				Optional.of(new ColecaoIdentificador("OP-01")), "Luffy (Played)", TipoProdutoLoja.CARTA_AVULSA,
				Optional.of("Played"), Optional.of("Vermelho"), Optional.of("L"), Optional.of("Leader"),
				new BigDecimal("30.00"), 10, true));
		produtoRepositorio.incluir(new ProdutoLoja(Optional.of(prodBox), Optional.empty(),
				Optional.of(new ColecaoIdentificador("OP-01")), "Booster Box", TipoProdutoLoja.BOOSTER_BOX,
				Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), new BigDecimal("480.00"), 450,
				true));

		var endereco = new EnderecoEntrega("01310-100", "Av. Paulista", "1000", Optional.empty(), "Bela Vista",
				"São Paulo", "SP");
		var frete = new TarifaFrete(ModalidadeFrete.PAC, new BigDecimal("18.00"), 5);
		var itens = List.of(
				new ItemPedido(prodNm, Optional.of(cartaId), "Luffy (Near Mint)", 2, new BigDecimal("45.00")),
				new ItemPedido(prodPl, Optional.of(cartaId), "Luffy (Played)", 1, new BigDecimal("30.00")),
				new ItemPedido(prodBox, Optional.empty(), "Booster Box", 1, new BigDecimal("480.00")));

		var pedido = pedidoRepositorio.incluir(Pedido.criar(comprador, Optional.empty(), itens, endereco, frete,
				MetodoPagamento.PIX, t0));
		var pedidoId = pedido.getIdentificador().orElseThrow();

		try {
			var observer = new RecomendacaoPerfilObserver(pedidoRepositorio, produtoRepositorio, perfilRepositorio,
					eventoRepositorio, Clock.fixed(t0, ZoneOffset.UTC));

			// Pedido ainda PENDENTE: pagamento não aprovado -> não altera perfil
			observer.aoConfirmarPagamentoEvento("evt-pendente-1", pedidoId);
			assertEquals(0, observer.consultarQuantidadeCartaNoPerfil(comprador, cartaId));
			assertFalse(eventoRepositorio.existePorEventoId("evt-pendente-1"));

			// Aprova pagamento -> consolida 2x45 + 1x30 = 3 unidades @ 40.00 em 1 único registro PCC
			var pago = pedido.confirmarPagamento(Optional.of(new TentativaPagamentoIdentificador("TENT-1")),
					MetodoPagamento.PIX, pedido.getValorTotal(), Optional.of("GW-1"), t0).getPedido();
			pedidoRepositorio.alterar(pago);

			observer.aoAprovarPagamento(pedidoId);
			assertTrue(eventoRepositorio.existePorEventoId("evt-pag-" + pedidoId));
			assertEquals(3, observer.consultarQuantidadeCartaNoPerfil(comprador, cartaId));

			var linhaConsolidada = perfilRepositorio.buscarPorChave(comprador, pedidoId, cartaId);
			assertEquals(new BigDecimal("40.00"), linhaConsolidada.getPrecoUnitario());
			assertEquals(3, linhaConsolidada.getQuantidadeLiquida());
			assertEquals(1, perfilRepositorio.listarPorUsuario(comprador).size());

			// Reenvio idempotente do mesmo evento não duplica
			observer.aoAprovarPagamento(pedidoId);
			assertEquals(3, observer.consultarQuantidadeCartaNoPerfil(comprador, cartaId));

			// Reembolso parcial idempotente (1 unidade)
			observer.aoConfirmarReembolsoEvento("evt-reemb-parcial-1", comprador, pedidoId, cartaId, 1);
			observer.aoConfirmarReembolsoEvento("evt-reemb-parcial-1", comprador, pedidoId, cartaId, 1);
			assertEquals(2, observer.consultarQuantidadeCartaNoPerfil(comprador, cartaId));

			// Reembolso integral do pedido via observer
			observer.aoReembolsarPedido(pedidoId);
			observer.aoReembolsarPedido(pedidoId);
			assertEquals(0, observer.consultarQuantidadeCartaNoPerfil(comprador, cartaId));
		} finally {
			if (pedidoRepositorio.existePorIdentificador(pedidoId)) {
				pedidoRepositorio.excluir(pedidoId);
			}
			for (var p : perfilRepositorio.listarPorUsuario(comprador)) {
				p.getIdentificador().ifPresent(perfilRepositorio::excluir);
			}
			for (var e : eventoRepositorioJpa.findAll()) {
				if (e.getUsuario().equals(comprador.toString()) && e.getIdentificador() != null) {
					eventoRepositorioJpa.deleteById(e.getIdentificador());
				}
			}
			produtoRepositorio.excluir(prodNm);
			produtoRepositorio.excluir(prodPl);
			produtoRepositorio.excluir(prodBox);
		}
	}

	@Test
	void garanteChaveUnicaCompostaDePerfilConsumo() {
		assertFalse(perfilRepositorio.existePorIdentificador(new PerfilConsumoCartaIdentificador("abc")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> perfilRepositorio.buscarPorChave(new UsuarioIdentificador("u"),
						new PedidoIdentificador("PED-X"), new CartaIdentificador("OP01-001")));

		var agora = Instant.parse("2026-12-01T10:00:00Z");
		perfilRepositorioJpa.saveAndFlush(new PerfilConsumoCartaJpa(null, "u1", "PED-1", "OP01-001", "OP-01", "Red",
				"Leader", "L", new BigDecimal("50.00"), 1, agora));
		assertThrows(DataIntegrityViolationException.class,
				() -> perfilRepositorioJpa.saveAndFlush(new PerfilConsumoCartaJpa(null, "u1", "PED-1", "OP01-001",
						"OP-01", "Red", "Leader", "L", new BigDecimal("50.00"), 2, agora)));
	}

	@Test
	void garanteChaveUnicaDeEventoId() {
		assertFalse(eventoRepositorio.existePorIdentificador(new EventoPerfilRecomendacaoIdentificador("abc")));

		var agora = Instant.parse("2026-12-01T10:00:00Z");
		eventoRepositorioJpa.saveAndFlush(new EventoPerfilRecomendacaoJpa(null, "evt-dup-1",
				TipoEventoPerfilRecomendacao.PAGAMENTO_APROVADO, "u1", "PED-1", "OP01-001", 1, agora));
		assertThrows(DataIntegrityViolationException.class,
				() -> eventoRepositorioJpa.saveAndFlush(new EventoPerfilRecomendacaoJpa(null, "evt-dup-1",
						TipoEventoPerfilRecomendacao.PAGAMENTO_APROVADO, "u1", "PED-1", "OP01-001", 1, agora)));
	}
}

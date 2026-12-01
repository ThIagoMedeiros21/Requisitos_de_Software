package com.cesar.tgchub.tcghub.infraestrutura.loja.compra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.avaliacaoproduto.AvaliacaoProdutoServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.avaliacaoproduto.NotaAvaliacao;
import com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.CompraVerificadaServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.TipoProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.compra.EnderecoEntrega;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ItemPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.MetodoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusConciliacao;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusEnvio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusTentativaPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.TentativaPagamentoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.TarifaFrete;
import com.cesar.tgchub.tcghub.infraestrutura.comunidade.avaliacaoproduto.AvaliacaoProdutoRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.comunidade.avaliacaoproduto.IAvaliacaoProdutoRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.comunidade.compraverificada.CompraVerificadaRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.comunidade.compraverificada.ICompraVerificadaRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.loja.catalogo.IProdutoLojaRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.loja.catalogo.ProdutoLojaRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.SegurancaServico;

@DataJpaTest
class PedidoRepositorioTest {
	@Autowired
	private IPedidoRepositorioJpa repositorioJpa;

	@Autowired
	private IProdutoLojaRepositorioJpa produtoRepositorioJpa;

	@Autowired
	private ICompraVerificadaRepositorioJpa compraVerificadaRepositorioJpa;

	@Autowired
	private IAvaliacaoProdutoRepositorioJpa avaliacaoRepositorioJpa;

	@Autowired
	private PlatformTransactionManager transactionManager;

	private PedidoRepositorio pedidoRepositorio;
	private ProdutoLojaRepositorio produtoRepositorio;
	private CompraVerificadaRepositorio compraVerificadaRepositorio;
	private AvaliacaoProdutoRepositorio avaliacaoRepositorio;

	@BeforeEach
	void configurar() {
		pedidoRepositorio = new PedidoRepositorio(repositorioJpa, transactionManager);
		produtoRepositorio = new ProdutoLojaRepositorio(produtoRepositorioJpa, transactionManager);
		compraVerificadaRepositorio = new CompraVerificadaRepositorio(compraVerificadaRepositorioJpa);
		avaliacaoRepositorio = new AvaliacaoProdutoRepositorio(avaliacaoRepositorioJpa);
		SecurityContextHolder.clearContext();
	}

	@AfterEach
	void limparSeguranca() {
		SecurityContextHolder.clearContext();
	}

	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	void persisteAtualizaTodasAsListasLazySemTransacaoExternaEIntegraCompraVerificadaObserver() {
		assertFalse(TransactionSynchronizationManager.isActualTransactionActive());

		var produtoId = new ProdutoIdentificador("PRD-OP05-119-OBS");
		if (produtoRepositorio.existePorIdentificador(produtoId)) {
			produtoRepositorio.excluir(produtoId);
		}
		produtoRepositorio.incluir(new ProdutoLoja(Optional.of(produtoId),
				Optional.of(new CartaIdentificador("OP05-119")), Optional.of(new ColecaoIdentificador("OP-05")),
				"Monkey.D.Luffy Manga (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, Optional.of("Near Mint"),
				Optional.of("Roxo"), Optional.of("SEC"), Optional.of("Character"), new BigDecimal("100.00"), 10, true));

		var t0 = Instant.parse("2026-11-30T10:00:00Z");
		var t1 = Instant.parse("2026-11-30T10:10:00Z");
		var t2 = Instant.parse("2026-11-30T10:15:00Z");
		var t3 = Instant.parse("2026-11-30T10:20:00Z");
		var t4 = Instant.parse("2026-11-30T10:25:00Z");

		var comprador = new UsuarioIdentificador("comprador_obs");
		var endereco = new EnderecoEntrega("01310-100", "Av. Paulista", "1000", Optional.of("Apto 42"),
				"Bela Vista", "São Paulo", "SP");
		var frete = new TarifaFrete(ModalidadeFrete.PAC, new BigDecimal("20.00"), 5);
		var item = new ItemPedido(produtoId, Optional.of(new CartaIdentificador("OP05-119")),
				"Monkey.D.Luffy Manga (Near Mint)", 2, new BigDecimal("100.00"));

		var pedidoNovo = Pedido.criar(comprador, Optional.empty(), List.of(item), endereco, frete,
				MetodoPagamento.CARTAO, t0);
		var salvo = pedidoRepositorio.incluir(pedidoNovo);
		var pedidoId = salvo.getIdentificador().orElseThrow();
		assertTrue(pedidoId.toString().startsWith("PED-10"));

		try {
			// Recusa -> retentativa PIX -> aprovação -> envio -> conciliação tardia -> reembolso
			var recusado = salvo.recusarTentativa(new TentativaPagamentoIdentificador("TENT-1"),
					Optional.of("Saldo insuficiente"), t1);
			var retentativaPix = recusado.iniciarTentativa(MetodoPagamento.PIX, t2);
			pedidoRepositorio.alterar(retentativaPix);

			var aposRetentativa = pedidoRepositorio.buscarPorIdentificador(pedidoId);
			assertEquals(2, aposRetentativa.getTentativas().size());
			assertEquals(StatusTentativaPagamento.RECUSADA, aposRetentativa.getTentativas().get(0).getStatus());
			assertEquals(new BigDecimal("210.00"), aposRetentativa.getValorTotal());

			var aprovado = aposRetentativa.confirmarPagamento(Optional.of(new TentativaPagamentoIdentificador("TENT-2")),
					MetodoPagamento.PIX, new BigDecimal("210.00"), Optional.of("GW-PIX-1"), t3).getPedido();
			var postado = aprovado.postarEnvio("BR987654321", t3);
			// Confirmação tardia para tentativa 1 gera conciliação
			var comConciliacao = postado.confirmarPagamento(Optional.of(new TentativaPagamentoIdentificador("TENT-1")),
					MetodoPagamento.CARTAO, new BigDecimal("220.00"), Optional.of("GW-LATE"), t4).getPedido();
			pedidoRepositorio.alterar(comConciliacao);

			var recarregado = pedidoRepositorio.buscarPorIdentificador(pedidoId);
			assertEquals(StatusPedido.PAGO, recarregado.getStatus());
			assertEquals(StatusEnvio.POSTADO, recarregado.getEnvio().getStatus());
			assertEquals(Optional.of("BR987654321"), recarregado.getEnvio().getCodigoRastreio());
			assertEquals(1, recarregado.getConciliacoes().size());
			assertEquals(StatusConciliacao.ESTORNO_REGISTRADO, recarregado.getConciliacoes().get(0).getStatus());
			assertTrue(recarregado.getEventos().size() >= 4);

			// Verifica buscarPorUsuario e buscarPendentesExpirados sem transação externa
			assertEquals(1, pedidoRepositorio.buscarPorUsuario(comprador).size());
			assertTrue(pedidoRepositorio.buscarPendentesExpirados(t4).isEmpty());

			// Testa CompraVerificadaPedidoObserver (aprovação -> avalia -> reembolso invalida)
			var seguranca = new SegurancaServico();
			var compraVerificadaServico = new CompraVerificadaServico(seguranca, compraVerificadaRepositorio);
			var avaliacaoServico = new AvaliacaoProdutoServico(seguranca, avaliacaoRepositorio,
					compraVerificadaRepositorio, compraVerificadaServico);
			var observer = new CompraVerificadaPedidoObserver(pedidoRepositorio, produtoRepositorio,
					compraVerificadaServico, avaliacaoServico, compraVerificadaRepositorio);

			observer.aoAprovarPagamento(pedidoId);
			var prodF003 = new com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.ProdutoIdentificador(
					"OP05-119");
			assertTrue(compraVerificadaRepositorio.existeCompraElegivel(comprador, prodF003));

			SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
					comprador.toString(), "pw", List.of(new SimpleGrantedAuthority(Autorizacao.USUARIO.name()))));
			avaliacaoServico.avaliar(comprador, prodF003, new NotaAvaliacao(5), Optional.of("Excelente carta!"));
			assertEquals(1, avaliacaoServico.listarAvaliacoesValidas(prodF003).size());

			var reembolsado = recarregado.reembolsar(t4);
			pedidoRepositorio.alterar(reembolsado);
			observer.aoReembolsarPedido(pedidoId);

			assertFalse(compraVerificadaRepositorio.existeCompraElegivel(comprador, prodF003));
			assertEquals(0, avaliacaoServico.listarAvaliacoesValidas(prodF003).size());
		} finally {
			if (pedidoRepositorio.existePorIdentificador(pedidoId)) {
				pedidoRepositorio.excluir(pedidoId);
			}
			if (produtoRepositorio.existePorIdentificador(produtoId)) {
				produtoRepositorio.excluir(produtoId);
			}
		}
	}

	@Test
	void garanteRestricoesUnicasBuscaExpiradosEInexistente() {
		assertFalse(pedidoRepositorio.existePorIdentificador(new PedidoIdentificador("PED-NAO-EXISTE")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> pedidoRepositorio.buscarPorIdentificador(new PedidoIdentificador("PED-NAO-EXISTE")));

		var t0 = Instant.parse("2026-11-30T10:00:00Z");
		var endereco = new EnderecoEntrega("01310-100", "Av. Paulista", "1000", Optional.empty(), "Bela Vista",
				"São Paulo", "SP");
		var frete = new TarifaFrete(ModalidadeFrete.PAC, new BigDecimal("18.00"), 5);
		var item = new ItemPedido(new ProdutoIdentificador("PRD-1"), Optional.empty(), "Produto 1", 1,
				new BigDecimal("50.00"));

		var p1 = pedidoRepositorio.incluir(Pedido.criar(new UsuarioIdentificador("u1"), Optional.empty(),
				List.of(item), endereco, frete, MetodoPagamento.CARTAO, t0));
		var p2 = pedidoRepositorio.incluir(Pedido.criar(new UsuarioIdentificador("u2"), Optional.empty(),
				List.of(item), endereco, frete, MetodoPagamento.PIX, t0));
		assertEquals("PED-1001", p1.getIdentificador().orElseThrow().toString());
		assertEquals("PED-1002", p2.getIdentificador().orElseThrow().toString());

		var expirados = pedidoRepositorio.buscarPendentesExpirados(Instant.parse("2026-11-30T10:31:00Z"));
		assertEquals(2, expirados.size());

		var dupCodigo = new PedidoJpa(null, "PED-1001", "u3", null, "COMPRA_DIRETA", "PENDENTE", "CARTAO", null,
				new BigDecimal("50.00"), new BigDecimal("18.00"), BigDecimal.ZERO, new BigDecimal("68.00"), "PAC", 5,
				endereco, t0, t0.plusSeconds(1800), null);
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa.saveAndFlush(dupCodigo));
	}
}

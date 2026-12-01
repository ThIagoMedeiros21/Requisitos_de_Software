package com.cesar.tgchub.tcghub.infraestrutura.loja.compra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.PlatformTransactionManager;

import com.cesar.tgchub.tcghub.aplicacao.loja.compra.PedidoAplicacaoServico;
import com.cesar.tgchub.tcghub.aplicacao.loja.compra.PedidoConsulta;
import com.cesar.tgchub.tcghub.aplicacao.loja.compra.PedidoOrdenacao;
import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.CompraServico;
import com.cesar.tgchub.tcghub.dominio.loja.compra.EnderecoEntrega;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ItemPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.MetodoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoEventoObserver;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusEnvio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.TentativaPagamentoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.frete.FreteServico;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.TarifaFrete;
import com.cesar.tgchub.tcghub.infraestrutura.loja.carrinho.CarrinhoRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.loja.carrinho.ICarrinhoRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.loja.catalogo.IProdutoLojaRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.loja.catalogo.ProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.loja.estoque.DisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.loja.estoque.IDisponibilidadeProdutoRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.loja.frete.IRegraTarifaFreteRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.loja.frete.RegraTarifaFreteRepositorio;

import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutenticadoExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.SegurancaServico;

@DataJpaTest
class PedidoAplicacaoRepositorioTest {
	@Autowired
	private IPedidoRepositorioJpa pedidoRepositorioJpa;

	@Autowired
	private ICarrinhoRepositorioJpa carrinhoRepositorioJpa;

	@Autowired
	private IProdutoLojaRepositorioJpa produtoRepositorioJpa;

	@Autowired
	private IDisponibilidadeProdutoRepositorioJpa disponibilidadeRepositorioJpa;

	@Autowired
	private IRegraTarifaFreteRepositorioJpa freteRepositorioJpa;

	@Autowired
	private PlatformTransactionManager transactionManager;

	private PedidoRepositorio pedidoRepositorio;
	private PedidoAplicacaoRepositorio aplicacaoRepositorio;
	private PedidoAplicacaoServico aplicacaoServico;

	@BeforeEach
	void configurar() {
		pedidoRepositorio = new PedidoRepositorio(pedidoRepositorioJpa, transactionManager);
		aplicacaoRepositorio = new PedidoAplicacaoRepositorio(pedidoRepositorioJpa);
		var seguranca = new SegurancaServico();
		var compraServico = new CompraServico(seguranca, pedidoRepositorio,
				new CarrinhoRepositorio(carrinhoRepositorioJpa, transactionManager),
				new ProdutoLojaRepositorio(produtoRepositorioJpa, transactionManager),
				new DisponibilidadeProdutoRepositorio(disponibilidadeRepositorioJpa, transactionManager),
				new FreteServico(new RegraTarifaFreteRepositorio(freteRepositorioJpa)),
				new PedidoEventoObserver(List.of()),
				Clock.fixed(Instant.parse("2026-11-30T10:00:00Z"), ZoneOffset.UTC));
		aplicacaoServico = new PedidoAplicacaoServico(aplicacaoRepositorio, compraServico, seguranca);
		SecurityContextHolder.clearContext();
	}

	@AfterEach
	void limparSeguranca() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void pesquisaFiltraPorDonoStatusTermoLikeEListaItens() {
		var t1 = Instant.parse("2026-11-30T10:00:00Z");
		var t2 = Instant.parse("2026-11-30T11:00:00Z");
		var endereco = new EnderecoEntrega("01310-100", "Av. Paulista", "1000", Optional.empty(), "Bela Vista",
				"São Paulo", "SP");
		var frete = new TarifaFrete(ModalidadeFrete.PAC, new BigDecimal("18.00"), 5);
		var item1 = new ItemPedido(new ProdutoIdentificador("PRD-OP01-003-NM"),
				Optional.of(new CartaIdentificador("OP01-003")), "Monkey.D.Luffy (Near Mint)", 2,
				new BigDecimal("45.00"));
		var item2 = new ItemPedido(new ProdutoIdentificador("PRD-OP05-119-NM"),
				Optional.of(new CartaIdentificador("OP05-119")), "Luffy Manga", 1, new BigDecimal("490.00"));

		var pedRicardo = Pedido.criar(new UsuarioIdentificador("ricardo"), Optional.empty(), List.of(item1, item2),
				endereco, frete, MetodoPagamento.PIX, t1)
				.confirmarPagamento(Optional.of(new TentativaPagamentoIdentificador("TENT-1")), MetodoPagamento.PIX,
						new BigDecimal("569.00"), Optional.of("GW-1"), t1)
				.getPedido()
				.postarEnvio("BR123_100%", t1);
		var pedRicardoSalvo = pedidoRepositorio.incluir(
				new Pedido(Optional.of(new PedidoIdentificador("PED-1001")), pedRicardo.getComprador(),
						pedRicardo.getDestinatario(), pedRicardo.getItens(), pedRicardo.getEnderecoEntrega(),
						pedRicardo.getFrete(), pedRicardo.getEnvio(), pedRicardo.getTentativas(),
						pedRicardo.getTentativaVigente(), pedRicardo.getEventos(), pedRicardo.getConciliacoes(),
						pedRicardo.getTipo(), pedRicardo.getStatus(), pedRicardo.getMetodoPagamentoAtual(),
						pedRicardo.getSubtotalProdutos(), pedRicardo.getValorFrete(), pedRicardo.getValorDesconto(),
						pedRicardo.getValorTotal(), pedRicardo.getCriadoEm(), pedRicardo.getExpiraEm(),
						pedRicardo.getPagoEm()));

		pedidoRepositorio.incluir(new Pedido(Optional.of(new PedidoIdentificador("PED-1002")),
				new UsuarioIdentificador("lucas"), Optional.empty(), List.of(item1), endereco, frete,
				Pedido.criar(new UsuarioIdentificador("lucas"), Optional.empty(), List.of(item1), endereco, frete,
						MetodoPagamento.CARTAO, t2).getEnvio(),
				List.of(), Optional.empty(), List.of(), List.of(), pedRicardo.getTipo(), StatusPedido.PENDENTE,
				MetodoPagamento.CARTAO, new BigDecimal("90.00"), new BigDecimal("18.00"), BigDecimal.ZERO,
				new BigDecimal("108.00"), t2, t2.plusSeconds(1800), Optional.empty()));

		// Escape de LIKE para % e _
		var filtroLike = aplicacaoRepositorio.pesquisar(new PedidoConsulta(Optional.of(PedidoOrdenacao.IDENTIFICADOR),
				Optional.of(false), Optional.of(0), Optional.of(10), Optional.empty(), Optional.of("BR123_100%")));
		assertEquals(1, filtroLike.getTotal());
		var proj = filtroLike.getProjecoes().get(0);
		assertEquals("PED-1001", proj.getIdentificador().toString());
		assertEquals(2, proj.getQuantidadeItens());
		assertEquals(StatusEnvio.POSTADO, proj.getStatusEnvio());
		assertEquals(Optional.of("BR123_100%"), proj.getCodigoRastreio());

		var itens = aplicacaoRepositorio.listarItensPorPedido("PED-1001");
		assertEquals(2, itens.size());
		assertEquals(new BigDecimal("90.00"), itens.get(0).getSubtotalItem());

		// Segurança no PedidoAplicacaoServico
		var consultaGeral = new PedidoConsulta(Optional.of(PedidoOrdenacao.CRIADO_EM), Optional.of(true),
				Optional.of(0), Optional.of(10), Optional.empty(), Optional.empty());
		assertThrows(NaoAutenticadoExcecao.class, () -> aplicacaoServico.pesquisar(consultaGeral));

		SecurityContextHolder.getContext().setAuthentication(
				new UsernamePasswordAuthenticationToken("guest", "pw", List.of(new SimpleGrantedAuthority("GUEST"))));
		assertThrows(NaoAutorizadoExcecao.class, () -> aplicacaoServico.pesquisar(consultaGeral));

		SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("ricardo", "pw",
				List.of(new SimpleGrantedAuthority(Autorizacao.USUARIO.name()))));
		var resultadoUsuario = aplicacaoServico.pesquisar(consultaGeral);
		assertEquals(1, resultadoUsuario.getTotal());
		assertEquals("ricardo", resultadoUsuario.getProjecoes().get(0).getComprador().toString());

		assertThrows(NaoAutorizadoExcecao.class,
				() -> aplicacaoServico.listarItensDoPedido(new PedidoIdentificador("PED-1002")));
		assertEquals(2, aplicacaoServico.listarItensDoPedido(pedRicardoSalvo.getIdentificador().orElseThrow()).size());

		SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("a", "pw",
				List.of(new SimpleGrantedAuthority(Autorizacao.ADMINISTRADOR.name()))));
		assertEquals(2, aplicacaoServico.pesquisar(consultaGeral).getTotal());
		assertTrue(aplicacaoServico.pesquisar(new PedidoConsulta(Optional.empty(), Optional.empty(), Optional.empty(),
				Optional.empty(), Optional.of("PAGO"), Optional.empty())).getTotal() == 1);
	}
}

package com.cesar.tgchub.tcghub.aplicacao.loja.compra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.cesar.tgchub.tcghub.aplicacao.loja.compra.spi.IPedidoAplicacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.spi.ICarrinhoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.CompraServico;
import com.cesar.tgchub.tcghub.dominio.loja.compra.EnderecoEntrega;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ItemPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.MetodoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoEventoObserver;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusEnvio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.TipoPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.frete.FreteServico;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.TarifaFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.spi.IRegraTarifaFreteRepositorio;

import dev.sauloaraujo.d5.framework.aplicacao.impl.ConsultaResultado;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutenticadoExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

class PedidoAplicacaoServicoTest {
	private IPedidoAplicacaoRepositorio aplicacaoRepositorio;
	private IPedidoRepositorio pedidoRepositorio;
	private ISegurancaServico segurancaServico;
	private PedidoAplicacaoServico aplicacaoServico;

	@BeforeEach
	void configurar() {
		aplicacaoRepositorio = mock(IPedidoAplicacaoRepositorio.class);
		pedidoRepositorio = mock(IPedidoRepositorio.class);
		segurancaServico = mock(ISegurancaServico.class);
		when(segurancaServico.possuiAutorizacao(anyString())).thenCallRealMethod();
		var compraServico = new CompraServico(segurancaServico, pedidoRepositorio,
				mock(ICarrinhoRepositorio.class), mock(IProdutoLojaRepositorio.class),
				mock(IDisponibilidadeProdutoRepositorio.class),
				new FreteServico(mock(IRegraTarifaFreteRepositorio.class)), new PedidoEventoObserver(),
				Clock.systemUTC());
		aplicacaoServico = new PedidoAplicacaoServico(aplicacaoRepositorio, compraServico, segurancaServico);
	}

	@Test
	void pesquisarExigeUsuarioAutenticado() {
		when(segurancaServico.getUsuario()).thenThrow(new NaoAutenticadoExcecao("Usuário não autenticado"));
		var consulta = novaConsulta(Optional.empty(), Optional.empty());

		assertThrows(NaoAutenticadoExcecao.class, () -> aplicacaoServico.pesquisar(consulta));
		verifyNoInteractions(aplicacaoRepositorio);
	}

	@Test
	void pesquisarRejeitaPrincipalSemPapelUsuarioOuAdministrador() {
		when(segurancaServico.getUsuario()).thenReturn("guest");
		when(segurancaServico.getAutorizacoes()).thenReturn(List.of("GUEST"));
		var consulta = novaConsulta(Optional.of("PENDENTE"), Optional.empty());

		assertThrows(NaoAutorizadoExcecao.class, () -> aplicacaoServico.pesquisar(consulta));
		verifyNoInteractions(aplicacaoRepositorio);
	}

	@Test
	void pesquisarRestringeCompradorAoProprioUsuarioParaUsuarioComum() {
		when(segurancaServico.getUsuario()).thenReturn("ricardo");
		when(segurancaServico.getAutorizacoes()).thenReturn(List.of(Autorizacao.USUARIO.name()));
		var agora = Instant.now();
		var projecao = new PedidoProjecao(new PedidoIdentificador("PED-1001"), new UsuarioIdentificador("ricardo"),
				Optional.empty(), TipoPedido.COMPRA_DIRETA, StatusPedido.PAGO, MetodoPagamento.PIX,
				new BigDecimal("100.00"), new BigDecimal("20.00"), new BigDecimal("5.00"), new BigDecimal("115.00"),
				ModalidadeFrete.PAC, 5, StatusEnvio.EM_PREPARACAO, Optional.empty(), 1, agora, agora.plusSeconds(1800),
				Optional.of(agora));
		when(aplicacaoRepositorio.pesquisar(any())).thenReturn(new ConsultaResultado<>(List.of(projecao), 1L));

		var resultado = aplicacaoServico.pesquisar(novaConsulta(Optional.of("PAGO"), Optional.of("Luffy")));

		assertEquals(1, resultado.getTotal());
		var captor = ArgumentCaptor.forClass(PedidoConsulta.class);
		verify(aplicacaoRepositorio).pesquisar(captor.capture());
		assertEquals(Optional.of("ricardo"), captor.getValue().getCompradorVisivel());
		assertEquals(Optional.of("PAGO"), captor.getValue().getStatus());
		assertEquals(Optional.of("Luffy"), captor.getValue().getTermo());
	}

	@Test
	void pesquisarPermiteConsultaIrrestritaParaAdministrador() {
		when(segurancaServico.getUsuario()).thenReturn("admin");
		when(segurancaServico.getAutorizacoes()).thenReturn(List.of(Autorizacao.ADMINISTRADOR.name()));
		when(aplicacaoRepositorio.pesquisar(any())).thenReturn(new ConsultaResultado<>(List.of(), 0L));

		var consultaComRestricaoForjada = novaConsulta(Optional.empty(), Optional.empty())
				.comCompradorVisivel("outro");
		aplicacaoServico.pesquisar(consultaComRestricaoForjada);

		var captor = ArgumentCaptor.forClass(PedidoConsulta.class);
		verify(aplicacaoRepositorio).pesquisar(captor.capture());
		assertEquals(Optional.empty(), captor.getValue().getCompradorVisivel());
	}

	@Test
	void listarItensDoPedidoRejeitaOutroUsuarioComNaoAutorizado() {
		when(segurancaServico.getUsuario()).thenReturn("outro");
		when(segurancaServico.getAutorizacoes()).thenReturn(List.of(Autorizacao.USUARIO.name()));
		var pedidoId = new PedidoIdentificador("PED-1001");
		var pedido = Pedido.criar(new UsuarioIdentificador("ricardo"), Optional.empty(),
				List.of(new ItemPedido(new ProdutoIdentificador("PRD-1"), Optional.empty(), "Luffy", 1,
						new BigDecimal("50.00"))),
				new EnderecoEntrega("01310-100", "Av. Paulista", "1000", Optional.empty(), "Bela Vista",
						"São Paulo", "SP"),
				new TarifaFrete(ModalidadeFrete.PAC, new BigDecimal("20.00"), 5), MetodoPagamento.CARTAO,
				Instant.now());
		when(pedidoRepositorio.existePorIdentificador(pedidoId)).thenReturn(true);
		when(pedidoRepositorio.buscarPorIdentificador(pedidoId)).thenReturn(pedido);

		assertThrows(NaoAutorizadoExcecao.class, () -> aplicacaoServico.listarItensDoPedido(pedidoId));
		verifyNoInteractions(aplicacaoRepositorio);
	}

	@Test
	void projecaoMapeiaDestinatarioOpcionalParaPedidoDePresente() {
		var agora = Instant.now();
		var presente = new PedidoProjecao("PED-2001", "visitante-1", "ricardo", "PRESENTE", "PENDENTE", "PIX",
				new BigDecimal("40.00"), new BigDecimal("20.00"), new BigDecimal("2.00"), new BigDecimal("58.00"),
				"PAC", 5, "AGUARDANDO_PAGAMENTO", null, 1, agora, agora.plusSeconds(1800), null);
		var direta = new PedidoProjecao("PED-2002", "ricardo", "  ", "COMPRA_DIRETA", "PAGO", "CARTAO",
				new BigDecimal("40.00"), new BigDecimal("20.00"), BigDecimal.ZERO, new BigDecimal("60.00"),
				"PAC", 5, "EM_PREPARACAO", "BR123", 1, agora, agora.plusSeconds(1800), agora);

		assertEquals(TipoPedido.PRESENTE, presente.getTipo());
		assertEquals(Optional.of(new UsuarioIdentificador("ricardo")), presente.getDestinatario());
		assertEquals(TipoPedido.COMPRA_DIRETA, direta.getTipo());
		assertEquals(Optional.empty(), direta.getDestinatario());
	}

	private static PedidoConsulta novaConsulta(Optional<String> status, Optional<String> termo) {
		return new PedidoConsulta(Optional.of(PedidoOrdenacao.CRIADO_EM), Optional.of(true), Optional.of(0),
				Optional.of(10), status, termo);
	}
}

package com.cesar.tgchub.tcghub.dominio.loja.recomendacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.TipoProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.EnderecoEntrega;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ItemPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.MetodoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProduto;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.TarifaFrete;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.ICartaPopularRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IEventoPerfilRecomendacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IPerfilConsumoCartaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IPreferenciasUsuarioRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

final class RecomendacaoDominioTest {
	private static final Instant AGORA = Instant.parse("2026-12-01T12:00:00Z");

	private final Map<PreferenciasUsuarioIdentificador, PreferenciasUsuario> bancoPreferencias = new LinkedHashMap<>();
	private final Map<CartaPopularIdentificador, CartaPopular> bancoPopulares = new LinkedHashMap<>();
	private final Map<PerfilConsumoCartaIdentificador, PerfilConsumoCarta> bancoPerfis = new LinkedHashMap<>();
	private final Map<EventoPerfilRecomendacaoIdentificador, EventoPerfilRecomendacao> bancoEventos = new LinkedHashMap<>();
	private final Map<ProdutoIdentificador, ProdutoLoja> bancoProdutos = new LinkedHashMap<>();
	private final Map<ProdutoIdentificador, DisponibilidadeProduto> bancoDisp = new LinkedHashMap<>();
	private final Map<PedidoIdentificador, Pedido> bancoPedidos = new LinkedHashMap<>();
	private final AtomicInteger seq = new AtomicInteger(0);

	private ISegurancaServico seguranca;
	private PreferenciasUsuarioServico preferenciasServico;
	private RecomendacaoServico recomendacaoServico;
	private RecomendacaoPerfilObserver observer;
	private String usuarioAutenticado = "ricardo";

	@BeforeEach
	void setup() {
		bancoPreferencias.clear();
		bancoPopulares.clear();
		bancoPerfis.clear();
		bancoEventos.clear();
		bancoProdutos.clear();
		bancoDisp.clear();
		bancoPedidos.clear();
		seq.set(0);
		usuarioAutenticado = "ricardo";

		seguranca = mock(ISegurancaServico.class);
		when(seguranca.getUsuario()).thenAnswer(inv -> usuarioAutenticado);
		when(seguranca.possuiAutorizacao(Autorizacao.USUARIO.name())).thenReturn(true);
		when(seguranca.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenReturn(false);

		var prefRepo = mock(IPreferenciasUsuarioRepositorio.class);
		when(prefRepo.existePorIdentificador(any())).thenAnswer(inv -> bancoPreferencias.containsKey(inv.getArgument(0)));
		when(prefRepo.buscarPorIdentificador(any())).thenAnswer(inv -> {
			var p = bancoPreferencias.get(inv.getArgument(0));
			if (p == null) {
				throw new AgregadoInexistenteExcecao("Inexistente");
			}
			return p;
		});
		when(prefRepo.existePorUsuario(any())).thenAnswer(inv -> bancoPreferencias.values().stream()
				.anyMatch(p -> p.getUsuario().equals(inv.getArgument(0))));
		when(prefRepo.buscarPorUsuario(any())).thenAnswer(inv -> bancoPreferencias.values().stream()
				.filter(p -> p.getUsuario().equals(inv.getArgument(0)))
				.findFirst()
				.orElseThrow());
		when(prefRepo.incluir(any())).thenAnswer(inv -> {
			PreferenciasUsuario in = inv.getArgument(0);
			var id = new PreferenciasUsuarioIdentificador("PRE-" + seq.incrementAndGet());
			var salvo = new PreferenciasUsuario(Optional.of(id), in.getUsuario(), in.getColecoes(), in.getCores(),
					in.getTipos(), in.getRaridades(), in.getFaixaPreco(), in.getCriadoEm(), in.getAtualizadoEm());
			bancoPreferencias.put(id, salvo);
			return salvo;
		});
		doAnswer(inv -> {
			PreferenciasUsuario alt = inv.getArgument(0);
			bancoPreferencias.put(alt.getIdentificador().orElseThrow(), alt);
			return null;
		}).when(prefRepo).alterar(any());

		var popRepo = mock(ICartaPopularRepositorio.class);
		when(popRepo.listarAtivasOrdenadas()).thenAnswer(inv -> bancoPopulares.values().stream()
				.filter(CartaPopular::isAtivo)
				.sorted(java.util.Comparator.comparingInt(CartaPopular::getPosicao))
				.toList());

		var perfilRepo = mock(IPerfilConsumoCartaRepositorio.class);
		when(perfilRepo.listarPorUsuario(any())).thenAnswer(inv -> bancoPerfis.values().stream()
				.filter(p -> p.getUsuario().equals(inv.getArgument(0)))
				.toList());
		when(perfilRepo.existePorChave(any(), any(), any())).thenAnswer(inv -> bancoPerfis.values().stream()
				.anyMatch(p -> p.getUsuario().equals(inv.getArgument(0)) && p.getPedido().equals(inv.getArgument(1))
						&& p.getCarta().equals(inv.getArgument(2))));
		when(perfilRepo.buscarPorChave(any(), any(), any())).thenAnswer(inv -> bancoPerfis.values().stream()
				.filter(p -> p.getUsuario().equals(inv.getArgument(0)) && p.getPedido().equals(inv.getArgument(1))
						&& p.getCarta().equals(inv.getArgument(2)))
				.findFirst()
				.orElseThrow());
		when(perfilRepo.incluir(any())).thenAnswer(inv -> {
			PerfilConsumoCarta in = inv.getArgument(0);
			var id = new PerfilConsumoCartaIdentificador("PCC-" + seq.incrementAndGet());
			var salvo = new PerfilConsumoCarta(Optional.of(id), in.getUsuario(), in.getPedido(), in.getCarta(),
					in.getColecao(), in.getCor(), in.getTipoCarta(), in.getRaridade(), in.getPrecoUnitario(),
					in.getQuantidadeLiquida(), in.getAtualizadoEm());
			bancoPerfis.put(id, salvo);
			return salvo;
		});
		doAnswer(inv -> {
			PerfilConsumoCarta alt = inv.getArgument(0);
			bancoPerfis.put(alt.getIdentificador().orElseThrow(), alt);
			return null;
		}).when(perfilRepo).alterar(any());

		var eventoRepo = mock(IEventoPerfilRecomendacaoRepositorio.class);
		when(eventoRepo.existePorEventoId(anyString())).thenAnswer(inv -> bancoEventos.values().stream()
				.anyMatch(e -> e.getEventoId().equals(inv.getArgument(0))));
		when(eventoRepo.incluir(any())).thenAnswer(inv -> {
			EventoPerfilRecomendacao in = inv.getArgument(0);
			var id = new EventoPerfilRecomendacaoIdentificador("EPR-" + seq.incrementAndGet());
			var salvo = new EventoPerfilRecomendacao(Optional.of(id), in.getEventoId(), in.getTipoEvento(),
					in.getUsuario(), in.getPedido(), in.getCarta(), in.getQuantidade(), in.getProcessadoEm());
			bancoEventos.put(id, salvo);
			return salvo;
		});

		var prodRepo = mock(IProdutoLojaRepositorio.class);
		when(prodRepo.existePorIdentificador(any())).thenAnswer(inv -> bancoProdutos.containsKey(inv.getArgument(0)));
		when(prodRepo.buscarPorIdentificador(any())).thenAnswer(inv -> bancoProdutos.get(inv.getArgument(0)));
		when(prodRepo.listarTodosAtivos()).thenAnswer(inv -> bancoProdutos.values().stream()
				.filter(ProdutoLoja::isAtivo)
				.toList());
		when(prodRepo.listarPorCarta(any())).thenAnswer(inv -> bancoProdutos.values().stream()
				.filter(p -> p.isAtivo() && p.getCarta().map(c -> c.equals(inv.getArgument(0))).orElse(false))
				.toList());

		var dispRepo = mock(IDisponibilidadeProdutoRepositorio.class);
		when(dispRepo.existePorProduto(any())).thenAnswer(inv -> bancoDisp.containsKey(inv.getArgument(0)));
		when(dispRepo.buscarPorProduto(any())).thenAnswer(inv -> bancoDisp.get(inv.getArgument(0)));

		var pedRepo = mock(IPedidoRepositorio.class);
		when(pedRepo.buscarPorIdentificador(any())).thenAnswer(inv -> bancoPedidos.get(inv.getArgument(0)));

		var relogio = Clock.fixed(AGORA, ZoneOffset.UTC);
		preferenciasServico = new PreferenciasUsuarioServico(seguranca, prefRepo, relogio);
		recomendacaoServico = new RecomendacaoServico(seguranca, prodRepo, dispRepo, prefRepo, perfilRepo, popRepo);
		observer = new RecomendacaoPerfilObserver(pedRepo, prodRepo, perfilRepo, eventoRepo, relogio);
	}

	@Test
	void faixaPrecoDeOpcionaisRejeitaLimitesUnilateraisENegativos() {
		assertEquals(Optional.empty(), FaixaPreco.deOpcionais(null, null));
		assertThrows(IllegalArgumentException.class, () -> FaixaPreco.deOpcionais(new BigDecimal("10.00"), null));
		assertThrows(IllegalArgumentException.class, () -> FaixaPreco.deOpcionais(null, new BigDecimal("50.00")));
		assertThrows(IllegalArgumentException.class,
				() -> FaixaPreco.deOpcionais(new BigDecimal("-1.00"), new BigDecimal("10.00")));
		assertThrows(IllegalArgumentException.class,
				() -> FaixaPreco.deOpcionais(new BigDecimal("80.00"), new BigDecimal("20.00")));
		var valida = FaixaPreco.deOpcionais(new BigDecimal("10.00"), new BigDecimal("50.00")).orElseThrow();
		assertTrue(valida.contem(new BigDecimal("10.00")));
		assertTrue(valida.contem(new BigDecimal("50.00")));
		assertFalse(valida.contem(new BigDecimal("50.01")));
	}

	@Test
	void observerPreAgregaMultiplasVariantesDaMesmaCartaEEvitandoDuplicacaoEIgnorandoSelados() {
		var cartaLuffy = new CartaIdentificador("OP01-001");
		var prodNmId = new ProdutoIdentificador("PRD-OP01-001-NM");
		var prodPlId = new ProdutoIdentificador("PRD-OP01-001-PL");
		var boxId = new ProdutoIdentificador("PRD-BOX-01");

		bancoProdutos.put(prodNmId, new ProdutoLoja(Optional.of(prodNmId), Optional.of(cartaLuffy),
				Optional.of(new ColecaoIdentificador("OP-01")), "Luffy NM", TipoProdutoLoja.CARTA_AVULSA,
				Optional.of("Near Mint"), Optional.of("Red"), Optional.of("L"), Optional.of("Leader"),
				new BigDecimal("60.00"), 20, true));
		bancoProdutos.put(prodPlId, new ProdutoLoja(Optional.of(prodPlId), Optional.of(cartaLuffy),
				Optional.of(new ColecaoIdentificador("OP-01")), "Luffy PL", TipoProdutoLoja.CARTA_AVULSA,
				Optional.of("Played"), Optional.of("Red"), Optional.of("L"), Optional.of("Leader"),
				new BigDecimal("30.00"), 20, true));
		bancoProdutos.put(boxId, new ProdutoLoja(Optional.of(boxId), Optional.empty(),
				Optional.of(new ColecaoIdentificador("OP-01")), "Booster Box OP-01", TipoProdutoLoja.BOOSTER_BOX,
				Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), new BigDecimal("450.00"), 500,
				true));

		var pedId = new PedidoIdentificador("PED-MULTI-1");
		var itens = List.of(
				new ItemPedido(prodNmId, Optional.of(cartaLuffy), "Luffy NM", 2, new BigDecimal("60.00")),
				new ItemPedido(prodPlId, Optional.of(cartaLuffy), "Luffy PL", 1, new BigDecimal("30.00")),
				new ItemPedido(boxId, Optional.empty(), "Booster Box OP-01", 1, new BigDecimal("450.00")));
		var criado = Pedido.criar(new UsuarioIdentificador("ricardo"), Optional.empty(), itens,
				new EnderecoEntrega("50030230", "Rua A", "10", Optional.empty(), "Bairro", "Recife", "PE"),
				new TarifaFrete(ModalidadeFrete.PAC, new BigDecimal("15.00"), 5), MetodoPagamento.CARTAO, AGORA);
		var pago = criado.confirmarPagamento(criado.getTentativaVigente(), MetodoPagamento.CARTAO,
				criado.getValorTotal(), Optional.of("REF-1"), AGORA).getPedido();
		var pagoPersistido = new Pedido(Optional.of(pedId), pago.getComprador(), pago.getDestinatario(), pago.getItens(),
				pago.getEnderecoEntrega(), pago.getFrete(), pago.getEnvio(), pago.getTentativas(),
				pago.getTentativaVigente(), pago.getEventos(), pago.getConciliacoes(), pago.getTipo(), pago.getStatus(),
				pago.getMetodoPagamentoAtual(), pago.getSubtotalProdutos(), pago.getValorFrete(),
				pago.getValorDesconto(), pago.getValorTotal(), pago.getCriadoEm(), pago.getExpiraEm(), pago.getPagoEm());
		bancoPedidos.put(pedId, pagoPersistido);

		observer.aoAprovarPagamento(pedId);
		observer.aoAprovarPagamento(pedId);

		assertEquals(1, bancoPerfis.size());
		var linha = bancoPerfis.values().iterator().next();
		assertEquals(3, linha.getQuantidadeLiquida());
		assertEquals(0, new BigDecimal("50.00").compareTo(linha.getPrecoUnitario()));
		assertEquals(3, observer.consultarQuantidadeCartaNoPerfil(new UsuarioIdentificador("ricardo"), cartaLuffy));

		observer.aoReembolsarPedido(pedId);
		observer.aoReembolsarPedido(pedId);
		assertEquals(0, observer.consultarQuantidadeCartaNoPerfil(new UsuarioIdentificador("ricardo"), cartaLuffy));
	}

	@Test
	void recomendacaoServicoCalculaHistoricoComToleranciaDePrecoEExibePrecoMedioHistorico() {
		var cartaHist = new CartaIdentificador("OP01-025");
		var cartaNova = new CartaIdentificador("OP01-047");
		var prodHist = new ProdutoIdentificador("PRD-OP01-025");
		var prodNova = new ProdutoIdentificador("PRD-OP01-047");

		bancoProdutos.put(prodHist, new ProdutoLoja(Optional.of(prodHist), Optional.of(cartaHist),
				Optional.of(new ColecaoIdentificador("OP-01")), "Zoro", TipoProdutoLoja.CARTA_AVULSA,
				Optional.of("Near Mint"), Optional.of("Red"), Optional.of("SR"), Optional.of("Character"),
				new BigDecimal("50.00"), 20, true));
		bancoProdutos.put(prodNova, new ProdutoLoja(Optional.of(prodNova), Optional.of(cartaNova),
				Optional.of(new ColecaoIdentificador("OP-01")), "Nami", TipoProdutoLoja.CARTA_AVULSA,
				Optional.of("Near Mint"), Optional.of("Red"), Optional.of("SR"), Optional.of("Character"),
				new BigDecimal("55.00"), 20, true));
		bancoDisp.put(prodHist, new DisponibilidadeProduto(Optional.of(new DisponibilidadeProdutoIdentificador("EST-1")),
				prodHist, 3, List.of()));
		bancoDisp.put(prodNova, new DisponibilidadeProduto(Optional.of(new DisponibilidadeProdutoIdentificador("EST-2")),
				prodNova, 3, List.of()));

		var pccId = new PerfilConsumoCartaIdentificador("PCC-1");
		bancoPerfis.put(pccId, new PerfilConsumoCarta(Optional.of(pccId), new UsuarioIdentificador("ricardo"),
				new PedidoIdentificador("PED-1"), cartaHist, Optional.of(new ColecaoIdentificador("OP-01")),
				Optional.of("Red"), Optional.of("Character"), Optional.of("SR"), new BigDecimal("50.00"), 2, AGORA));

		var resultado = recomendacaoServico.recomendar(new UsuarioIdentificador("ricardo"));
		assertEquals(RecomendacaoServico.FONTE_HISTORICO, resultado.getFonte());
		assertEquals(Optional.of("OP-01"), resultado.getColecaoFavorita());
		assertEquals(Optional.of("Character"), resultado.getCategoriaMaisComprada());
		assertEquals(Optional.of(new BigDecimal("50.00")), resultado.getPrecoMedioHistorico());

		var recNova = resultado.getItens().stream().filter(r -> r.getCarta().equals(cartaNova)).findFirst()
				.orElseThrow();
		assertEquals(0, BigDecimal.ONE.compareTo(recNova.getPontuacao()));
		assertNull(recNova.getPontuacaoPreferencias());
		assertEquals(0, new BigDecimal("0.90")
				.compareTo(recomendacaoServico.calcularCompatibilidade(new UsuarioIdentificador("ricardo"), cartaHist)));
	}

	@Test
	void exigeProprietarioParaPreferenciasERecomendacoes() {
		usuarioAutenticado = "outro-usuario";
		assertThrows(NaoAutorizadoExcecao.class,
				() -> preferenciasServico.consultarOuInstanciar(new UsuarioIdentificador("ricardo")));
		assertThrows(NaoAutorizadoExcecao.class,
				() -> recomendacaoServico.recomendar(new UsuarioIdentificador("ricardo")));
		assertThrows(NaoAutorizadoExcecao.class,
				() -> recomendacaoServico.calcularCompatibilidade(new UsuarioIdentificador("ricardo"),
						new CartaIdentificador("OP01-001")));
	}
}

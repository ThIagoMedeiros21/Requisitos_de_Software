package com.cesar.tgchub.tcghub.dominio.loja.wishlist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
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
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CondicaoCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.IdiomaCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ItemColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.IColecaoPessoalRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.Carrinho;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.CarrinhoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.CarrinhoServico;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.spi.ICarrinhoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.CatalogoLojaServico;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.TipoProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.CompraServico;
import com.cesar.tgchub.tcghub.dominio.loja.compra.EnderecoEntrega;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ItemPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.MetodoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoEventoObserver;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoCliente;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoClienteIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.spi.IEnderecoClienteRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeEstoqueObserver;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProduto;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProdutoServico;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.frete.FreteServico;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.RegraTarifaFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.TarifaFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.spi.IRegraTarifaFreteRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.spi.IWishlistRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

class WishlistDominioTest {
	private static final Instant INSTANTE_BASE = Instant.parse("2026-12-02T12:00:00Z");

	private Map<WishlistIdentificador, Wishlist> bancoWishlists;
	private Map<ProdutoIdentificador, ProdutoLoja> bancoProdutos;
	private Map<DisponibilidadeProdutoIdentificador, DisponibilidadeProduto> bancoDisponibilidades;
	private Map<EnderecoClienteIdentificador, EnderecoCliente> bancoEnderecos;
	private Map<CarrinhoIdentificador, Carrinho> bancoCarrinhos;
	private Map<PedidoIdentificador, Pedido> bancoPedidos;
	private Map<UsuarioIdentificador, ColecaoPessoal> bancoColecoes;

	private String usuarioAtual;
	private boolean adminAtual;
	private ISegurancaServico segurancaServico;
	private IWishlistRepositorio wishlistRepositorio;
	private WishlistServico wishlistServico;
	private PresenteServico presenteServico;
	private CarrinhoServico carrinhoServico;
	private CompraServico compraServico;
	private CatalogoLojaServico catalogoLojaServico;
	private DisponibilidadeProdutoServico disponibilidadeProdutoServico;
	private WishlistAlertaObserver wishlistAlertaObserver;

	@BeforeEach
	void configurar() {
		bancoWishlists = new LinkedHashMap<>();
		bancoProdutos = new LinkedHashMap<>();
		bancoDisponibilidades = new LinkedHashMap<>();
		bancoEnderecos = new LinkedHashMap<>();
		bancoCarrinhos = new LinkedHashMap<>();
		bancoPedidos = new LinkedHashMap<>();
		bancoColecoes = new LinkedHashMap<>();

		usuarioAtual = "ricardo";
		adminAtual = false;

		segurancaServico = mock(ISegurancaServico.class);
		when(segurancaServico.getUsuario()).thenAnswer(inv -> usuarioAtual);
		when(segurancaServico.possuiAutorizacao(Autorizacao.USUARIO.name())).thenReturn(true);
		when(segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenAnswer(inv -> adminAtual);

		var seqWis = new AtomicInteger();
		wishlistRepositorio = mock(IWishlistRepositorio.class);
		when(wishlistRepositorio.existePorIdentificador(any())).thenAnswer(inv -> bancoWishlists.containsKey(inv.getArgument(0)));
		when(wishlistRepositorio.buscarPorIdentificador(any())).thenAnswer(inv -> bancoWishlists.get(inv.getArgument(0)));
		when(wishlistRepositorio.existePorUsuario(any())).thenAnswer(
				inv -> bancoWishlists.values().stream().anyMatch(w -> w.getUsuario().equals(inv.getArgument(0))));
		when(wishlistRepositorio.buscarPorUsuario(any())).thenAnswer(inv -> bancoWishlists.values().stream()
				.filter(w -> w.getUsuario().equals(inv.getArgument(0))).findFirst().orElseThrow());
		when(wishlistRepositorio.existePorToken(anyString())).thenAnswer(inv -> bancoWishlists.values().stream()
				.anyMatch(w -> w.getTokenPublico().map(t -> t.equals(inv.getArgument(0))).orElse(false)));
		when(wishlistRepositorio.buscarPorToken(anyString())).thenAnswer(inv -> bancoWishlists.values().stream()
				.filter(w -> w.getTokenPublico().map(t -> t.equals(inv.getArgument(0))).orElse(false)).findFirst()
				.orElseThrow());
		when(wishlistRepositorio.listarTodas()).thenAnswer(inv -> List.copyOf(bancoWishlists.values()));
		when(wishlistRepositorio.existePorPedidoPresente(any())).thenAnswer(inv -> bancoWishlists.values().stream()
				.anyMatch(w -> w.contemPedidoPresente(inv.getArgument(0))));
		when(wishlistRepositorio.buscarPorPedidoPresente(any())).thenAnswer(inv -> bancoWishlists.values().stream()
				.filter(w -> w.contemPedidoPresente(inv.getArgument(0))).findFirst().orElseThrow());
		when(wishlistRepositorio.incluir(any())).thenAnswer(inv -> {
			Wishlist w = inv.getArgument(0);
			var id = w.getIdentificador().orElseGet(() -> new WishlistIdentificador("WIS-" + seqWis.incrementAndGet()));
			var salvo = new Wishlist(Optional.of(id), w.getUsuario(), w.isPublica(), w.getTokenPublico(), w.getItens(),
					w.getCriadoEm(), w.getAtualizadoEm());
			bancoWishlists.put(id, salvo);
			return salvo;
		});
		doAnswer(inv -> {
			Wishlist w = inv.getArgument(0);
			bancoWishlists.put(w.getIdentificador().orElseThrow(), w);
			return null;
		}).when(wishlistRepositorio).alterar(any());

		var produtoRepo = mock(IProdutoLojaRepositorio.class);
		when(produtoRepo.existePorIdentificador(any())).thenAnswer(inv -> bancoProdutos.containsKey(inv.getArgument(0)));
		when(produtoRepo.buscarPorIdentificador(any())).thenAnswer(inv -> bancoProdutos.get(inv.getArgument(0)));
		when(produtoRepo.listarPorCarta(any())).thenAnswer(inv -> bancoProdutos.values().stream()
				.filter(p -> p.getCarta().map(c -> c.equals(inv.getArgument(0))).orElse(false)).toList());
		doAnswer(inv -> {
			ProdutoLoja p = inv.getArgument(0);
			bancoProdutos.put(p.getIdentificador().orElseThrow(), p);
			return null;
		}).when(produtoRepo).alterar(any());

		var dispRepo = mock(IDisponibilidadeProdutoRepositorio.class);
		when(dispRepo.existePorProduto(any())).thenAnswer(inv -> bancoDisponibilidades.values().stream()
				.anyMatch(d -> d.getProduto().equals(inv.getArgument(0))));
		when(dispRepo.buscarPorProduto(any())).thenAnswer(inv -> bancoDisponibilidades.values().stream()
				.filter(d -> d.getProduto().equals(inv.getArgument(0))).findFirst().orElseThrow());
		doAnswer(inv -> {
			DisponibilidadeProduto d = inv.getArgument(0);
			bancoDisponibilidades.put(d.getIdentificador().orElseThrow(), d);
			return null;
		}).when(dispRepo).alterar(any());

		var endRepo = mock(IEnderecoClienteRepositorio.class);
		when(endRepo.listarPorUsuario(any())).thenAnswer(inv -> bancoEnderecos.values().stream()
				.filter(e -> e.getUsuario().equals(inv.getArgument(0))).toList());

		var tarifaRepo = mock(IRegraTarifaFreteRepositorio.class);
		when(tarifaRepo.listarAtivas()).thenReturn(List.of(new RegraTarifaFrete(Optional.empty(), "00000-000",
				"99999-999", 10000, ModalidadeFrete.PAC, new BigDecimal("20.00"), 5, true)));

		var seqPed = new AtomicInteger();
		var pedidoRepo = mock(IPedidoRepositorio.class);
		when(pedidoRepo.existePorIdentificador(any())).thenAnswer(inv -> bancoPedidos.containsKey(inv.getArgument(0)));
		when(pedidoRepo.buscarPorIdentificador(any())).thenAnswer(inv -> bancoPedidos.get(inv.getArgument(0)));
		when(pedidoRepo.incluir(any())).thenAnswer(inv -> {
			Pedido p = inv.getArgument(0);
			var id = p.getIdentificador().orElseGet(() -> new PedidoIdentificador("PED-" + seqPed.incrementAndGet()));
			var salvo = new Pedido(Optional.of(id), p.getComprador(), p.getDestinatario(), p.getItens(),
					p.getEnderecoEntrega(), p.getFrete(), p.getEnvio(), p.getTentativas(), p.getTentativaVigente(),
					p.getEventos(), p.getConciliacoes(), p.getTipo(), p.getStatus(), p.getMetodoPagamentoAtual(),
					p.getSubtotalProdutos(), p.getValorFrete(), p.getValorDesconto(), p.getValorTotal(),
					p.getCriadoEm(), p.getExpiraEm(), p.getPagoEm());
			bancoPedidos.put(id, salvo);
			return salvo;
		});
		doAnswer(inv -> {
			Pedido p = inv.getArgument(0);
			bancoPedidos.put(p.getIdentificador().orElseThrow(), p);
			return null;
		}).when(pedidoRepo).alterar(any());

		var colecaoRepo = mock(IColecaoPessoalRepositorio.class);
		when(colecaoRepo.existePorUsuario(any())).thenAnswer(inv -> bancoColecoes.containsKey(inv.getArgument(0)));
		when(colecaoRepo.buscarPorUsuario(any())).thenAnswer(inv -> bancoColecoes.get(inv.getArgument(0)));

		var seqCar = new AtomicInteger();
		var carrinhoRepo = mock(ICarrinhoRepositorio.class);
		when(carrinhoRepo.existePorUsuario(any())).thenAnswer(inv -> bancoCarrinhos.values().stream()
				.anyMatch(c -> c.getUsuario().equals(inv.getArgument(0))));
		when(carrinhoRepo.buscarPorUsuario(any())).thenAnswer(inv -> bancoCarrinhos.values().stream()
				.filter(c -> c.getUsuario().equals(inv.getArgument(0))).findFirst().orElseThrow());
		when(carrinhoRepo.incluir(any())).thenAnswer(inv -> {
			Carrinho c = inv.getArgument(0);
			var id = c.getIdentificador().orElseGet(() -> new CarrinhoIdentificador("CAR-" + seqCar.incrementAndGet()));
			var salvo = new Carrinho(Optional.of(id), c.getUsuario(), c.getItens(), c.getAtualizadoEm());
			bancoCarrinhos.put(id, salvo);
			return salvo;
		});
		doAnswer(inv -> {
			Carrinho c = inv.getArgument(0);
			bancoCarrinhos.put(c.getIdentificador().orElseThrow(), c);
			return null;
		}).when(carrinhoRepo).alterar(any());

		var relogio = Clock.fixed(INSTANTE_BASE, ZoneOffset.UTC);
		wishlistAlertaObserver = new WishlistAlertaObserver(wishlistRepositorio, produtoRepo, dispRepo, relogio);
		var dispObserver = new DisponibilidadeEstoqueObserver(pedidoRepo, dispRepo, List.of(wishlistAlertaObserver));
		var pedidoObserver = new PedidoEventoObserver(List.of(dispObserver, wishlistAlertaObserver));
		catalogoLojaServico = new CatalogoLojaServico(segurancaServico, produtoRepo, List.of(wishlistAlertaObserver));
		disponibilidadeProdutoServico = new DisponibilidadeProdutoServico(segurancaServico, dispRepo,
				List.of(wishlistAlertaObserver));
		carrinhoServico = new CarrinhoServico(segurancaServico, carrinhoRepo, produtoRepo, dispRepo);
		compraServico = new CompraServico(segurancaServico, pedidoRepo, carrinhoRepo, produtoRepo,
				dispRepo, new FreteServico(tarifaRepo), pedidoObserver, relogio);
		wishlistServico = new WishlistServico(segurancaServico, wishlistRepositorio, produtoRepo, dispRepo, colecaoRepo,
				relogio);
		presenteServico = new PresenteServico(segurancaServico, wishlistRepositorio, produtoRepo, dispRepo, endRepo,
				new FreteServico(tarifaRepo), compraServico, relogio);
	}

	@Test
	void consultarQuantidadePossuidaSomaTodosIdiomasECondicoesR1Rn007() {
		var ricardo = new UsuarioIdentificador("ricardo");
		var zoro = new CartaIdentificador("OP01-025");
		var colecao = ColecaoPessoal.nova(ricardo, INSTANTE_BASE)
				.adicionarCarta(new ItemColecaoPessoal(zoro, IdiomaCarta.PORTUGUES, CondicaoCarta.NEAR_MINT, 2,
						Optional.empty(), INSTANTE_BASE, INSTANTE_BASE))
				.adicionarCarta(new ItemColecaoPessoal(zoro, IdiomaCarta.INGLES, CondicaoCarta.PLAYED, 1,
						Optional.empty(), INSTANTE_BASE, INSTANTE_BASE));
		bancoColecoes.put(ricardo, colecao);

		assertEquals(3, wishlistServico.consultarQuantidadePossuida(ricardo, zoro));
		assertEquals(0, wishlistServico.consultarQuantidadePossuida(ricardo, new CartaIdentificador("OP01-016")));
	}

	@Test
	void rotacionarTokenInvalidaAnteriorEPreservaItens() {
		var ricardo = new UsuarioIdentificador("ricardo");
		wishlistServico.adicionarItem(ricardo, new CartaIdentificador("OP01-016"), "Near Mint", 2, Optional.empty(),
				false, false);
		var habilitada = wishlistServico.habilitarCompartilhamento(ricardo);
		var token1 = habilitada.getTokenPublico().orElseThrow();

		var rotacionada = wishlistServico.rotacionarToken(ricardo);
		var token2 = rotacionada.getTokenPublico().orElseThrow();

		assertNotEquals(token1, token2);
		assertThrows(AgregadoInexistenteExcecao.class, () -> wishlistServico.consultarPorToken(token1));
		assertEquals(1, wishlistServico.consultarPorToken(token2).getItens().size());
	}

	@Test
	void reembolsoLiberaReservaPresenteERestauraRestante() {
		var ricardo = new UsuarioIdentificador("ricardo");
		var comprador = new UsuarioIdentificador("amigo");
		var nami = new CartaIdentificador("OP01-016");
		var prodId = new ProdutoIdentificador("PRD-OP01-016-NM");
		bancoProdutos.put(prodId, new ProdutoLoja(Optional.of(prodId), Optional.of(nami),
				Optional.of(new ColecaoIdentificador("OP-01")), "Nami (Near Mint)", TipoProdutoLoja.CARTA_AVULSA,
				Optional.of("Near Mint"), Optional.of("Red"), Optional.of("R"), Optional.of("Character"),
				new BigDecimal("40.00"), 50, true));
		var estId = new DisponibilidadeProdutoIdentificador("EST-1");
		bancoDisponibilidades.put(estId, new DisponibilidadeProduto(Optional.of(estId), prodId, 5, List.of()));
		var endId = new EnderecoClienteIdentificador("END-1");
		bancoEnderecos.put(endId, new EnderecoCliente(Optional.of(endId), ricardo, "Ricardo", "01310-100",
				"Av. Paulista", "1000", Optional.empty(), "Bela Vista", "São Paulo", "SP", true, INSTANTE_BASE,
				INSTANTE_BASE));

		var w = wishlistServico.adicionarItem(ricardo, nami, "Near Mint", 1, Optional.empty(), false, false);
		w = wishlistServico.habilitarCompartilhamento(ricardo);
		var token = w.getTokenPublico().orElseThrow();
		var itemId = w.getItens().get(0).getIdentificador();

		usuarioAtual = "amigo";
		var pedido = presenteServico.comprarPresente(token, itemId, comprador, prodId, 1, ModalidadeFrete.PAC,
				MetodoPagamento.PIX);
		var pedidoId = pedido.getIdentificador().orElseThrow();
		compraServico.confirmarPagamento(pedidoId, pedido.getTentativaVigente(), MetodoPagamento.PIX,
				pedido.getValorTotal(), Optional.of("REF-OK"));

		assertEquals(0, wishlistRepositorio.buscarPorUsuario(ricardo).obterItem(itemId).quantidadeRestante());
		assertEquals(1, wishlistRepositorio.buscarPorUsuario(ricardo).obterItem(itemId).quantidadeAdquirida());

		compraServico.reembolsarPedido(comprador, pedidoId);

		var itemPosReembolso = wishlistRepositorio.buscarPorUsuario(ricardo).obterItem(itemId);
		assertEquals(StatusReservaPresente.LIBERADA, itemPosReembolso.getReservas().get(0).getStatus());
		assertEquals(0, itemPosReembolso.quantidadeAdquirida());
		assertEquals(1, itemPosReembolso.quantidadeRestante());
	}

	@Test
	void histereseDeEstoqueRearmaAposEsgotamentoERejeitaAutoPresente() {
		var ricardo = new UsuarioIdentificador("ricardo");
		var robin = new CartaIdentificador("OP01-018");
		var prodId = new ProdutoIdentificador("PRD-OP01-018-NM");
		bancoProdutos.put(prodId, new ProdutoLoja(Optional.of(prodId), Optional.of(robin),
				Optional.of(new ColecaoIdentificador("OP-01")), "Robin (Near Mint)", TipoProdutoLoja.CARTA_AVULSA,
				Optional.of("Near Mint"), Optional.of("Purple"), Optional.of("R"), Optional.of("Character"),
				new BigDecimal("35.00"), 50, true));
		var estId = new DisponibilidadeProdutoIdentificador("EST-2");
		bancoDisponibilidades.put(estId, new DisponibilidadeProduto(Optional.of(estId), prodId, 0, List.of()));
		var endId = new EnderecoClienteIdentificador("END-2");
		bancoEnderecos.put(endId, new EnderecoCliente(Optional.of(endId), ricardo, "Ricardo", "01310-100",
				"Av. Paulista", "1000", Optional.empty(), "Bela Vista", "São Paulo", "SP", true, INSTANTE_BASE,
				INSTANTE_BASE));

		var w = wishlistServico.adicionarItem(ricardo, robin, "Near Mint", 1, Optional.empty(), false, true);
		w = wishlistServico.habilitarCompartilhamento(ricardo);
		var token = w.getTokenPublico().orElseThrow();
		var itemId = w.getItens().get(0).getIdentificador();

		adminAtual = true;
		disponibilidadeProdutoServico.atualizarQuantidadeTotal(prodId, 3);
		disponibilidadeProdutoServico.atualizarQuantidadeTotal(prodId, 5);
		assertEquals(1, wishlistRepositorio.buscarPorUsuario(ricardo).obterItem(itemId).getNotificacoes().size());

		disponibilidadeProdutoServico.atualizarQuantidadeTotal(prodId, 0);
		assertFalse(wishlistRepositorio.buscarPorUsuario(ricardo).obterItem(itemId).isEstoqueCondicaoAtendida());

		disponibilidadeProdutoServico.atualizarQuantidadeTotal(prodId, 2);
		var itemFinal = wishlistRepositorio.buscarPorUsuario(ricardo).obterItem(itemId);
		assertTrue(itemFinal.isEstoqueCondicaoAtendida());
		assertEquals(2, itemFinal.getNotificacoes().size());

		adminAtual = false;
		assertThrows(IllegalArgumentException.class, () -> presenteServico.comprarPresente(token, itemId, ricardo,
				prodId, 1, ModalidadeFrete.PAC, MetodoPagamento.PIX));

		var itemPedido = new ItemPedido(prodId, Optional.of(robin), "Robin", 1, new BigDecimal("35.00"));
		var endereco = new EnderecoEntrega("01310-100", "Av. Paulista", "1000", Optional.empty(), "Bela Vista",
				"São Paulo", "SP");
		var tarifa = new TarifaFrete(ModalidadeFrete.PAC, new BigDecimal("20.00"), 5);
		assertThrows(IllegalArgumentException.class, () -> Pedido.criarPresente(ricardo, ricardo,
				List.of(itemPedido), endereco, tarifa, MetodoPagamento.PIX, INSTANTE_BASE));
	}

	@Test
	void esgotamentoPorPedidoNormalRearmaHistereseEstoqueEPrecoParaNovaReposicao() {
		var ricardo = new UsuarioIdentificador("ricardo");
		var comprador = new UsuarioIdentificador("comprador");
		var chopper = new CartaIdentificador("OP01-015");
		var prodId = new ProdutoIdentificador("PRD-OP01-015-NM");
		bancoProdutos.put(prodId, new ProdutoLoja(Optional.of(prodId), Optional.of(chopper),
				Optional.of(new ColecaoIdentificador("OP-01")), "Chopper (Near Mint)", TipoProdutoLoja.CARTA_AVULSA,
				Optional.of("Near Mint"), Optional.of("Red"), Optional.of("UC"), Optional.of("Character"),
				new BigDecimal("4.20"), 10, true));
		var estId = new DisponibilidadeProdutoIdentificador("EST-3");
		bancoDisponibilidades.put(estId, new DisponibilidadeProduto(Optional.of(estId), prodId, 3, List.of()));

		var w = wishlistServico.adicionarItem(ricardo, chopper, "Near Mint", 1, Optional.of(new BigDecimal("5.00")),
				true, true);
		var itemId = w.getItens().get(0).getIdentificador();
		w = wishlistServico.verificarAlertasUsuario(ricardo);
		var itemInicial = w.obterItem(itemId);
		assertTrue(itemInicial.isEstoqueCondicaoAtendida());
		assertTrue(itemInicial.isPrecoCondicaoAtendida());
		assertEquals(2, itemInicial.getNotificacoes().size());

		usuarioAtual = "comprador";
		carrinhoServico.adicionarProduto(comprador, prodId, 3);
		var enderecoComprador = new EnderecoEntrega("01310-100", "Av. Paulista", "200", Optional.empty(),
				"Bela Vista", "São Paulo", "SP");
		var pedido = compraServico.criarPedido(comprador, enderecoComprador, ModalidadeFrete.PAC, MetodoPagamento.PIX);

		var itemAposEsgotamento = wishlistRepositorio.buscarPorUsuario(ricardo).obterItem(itemId);
		assertFalse(itemAposEsgotamento.isEstoqueCondicaoAtendida());
		assertFalse(itemAposEsgotamento.isPrecoCondicaoAtendida());

		compraServico.confirmarPagamento(pedido.getIdentificador().orElseThrow(), pedido.getTentativaVigente(),
				MetodoPagamento.PIX, pedido.getValorTotal(), Optional.of("REF-PED-1"));

		adminAtual = true;
		disponibilidadeProdutoServico.atualizarQuantidadeTotal(prodId, 2);

		var itemAposReposicao = wishlistRepositorio.buscarPorUsuario(ricardo).obterItem(itemId);
		assertTrue(itemAposReposicao.isEstoqueCondicaoAtendida());
		assertTrue(itemAposReposicao.isPrecoCondicaoAtendida());
		assertEquals(4, itemAposReposicao.getNotificacoes().size());
		assertEquals(2, itemAposReposicao.getNotificacoes().stream()
				.filter(n -> n.getTipo() == TipoNotificacaoWishlist.ESTOQUE).count());
		assertEquals(2, itemAposReposicao.getNotificacoes().stream()
				.filter(n -> n.getTipo() == TipoNotificacaoWishlist.PRECO).count());
	}

	@Test
	void esgotamentoVarianteMaisBarataPorPedidoRearmaHistereseDePrecoComDuasVariantes() {
		var ricardo = new UsuarioIdentificador("ricardo");
		var comprador = new UsuarioIdentificador("comprador2");
		var zoro = new CartaIdentificador("OP01-001");
		var prodCaro = new ProdutoIdentificador("PRD-OP01-001-NM");
		var prodBarato = new ProdutoIdentificador("PRD-OP01-001-NM-CHEAP");
		bancoProdutos.put(prodCaro, new ProdutoLoja(Optional.of(prodCaro), Optional.of(zoro),
				Optional.of(new ColecaoIdentificador("OP-01")), "Zoro (Near Mint)", TipoProdutoLoja.CARTA_AVULSA,
				Optional.of("Near Mint"), Optional.of("Red"), Optional.of("L"), Optional.of("Leader"),
				new BigDecimal("68.90"), 10, true));
		bancoProdutos.put(prodBarato, new ProdutoLoja(Optional.of(prodBarato), Optional.of(zoro),
				Optional.of(new ColecaoIdentificador("OP-01")), "Zoro Promo (Near Mint)",
				TipoProdutoLoja.CARTA_AVULSA, Optional.of("Near Mint"), Optional.of("Red"), Optional.of("L"),
				Optional.of("Leader"), new BigDecimal("40.00"), 10, true));
		var estCaro = new DisponibilidadeProdutoIdentificador("EST-4A");
		var estBarato = new DisponibilidadeProdutoIdentificador("EST-4B");
		bancoDisponibilidades.put(estCaro, new DisponibilidadeProduto(Optional.of(estCaro), prodCaro, 4, List.of()));
		bancoDisponibilidades.put(estBarato, new DisponibilidadeProduto(Optional.of(estBarato), prodBarato, 1, List.of()));

		var w = wishlistServico.adicionarItem(ricardo, zoro, "Near Mint", 1, Optional.of(new BigDecimal("50.00")),
				true, false);
		var itemId = w.getItens().get(0).getIdentificador();
		w = wishlistServico.verificarAlertasUsuario(ricardo);
		assertTrue(w.obterItem(itemId).isPrecoCondicaoAtendida());
		assertEquals(1, w.obterItem(itemId).getNotificacoes().size());

		usuarioAtual = "comprador2";
		carrinhoServico.adicionarProduto(comprador, prodBarato, 1);
		var enderecoComprador = new EnderecoEntrega("01310-100", "Av. Paulista", "300", Optional.empty(),
				"Bela Vista", "São Paulo", "SP");
		var pedido = compraServico.criarPedido(comprador, enderecoComprador, ModalidadeFrete.PAC, MetodoPagamento.PIX);

		var itemAposEsgotarBarata = wishlistRepositorio.buscarPorUsuario(ricardo).obterItem(itemId);
		assertFalse(itemAposEsgotarBarata.isPrecoCondicaoAtendida());

		compraServico.confirmarPagamento(pedido.getIdentificador().orElseThrow(), pedido.getTentativaVigente(),
				MetodoPagamento.PIX, pedido.getValorTotal(), Optional.of("REF-PED-2"));

		adminAtual = true;
		disponibilidadeProdutoServico.atualizarQuantidadeTotal(prodBarato, 2);

		var itemAposReposicao = wishlistRepositorio.buscarPorUsuario(ricardo).obterItem(itemId);
		assertTrue(itemAposReposicao.isPrecoCondicaoAtendida());
		assertEquals(2, itemAposReposicao.getNotificacoes().stream()
				.filter(n -> n.getTipo() == TipoNotificacaoWishlist.PRECO).count());
	}

	@Test
	void comprarPresenteEsgotandoEstoquePreservaFlagsRearmadasERegistraReservaPresente() {
		var ricardo = new UsuarioIdentificador("ricardo");
		var amigo = new UsuarioIdentificador("amigo_presente");
		var sanji = new CartaIdentificador("OP01-013");
		var prodId = new ProdutoIdentificador("PRD-OP01-013-NM");
		bancoProdutos.put(prodId, new ProdutoLoja(Optional.of(prodId), Optional.of(sanji),
				Optional.of(new ColecaoIdentificador("OP-01")), "Sanji (Near Mint)", TipoProdutoLoja.CARTA_AVULSA,
				Optional.of("Near Mint"), Optional.of("Red"), Optional.of("R"), Optional.of("Character"),
				new BigDecimal("25.00"), 10, true));
		var estId = new DisponibilidadeProdutoIdentificador("EST-5");
		bancoDisponibilidades.put(estId, new DisponibilidadeProduto(Optional.of(estId), prodId, 1, List.of()));
		var endId = new EnderecoClienteIdentificador("END-5");
		bancoEnderecos.put(endId, new EnderecoCliente(Optional.of(endId), ricardo, "Ricardo", "01310-100",
				"Av. Paulista", "1000", Optional.empty(), "Bela Vista", "São Paulo", "SP", true, INSTANTE_BASE,
				INSTANTE_BASE));

		var w = wishlistServico.adicionarItem(ricardo, sanji, "Near Mint", 2, Optional.of(new BigDecimal("30.00")),
				true, true);
		w = wishlistServico.habilitarCompartilhamento(ricardo);
		var token = w.getTokenPublico().orElseThrow();
		var itemId = w.getItens().get(0).getIdentificador();
		w = wishlistServico.verificarAlertasUsuario(ricardo);
		assertTrue(w.obterItem(itemId).isEstoqueCondicaoAtendida());
		assertTrue(w.obterItem(itemId).isPrecoCondicaoAtendida());
		assertEquals(2, w.obterItem(itemId).getNotificacoes().size());

		usuarioAtual = "amigo_presente";
		var pedido = presenteServico.comprarPresente(token, itemId, amigo, prodId, 1, ModalidadeFrete.PAC,
				MetodoPagamento.PIX);
		var pedidoId = pedido.getIdentificador().orElseThrow();

		var itemPosPresente = wishlistRepositorio.buscarPorUsuario(ricardo).obterItem(itemId);
		assertFalse(itemPosPresente.isEstoqueCondicaoAtendida());
		assertFalse(itemPosPresente.isPrecoCondicaoAtendida());
		assertEquals(1, itemPosPresente.getReservas().size());
		assertEquals(pedidoId, itemPosPresente.getReservas().get(0).getPedido());
		assertEquals(StatusReservaPresente.RESERVADA, itemPosPresente.getReservas().get(0).getStatus());
		assertEquals(1, itemPosPresente.quantidadeReservada());
		assertEquals(1, itemPosPresente.quantidadeRestante());

		compraServico.confirmarPagamento(pedidoId, pedido.getTentativaVigente(), MetodoPagamento.PIX,
				pedido.getValorTotal(), Optional.of("REF-PRES-LAST"));

		adminAtual = true;
		disponibilidadeProdutoServico.atualizarQuantidadeTotal(prodId, 3);

		var itemPosReposicao = wishlistRepositorio.buscarPorUsuario(ricardo).obterItem(itemId);
		assertTrue(itemPosReposicao.isEstoqueCondicaoAtendida());
		assertTrue(itemPosReposicao.isPrecoCondicaoAtendida());
		assertEquals(StatusReservaPresente.ADQUIRIDA, itemPosReposicao.getReservas().get(0).getStatus());
		assertEquals(1, itemPosReposicao.quantidadeAdquirida());
		assertEquals(4, itemPosReposicao.getNotificacoes().size());
	}
}

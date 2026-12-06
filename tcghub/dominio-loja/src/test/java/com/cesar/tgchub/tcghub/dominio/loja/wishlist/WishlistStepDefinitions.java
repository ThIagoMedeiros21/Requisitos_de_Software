package com.cesar.tgchub.tcghub.dominio.loja.wishlist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.IColecaoPessoalRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.Carrinho;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.CarrinhoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.CarrinhoServico;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.spi.ICarrinhoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.CatalogoLojaServico;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.FiltroCatalogoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.TipoProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.CompraServico;
import com.cesar.tgchub.tcghub.dominio.loja.compra.MetodoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoEventoObserver;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ResumoCheckout;
import com.cesar.tgchub.tcghub.dominio.loja.compra.TipoPedido;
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
import com.cesar.tgchub.tcghub.dominio.loja.frete.RegraTarifaFreteIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.frete.spi.IRegraTarifaFreteRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.spi.IWishlistRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.Before;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class WishlistStepDefinitions {
	private static final LocalDate DATA_BASE = LocalDate.of(2026, 12, 2);

	private final Map<WishlistIdentificador, Wishlist> bancoWishlists = new LinkedHashMap<>();
	private final Map<ProdutoIdentificador, ProdutoLoja> bancoProdutos = new LinkedHashMap<>();
	private final Map<DisponibilidadeProdutoIdentificador, DisponibilidadeProduto> bancoDisponibilidades = new LinkedHashMap<>();
	private final Map<EnderecoClienteIdentificador, EnderecoCliente> bancoEnderecos = new LinkedHashMap<>();
	private final Map<RegraTarifaFreteIdentificador, RegraTarifaFrete> bancoTarifas = new LinkedHashMap<>();
	private final Map<CarrinhoIdentificador, Carrinho> bancoCarrinhos = new LinkedHashMap<>();
	private final Map<PedidoIdentificador, Pedido> bancoPedidos = new LinkedHashMap<>();
	private final Map<UsuarioIdentificador, ColecaoPessoal> bancoColecoes = new LinkedHashMap<>();

	private final Map<String, CartaIdentificador> aliasCartaPorNome = new LinkedHashMap<>();
	private final Map<String, List<ProdutoIdentificador>> aliasProdutosPorCarta = new LinkedHashMap<>();
	private final Map<String, PedidoIdentificador> aliasPedidos = new LinkedHashMap<>();

	private final AtomicInteger seqWishlist = new AtomicInteger();
	private final AtomicInteger seqToken = new AtomicInteger();
	private final AtomicInteger seqProduto = new AtomicInteger();
	private final AtomicInteger seqDisp = new AtomicInteger();
	private final AtomicInteger seqEndereco = new AtomicInteger();
	private final AtomicInteger seqTarifa = new AtomicInteger();
	private final AtomicInteger seqCarrinho = new AtomicInteger();
	private final AtomicInteger seqPedido = new AtomicInteger();

	private MutableClock relogio;
	private String usuarioAutenticado;
	private String usuarioOperando;
	private boolean adminAtual;

	private ISegurancaServico segurancaServico;
	private IWishlistRepositorio wishlistRepositorio;
	private IProdutoLojaRepositorio produtoRepositorio;
	private IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio;
	private IEnderecoClienteRepositorio enderecoRepositorio;
	private IRegraTarifaFreteRepositorio tarifaRepositorio;
	private ICarrinhoRepositorio carrinhoRepositorio;
	private IPedidoRepositorio pedidoRepositorio;
	private IColecaoPessoalRepositorio colecaoRepositorio;

	private WishlistAlertaObserver wishlistAlertaObserver;
	private DisponibilidadeEstoqueObserver disponibilidadeEstoqueObserver;
	private PedidoEventoObserver pedidoEventoObserver;
	private CatalogoLojaServico catalogoLojaServico;
	private DisponibilidadeProdutoServico disponibilidadeProdutoServico;
	private CarrinhoServico carrinhoServico;
	private FreteServico freteServico;
	private CompraServico compraServico;
	private WishlistServico wishlistServico;
	private PresenteServico presenteServico;

	private Wishlist ultimaWishlist;
	private Wishlist wishlistPublicaConsultada;
	private ResumoCheckout ultimoResumoPresente;
	private Pedido ultimoPedidoPresente;
	private Throwable ultimaExcecao;
	private List<ProdutoIdentificador> variantesMonitoradas = new ArrayList<>();
	private String ultimoTokenGerado;
	private String ultimoEnderecoCadastradoTexto;
	private ProdutoIdentificador produtoUltimoPresente;

	@Before
	public void configurarCenario() {
		bancoWishlists.clear();
		bancoProdutos.clear();
		bancoDisponibilidades.clear();
		bancoEnderecos.clear();
		bancoTarifas.clear();
		bancoCarrinhos.clear();
		bancoPedidos.clear();
		bancoColecoes.clear();
		aliasCartaPorNome.clear();
		aliasProdutosPorCarta.clear();
		aliasPedidos.clear();
		variantesMonitoradas.clear();

		seqWishlist.set(0);
		seqToken.set(0);
		seqProduto.set(0);
		seqDisp.set(0);
		seqEndereco.set(0);
		seqTarifa.set(0);
		seqCarrinho.set(0);
		seqPedido.set(1000);

		relogio = new MutableClock(DATA_BASE.atTime(10, 0).toInstant(ZoneOffset.UTC));
		usuarioAutenticado = "dono-1";
		usuarioOperando = "dono-1";
		adminAtual = false;
		ultimaWishlist = null;
		wishlistPublicaConsultada = null;
		ultimoResumoPresente = null;
		ultimoPedidoPresente = null;
		ultimaExcecao = null;
		ultimoTokenGerado = null;
		ultimoEnderecoCadastradoTexto = null;
		produtoUltimoPresente = null;

		aliasCartaPorNome.put("Nami OP-01", new CartaIdentificador("OP01-016"));
		aliasCartaPorNome.put("Zoro", new CartaIdentificador("OP01-025"));
		aliasCartaPorNome.put("Sanji", new CartaIdentificador("OP01-013"));
		aliasCartaPorNome.put("Robin", new CartaIdentificador("OP01-018"));

		segurancaServico = mock(ISegurancaServico.class);
		when(segurancaServico.getUsuario()).thenAnswer(inv -> usuarioOperando);
		when(segurancaServico.possuiAutorizacao(Autorizacao.USUARIO.name())).thenReturn(true);
		when(segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenAnswer(inv -> adminAtual);

		configurarRepositorios();

		wishlistAlertaObserver = new WishlistAlertaObserver(wishlistRepositorio, produtoRepositorio,
				disponibilidadeRepositorio, relogio);
		disponibilidadeEstoqueObserver = new DisponibilidadeEstoqueObserver(pedidoRepositorio,
				disponibilidadeRepositorio, List.of(wishlistAlertaObserver));
		pedidoEventoObserver = new PedidoEventoObserver(List.of(disponibilidadeEstoqueObserver, wishlistAlertaObserver));
		catalogoLojaServico = new CatalogoLojaServico(segurancaServico, produtoRepositorio,
				List.of(wishlistAlertaObserver));
		disponibilidadeProdutoServico = new DisponibilidadeProdutoServico(segurancaServico, disponibilidadeRepositorio,
				List.of(wishlistAlertaObserver));
		carrinhoServico = new CarrinhoServico(segurancaServico, carrinhoRepositorio, produtoRepositorio,
				disponibilidadeRepositorio);
		freteServico = new FreteServico(tarifaRepositorio);
		compraServico = new CompraServico(segurancaServico, pedidoRepositorio, carrinhoRepositorio, produtoRepositorio,
				disponibilidadeRepositorio, freteServico, pedidoEventoObserver, relogio);
		wishlistServico = WishlistServico.comGeradorToken(segurancaServico, wishlistRepositorio, produtoRepositorio,
				disponibilidadeRepositorio, colecaoRepositorio, relogio, () -> "tok-" + seqToken.incrementAndGet());
		presenteServico = new PresenteServico(segurancaServico, wishlistRepositorio, produtoRepositorio,
				disponibilidadeRepositorio, enderecoRepositorio, freteServico, compraServico, relogio);

		var regraId = new RegraTarifaFreteIdentificador("TRF-PADRAO");
		bancoTarifas.put(regraId, new RegraTarifaFrete(Optional.of(regraId), "00000-000", "99999-999", 10000,
				ModalidadeFrete.PAC, new BigDecimal("20.00"), 5, true));
	}

	private void configurarRepositorios() {
		wishlistRepositorio = mock(IWishlistRepositorio.class);
		when(wishlistRepositorio.existePorIdentificador(any(WishlistIdentificador.class)))
				.thenAnswer(inv -> bancoWishlists.containsKey(inv.getArgument(0)));
		when(wishlistRepositorio.buscarPorIdentificador(any(WishlistIdentificador.class))).thenAnswer(inv -> {
			WishlistIdentificador id = inv.getArgument(0);
			var w = bancoWishlists.get(id);
			if (w == null) {
				throw new AgregadoInexistenteExcecao(WishlistServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(id));
			}
			return w;
		});
		when(wishlistRepositorio.incluir(any(Wishlist.class))).thenAnswer(inv -> {
			Wishlist entrada = inv.getArgument(0);
			var id = entrada.getIdentificador()
					.orElseGet(() -> new WishlistIdentificador("WIS-" + seqWishlist.incrementAndGet()));
			var salvo = new Wishlist(Optional.of(id), entrada.getUsuario(), entrada.isPublica(),
					entrada.getTokenPublico(), entrada.getItens(), entrada.getCriadoEm(), entrada.getAtualizadoEm());
			bancoWishlists.put(id, salvo);
			return salvo;
		});
		when(wishlistRepositorio.existePorUsuario(any(UsuarioIdentificador.class))).thenAnswer(inv -> {
			UsuarioIdentificador u = inv.getArgument(0);
			return bancoWishlists.values().stream().anyMatch(w -> w.getUsuario().equals(u));
		});
		when(wishlistRepositorio.buscarPorUsuario(any(UsuarioIdentificador.class))).thenAnswer(inv -> {
			UsuarioIdentificador u = inv.getArgument(0);
			return bancoWishlists.values().stream().filter(w -> w.getUsuario().equals(u)).findFirst()
					.orElseThrow(() -> new AgregadoInexistenteExcecao("Wishlist inexistente para usuário: " + u));
		});
		when(wishlistRepositorio.existePorToken(anyString())).thenAnswer(inv -> {
			String token = inv.getArgument(0);
			return bancoWishlists.values().stream()
					.anyMatch(w -> w.getTokenPublico().map(token::equals).orElse(false));
		});
		when(wishlistRepositorio.buscarPorToken(anyString())).thenAnswer(inv -> {
			String token = inv.getArgument(0);
			return bancoWishlists.values().stream()
					.filter(w -> w.getTokenPublico().map(token::equals).orElse(false)).findFirst()
					.orElseThrow(() -> new AgregadoInexistenteExcecao("Wishlist inexistente para token: " + token));
		});
		when(wishlistRepositorio.listarTodas()).thenAnswer(inv -> List.copyOf(bancoWishlists.values()));
		when(wishlistRepositorio.existePorPedidoPresente(any(PedidoIdentificador.class))).thenAnswer(inv -> {
			PedidoIdentificador pedido = inv.getArgument(0);
			return bancoWishlists.values().stream().anyMatch(w -> w.contemPedidoPresente(pedido));
		});
		when(wishlistRepositorio.buscarPorPedidoPresente(any(PedidoIdentificador.class))).thenAnswer(inv -> {
			PedidoIdentificador pedido = inv.getArgument(0);
			return bancoWishlists.values().stream().filter(w -> w.contemPedidoPresente(pedido)).findFirst()
					.orElseThrow(() -> new AgregadoInexistenteExcecao("Wishlist inexistente para pedido: " + pedido));
		});
		org.mockito.Mockito.doAnswer(inv -> {
			Wishlist atualizado = inv.getArgument(0);
			var id = atualizado.getIdentificador().orElseThrow();
			bancoWishlists.put(id, atualizado);
			return null;
		}).when(wishlistRepositorio).alterar(any(Wishlist.class));

		produtoRepositorio = mock(IProdutoLojaRepositorio.class);
		when(produtoRepositorio.existePorIdentificador(any(ProdutoIdentificador.class)))
				.thenAnswer(inv -> bancoProdutos.containsKey(inv.getArgument(0)));
		when(produtoRepositorio.buscarPorIdentificador(any(ProdutoIdentificador.class))).thenAnswer(inv -> {
			ProdutoIdentificador id = inv.getArgument(0);
			var p = bancoProdutos.get(id);
			if (p == null) {
				throw new AgregadoInexistenteExcecao(CatalogoLojaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(id));
			}
			return p;
		});
		when(produtoRepositorio.incluir(any(ProdutoLoja.class))).thenAnswer(inv -> {
			ProdutoLoja entrada = inv.getArgument(0);
			var id = entrada.getIdentificador()
					.orElseGet(() -> new ProdutoIdentificador("PRD-" + seqProduto.incrementAndGet()));
			var salvo = new ProdutoLoja(Optional.of(id), entrada.getCarta(), entrada.getColecao(), entrada.getNome(),
					entrada.getTipoProduto(), entrada.getCondicao(), entrada.getCor(), entrada.getRaridade(),
					entrada.getTipoCarta(), entrada.getPrecoAtual(), entrada.getPesoGramas(), entrada.isAtivo());
			bancoProdutos.put(id, salvo);
			return salvo;
		});
		org.mockito.Mockito.doAnswer(inv -> {
			ProdutoLoja atualizado = inv.getArgument(0);
			bancoProdutos.put(atualizado.getIdentificador().orElseThrow(), atualizado);
			return null;
		}).when(produtoRepositorio).alterar(any(ProdutoLoja.class));
		when(produtoRepositorio.listarPorCarta(any(CartaIdentificador.class))).thenAnswer(inv -> {
			CartaIdentificador carta = inv.getArgument(0);
			return bancoProdutos.values().stream()
					.filter(p -> p.getCarta().map(carta::equals).orElse(false))
					.toList();
		});
		when(produtoRepositorio.listarTodosAtivos())
				.thenAnswer(inv -> bancoProdutos.values().stream().filter(ProdutoLoja::isAtivo).toList());
		when(produtoRepositorio.listarAtivosPorFiltro(any(FiltroCatalogoLoja.class)))
				.thenAnswer(inv -> bancoProdutos.values().stream()
						.filter(p -> p.correspondeFiltro(inv.getArgument(0))).toList());

		disponibilidadeRepositorio = mock(IDisponibilidadeProdutoRepositorio.class);
		when(disponibilidadeRepositorio.existePorProduto(any(ProdutoIdentificador.class))).thenAnswer(inv -> {
			ProdutoIdentificador pid = inv.getArgument(0);
			return bancoDisponibilidades.values().stream().anyMatch(d -> d.getProduto().equals(pid));
		});
		when(disponibilidadeRepositorio.buscarPorProduto(any(ProdutoIdentificador.class))).thenAnswer(inv -> {
			ProdutoIdentificador pid = inv.getArgument(0);
			return bancoDisponibilidades.values().stream().filter(d -> d.getProduto().equals(pid)).findFirst()
					.orElseThrow(() -> new AgregadoInexistenteExcecao(
							DisponibilidadeProdutoServico.PRODUTO_INEXISTENTE_MODELO.formatted(pid)));
		});
		when(disponibilidadeRepositorio.incluir(any(DisponibilidadeProduto.class))).thenAnswer(inv -> {
			DisponibilidadeProduto entrada = inv.getArgument(0);
			var id = entrada.getIdentificador()
					.orElseGet(() -> new DisponibilidadeProdutoIdentificador("EST-" + seqDisp.incrementAndGet()));
			var salvo = new DisponibilidadeProduto(Optional.of(id), entrada.getProduto(), entrada.getQuantidadeTotal(),
					entrada.getReservas());
			bancoDisponibilidades.put(id, salvo);
			return salvo;
		});
		org.mockito.Mockito.doAnswer(inv -> {
			DisponibilidadeProduto atualizada = inv.getArgument(0);
			bancoDisponibilidades.put(atualizada.getIdentificador().orElseThrow(), atualizada);
			return null;
		}).when(disponibilidadeRepositorio).alterar(any(DisponibilidadeProduto.class));

		enderecoRepositorio = mock(IEnderecoClienteRepositorio.class);
		when(enderecoRepositorio.listarPorUsuario(any(UsuarioIdentificador.class))).thenAnswer(inv -> {
			UsuarioIdentificador u = inv.getArgument(0);
			return bancoEnderecos.values().stream().filter(e -> e.getUsuario().equals(u)).toList();
		});
		when(enderecoRepositorio.incluir(any(EnderecoCliente.class))).thenAnswer(inv -> {
			EnderecoCliente entrada = inv.getArgument(0);
			var id = entrada.getIdentificador()
					.orElseGet(() -> new EnderecoClienteIdentificador("END-" + seqEndereco.incrementAndGet()));
			var salvo = new EnderecoCliente(Optional.of(id), entrada.getUsuario(), entrada.getDestinatario(),
					entrada.getCep(), entrada.getLogradouro(), entrada.getNumero(), entrada.getComplemento(),
					entrada.getBairro(), entrada.getCidade(), entrada.getUf(), entrada.isPrincipal(),
					entrada.getCriadoEm(), entrada.getAtualizadoEm());
			bancoEnderecos.put(id, salvo);
			return salvo;
		});

		tarifaRepositorio = mock(IRegraTarifaFreteRepositorio.class);
		when(tarifaRepositorio.listarAtivas())
				.thenAnswer(inv -> bancoTarifas.values().stream().filter(RegraTarifaFrete::isAtiva).toList());

		carrinhoRepositorio = mock(ICarrinhoRepositorio.class);
		when(carrinhoRepositorio.existePorUsuario(any(UsuarioIdentificador.class))).thenAnswer(inv -> {
			UsuarioIdentificador u = inv.getArgument(0);
			return bancoCarrinhos.values().stream().anyMatch(c -> c.getUsuario().equals(u));
		});
		when(carrinhoRepositorio.buscarPorUsuario(any(UsuarioIdentificador.class))).thenAnswer(inv -> {
			UsuarioIdentificador u = inv.getArgument(0);
			return bancoCarrinhos.values().stream().filter(c -> c.getUsuario().equals(u)).findFirst()
					.orElseThrow(() -> new AgregadoInexistenteExcecao("Carrinho inexistente para usuário: " + u));
		});
		when(carrinhoRepositorio.incluir(any(Carrinho.class))).thenAnswer(inv -> {
			Carrinho entrada = inv.getArgument(0);
			var id = entrada.getIdentificador()
					.orElseGet(() -> new CarrinhoIdentificador("CAR-" + seqCarrinho.incrementAndGet()));
			var salvo = new Carrinho(Optional.of(id), entrada.getUsuario(), entrada.getItens(),
					entrada.getAtualizadoEm());
			bancoCarrinhos.put(id, salvo);
			return salvo;
		});
		org.mockito.Mockito.doAnswer(inv -> {
			Carrinho atualizado = inv.getArgument(0);
			bancoCarrinhos.put(atualizado.getIdentificador().orElseThrow(), atualizado);
			return null;
		}).when(carrinhoRepositorio).alterar(any(Carrinho.class));

		pedidoRepositorio = mock(IPedidoRepositorio.class);
		when(pedidoRepositorio.existePorIdentificador(any(PedidoIdentificador.class)))
				.thenAnswer(inv -> bancoPedidos.containsKey(inv.getArgument(0)));
		when(pedidoRepositorio.buscarPorIdentificador(any(PedidoIdentificador.class))).thenAnswer(inv -> {
			PedidoIdentificador id = inv.getArgument(0);
			var p = bancoPedidos.get(id);
			if (p == null) {
				throw new AgregadoInexistenteExcecao(CompraServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(id));
			}
			return p;
		});
		when(pedidoRepositorio.incluir(any(Pedido.class))).thenAnswer(inv -> {
			Pedido entrada = inv.getArgument(0);
			var id = entrada.getIdentificador()
					.orElseGet(() -> new PedidoIdentificador("PED-" + seqPedido.incrementAndGet()));
			var salvo = new Pedido(Optional.of(id), entrada.getComprador(), entrada.getDestinatario(),
					entrada.getItens(), entrada.getEnderecoEntrega(), entrada.getFrete(), entrada.getEnvio(),
					entrada.getTentativas(), entrada.getTentativaVigente(), entrada.getEventos(),
					entrada.getConciliacoes(), entrada.getTipo(), entrada.getStatus(),
					entrada.getMetodoPagamentoAtual(), entrada.getSubtotalProdutos(), entrada.getValorFrete(),
					entrada.getValorDesconto(), entrada.getValorTotal(), entrada.getCriadoEm(), entrada.getExpiraEm(),
					entrada.getPagoEm());
			bancoPedidos.put(id, salvo);
			return salvo;
		});
		org.mockito.Mockito.doAnswer(inv -> {
			Pedido atualizado = inv.getArgument(0);
			bancoPedidos.put(atualizado.getIdentificador().orElseThrow(), atualizado);
			return null;
		}).when(pedidoRepositorio).alterar(any(Pedido.class));
		when(pedidoRepositorio.buscarPendentesExpirados(any(Instant.class))).thenAnswer(inv -> {
			Instant agora = inv.getArgument(0);
			return bancoPedidos.values().stream().filter(p -> p.estaExpirado(agora)).toList();
		});
		when(pedidoRepositorio.buscarPorUsuario(any(UsuarioIdentificador.class))).thenAnswer(inv -> {
			UsuarioIdentificador u = inv.getArgument(0);
			return bancoPedidos.values().stream().filter(p -> p.getComprador().equals(u)).toList();
		});

		colecaoRepositorio = mock(IColecaoPessoalRepositorio.class);
		when(colecaoRepositorio.existePorUsuario(any(UsuarioIdentificador.class)))
				.thenAnswer(inv -> bancoColecoes.containsKey(inv.getArgument(0)));
		when(colecaoRepositorio.buscarPorUsuario(any(UsuarioIdentificador.class))).thenAnswer(inv -> {
			UsuarioIdentificador u = inv.getArgument(0);
			var c = bancoColecoes.get(u);
			if (c == null) {
				throw new AgregadoInexistenteExcecao("Coleção inexistente: " + u);
			}
			return c;
		});
	}

	private CartaIdentificador cartaPorNome(String nome) {
		return aliasCartaPorNome.computeIfAbsent(nome, n -> new CartaIdentificador(n.toUpperCase().replace(' ', '-')));
	}

	private ProdutoIdentificador cadastrarVariante(String nomeCarta, String condicao, BigDecimal preco, int estoque,
			boolean ativo) {
		var carta = cartaPorNome(nomeCarta);
		var produtoSalvo = produtoRepositorio.incluir(new ProdutoLoja(Optional.empty(), Optional.of(carta),
				Optional.of(new ColecaoIdentificador("OP-01")), nomeCarta + " (" + condicao + ")",
				TipoProdutoLoja.CARTA_AVULSA, Optional.of(condicao), Optional.of("Red"), Optional.of("R"),
				Optional.of("Character"), preco, 50, ativo));
		var pid = produtoSalvo.getIdentificador().orElseThrow();
		disponibilidadeRepositorio.incluir(new DisponibilidadeProduto(Optional.empty(), pid, estoque, List.of()));
		aliasProdutosPorCarta.computeIfAbsent(nomeCarta, ignored -> new ArrayList<>()).add(pid);
		return pid;
	}

	private void limparVariantesDeCarta(String nomeCarta) {
		var carta = cartaPorNome(nomeCarta);
		var paraRemover = bancoProdutos.entrySet().stream()
				.filter(e -> e.getValue().getCarta().map(carta::equals).orElse(false))
				.map(Map.Entry::getKey)
				.toList();
		for (var pid : paraRemover) {
			bancoProdutos.remove(pid);
			bancoDisponibilidades.entrySet().removeIf(e -> e.getValue().getProduto().equals(pid));
		}
		aliasProdutosPorCarta.remove(nomeCarta);
	}

	private void cadastrarEnderecoPadrao(String usuario) {
		var uid = new UsuarioIdentificador(usuario);
		if (bancoEnderecos.values().stream().noneMatch(e -> e.getUsuario().equals(uid))) {
			enderecoRepositorio.incluir(new EnderecoCliente(Optional.empty(), uid, "Proprietário " + usuario,
					"20040-020", "Av. Brasil", "500", Optional.of("Apto 12"), "Centro", "Rio de Janeiro", "RJ", true,
					relogio.instant(), relogio.instant()));
		}
	}

	private void executarComo(String usuario, boolean comoAdmin, Runnable acao) {
		var anteriorUsuario = usuarioOperando;
		var anteriorAdmin = adminAtual;
		usuarioOperando = usuario;
		adminAtual = comoAdmin;
		ultimaExcecao = null;
		try {
			acao.run();
		} catch (Throwable t) {
			ultimaExcecao = t;
		} finally {
			usuarioOperando = anteriorUsuario;
			adminAtual = anteriorAdmin;
		}
	}

	private void executarComoAutenticado(Runnable acao) {
		executarComo(usuarioAutenticado, false, acao);
	}

	private ItemWishlist encontrarItem(Wishlist wishlist, String nomeCarta, String condicao) {
		var carta = cartaPorNome(nomeCarta);
		return wishlist.getItens().stream()
				.filter(i -> i.mesmaChave(carta, condicao))
				.findFirst()
				.orElseThrow(() -> new AssertionError(
						"Item não encontrado na wishlist: " + nomeCarta + " / " + condicao));
	}

	private ItemWishlist encontrarItemPorCarta(Wishlist wishlist, String nomeCarta) {
		var carta = cartaPorNome(nomeCarta);
		return wishlist.getItens().stream()
				.filter(i -> i.getCarta().equals(carta))
				.findFirst()
				.orElseThrow(() -> new AssertionError("Item não encontrado na wishlist: " + nomeCarta));
	}

	@Dado("que existem cartas catalogadas com suas variantes comerciais de produto e estoque")
	public void que_existem_cartas_catalogadas_com_suas_variantes_comerciais_de_produto_e_estoque() {
		cadastrarVariante("Nami OP-01", "Near Mint", new BigDecimal("40.00"), 10, true);
		cadastrarVariante("Nami OP-01", "Played", new BigDecimal("25.00"), 5, true);
	}

	@Dado("que sou o usuário {string} autenticado")
	public void que_sou_o_usuario_autenticado(String usuario) {
		usuarioAutenticado = usuario;
		usuarioOperando = usuario;
		adminAtual = false;
	}

	@Dado("que existe a carta {string} no catálogo")
	public void que_existe_a_carta_no_catalogo(String nomeCarta) {
		var carta = cartaPorNome(nomeCarta);
		if (produtoRepositorio.listarPorCarta(carta).isEmpty()) {
			cadastrarVariante(nomeCarta, "Near Mint", new BigDecimal("40.00"), 5, true);
		}
	}

	@Quando("eu adiciono {string} à minha wishlist com condição {string}, quantidade desejada {string}, preço-alvo {string}, alerta de preço ativo e alerta de reposição ativo")
	public void eu_adiciono_a_minha_wishlist_com_condicao_quantidade_desejada_preco_alvo_alerta_de_preco_ativo_e_alerta_de_reposicao_ativo(
			String nomeCarta, String condicao, String quantidadeStr, String precoAlvoStr) {
		executarComoAutenticado(() -> ultimaWishlist = wishlistServico.adicionarItem(
				new UsuarioIdentificador(usuarioAutenticado), cartaPorNome(nomeCarta), condicao,
				Integer.parseInt(quantidadeStr), Optional.of(new BigDecimal(precoAlvoStr)), true, true));
		assertEquals(null, ultimaExcecao);
	}

	@Entao("o item {string} na condição {string} é cadastrado na wishlist com quantidade desejada {string}")
	public void o_item_na_condicao_e_cadastrado_na_wishlist_com_quantidade_desejada(String nomeCarta, String condicao,
			String quantidadeStr) {
		var item = encontrarItem(ultimaWishlist, nomeCarta, condicao);
		assertEquals(Integer.parseInt(quantidadeStr), item.getQuantidadeDesejada());
	}

	@Quando("eu consulto minha wishlist")
	public void eu_consulto_minha_wishlist() {
		executarComoAutenticado(
				() -> ultimaWishlist = wishlistServico.consultarOuCriar(new UsuarioIdentificador(usuarioAutenticado)));
		assertEquals(null, ultimaExcecao);
	}

	@Entao("o item {string} é exibido com condição {string}, quantidade desejada {string} e quantidade restante {string}")
	public void o_item_e_exibido_com_condicao_quantidade_desejada_e_quantidade_restante(String nomeCarta,
			String condicao, String desejadaStr, String restanteStr) {
		var item = encontrarItem(ultimaWishlist, nomeCarta, condicao);
		assertEquals(Integer.parseInt(desejadaStr), item.getQuantidadeDesejada());
		assertEquals(Integer.parseInt(restanteStr), item.quantidadeRestante());
	}

	@Quando("eu edito o item {string} na condição {string} para quantidade desejada {string} e preço-alvo {string}")
	public void eu_edito_o_item_na_condicao_para_quantidade_desejada_e_preco_alvo(String nomeCarta, String condicao,
			String quantidadeStr, String precoAlvoStr) {
		executarComoAutenticado(() -> {
			var wishlist = wishlistServico.consultarOuCriar(new UsuarioIdentificador(usuarioAutenticado));
			var item = encontrarItem(wishlist, nomeCarta, condicao);
			ultimaWishlist = wishlistServico.editarItem(new UsuarioIdentificador(usuarioAutenticado),
					item.getIdentificador(), Integer.parseInt(quantidadeStr), Optional.of(new BigDecimal(precoAlvoStr)),
					item.isAlertaPrecoAtivo(), item.isAlertaEstoqueAtivo());
		});
		assertEquals(null, ultimaExcecao);
	}

	@Entao("o item passa a ter quantidade desejada {string} e preço-alvo {string}")
	public void o_item_passa_a_ter_quantidade_desejada_e_preco_alvo(String quantidadeStr, String precoAlvoStr) {
		var item = ultimaWishlist.getItens().get(0);
		assertEquals(Integer.parseInt(quantidadeStr), item.getQuantidadeDesejada());
		assertEquals(Optional.of(new BigDecimal(precoAlvoStr)), item.getPrecoAlvo());
	}

	@Quando("eu removo o item {string} na condição {string} da minha wishlist")
	public void eu_removo_o_item_na_condicao_da_minha_wishlist(String nomeCarta, String condicao) {
		executarComoAutenticado(() -> {
			var wishlist = wishlistServico.consultarOuCriar(new UsuarioIdentificador(usuarioAutenticado));
			var item = encontrarItem(wishlist, nomeCarta, condicao);
			ultimaWishlist = wishlistServico.removerItem(new UsuarioIdentificador(usuarioAutenticado),
					item.getIdentificador());
		});
		assertEquals(null, ultimaExcecao);
	}

	@Entao("o item deixa de constar na minha wishlist ativa")
	public void o_item_deixa_de_constar_na_minha_wishlist_ativa() {
		assertTrue(ultimaWishlist.getItens().isEmpty());
	}

	@Dado("que minha wishlist já contém a carta {string} na condição {string}")
	public void que_minha_wishlist_ja_contem_a_carta_na_condicao(String nomeCarta, String condicao) {
		executarComoAutenticado(() -> ultimaWishlist = wishlistServico.adicionarItem(
				new UsuarioIdentificador(usuarioAutenticado), cartaPorNome(nomeCarta), condicao, 1, Optional.empty(),
				false, false));
		assertEquals(null, ultimaExcecao);
	}

	@Quando("eu tento adicionar novamente {string} na condição {string}")
	public void eu_tento_adicionar_novamente_na_condicao(String nomeCarta, String condicao) {
		executarComoAutenticado(() -> ultimaWishlist = wishlistServico.adicionarItem(
				new UsuarioIdentificador(usuarioAutenticado), cartaPorNome(nomeCarta), condicao, 1, Optional.empty(),
				false, false));
	}

	@Entao("a inclusão é rejeitada por duplicidade de carta e condição na wishlist")
	public void a_inclusao_e_rejeitada_por_duplicidade_de_carta_e_condicao_na_wishlist() {
		assertInstanceOf(IllegalArgumentException.class, ultimaExcecao);
	}

	@Quando("eu adiciono {string} na condição {string} com quantidade desejada {string}")
	public void eu_adiciono_na_condicao_com_quantidade_desejada(String nomeCarta, String condicao,
			String quantidadeStr) {
		executarComoAutenticado(() -> ultimaWishlist = wishlistServico.adicionarItem(
				new UsuarioIdentificador(usuarioAutenticado), cartaPorNome(nomeCarta), condicao,
				Integer.parseInt(quantidadeStr), Optional.empty(), false, false));
		assertEquals(null, ultimaExcecao);
	}

	@Entao("a wishlist passa a conter {string} em {string} e {string} em {string}")
	public void a_wishlist_passa_a_conter_em_e_em(String carta1, String condicao1, String carta2, String condicao2) {
		assertNotNull(encontrarItem(ultimaWishlist, carta1, condicao1));
		assertNotNull(encontrarItem(ultimaWishlist, carta2, condicao2));
	}

	@Quando("eu tento adicionar {string} na condição {string} com quantidade desejada {string}")
	public void eu_tento_adicionar_na_condicao_com_quantidade_desejada(String nomeCarta, String condicao,
			String quantidadeStr) {
		executarComoAutenticado(() -> ultimaWishlist = wishlistServico.adicionarItem(
				new UsuarioIdentificador(usuarioAutenticado), cartaPorNome(nomeCarta), condicao,
				Integer.parseInt(quantidadeStr), Optional.empty(), false, false));
	}

	@Entao("a inclusão é rejeitada porque a quantidade desejada deve ser positiva")
	public void a_inclusao_e_rejeitada_porque_a_quantidade_desejada_deve_ser_positiva() {
		assertInstanceOf(IllegalArgumentException.class, ultimaExcecao);
	}

	@Dado("que sou o usuário {string} autenticado com a wishlist contendo {string}")
	public void que_sou_o_usuario_autenticado_com_a_wishlist_contendo(String usuario, String nomeCarta) {
		que_sou_o_usuario_autenticado(usuario);
		executarComoAutenticado(() -> ultimaWishlist = wishlistServico.adicionarItem(
				new UsuarioIdentificador(usuario), cartaPorNome(nomeCarta), "Near Mint", 1, Optional.empty(), false,
				false));
		assertEquals(null, ultimaExcecao);
	}

	@Dado("que o usuário {string} tenta acessar a wishlist de {string} sem token")
	public void que_o_usuario_tenta_acessar_a_wishlist_de_sem_token(String visitante, String dono) {
		executarComo(visitante, false, () -> wishlistServico.consultarOuCriar(new UsuarioIdentificador(dono)));
	}

	@Entao("o acesso de {string} é rejeitado porque a wishlist é privada por padrão")
	public void o_acesso_de_e_rejeitado_porque_a_wishlist_e_privada_por_padrao(String visitante) {
		assertInstanceOf(NaoAutorizadoExcecao.class, ultimaExcecao);
	}

	@Quando("eu habilito o compartilhamento da minha wishlist")
	public void eu_habilito_o_compartilhamento_da_minha_wishlist() {
		executarComoAutenticado(() -> {
			ultimaWishlist = wishlistServico.habilitarCompartilhamento(new UsuarioIdentificador(usuarioAutenticado));
			ultimoTokenGerado = ultimaWishlist.getTokenPublico().orElseThrow();
		});
		assertEquals(null, ultimaExcecao);
	}

	@Entao("é gerado um token público único {string} associado à wishlist")
	public void e_gerado_um_token_publico_unico_associado_a_wishlist(String tokenEsperado) {
		assertTrue(ultimaWishlist.isPublica());
		assertEquals(Optional.of(tokenEsperado), ultimaWishlist.getTokenPublico());
	}

	@Quando("{string} acessa a wishlist usando o token {string}")
	public void acessa_a_wishlist_usando_o_token(String visitante, String token) {
		executarComo(visitante, false, () -> wishlistPublicaConsultada = wishlistServico.consultarPorToken(token));
		assertEquals(null, ultimaExcecao);
	}

	@Entao("{string} visualiza os itens desejados da wishlist")
	public void visualiza_os_itens_desejados_da_wishlist(String visitante) {
		assertNotNull(wishlistPublicaConsultada);
		assertTrue(wishlistPublicaConsultada.isPublica());
		assertFalse(wishlistPublicaConsultada.getItens().isEmpty());
	}

	@Quando("{string} tenta adicionar ou remover um item na wishlist de {string}")
	public void tenta_adicionar_ou_remover_um_item_na_wishlist_de(String visitante, String dono) {
		executarComo(visitante, false, () -> wishlistServico.adicionarItem(new UsuarioIdentificador(dono),
				cartaPorNome("Zoro"), "Near Mint", 1, Optional.empty(), false, false));
	}

	@Entao("a alteração é rejeitada por falta de autorização")
	public void a_alteracao_e_rejeitada_por_falta_de_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, ultimaExcecao);
	}

	@Quando("eu desabilito o compartilhamento da minha wishlist")
	public void eu_desabilito_o_compartilhamento_da_minha_wishlist() {
		executarComoAutenticado(
				() -> ultimaWishlist = wishlistServico.desabilitarCompartilhamento(new UsuarioIdentificador(usuarioAutenticado)));
		assertEquals(null, ultimaExcecao);
	}

	@Entao("o token {string} é revogado")
	public void o_token_e_revogado(String token) {
		assertFalse(ultimaWishlist.isPublica());
		assertTrue(ultimaWishlist.getTokenPublico().isEmpty());
		assertFalse(wishlistRepositorio.existePorToken(token));
	}

	@Quando("{string} tenta acessar novamente a wishlist com o token {string}")
	public void tenta_acessar_novamente_a_wishlist_com_o_token(String visitante, String token) {
		executarComo(visitante, false, () -> wishlistServico.consultarPorToken(token));
	}

	@Entao("o acesso é rejeitado porque o compartilhamento foi revogado")
	public void o_acesso_e_rejeitado_porque_o_compartilhamento_foi_revogado() {
		assertInstanceOf(AgregadoInexistenteExcecao.class, ultimaExcecao);
	}

	@Dado("que a wishlist compartilhada de {string} possui a carta {string} na condição desejada {string} e quantidade {string}")
	public void que_a_wishlist_compartilhada_de_possui_a_carta_na_condicao_desejada_e_quantidade(String dono,
			String nomeCarta, String condicao, String quantidadeStr) {
		executarComo(dono, false, () -> {
			var uid = new UsuarioIdentificador(dono);
			wishlistServico.adicionarItem(uid, cartaPorNome(nomeCarta), condicao, Integer.parseInt(quantidadeStr),
					Optional.empty(), false, false);
			ultimaWishlist = wishlistServico.habilitarCompartilhamento(uid);
			ultimoTokenGerado = ultimaWishlist.getTokenPublico().orElseThrow();
		});
		assertEquals(null, ultimaExcecao);
	}

	@Dado("que existe apenas uma variante ativa de {string} na condição {string} com estoque {string} e nenhuma na condição {string} com estoque disponível")
	public void que_existe_apenas_uma_variante_ativa_de_na_condicao_com_estoque_e_nenhuma_na_condicao_com_estoque_disponivel(
			String nomeCarta, String condicaoComEstoque, String estoqueStr, String condicaoSemEstoque) {
		limparVariantesDeCarta(nomeCarta);
		cadastrarVariante(nomeCarta, condicaoComEstoque, new BigDecimal("35.00"), Integer.parseInt(estoqueStr), true);
	}

	@Quando("o visitante {string} visualiza a wishlist compartilhada pelo token válido")
	public void o_visitante_visualiza_a_wishlist_compartilhada_pelo_token_valido(String visitante) {
		executarComo(visitante, false,
				() -> wishlistPublicaConsultada = wishlistServico.consultarPorToken(ultimoTokenGerado));
		assertEquals(null, ultimaExcecao);
	}

	@Entao("o item {string} em condição {string} é exibido como indisponível")
	public void o_item_em_condicao_e_exibido_como_indisponivel(String nomeCarta, String condicao) {
		var item = encontrarItem(wishlistPublicaConsultada, nomeCarta, condicao);
		assertTrue(wishlistServico.listarVariantesCompativeisDisponiveis(item.getCarta(), item.getCondicaoDesejada())
				.isEmpty());
	}

	@Quando("{string} tenta iniciar a compra de presente para o item {string}")
	public void tenta_iniciar_a_compra_de_presente_para_o_item(String visitante, String nomeCarta) {
		var item = encontrarItemPorCarta(wishlistPublicaConsultada, nomeCarta);
		cadastrarEnderecoPadrao(wishlistPublicaConsultada.getUsuario().toString());
		var varianteIncompativel = aliasProdutosPorCarta.get(nomeCarta).get(0);
		executarComo(visitante, false,
				() -> presenteServico.comprarPresente(ultimoTokenGerado, item.getIdentificador(),
						new UsuarioIdentificador(visitante), varianteIncompativel, 1, ModalidadeFrete.PAC,
						MetodoPagamento.PIX));
	}

	@Entao("a compra é rejeitada porque não há variante ativa compatível com a condição desejada e com estoque disponível")
	public void a_compra_e_rejeitada_porque_nao_ha_variante_ativa_compativel_com_a_condicao_desejada_e_com_estoque_disponivel() {
		assertInstanceOf(IllegalArgumentException.class, ultimaExcecao);
	}

	@Dado("que minha wishlist possui {string} na condição {string}, preço-alvo {string} e alerta de preço ativado")
	public void que_minha_wishlist_possui_na_condicao_preco_alvo_e_alerta_de_preco_ativado(String nomeCarta,
			String condicao, String precoAlvoStr) {
		executarComoAutenticado(() -> ultimaWishlist = wishlistServico.adicionarItem(
				new UsuarioIdentificador(usuarioAutenticado), cartaPorNome(nomeCarta), condicao, 1,
				Optional.of(new BigDecimal(precoAlvoStr)), true, false));
		assertEquals(null, ultimaExcecao);
	}

	@Dado("que as variantes compatíveis ativas e com estoque de {string} em {string} custam {string} e {string}")
	public void que_as_variantes_compativeis_ativas_e_com_estoque_de_em_custam_e(String nomeCarta, String condicao,
			String preco1Str, String preco2Str) {
		limparVariantesDeCarta(nomeCarta);
		variantesMonitoradas.clear();
		variantesMonitoradas.add(cadastrarVariante(nomeCarta, condicao, new BigDecimal(preco1Str), 5, true));
		variantesMonitoradas.add(cadastrarVariante(nomeCarta, condicao, new BigDecimal(preco2Str), 5, true));
	}

	@Quando("o monitoramento verifica os preços disponíveis")
	public void o_monitoramento_verifica_os_precos_disponiveis() {
		executarComoAutenticado(() -> wishlistServico.verificarAlertas());
		assertEquals(null, ultimaExcecao);
		ultimaWishlist = wishlistRepositorio.buscarPorUsuario(new UsuarioIdentificador(usuarioAutenticado));
	}

	@Entao("nenhuma notificação de preço é gerada porque o menor preço compatível é {string}")
	public void nenhuma_notificacao_de_preco_e_gerada_porque_o_menor_preco_compativel_e(String menorPrecoEsperado) {
		ultimaWishlist = wishlistRepositorio.buscarPorUsuario(new UsuarioIdentificador(usuarioAutenticado));
		long qtdPreco = ultimaWishlist.getItens().stream()
				.flatMap(i -> i.getNotificacoes().stream())
				.filter(n -> n.getTipo() == TipoNotificacaoWishlist.PRECO)
				.count();
		assertEquals(0L, qtdPreco);
	}

	@Quando("uma das variantes compatíveis tem seu preço reduzido para {string}")
	public void uma_das_variantes_compativeis_tem_seu_preco_reduzido_para(String novoPrecoStr) {
		executarComo("admin", true,
				() -> catalogoLojaServico.atualizarPreco(variantesMonitoradas.get(0), new BigDecimal(novoPrecoStr)));
		assertEquals(null, ultimaExcecao);
		ultimaWishlist = wishlistRepositorio.buscarPorUsuario(new UsuarioIdentificador(usuarioAutenticado));
	}

	@Entao("é gerada uma única notificação de alerta de preço para {string} informando o menor preço {string}")
	public void e_gerada_uma_unica_notificacao_de_alerta_de_preco_para_informando_o_menor_preco(String nomeCarta,
			String menorPrecoStr) {
		var item = encontrarItemPorCarta(ultimaWishlist, nomeCarta);
		var alertasPreco = item.getNotificacoes().stream()
				.filter(n -> n.getTipo() == TipoNotificacaoWishlist.PRECO)
				.toList();
		assertEquals(1, alertasPreco.size());
		assertTrue(alertasPreco.get(0).getMensagem().contains(menorPrecoStr));
	}

	@Quando("outra variante compatível também reduz o preço para {string} enquanto a condição já estava atendida")
	public void outra_variante_compatível_tambem_reduz_o_preco_para_enquanto_a_condicao_ja_estava_atendida(
			String novoPrecoStr) {
		executarComo("admin", true,
				() -> catalogoLojaServico.atualizarPreco(variantesMonitoradas.get(1), new BigDecimal(novoPrecoStr)));
		assertEquals(null, ultimaExcecao);
		ultimaWishlist = wishlistRepositorio.buscarPorUsuario(new UsuarioIdentificador(usuarioAutenticado));
	}

	@Entao("nenhuma notificação repetida de preço é gerada")
	public void nenhuma_notificacao_repetida_de_preco_e_gerada() {
		long qtdPreco = ultimaWishlist.getItens().stream()
				.flatMap(i -> i.getNotificacoes().stream())
				.filter(n -> n.getTipo() == TipoNotificacaoWishlist.PRECO)
				.count();
		assertEquals(1L, qtdPreco);
	}

	@Quando("os preços voltam a subir para {string} e depois caem novamente para {string}")
	public void os_precos_voltam_a_subir_para_e_depois_caem_novamente_para(String precoAltoStr,
			String novoPrecoBaixoStr) {
		executarComo("admin", true, () -> {
			catalogoLojaServico.atualizarPreco(variantesMonitoradas.get(0), new BigDecimal(precoAltoStr));
			catalogoLojaServico.atualizarPreco(variantesMonitoradas.get(1), new BigDecimal(precoAltoStr));
			catalogoLojaServico.atualizarPreco(variantesMonitoradas.get(0), new BigDecimal(novoPrecoBaixoStr));
		});
		assertEquals(null, ultimaExcecao);
		ultimaWishlist = wishlistRepositorio.buscarPorUsuario(new UsuarioIdentificador(usuarioAutenticado));
	}

	@Entao("uma nova notificação de preço é gerada na nova transição para condição atendida")
	public void uma_nova_notificacao_de_preco_e_gerada_na_nova_transicao_para_condicao_atendida() {
		var alertasPreco = ultimaWishlist.getItens().stream()
				.flatMap(i -> i.getNotificacoes().stream())
				.filter(n -> n.getTipo() == TipoNotificacaoWishlist.PRECO)
				.toList();
		assertEquals(2, alertasPreco.size());
		assertTrue(alertasPreco.get(1).getMensagem().contains("49.00"));
	}

	@Dado("que minha wishlist possui {string} na condição {string} com alerta de reposição ativado e atualmente sem estoque compatível")
	public void que_minha_wishlist_possui_na_condicao_com_alerta_de_reposicao_ativado_e_atualmente_sem_estoque_compativel(
			String nomeCarta, String condicao) {
		limparVariantesDeCarta(nomeCarta);
		variantesMonitoradas.clear();
		variantesMonitoradas.add(cadastrarVariante(nomeCarta, condicao, new BigDecimal("35.00"), 0, true));
		variantesMonitoradas.add(cadastrarVariante(nomeCarta, condicao, new BigDecimal("38.00"), 0, true));
		executarComoAutenticado(() -> ultimaWishlist = wishlistServico.adicionarItem(
				new UsuarioIdentificador(usuarioAutenticado), cartaPorNome(nomeCarta), condicao, 1, Optional.empty(),
				false, true));
		assertEquals(null, ultimaExcecao);
	}

	@Quando("uma variante ativa de {string} na condição {string} recebe estoque {string}")
	public void uma_variante_ativa_de_na_condicao_recebe_estoque(String nomeCarta, String condicao,
			String estoqueStr) {
		executarComo("admin", true, () -> disponibilidadeProdutoServico
				.atualizarQuantidadeTotal(variantesMonitoradas.get(0), Integer.parseInt(estoqueStr)));
		assertEquals(null, ultimaExcecao);
		ultimaWishlist = wishlistRepositorio.buscarPorUsuario(new UsuarioIdentificador(usuarioAutenticado));
	}

	@Entao("é gerada uma única notificação de reposição para {string}")
	public void e_gerada_uma_unica_notificacao_de_reposicao_para(String nomeCarta) {
		var item = encontrarItemPorCarta(ultimaWishlist, nomeCarta);
		var alertasEstoque = item.getNotificacoes().stream()
				.filter(n -> n.getTipo() == TipoNotificacaoWishlist.ESTOQUE)
				.toList();
		assertEquals(1, alertasEstoque.size());
	}

	@Quando("outra variante compatível também recebe estoque {string} enquanto o item já estava disponível")
	public void outra_variante_compativel_tambem_recebe_estoque_enquanto_o_item_ja_estava_disponivel(
			String estoqueStr) {
		executarComo("admin", true, () -> disponibilidadeProdutoServico
				.atualizarQuantidadeTotal(variantesMonitoradas.get(1), Integer.parseInt(estoqueStr)));
		assertEquals(null, ultimaExcecao);
		ultimaWishlist = wishlistRepositorio.buscarPorUsuario(new UsuarioIdentificador(usuarioAutenticado));
	}

	@Entao("nenhuma notificação repetida de reposição é gerada")
	public void nenhuma_notificacao_repetida_de_reposicao_e_gerada() {
		long qtdEstoque = ultimaWishlist.getItens().stream()
				.flatMap(i -> i.getNotificacoes().stream())
				.filter(n -> n.getTipo() == TipoNotificacaoWishlist.ESTOQUE)
				.count();
		assertEquals(1L, qtdEstoque);
	}

	@Dado("que a wishlist compartilhada de {string} com token {string} possui {string} em {string} disponível")
	public void que_a_wishlist_compartilhada_de_com_token_possui_em_disponivel(String dono, String token,
			String nomeCarta, String condicao) {
		executarComo(dono, false, () -> {
			var uid = new UsuarioIdentificador(dono);
			wishlistServico.adicionarItem(uid, cartaPorNome(nomeCarta), condicao, 1, Optional.empty(), false, false);
			var w = wishlistServico.habilitarCompartilhamento(uid);
			ultimaWishlist = wishlistServico.consultarPorToken(w.getTokenPublico().orElseThrow());
			ultimoTokenGerado = ultimaWishlist.getTokenPublico().orElseThrow();
		});
		if (!token.equals(ultimoTokenGerado)) {
			var ajustada = new Wishlist(ultimaWishlist.getIdentificador(), ultimaWishlist.getUsuario(), true,
					Optional.of(token), ultimaWishlist.getItens(), ultimaWishlist.getCriadoEm(),
					ultimaWishlist.getAtualizadoEm());
			wishlistRepositorio.alterar(ajustada);
			ultimaWishlist = ajustada;
			ultimoTokenGerado = token;
		}
	}

	@Dado("que {string} não possui nenhum endereço de entrega válido cadastrado")
	public void que_nao_possui_nenhum_endereco_de_entrega_valido_cadastrado(String usuario) {
		var uid = new UsuarioIdentificador(usuario);
		bancoEnderecos.entrySet().removeIf(e -> e.getValue().getUsuario().equals(uid));
	}

	@Dado("que sou o visitante {string} autenticado")
	public void que_sou_o_visitante_autenticado(String visitante) {
		usuarioAutenticado = visitante;
		usuarioOperando = visitante;
		adminAtual = false;
	}

	@Quando("eu tento iniciar a compra de presente de {string} unidade de {string} da wishlist de {string}")
	public void eu_tento_iniciar_a_compra_de_presente_de_unidade_de_da_wishlist_de(String quantidadeStr,
			String nomeCarta, String dono) {
		var wishlist = wishlistRepositorio.buscarPorUsuario(new UsuarioIdentificador(dono));
		var item = encontrarItemPorCarta(wishlist, nomeCarta);
		var variante = wishlistServico
				.listarVariantesCompativeisDisponiveis(item.getCarta(), item.getCondicaoDesejada()).get(0)
				.getIdentificador().orElseThrow();
		executarComoAutenticado(() -> presenteServico.comprarPresente(wishlist.getTokenPublico().orElseThrow(),
				item.getIdentificador(), new UsuarioIdentificador(usuarioAutenticado), variante,
				Integer.parseInt(quantidadeStr), ModalidadeFrete.PAC, MetodoPagamento.PIX));
	}

	@Entao("a compra de presente é rejeitada porque o destinatário não possui endereço de entrega válido")
	public void a_compra_de_presente_e_rejeitada_porque_o_destinatario_nao_possui_endereco_de_entrega_valido() {
		assertInstanceOf(IllegalArgumentException.class, ultimaExcecao);
	}

	@Dado("que {string} possui endereço válido cadastrado {string}")
	public void que_possui_endereco_valido_cadastrado(String usuario, String enderecoTexto) {
		ultimoEnderecoCadastradoTexto = enderecoTexto;
		var uid = new UsuarioIdentificador(usuario);
		bancoEnderecos.entrySet().removeIf(e -> e.getValue().getUsuario().equals(uid));
		enderecoRepositorio.incluir(new EnderecoCliente(Optional.empty(), uid, "Proprietário " + usuario, "20040-020",
				"Av. Brasil", "500", Optional.of("Apto 12"), "Centro", "Rio de Janeiro", "RJ", true,
				relogio.instant(), relogio.instant()));
	}

	@Dado("que a wishlist compartilhada de {string} com token {string} possui {string} em {string} com quantidade desejada {string}")
	public void que_a_wishlist_compartilhada_de_com_token_possui_em_com_quantidade_desejada(String dono, String token,
			String nomeCarta, String condicao, String quantidadeStr) {
		executarComo(dono, false, () -> {
			var uid = new UsuarioIdentificador(dono);
			wishlistServico.adicionarItem(uid, cartaPorNome(nomeCarta), condicao, Integer.parseInt(quantidadeStr),
					Optional.empty(), false, false);
			ultimaWishlist = wishlistServico.habilitarCompartilhamento(uid);
		});
		var ajustada = new Wishlist(ultimaWishlist.getIdentificador(), ultimaWishlist.getUsuario(), true,
				Optional.of(token), ultimaWishlist.getItens(), ultimaWishlist.getCriadoEm(),
				ultimaWishlist.getAtualizadoEm());
		wishlistRepositorio.alterar(ajustada);
		ultimaWishlist = ajustada;
		ultimoTokenGerado = token;
	}

	@Dado("que existe variante compatível ativa com estoque {string} e preço {string}")
	public void que_existe_variante_compativel_ativa_com_estoque_e_preco(String estoqueStr, String precoStr) {
		var item = ultimaWishlist.getItens().get(0);
		var carta = item.getCarta();
		var condicao = item.getCondicaoDesejada();
		var existentes = bancoProdutos.entrySet().stream()
				.filter(e -> e.getValue().getCarta().map(carta::equals).orElse(false)
						&& item.correspondeCondicao(e.getValue().getCondicao()))
				.map(Map.Entry::getKey)
				.toList();
		for (var pid : existentes) {
			bancoProdutos.remove(pid);
			bancoDisponibilidades.entrySet().removeIf(e -> e.getValue().getProduto().equals(pid));
		}
		produtoUltimoPresente = cadastrarVariante("Nami OP-01", condicao, new BigDecimal(precoStr),
				Integer.parseInt(estoqueStr), true);
	}

	@Quando("eu crio um pedido de presente para {string} unidade de {string} usando o token {string}")
	public void eu_crio_um_pedido_de_presente_para_unidade_de_usando_o_token(String quantidadeStr, String nomeCarta,
			String token) {
		var wishlist = wishlistServico.consultarPorToken(token);
		var item = encontrarItemPorCarta(wishlist, nomeCarta);
		var variante = wishlistServico
				.listarVariantesCompativeisDisponiveis(item.getCarta(), item.getCondicaoDesejada()).get(0)
				.getIdentificador().orElseThrow();
		int quantidade = Integer.parseInt(quantidadeStr);
		executarComoAutenticado(() -> {
			ultimoResumoPresente = presenteServico.calcularResumoPresente(token, item.getIdentificador(),
					new UsuarioIdentificador(usuarioAutenticado), variante, quantidade, ModalidadeFrete.PAC,
					MetodoPagamento.PIX);
			ultimoPedidoPresente = presenteServico.comprarPresente(token, item.getIdentificador(),
					new UsuarioIdentificador(usuarioAutenticado), variante, quantidade, ModalidadeFrete.PAC,
					MetodoPagamento.PIX);
		});
		assertEquals(null, ultimaExcecao);
	}

	@Entao("o pedido de presente é criado em nome do comprador {string} com destinatário {string}")
	public void o_pedido_de_presente_e_criado_em_nome_do_comprador_com_destinatario(String comprador,
			String destinatario) {
		assertNotNull(ultimoPedidoPresente);
		assertEquals(TipoPedido.PRESENTE, ultimoPedidoPresente.getTipo());
		assertEquals(new UsuarioIdentificador(comprador), ultimoPedidoPresente.getComprador());
		assertEquals(Optional.of(new UsuarioIdentificador(destinatario)), ultimoPedidoPresente.getDestinatario());
	}

	@Entao("o endereço completo de {string} permanece oculto para {string} no checkout, nos detalhes do pedido e no rastreamento")
	public void o_endereco_completo_de_permanece_oculto_para_no_checkout_nos_detalhes_do_pedido_e_no_rastreamento(
			String dono, String visitante) {
		assertNotNull(ultimoResumoPresente);
		assertEquals(TipoPedido.PRESENTE, ultimoPedidoPresente.getTipo());
		assertFalse(ultimoPedidoPresente.getComprador().equals(ultimoPedidoPresente.getDestinatario().orElseThrow()));
		for (var evento : ultimoPedidoPresente.getEventos()) {
			assertFalse(evento.getDescricao().contains("Av. Brasil"));
			assertFalse(evento.getDescricao().contains("20040-020"));
		}
		assertNotNull(ultimoEnderecoCadastradoTexto);
	}

	@Dado("que {string} possui endereço válido cadastrado e wishlist compartilhada com {string} em {string} com quantidade desejada {string}")
	public void que_possui_endereco_valido_cadastrado_e_wishlist_compartilhada_com_em_com_quantidade_desejada(
			String dono, String nomeCarta, String condicao, String quantidadeStr) {
		cadastrarEnderecoPadrao(dono);
		que_a_wishlist_compartilhada_de_possui_a_carta_na_condicao_desejada_e_quantidade(dono, nomeCarta, condicao,
				quantidadeStr);
	}

	@Dado("que {string} comprou {string} unidades de {string} em um pedido normal próprio fora da wishlist")
	public void que_comprou_unidades_de_em_um_pedido_normal_proprio_fora_da_wishlist(String dono, String quantidadeStr,
			String nomeCarta) {
		var variante = wishlistServico.listarVariantesCompativeisDisponiveis(cartaPorNome(nomeCarta), "Near Mint")
				.get(0).getIdentificador().orElseThrow();
		var endereco = enderecoRepositorio.listarPorUsuario(new UsuarioIdentificador(dono)).get(0)
				.paraSnapshotEntrega();
		executarComo(dono, false, () -> {
			var uid = new UsuarioIdentificador(dono);
			carrinhoServico.adicionarProduto(uid, variante, Integer.parseInt(quantidadeStr));
			var pedido = compraServico.criarPedido(uid, endereco, ModalidadeFrete.PAC, MetodoPagamento.PIX);
			assertEquals(TipoPedido.COMPRA_DIRETA, pedido.getTipo());
		});
		assertEquals(null, ultimaExcecao);
	}

	@Dado("que o visitante {string} criou um pedido de presente pendente reservando {string} unidade de {string}")
	public void que_o_visitante_criou_um_pedido_de_presente_pendente_reservando_unidade_de(String visitante,
			String quantidadeStr, String nomeCarta) {
		var wishlist = wishlistServico.consultarPorToken(ultimoTokenGerado);
		var item = encontrarItemPorCarta(wishlist, nomeCarta);
		var variante = wishlistServico
				.listarVariantesCompativeisDisponiveis(item.getCarta(), item.getCondicaoDesejada()).get(0)
				.getIdentificador().orElseThrow();
		executarComo(visitante, false, () -> {
			ultimoPedidoPresente = presenteServico.comprarPresente(ultimoTokenGerado, item.getIdentificador(),
					new UsuarioIdentificador(visitante), variante, Integer.parseInt(quantidadeStr),
					ModalidadeFrete.PAC, MetodoPagamento.PIX);
		});
		assertEquals(null, ultimaExcecao);
	}

	@Quando("eu tento comprar {string} unidades de {string} como presente na wishlist de {string}")
	public void eu_tento_comprar_unidades_de_como_presente_na_wishlist_de(String quantidadeStr, String nomeCarta,
			String dono) {
		var wishlist = wishlistRepositorio.buscarPorUsuario(new UsuarioIdentificador(dono));
		var item = encontrarItemPorCarta(wishlist, nomeCarta);
		var variante = wishlistServico
				.listarVariantesCompativeisDisponiveis(item.getCarta(), item.getCondicaoDesejada()).get(0)
				.getIdentificador().orElseThrow();
		executarComoAutenticado(() -> presenteServico.comprarPresente(wishlist.getTokenPublico().orElseThrow(),
				item.getIdentificador(), new UsuarioIdentificador(usuarioAutenticado), variante,
				Integer.parseInt(quantidadeStr), ModalidadeFrete.PAC, MetodoPagamento.PIX));
	}

	@Entao("a compra é rejeitada porque resta apenas {string} unidade disponível para presentear")
	public void a_compra_e_rejeitada_porque_resta_apenas_unidade_disponivel_para_presentear(String restanteEsperado) {
		assertInstanceOf(IllegalArgumentException.class, ultimaExcecao);
		assertTrue(ultimaExcecao.getMessage().contains(restanteEsperado));
	}

	@Quando("eu compro {string} unidade de {string} como presente na wishlist de {string}")
	public void eu_compro_unidade_de_como_presente_na_wishlist_de(String quantidadeStr, String nomeCarta, String dono) {
		var wishlist = wishlistRepositorio.buscarPorUsuario(new UsuarioIdentificador(dono));
		var item = encontrarItemPorCarta(wishlist, nomeCarta);
		var variante = wishlistServico
				.listarVariantesCompativeisDisponiveis(item.getCarta(), item.getCondicaoDesejada()).get(0)
				.getIdentificador().orElseThrow();
		executarComoAutenticado(() -> ultimoPedidoPresente = presenteServico.comprarPresente(
				wishlist.getTokenPublico().orElseThrow(), item.getIdentificador(),
				new UsuarioIdentificador(usuarioAutenticado), variante, Integer.parseInt(quantidadeStr),
				ModalidadeFrete.PAC, MetodoPagamento.PIX));
		assertEquals(null, ultimaExcecao);
		ultimaWishlist = wishlistRepositorio.buscarPorUsuario(new UsuarioIdentificador(dono));
	}

	@Entao("a compra de {string} unidade é aceita e a quantidade restante da wishlist passa a ser {string}")
	public void a_compra_de_unidade_e_aceita_e_a_quantidade_restante_da_wishlist_passa_a_ser(String quantidadeComprada,
			String restanteEsperado) {
		assertNotNull(ultimoPedidoPresente);
		assertEquals(Integer.parseInt(quantidadeComprada), ultimoPedidoPresente.getItens().get(0).getQuantidade());
		assertEquals(Integer.parseInt(restanteEsperado), ultimaWishlist.getItens().get(0).quantidadeRestante());
	}

	@Dado("que o visitante {string} criou o pedido de presente pendente {string} para {string} unidade de {string} da wishlist de {string} com quantidade desejada {string}")
	public void que_o_visitante_criou_o_pedido_de_presente_pendente_para_unidade_de_da_wishlist_de_com_quantidade_desejada(
			String visitante, String aliasPedido, String quantidadePresenteStr, String nomeCarta, String dono,
			String quantidadeDesejadaStr) {
		cadastrarEnderecoPadrao(dono);
		que_a_wishlist_compartilhada_de_possui_a_carta_na_condicao_desejada_e_quantidade(dono, nomeCarta, "Near Mint",
				quantidadeDesejadaStr);
		var wishlist = wishlistRepositorio.buscarPorUsuario(new UsuarioIdentificador(dono));
		var item = encontrarItemPorCarta(wishlist, nomeCarta);
		var variante = wishlistServico
				.listarVariantesCompativeisDisponiveis(item.getCarta(), item.getCondicaoDesejada()).get(0)
				.getIdentificador().orElseThrow();
		produtoUltimoPresente = variante;
		executarComo(visitante, false, () -> {
			ultimoPedidoPresente = presenteServico.comprarPresente(ultimoTokenGerado, item.getIdentificador(),
					new UsuarioIdentificador(visitante), variante, Integer.parseInt(quantidadePresenteStr),
					ModalidadeFrete.PAC, MetodoPagamento.PIX);
			aliasPedidos.put(aliasPedido, ultimoPedidoPresente.getIdentificador().orElseThrow());
		});
		assertEquals(null, ultimaExcecao);
		ultimaWishlist = wishlistRepositorio.buscarPorUsuario(new UsuarioIdentificador(dono));
	}

	@Quando("uma tentativa de pagamento de {string} falha dentro do prazo de {int} minutos")
	public void uma_tentativa_de_pagamento_de_falha_dentro_do_prazo_de_minutos(String aliasPedido, Integer minutos) {
		relogio.avancar(Duration.ofMinutes(Math.min(10, minutos - 1)));
		var pedidoId = aliasPedidos.get(aliasPedido);
		var pedido = pedidoRepositorio.buscarPorIdentificador(pedidoId);
		compraServico.recusarPagamento(pedidoId, pedido.getTentativaVigente().orElseThrow(),
				Optional.of("Pagamento recusado"));
		ultimaWishlist = wishlistRepositorio.buscarPorPedidoPresente(pedidoId);
	}

	@Entao("a reserva de presente de {string} permanece {string} e o estoque do produto permanece reservado")
	public void a_reserva_de_presente_de_permanece_e_o_estoque_do_produto_permanece_reservado(String aliasPedido,
			String statusEsperado) {
		var pedidoId = aliasPedidos.get(aliasPedido);
		var reservaPresente = ultimaWishlist.getItens().stream()
				.flatMap(i -> i.getReservas().stream())
				.filter(r -> r.getPedido().equals(pedidoId))
				.findFirst()
				.orElseThrow();
		assertEquals(StatusReservaPresente.valueOf(statusEsperado), reservaPresente.getStatus());
		var disponibilidade = disponibilidadeRepositorio.buscarPorProduto(produtoUltimoPresente);
		assertTrue(disponibilidade.buscarReservaPorPedido(pedidoId).orElseThrow().estaAtiva());
	}

	@Quando("o pedido {string} expira após {int} minutos ou é cancelado antes do pagamento")
	public void o_pedido_expira_apos_minutos_ou_e_cancelado_antes_do_pagamento(String aliasPedido, Integer minutos) {
		relogio.avancar(Duration.ofMinutes(minutos + 1L));
		compraServico.expirarPedidosPendentes();
		var pedidoId = aliasPedidos.get(aliasPedido);
		ultimaWishlist = wishlistRepositorio.buscarPorPedidoPresente(pedidoId);
	}

	@Entao("a reserva de presente passa para {string}")
	public void a_reserva_de_presente_passa_para(String statusEsperado) {
		var pedidoId = aliasPedidos.get("ped-pres-1");
		var reservaPresente = ultimaWishlist.getItens().stream()
				.flatMap(i -> i.getReservas().stream())
				.filter(r -> r.getPedido().equals(pedidoId))
				.findFirst()
				.orElseThrow();
		assertEquals(StatusReservaPresente.valueOf(statusEsperado), reservaPresente.getStatus());
	}

	@Entao("o item {string} volta a ter {string} unidade restante disponível para ser presenteada por outro visitante")
	public void o_item_volta_a_ter_unidade_restante_disponivel_para_ser_presenteada_por_outro_visitante(
			String nomeCarta, String restanteEsperado) {
		var item = encontrarItemPorCarta(ultimaWishlist, nomeCarta);
		assertEquals(Integer.parseInt(restanteEsperado), item.quantidadeRestante());
	}

	@Quando("o visitante {string} cria o pedido de presente {string} para {string} unidade e o pagamento é aprovado")
	public void o_visitante_cria_o_pedido_de_presente_para_unidade_e_o_pagamento_e_aprovado(String visitante,
			String aliasPedido, String quantidadeStr) {
		var item = ultimaWishlist.getItens().get(0);
		var variante = wishlistServico
				.listarVariantesCompativeisDisponiveis(item.getCarta(), item.getCondicaoDesejada()).get(0)
				.getIdentificador().orElseThrow();
		executarComo(visitante, false, () -> {
			var pedido = presenteServico.comprarPresente(ultimoTokenGerado, item.getIdentificador(),
					new UsuarioIdentificador(visitante), variante, Integer.parseInt(quantidadeStr),
					ModalidadeFrete.PAC, MetodoPagamento.PIX);
			var pid = pedido.getIdentificador().orElseThrow();
			aliasPedidos.put(aliasPedido, pid);
			ultimoPedidoPresente = compraServico.confirmarPagamento(pid, pedido.getTentativaVigente(),
					pedido.getMetodoPagamentoAtual(), pedido.getValorTotal(), Optional.of("REF-" + aliasPedido));
		});
		assertEquals(null, ultimaExcecao);
		ultimaWishlist = wishlistRepositorio.buscarPorPedidoPresente(aliasPedidos.get(aliasPedido));
	}

	@Entao("a reserva de presente de {string} passa para {string}")
	public void a_reserva_de_presente_de_passa_para(String aliasPedido, String statusEsperado) {
		var pedidoId = aliasPedidos.get(aliasPedido);
		var reservaPresente = ultimaWishlist.getItens().stream()
				.flatMap(i -> i.getReservas().stream())
				.filter(r -> r.getPedido().equals(pedidoId))
				.findFirst()
				.orElseThrow();
		assertEquals(StatusReservaPresente.valueOf(statusEsperado), reservaPresente.getStatus());
	}

	@Entao("o item {string} passa a registrar {string} unidade adquirida e {string} restante")
	public void o_item_passa_a_registrar_unidade_adquirida_e_restante(String nomeCarta, String adquiridaEsperada,
			String restanteEsperado) {
		var item = encontrarItemPorCarta(ultimaWishlist, nomeCarta);
		assertEquals(Integer.parseInt(adquiridaEsperada), item.quantidadeAdquirida());
		assertEquals(Integer.parseInt(restanteEsperado), item.quantidadeRestante());
	}

	private static final class MutableClock extends Clock {
		private Instant instante;

		private MutableClock(Instant instante) {
			this.instante = instante;
		}

		private void avancar(Duration duracao) {
			this.instante = this.instante.plus(duracao);
		}

		@Override
		public ZoneOffset getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(java.time.ZoneId zone) {
			return this;
		}

		@Override
		public Instant instant() {
			return instante;
		}
	}
}

package com.cesar.tgchub.tcghub.dominio.loja.compra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.Carrinho;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.CarrinhoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.CarrinhoServico;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.ItemCarrinho;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.spi.ICarrinhoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.CatalogoLojaServico;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.FiltroCatalogoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.TipoProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoCliente;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoClienteIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoClienteServico;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.spi.IEnderecoClienteRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeEstoqueObserver;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProduto;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.ReservaEstoque;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.StatusReservaEstoque;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.frete.FreteServico;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.RegraTarifaFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.RegraTarifaFreteIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.frete.TarifaFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.spi.IRegraTarifaFreteRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.Before;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class ComprarProdutoStepDefinitions {
	private static final LocalDate DATA_BASE = LocalDate.of(2026, 11, 30);

	private final Map<ProdutoIdentificador, ProdutoLoja> bancoProdutos = new LinkedHashMap<>();
	private final Map<DisponibilidadeProdutoIdentificador, DisponibilidadeProduto> bancoDisponibilidades = new LinkedHashMap<>();
	private final Map<CarrinhoIdentificador, Carrinho> bancoCarrinhos = new LinkedHashMap<>();
	private final Map<EnderecoClienteIdentificador, EnderecoCliente> bancoEnderecos = new LinkedHashMap<>();
	private final Map<RegraTarifaFreteIdentificador, RegraTarifaFrete> bancoTarifas = new LinkedHashMap<>();
	private final Map<PedidoIdentificador, Pedido> bancoPedidos = new LinkedHashMap<>();

	private final Map<String, ProdutoIdentificador> aliasProdutoPorNome = new LinkedHashMap<>();
	private final Map<String, CartaIdentificador> aliasCartaPorNome = new LinkedHashMap<>();
	private final Map<String, EnderecoClienteIdentificador> aliasEnderecos = new LinkedHashMap<>();
	private final Map<String, PedidoIdentificador> aliasPedidos = new LinkedHashMap<>();
	private final Map<String, TentativaPagamentoIdentificador> aliasTentativas = new LinkedHashMap<>();

	private final AtomicInteger seqProduto = new AtomicInteger(0);
	private final AtomicInteger seqDisp = new AtomicInteger(0);
	private final AtomicInteger seqCarrinho = new AtomicInteger(0);
	private final AtomicInteger seqEndereco = new AtomicInteger(0);
	private final AtomicInteger seqTarifa = new AtomicInteger(0);
	private final AtomicInteger seqPedido = new AtomicInteger(1000);

	private MutableClock relogio;
	private ISegurancaServico segurancaServico;
	private IProdutoLojaRepositorio produtoRepositorio;
	private IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio;
	private ICarrinhoRepositorio carrinhoRepositorio;
	private IEnderecoClienteRepositorio enderecoRepositorio;
	private IRegraTarifaFreteRepositorio tarifaRepositorio;
	private IPedidoRepositorio pedidoRepositorio;

	private DisponibilidadeEstoqueObserver disponibilidadeEstoqueObserver;
	private PedidoEventoObserver pedidoEventoObserver;
	private CatalogoLojaServico catalogoLojaServico;
	private CarrinhoServico carrinhoServico;
	private EnderecoClienteServico enderecoClienteServico;
	private FreteServico freteServico;
	private CompraServico compraServico;

	private String usuarioAtual;
	private boolean adminAtual;
	private EnderecoCliente enderecoSelecionado;
	private ModalidadeFrete modalidadeSelecionada;
	private List<ProdutoLoja> ultimoCatalogo;
	private ProdutoLoja ultimoProdutoConsultado;
	private DisponibilidadeProduto ultimaDisponibilidadeConsultada;
	private TarifaFrete ultimaTarifaCalculada;
	private ResumoCheckout ultimoResumoCheckout;
	private Pedido ultimoPedido;
	private List<Pedido> ultimoHistoricoPedidos;
	private Throwable ultimaExcecao;

	@Before
	public void configurarCenario() {
		bancoProdutos.clear();
		bancoDisponibilidades.clear();
		bancoCarrinhos.clear();
		bancoEnderecos.clear();
		bancoTarifas.clear();
		bancoPedidos.clear();
		aliasProdutoPorNome.clear();
		aliasCartaPorNome.clear();
		aliasEnderecos.clear();
		aliasPedidos.clear();
		aliasTentativas.clear();
		seqProduto.set(0);
		seqDisp.set(0);
		seqCarrinho.set(0);
		seqEndereco.set(0);
		seqTarifa.set(0);
		seqPedido.set(1000);

		relogio = new MutableClock(DATA_BASE.atTime(10, 0).toInstant(ZoneOffset.UTC));
		usuarioAtual = "cliente-1";
		adminAtual = false;
		enderecoSelecionado = null;
		modalidadeSelecionada = ModalidadeFrete.PAC;
		ultimoCatalogo = List.of();
		ultimoProdutoConsultado = null;
		ultimaDisponibilidadeConsultada = null;
		ultimaTarifaCalculada = null;
		ultimoResumoCheckout = null;
		ultimoPedido = null;
		ultimoHistoricoPedidos = List.of();
		ultimaExcecao = null;

		segurancaServico = mock(ISegurancaServico.class);
		when(segurancaServico.getUsuario()).thenAnswer(inv -> usuarioAtual);
		when(segurancaServico.possuiAutorizacao(Autorizacao.USUARIO.name())).thenReturn(true);
		when(segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenAnswer(inv -> adminAtual);

		configurarRepositorios();

		disponibilidadeEstoqueObserver = spy(
				new DisponibilidadeEstoqueObserver(pedidoRepositorio, disponibilidadeRepositorio));
		pedidoEventoObserver = spy(new PedidoEventoObserver(List.of(disponibilidadeEstoqueObserver)));
		catalogoLojaServico = new CatalogoLojaServico(segurancaServico, produtoRepositorio);
		carrinhoServico = new CarrinhoServico(segurancaServico, carrinhoRepositorio, produtoRepositorio,
				disponibilidadeRepositorio);
		enderecoClienteServico = new EnderecoClienteServico(segurancaServico, enderecoRepositorio);
		freteServico = new FreteServico(tarifaRepositorio);
		compraServico = new CompraServico(segurancaServico, pedidoRepositorio, carrinhoRepositorio, produtoRepositorio,
				disponibilidadeRepositorio, freteServico, pedidoEventoObserver, relogio);
	}

	private void configurarRepositorios() {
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
		doAnswer(inv -> {
			ProdutoLoja alt = inv.getArgument(0);
			bancoProdutos.put(alt.getIdentificador().orElseThrow(), alt);
			return null;
		}).when(produtoRepositorio).alterar(any(ProdutoLoja.class));
		when(produtoRepositorio.listarTodosAtivos())
				.thenAnswer(inv -> bancoProdutos.values().stream().filter(ProdutoLoja::isAtivo).toList());
		when(produtoRepositorio.listarAtivosPorFiltro(any(FiltroCatalogoLoja.class))).thenAnswer(inv -> {
			FiltroCatalogoLoja filtro = inv.getArgument(0);
			return bancoProdutos.values().stream().filter(p -> p.correspondeFiltro(filtro)).toList();
		});
		when(produtoRepositorio.listarPorCarta(any(CartaIdentificador.class))).thenAnswer(inv -> {
			CartaIdentificador carta = inv.getArgument(0);
			return bancoProdutos.values().stream()
					.filter(p -> p.isAtivo() && p.getCarta().map(c -> c.equals(carta)).orElse(false))
					.toList();
		});

		disponibilidadeRepositorio = mock(IDisponibilidadeProdutoRepositorio.class);
		when(disponibilidadeRepositorio.existePorIdentificador(any(DisponibilidadeProdutoIdentificador.class)))
				.thenAnswer(inv -> bancoDisponibilidades.containsKey(inv.getArgument(0)));
		when(disponibilidadeRepositorio.buscarPorIdentificador(any(DisponibilidadeProdutoIdentificador.class)))
				.thenAnswer(inv -> {
					DisponibilidadeProdutoIdentificador id = inv.getArgument(0);
					var d = bancoDisponibilidades.get(id);
					if (d == null) {
						throw new AgregadoInexistenteExcecao("Disponibilidade inexistente: " + id);
					}
					return d;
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
		doAnswer(inv -> {
			DisponibilidadeProduto alt = inv.getArgument(0);
			bancoDisponibilidades.put(alt.getIdentificador().orElseThrow(), alt);
			return null;
		}).when(disponibilidadeRepositorio).alterar(any(DisponibilidadeProduto.class));
		when(disponibilidadeRepositorio.existePorProduto(any(ProdutoIdentificador.class))).thenAnswer(inv -> {
			ProdutoIdentificador prod = inv.getArgument(0);
			return bancoDisponibilidades.values().stream().anyMatch(d -> d.getProduto().equals(prod));
		});
		when(disponibilidadeRepositorio.buscarPorProduto(any(ProdutoIdentificador.class))).thenAnswer(inv -> {
			ProdutoIdentificador prod = inv.getArgument(0);
			return bancoDisponibilidades.values().stream()
					.filter(d -> d.getProduto().equals(prod))
					.findFirst()
					.orElseThrow(() -> new AgregadoInexistenteExcecao("Disponibilidade não encontrada para " + prod));
		});

		carrinhoRepositorio = mock(ICarrinhoRepositorio.class);
		when(carrinhoRepositorio.existePorIdentificador(any(CarrinhoIdentificador.class)))
				.thenAnswer(inv -> bancoCarrinhos.containsKey(inv.getArgument(0)));
		when(carrinhoRepositorio.buscarPorIdentificador(any(CarrinhoIdentificador.class))).thenAnswer(inv -> {
			CarrinhoIdentificador id = inv.getArgument(0);
			var c = bancoCarrinhos.get(id);
			if (c == null) {
				throw new AgregadoInexistenteExcecao(CarrinhoServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(id));
			}
			return c;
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
		doAnswer(inv -> {
			Carrinho alt = inv.getArgument(0);
			bancoCarrinhos.put(alt.getIdentificador().orElseThrow(), alt);
			return null;
		}).when(carrinhoRepositorio).alterar(any(Carrinho.class));
		when(carrinhoRepositorio.existePorUsuario(any(UsuarioIdentificador.class))).thenAnswer(inv -> {
			UsuarioIdentificador u = inv.getArgument(0);
			return bancoCarrinhos.values().stream().anyMatch(c -> c.getUsuario().equals(u));
		});
		when(carrinhoRepositorio.buscarPorUsuario(any(UsuarioIdentificador.class))).thenAnswer(inv -> {
			UsuarioIdentificador u = inv.getArgument(0);
			return bancoCarrinhos.values().stream()
					.filter(c -> c.getUsuario().equals(u))
					.findFirst()
					.orElseThrow(() -> new AgregadoInexistenteExcecao(
							CarrinhoServico.CARRINHO_INEXISTENTE_MODELO.formatted(u)));
		});

		enderecoRepositorio = mock(IEnderecoClienteRepositorio.class);
		when(enderecoRepositorio.existePorIdentificador(any(EnderecoClienteIdentificador.class)))
				.thenAnswer(inv -> bancoEnderecos.containsKey(inv.getArgument(0)));
		when(enderecoRepositorio.buscarPorIdentificador(any(EnderecoClienteIdentificador.class))).thenAnswer(inv -> {
			EnderecoClienteIdentificador id = inv.getArgument(0);
			var e = bancoEnderecos.get(id);
			if (e == null) {
				throw new AgregadoInexistenteExcecao(
						EnderecoClienteServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(id));
			}
			return e;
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
		doAnswer(inv -> {
			EnderecoCliente alt = inv.getArgument(0);
			bancoEnderecos.put(alt.getIdentificador().orElseThrow(), alt);
			return null;
		}).when(enderecoRepositorio).alterar(any(EnderecoCliente.class));
		doAnswer(inv -> {
			EnderecoClienteIdentificador id = inv.getArgument(0);
			bancoEnderecos.remove(id);
			return null;
		}).when(enderecoRepositorio).excluir(any(EnderecoClienteIdentificador.class));
		when(enderecoRepositorio.listarPorUsuario(any(UsuarioIdentificador.class))).thenAnswer(inv -> {
			UsuarioIdentificador u = inv.getArgument(0);
			return bancoEnderecos.values().stream().filter(e -> e.getUsuario().equals(u)).toList();
		});

		tarifaRepositorio = mock(IRegraTarifaFreteRepositorio.class);
		when(tarifaRepositorio.incluir(any(RegraTarifaFrete.class))).thenAnswer(inv -> {
			RegraTarifaFrete entrada = inv.getArgument(0);
			var id = entrada.getIdentificador()
					.orElseGet(() -> new RegraTarifaFreteIdentificador("TRF-" + seqTarifa.incrementAndGet()));
			var salvo = new RegraTarifaFrete(Optional.of(id), entrada.getCepInicio(), entrada.getCepFim(),
					entrada.getPesoMaximoGramas(), entrada.getModalidade(), entrada.getValor(), entrada.getPrazoDias(),
					entrada.isAtiva());
			bancoTarifas.put(id, salvo);
			return salvo;
		});
		when(tarifaRepositorio.listarAtivas())
				.thenAnswer(inv -> bancoTarifas.values().stream().filter(RegraTarifaFrete::isAtiva).toList());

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
		doAnswer(inv -> {
			Pedido alt = inv.getArgument(0);
			bancoPedidos.put(alt.getIdentificador().orElseThrow(), alt);
			return null;
		}).when(pedidoRepositorio).alterar(any(Pedido.class));
		when(pedidoRepositorio.buscarPorUsuario(any(UsuarioIdentificador.class))).thenAnswer(inv -> {
			UsuarioIdentificador u = inv.getArgument(0);
			return bancoPedidos.values().stream().filter(p -> p.getComprador().equals(u)).toList();
		});
		when(pedidoRepositorio.buscarPendentesExpirados(any(Instant.class))).thenAnswer(inv -> {
			Instant agora = inv.getArgument(0);
			return bancoPedidos.values().stream()
					.filter(p -> p.getStatus() == StatusPedido.PENDENTE && p.estaExpirado(agora))
					.toList();
		});
	}

	@Dado("que existem produtos ativos cadastrados no catálogo com seus respectivos estoques")
	public void que_existem_produtos_ativos_cadastrados_no_catalogo_com_seus_respectivos_estoques() {
		registrarProdutoComEstoque("Monkey.D.Luffy NM", Optional.of("OP01-003"), Optional.of("OP-01"),
				TipoProdutoLoja.CARTA_AVULSA, Optional.of("Near Mint"), Optional.of("Red"), Optional.of("L"),
				Optional.of("Leader"), new BigDecimal("45.00"), 10, 5, 0);
		registrarProdutoComEstoque("Box OP-01", Optional.empty(), Optional.of("OP-01"), TipoProdutoLoja.BOOSTER_BOX,
				Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), new BigDecimal("420.00"), 200,
				5, 0);
	}

	@Dado("que existe uma tabela de tarifas de frete configurada para PAC e Sedex")
	public void que_existe_uma_tabela_de_tarifas_de_frete_configurada_para_pac_e_sedex() {
		registrarTarifa("01000-000", "29999-999", 5000, ModalidadeFrete.PAC, new BigDecimal("20.00"), 5);
		registrarTarifa("01000-000", "29999-999", 5000, ModalidadeFrete.SEDEX, new BigDecimal("35.00"), 2);
	}

	@Dado("que existem produtos de cartas e boxes cadastrados em diferentes coleções, cores, raridades, tipos e preços")
	public void que_existem_produtos_de_cartas_e_boxes_cadastrados_em_diferentes_colecoes_cores_raridades_tipos_e_precos() {
		registrarProdutoComEstoque("Nami OP01-016 SR", Optional.of("OP01-016"), Optional.of("OP-01"),
				TipoProdutoLoja.CARTA_AVULSA, Optional.of("Near Mint"), Optional.of("Red"), Optional.of("SR"),
				Optional.of("Character"), new BigDecimal("45.00"), 10, 4, 0);
		registrarProdutoComEstoque("Zoro OP01-025 SR", Optional.of("OP01-025"), Optional.of("OP-01"),
				TipoProdutoLoja.CARTA_AVULSA, Optional.of("Near Mint"), Optional.of("Green"), Optional.of("SR"),
				Optional.of("Character"), new BigDecimal("55.00"), 10, 3, 0);
		registrarProdutoComEstoque("Shanks OP01-120 SEC", Optional.of("OP01-120"), Optional.of("OP-01"),
				TipoProdutoLoja.CARTA_AVULSA, Optional.of("Near Mint"), Optional.of("Red"), Optional.of("SEC"),
				Optional.of("Character"), new BigDecimal("140.00"), 10, 2, 0);
		registrarProdutoComEstoque("Box OP-02", Optional.empty(), Optional.of("OP-02"), TipoProdutoLoja.BOOSTER_BOX,
				Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), new BigDecimal("430.00"), 450,
				5, 0);
	}

	@Quando("eu consulto o catálogo aplicando filtros de coleção {string}, cor {string}, raridade {string}, tipo {string} e preço entre {string} e {string}")
	public void eu_consulto_o_catalogo_aplicando_filtros_de_colecao_cor_raridade_tipo_e_preco_entre_e(
			String colecao, String cor, String raridade, String tipo, String precoMin, String precoMax) {
		var filtro = new FiltroCatalogoLoja(Optional.empty(), Optional.of(colecao), Optional.of(cor),
				Optional.of(raridade), Optional.of(tipo), Optional.of(new BigDecimal(precoMin)),
				Optional.of(new BigDecimal(precoMax)));
		executarCapturando(() -> ultimoCatalogo = catalogoLojaServico.listarCatalogo(filtro));
	}

	@Entao("são exibidos apenas os produtos compatíveis com todos os filtros e com sua disponibilidade atual")
	public void sao_exibidos_apenas_os_produtos_compativeis_com_todos_os_filtros_e_com_sua_disponibilidade_atual() {
		assertNull(ultimaExcecao);
		assertFalse(ultimoCatalogo.isEmpty());
		for (var produto : ultimoCatalogo) {
			assertEquals("OP-01", produto.getColecao().orElseThrow().toString());
			assertEquals("red", FiltroCatalogoLoja.normalizarCor(produto.getCor().orElseThrow()));
			assertEquals("SR", produto.getRaridade().orElseThrow());
			assertEquals("Character", produto.getTipoCarta().orElseThrow());
			assertTrue(produto.getPrecoAtual().compareTo(new BigDecimal("10.00")) >= 0);
			assertTrue(produto.getPrecoAtual().compareTo(new BigDecimal("100.00")) <= 0);
			var disp = disponibilidadeRepositorio.buscarPorProduto(produto.getIdentificador().orElseThrow());
			assertTrue(disp.quantidadeDisponivel() >= 0);
		}
		assertTrue(ultimoCatalogo.stream().anyMatch(p -> p.getNome().contains("Nami")));
		assertFalse(ultimoCatalogo.stream().anyMatch(p -> p.getNome().contains("Zoro")));
		assertFalse(ultimoCatalogo.stream().anyMatch(p -> p.getNome().contains("Shanks")));
		assertFalse(ultimoCatalogo.stream().anyMatch(p -> p.getNome().contains("Box OP-02")));
	}

	@Dado("que a carta {string} possui variante {string} por {string} com estoque {string} e variante {string} por {string} com estoque {string}")
	public void que_a_carta_possui_variante_por_com_estoque_e_variante_por_com_estoque(String carta, String cond1,
			String preco1, String est1, String cond2, String preco2, String est2) {
		var cartaId = resolverCartaPorNome(carta, "OP01-003");
		bancoProdutos.entrySet().removeIf(e -> e.getValue().getCarta().map(c -> c.equals(cartaId)).orElse(false));
		registrarProdutoComEstoque(carta + " (" + cond1 + ")", Optional.of(cartaId.toString()), Optional.of("OP-01"),
				TipoProdutoLoja.CARTA_AVULSA, Optional.of(cond1), Optional.of("Red"), Optional.of("L"),
				Optional.of("Leader"), new BigDecimal(preco1), 10, Integer.parseInt(est1), 0);
		registrarProdutoComEstoque(carta + " (" + cond2 + ")", Optional.of(cartaId.toString()), Optional.of("OP-01"),
				TipoProdutoLoja.CARTA_AVULSA, Optional.of(cond2), Optional.of("Red"), Optional.of("L"),
				Optional.of("Leader"), new BigDecimal(preco2), 10, Integer.parseInt(est2), 0);
	}

	@Quando("eu consulto os detalhes da variante {string} da carta {string}")
	public void eu_consulto_os_detalhes_da_variante_da_carta(String condicao, String carta) {
		var cartaId = resolverCartaPorNome(carta, "OP01-003");
		executarCapturando(() -> {
			var variantes = catalogoLojaServico.listarVariantesCarta(cartaId);
			var escolhida = variantes.stream()
					.filter(v -> v.getCondicao().map(c -> c.equalsIgnoreCase(condicao)).orElse(false))
					.findFirst()
					.orElseThrow();
			ultimoProdutoConsultado = catalogoLojaServico.buscarProduto(escolhida.getIdentificador().orElseThrow());
			ultimaDisponibilidadeConsultada = disponibilidadeRepositorio
					.buscarPorProduto(ultimoProdutoConsultado.getIdentificador().orElseThrow());
		});
	}

	@Entao("são exibidos o preço {string}, a condição {string} e a disponibilidade de {string} unidades")
	public void sao_exibidos_o_preco_a_condicao_e_a_disponibilidade_de_unidades(String preco, String condicao,
			String unidades) {
		assertNull(ultimaExcecao);
		assertNotNull(ultimoProdutoConsultado);
		assertNotNull(ultimaDisponibilidadeConsultada);
		assertEquals(0, new BigDecimal(preco).compareTo(ultimoProdutoConsultado.getPrecoAtual()));
		assertEquals(condicao, ultimoProdutoConsultado.getCondicao().orElseThrow());
		assertEquals(Integer.parseInt(unidades), ultimaDisponibilidadeConsultada.quantidadeDisponivel());
	}

	@Dado("que sou o cliente {string} autenticado")
	public void que_sou_o_cliente_autenticado(String cliente) {
		this.usuarioAtual = cliente;
	}

	@Dado("que o produto {string} possui estoque total {string} e estoque reservado {string}")
	public void que_o_produto_possui_estoque_total_e_estoque_reservado(String nomeProduto, String total,
			String reservado) {
		configurarEstoqueProduto(nomeProduto, Integer.parseInt(total), Integer.parseInt(reservado), Optional.empty(),
				Optional.empty());
	}

	@Quando("eu adiciono {string} unidades de {string} ao meu carrinho")
	public void eu_adiciono_unidades_de_ao_meu_carrinho(String qtd, String nomeProduto) {
		var produtoId = garantirProdutoAtivo(nomeProduto);
		executarCapturando(() -> carrinhoServico.adicionarProduto(new UsuarioIdentificador(usuarioAtual), produtoId,
				Integer.parseInt(qtd)));
	}

	@Entao("o produto {string} é mantido no carrinho com quantidade {string}")
	public void o_produto_e_mantido_no_carrinho_com_quantidade(String nomeProduto, String qtd) {
		assertNull(ultimaExcecao);
		var produtoId = aliasProdutoPorNome.get(normalizarChave(nomeProduto));
		var carrinho = carrinhoServico.consultarOuCriar(new UsuarioIdentificador(usuarioAtual));
		assertEquals(Integer.parseInt(qtd), carrinho.quantidadeDoProduto(produtoId));
	}

	@Entao("o estoque reservado de {string} permanece {string}")
	public void o_estoque_reservado_de_permanece(String nomeProduto, String reservado) {
		var produtoId = aliasProdutoPorNome.get(normalizarChave(nomeProduto));
		var disp = disponibilidadeRepositorio.buscarPorProduto(produtoId);
		assertEquals(Integer.parseInt(reservado), disp.quantidadeReservada());
	}

	@Entao("o estoque disponível de {string} permanece {string}")
	public void o_estoque_disponivel_de_permanece(String nomeProduto, String disponivel) {
		var produtoId = aliasProdutoPorNome.get(normalizarChave(nomeProduto));
		var disp = disponibilidadeRepositorio.buscarPorProduto(produtoId);
		assertEquals(Integer.parseInt(disponivel), disp.quantidadeDisponivel());
	}

	@Dado("que o produto {string} possui estoque disponível {string}")
	public void que_o_produto_possui_estoque_disponivel(String nomeProduto, String disponivel) {
		configurarEstoqueProduto(nomeProduto, Integer.parseInt(disponivel), 0, Optional.empty(), Optional.empty());
	}

	@Dado("que meu carrinho já possui {string} unidades de {string}")
	public void que_meu_carrinho_ja_possui_unidades_de(String qtd, String nomeProduto) {
		adicionarAoCarrinhoNoSetup(nomeProduto, Integer.parseInt(qtd));
	}

	@Quando("eu adiciono {string} unidade de {string} ao meu carrinho")
	public void eu_adiciono_unidade_de_ao_meu_carrinho(String qtd, String nomeProduto) {
		eu_adiciono_unidades_de_ao_meu_carrinho(qtd, nomeProduto);
	}

	@Entao("o meu carrinho possui apenas um item para {string} com quantidade {string}")
	public void o_meu_carrinho_possui_apenas_um_item_para_com_quantidade(String nomeProduto, String qtd) {
		assertNull(ultimaExcecao);
		var produtoId = aliasProdutoPorNome.get(normalizarChave(nomeProduto));
		var carrinho = carrinhoServico.consultarOuCriar(new UsuarioIdentificador(usuarioAtual));
		var correspondentes = carrinho.getItens().stream().filter(i -> i.getProduto().equals(produtoId)).toList();
		assertEquals(1, correspondentes.size());
		assertEquals(Integer.parseInt(qtd), correspondentes.get(0).getQuantidade());
	}

	@Dado("que meu carrinho possui {string} unidades de {string} e {string} unidade de {string}")
	public void que_meu_carrinho_possui_unidades_de_e_unidade_de(String q1, String p1, String q2, String p2) {
		adicionarAoCarrinhoNoSetup(p1, Integer.parseInt(q1));
		adicionarAoCarrinhoNoSetup(p2, Integer.parseInt(q2));
	}

	@Quando("eu altero a quantidade de {string} no carrinho para {string}")
	public void eu_altero_a_quantidade_de_no_carrinho_para(String nomeProduto, String qtd) {
		var produtoId = garantirProdutoAtivo(nomeProduto);
		executarCapturando(() -> carrinhoServico.alterarQuantidade(new UsuarioIdentificador(usuarioAtual), produtoId,
				Integer.parseInt(qtd)));
	}

	@Quando("eu removo {string} do carrinho")
	public void eu_removo_do_carrinho(String nomeProduto) {
		var produtoId = garantirProdutoAtivo(nomeProduto);
		executarCapturando(
				() -> carrinhoServico.removerProduto(new UsuarioIdentificador(usuarioAtual), produtoId));
	}

	@Entao("o meu carrinho passa a conter apenas {string} com quantidade {string}")
	public void o_meu_carrinho_passa_a_conter_apenas_com_quantidade(String nomeProduto, String qtd) {
		assertNull(ultimaExcecao);
		var produtoId = aliasProdutoPorNome.get(normalizarChave(nomeProduto));
		var carrinho = carrinhoServico.consultarOuCriar(new UsuarioIdentificador(usuarioAtual));
		assertEquals(1, carrinho.getItens().size());
		assertEquals(produtoId, carrinho.getItens().get(0).getProduto());
		assertEquals(Integer.parseInt(qtd), carrinho.getItens().get(0).getQuantidade());
	}

	@Quando("eu tento adicionar {string} unidades de {string} ao meu carrinho")
	public void eu_tento_adicionar_unidades_de_ao_meu_carrinho(String qtd, String nomeProduto) {
		eu_adiciono_unidades_de_ao_meu_carrinho(qtd, nomeProduto);
	}

	@Entao("a operação no carrinho é rejeitada porque a quantidade deve ser um inteiro positivo")
	public void a_operacao_no_carrinho_e_rejeitada_porque_a_quantidade_deve_ser_um_inteiro_positivo() {
		assertInstanceOf(IllegalArgumentException.class, ultimaExcecao);
		assertTrue(ultimaExcecao.getMessage().toLowerCase(Locale.ROOT).contains("positivo"));
	}

	@Entao("a operação no carrinho é rejeitada por insuficiência de estoque disponível")
	public void a_operacao_no_carrinho_e_rejeitada_por_insuficiencia_de_estoque_disponivel() {
		assertInstanceOf(IllegalArgumentException.class, ultimaExcecao);
		assertTrue(ultimaExcecao.getMessage().toLowerCase(Locale.ROOT).contains("estoque"));
	}

	@Dado("que sou o cliente {string} autenticado com endereço cadastrado de CEP {string}")
	public void que_sou_o_cliente_autenticado_com_endereco_cadastrado_de_cep(String cliente, String cep) {
		this.usuarioAtual = cliente;
		this.enderecoSelecionado = enderecoClienteServico.cadastrar(new UsuarioIdentificador(cliente),
				cliente, cep, "Av. Paulista", "1000", Optional.empty(), "Bela Vista", "São Paulo", "SP", true);
	}

	@Dado("que o produto {string} possui estoque total {string}, reservado {string}, preço {string} e peso {string} gramas")
	public void que_o_produto_possui_estoque_total_reservado_preco_e_peso_gramas(String nomeProduto, String total,
			String reservado, String preco, String peso) {
		configurarEstoqueProduto(nomeProduto, Integer.parseInt(total), Integer.parseInt(reservado),
				Optional.of(new BigDecimal(preco)), Optional.of(Integer.parseInt(peso)));
	}

	@Dado("que meu carrinho possui {string} unidades de {string}")
	public void que_meu_carrinho_possui_unidades_de(String qtd, String nomeProduto) {
		adicionarAoCarrinhoNoSetup(nomeProduto, Integer.parseInt(qtd));
	}

	@Quando("eu crio o pedido no checkout com o endereço selecionado, modalidade {string} e método {string}")
	public void eu_crio_o_pedido_no_checkout_com_o_endereco_selecionado_modalidade_e_metodo(String modalidade,
			String metodo) {
		this.modalidadeSelecionada = ModalidadeFrete.deTexto(modalidade);
		executarCapturando(() -> ultimoPedido = compraServico.criarPedido(new UsuarioIdentificador(usuarioAtual),
				enderecoSelecionado.paraSnapshotEntrega(), ModalidadeFrete.deTexto(modalidade),
				MetodoPagamento.deTexto(metodo)));
	}

	@Entao("o pedido é criado com status {string} e prazo de expiração de {string} minutos")
	public void o_pedido_e_criado_com_status_e_prazo_de_expiracao_de_minutos(String status, String minutos) {
		assertNull(ultimaExcecao);
		assertNotNull(ultimoPedido);
		assertEquals(StatusPedido.valueOf(status), ultimoPedido.getStatus());
		assertEquals(ultimoPedido.getCriadoEm().plusSeconds(Long.parseLong(minutos) * 60),
				ultimoPedido.getExpiraEm());
		verify(pedidoEventoObserver, atLeastOnce()).notificarPedidoCriado(ultimoPedido.getIdentificador().orElseThrow());
	}

	@Entao("o produto {string} passa a ter estoque reservado {string} e estoque disponível {string}")
	public void o_produto_passa_a_ter_estoque_reservado_e_estoque_disponivel(String nomeProduto, String reservado,
			String disponivel) {
		var produtoId = aliasProdutoPorNome.get(normalizarChave(nomeProduto));
		var disp = disponibilidadeRepositorio.buscarPorProduto(produtoId);
		assertEquals(Integer.parseInt(reservado), disp.quantidadeReservada());
		assertEquals(Integer.parseInt(disponivel), disp.quantidadeDisponivel());
	}

	@Entao("o item do pedido registra preço unitário congelado de {string}")
	public void o_item_do_pedido_registra_preco_unitario_congelado_de(String precoUnitario) {
		assertNotNull(ultimoPedido);
		assertFalse(ultimoPedido.getItens().isEmpty());
		assertEquals(0, new BigDecimal(precoUnitario).compareTo(ultimoPedido.getItens().get(0).getPrecoUnitario()));
	}

	@Dado("que o produto {string} possui estoque total {string} e reservado {string}")
	public void que_o_produto_possui_estoque_total_e_reservado(String nomeProduto, String total, String reservado) {
		que_o_produto_possui_estoque_total_e_estoque_reservado(nomeProduto, total, reservado);
	}

	@Dado("que o cliente {string} criou um pedido pendente com {string} unidades de {string}")
	public void que_o_cliente_criou_um_pedido_pendente_com_unidades_de(String cliente, String qtd, String nomeProduto) {
		var anterior = this.usuarioAtual;
		this.usuarioAtual = cliente;
		var end = enderecoClienteServico.cadastrar(new UsuarioIdentificador(cliente), cliente, "01310-100",
				"Av. Paulista", "1000", Optional.empty(), "Bela Vista", "São Paulo", "SP", true);
		var produtoId = garantirProdutoAtivo(nomeProduto);
		carrinhoServico.adicionarProduto(new UsuarioIdentificador(cliente), produtoId, Integer.parseInt(qtd));
		ultimoPedido = compraServico.criarPedido(new UsuarioIdentificador(cliente), end.paraSnapshotEntrega(),
				ModalidadeFrete.PAC, MetodoPagamento.CARTAO);
		this.usuarioAtual = anterior;
	}

	@Quando("eu tento criar um pedido com {string} unidade de {string}")
	public void eu_tento_criar_um_pedido_com_unidade_de(String qtd, String nomeProduto) {
		var produtoId = garantirProdutoAtivo(nomeProduto);
		var usuarioId = new UsuarioIdentificador(usuarioAtual);
		var carrinho = new Carrinho(Optional.of(new CarrinhoIdentificador("CAR-" + seqCarrinho.incrementAndGet())),
				usuarioId, List.of(new ItemCarrinho(produtoId, Integer.parseInt(qtd))), relogio.instant());
		bancoCarrinhos.put(carrinho.getIdentificador().orElseThrow(), carrinho);
		executarCapturando(() -> ultimoPedido = compraServico.criarPedido(usuarioId,
				enderecoSelecionado.paraSnapshotEntrega(), ModalidadeFrete.PAC, MetodoPagamento.CARTAO));
	}

	@Entao("a criação do pedido é rejeitada por insuficiência de estoque disponível")
	public void a_criacao_do_pedido_e_rejeitada_por_insuficiencia_de_estoque_disponivel() {
		assertInstanceOf(IllegalArgumentException.class, ultimaExcecao);
		assertTrue(ultimaExcecao.getMessage().toLowerCase(Locale.ROOT).contains("estoque"));
	}

	@Dado("que existe tarifa de frete para a faixa de CEP {string} a {string} e peso até {string} gramas com valor {string} em {string} e prazo {string} dias")
	public void que_existe_tarifa_de_frete_para_a_faixa_de_cep_a_e_peso_ate_gramas_com_valor_em_e_prazo_dias(
			String cepInicio, String cepFim, String pesoMaximo, String valor, String modalidade, String prazoDias) {
		registrarTarifa(cepInicio, cepFim, Integer.parseInt(pesoMaximo), ModalidadeFrete.deTexto(modalidade),
				new BigDecimal(valor), Integer.parseInt(prazoDias));
	}

	@Dado("que meu carrinho possui {string} unidades de {string} com peso unitário de {string} gramas")
	public void que_meu_carrinho_possui_unidades_de_com_peso_unitario_de_gramas(String qtd, String nomeProduto,
			String pesoUnitario) {
		configurarEstoqueProduto(nomeProduto, Math.max(10, Integer.parseInt(qtd)), 0,
				Optional.of(new BigDecimal("50.00")), Optional.of(Integer.parseInt(pesoUnitario)));
		adicionarAoCarrinhoNoSetup(nomeProduto, Integer.parseInt(qtd));
	}

	@Quando("eu simulo o frete para o CEP {string} na modalidade {string}")
	public void eu_simulo_o_frete_para_o_cep_na_modalidade(String cep, String modalidade) {
		executarCapturando(() -> {
			int pesoTotal = calcularPesoCarrinhoUsuario(new UsuarioIdentificador(usuarioAtual));
			ultimaTarifaCalculada = freteServico.calcular(cep, pesoTotal, ModalidadeFrete.deTexto(modalidade));
		});
	}

	@Entao("o frete calculado é {string} com prazo de {string} dias")
	public void o_frete_calculado_e_com_prazo_de_dias(String valor, String prazoDias) {
		assertNull(ultimaExcecao);
		assertNotNull(ultimaTarifaCalculada);
		assertEquals(0, new BigDecimal(valor).compareTo(ultimaTarifaCalculada.getValor()));
		assertEquals(Integer.parseInt(prazoDias), ultimaTarifaCalculada.getPrazoDias());
	}

	@Dado("que meu carrinho possui {string} unidade de {string} com peso unitário de {string} gramas")
	public void que_meu_carrinho_possui_unidade_de_com_peso_unitario_de_gramas(String qtd, String nomeProduto,
			String pesoUnitario) {
		que_meu_carrinho_possui_unidades_de_com_peso_unitario_de_gramas(qtd, nomeProduto, pesoUnitario);
	}

	@Quando("eu tento simular o frete para o CEP {string} na modalidade {string}")
	public void eu_tento_simular_o_frete_para_o_cep_na_modalidade(String cep, String modalidade) {
		eu_simulo_o_frete_para_o_cep_na_modalidade(cep, modalidade);
	}

	@Entao("o cálculo de frete é rejeitado porque não existe tarifa disponível para o CEP e peso informados")
	public void o_calculo_de_frete_e_rejeitado_porque_nao_existe_tarifa_disponivel_para_o_cep_e_peso_informados() {
		assertInstanceOf(IllegalArgumentException.class, ultimaExcecao);
		assertEquals(FreteServico.SEM_TARIFA_DISPONIVEL_MENSAGEM, ultimaExcecao.getMessage());
	}

	@Dado("que a tarifa {string} para o pedido é {string}")
	public void que_a_tarifa_para_o_pedido_e(String modalidade, String valor) {
		this.modalidadeSelecionada = ModalidadeFrete.deTexto(modalidade);
		bancoTarifas.entrySet().removeIf(e -> e.getValue().getModalidade() == modalidadeSelecionada);
		registrarTarifa("00000-000", "99999-999", 50000, modalidadeSelecionada, new BigDecimal(valor), 5);
	}

	@Dado("que meu carrinho possui {string} unidades de {string} ao preço de {string} cada")
	public void que_meu_carrinho_possui_unidades_de_ao_preco_de_cada(String qtd, String nomeProduto, String preco) {
		configurarEstoqueProduto(nomeProduto, Math.max(10, Integer.parseInt(qtd)), 0,
				Optional.of(new BigDecimal(preco)), Optional.of(10));
		adicionarAoCarrinhoNoSetup(nomeProduto, Integer.parseInt(qtd));
	}

	@Quando("eu seleciono o método de pagamento {string} no checkout")
	public void eu_seleciono_o_metodo_de_pagamento_no_checkout(String metodo) {
		executarCapturando(() -> ultimoResumoCheckout = compraServico.calcularResumoCheckout(
				new UsuarioIdentificador(usuarioAtual), enderecoSelecionado.getCep(), modalidadeSelecionada,
				MetodoPagamento.deTexto(metodo)));
	}

	@Entao("o resumo exibe subtotal {string}, frete {string}, desconto {string} e total {string}")
	public void o_resumo_exibe_subtotal_frete_desconto_e_total(String subtotal, String frete, String desconto,
			String total) {
		assertNull(ultimaExcecao);
		assertNotNull(ultimoResumoCheckout);
		assertEquals(0, new BigDecimal(subtotal).compareTo(ultimoResumoCheckout.getSubtotalProdutos()));
		assertEquals(0, new BigDecimal(frete).compareTo(ultimoResumoCheckout.getValorFrete()));
		assertEquals(0, new BigDecimal(desconto).compareTo(ultimoResumoCheckout.getValorDesconto()));
		assertEquals(0, new BigDecimal(total).compareTo(ultimoResumoCheckout.getValorTotal()));
	}

	@Quando("eu troco o método de pagamento para {string} no checkout")
	public void eu_troco_o_metodo_de_pagamento_para_no_checkout(String metodo) {
		eu_seleciono_o_metodo_de_pagamento_no_checkout(metodo);
	}

	@Entao("o resumo recalcula para subtotal {string}, frete {string}, desconto {string} e total {string}")
	public void o_resumo_recalcula_para_subtotal_frete_desconto_e_total(String subtotal, String frete, String desconto,
			String total) {
		o_resumo_exibe_subtotal_frete_desconto_e_total(subtotal, frete, desconto, total);
	}

	@Quando("eu troco o método de pagamento novamente para {string} no checkout")
	public void eu_troco_o_metodo_de_pagamento_novamente_para_no_checkout(String metodo) {
		eu_seleciono_o_metodo_de_pagamento_no_checkout(metodo);
	}

	@Dado("que cadastrei o endereço {string} com logradouro {string}, número {string}, cidade {string}, UF {string} e CEP {string}")
	public void que_cadastrei_o_endereco_com_logradouro_numero_cidade_uf_e_cep(String aliasEnd, String logradouro,
			String numero, String cidade, String uf, String cep) {
		var salvo = enderecoClienteServico.cadastrar(new UsuarioIdentificador(usuarioAtual), usuarioAtual, cep,
				logradouro, numero, Optional.empty(), "Centro", cidade, uf, true);
		aliasEnderecos.put(aliasEnd, salvo.getIdentificador().orElseThrow());
		this.enderecoSelecionado = salvo;
	}

	@Dado("que criei o pedido {string} selecionando o endereço {string}")
	public void que_criei_o_pedido_selecionando_o_endereco(String aliasPed, String aliasEnd) {
		var end = enderecoRepositorio.buscarPorIdentificador(aliasEnderecos.get(aliasEnd));
		var usuarioId = new UsuarioIdentificador(usuarioAtual);
		if (!carrinhoRepositorio.existePorUsuario(usuarioId)
				|| carrinhoRepositorio.buscarPorUsuario(usuarioId).getItens().isEmpty()) {
			var prodId = garantirProdutoAtivo("Monkey.D.Luffy NM");
			carrinhoServico.adicionarProduto(usuarioId, prodId, 1);
		}
		var pedido = compraServico.criarPedido(usuarioId, end.paraSnapshotEntrega(), ModalidadeFrete.PAC,
				MetodoPagamento.CARTAO);
		aliasPedidos.put(aliasPed, pedido.getIdentificador().orElseThrow());
		ultimoPedido = pedido;
	}

	@Quando("eu altero o meu endereço cadastrado {string} para logradouro {string}, número {string} e CEP {string}")
	public void eu_altero_o_meu_endereco_cadastrado_para_logradouro_numero_e_cep(String aliasEnd, String logradouro,
			String numero, String cep) {
		var endId = aliasEnderecos.get(aliasEnd);
		var atual = enderecoRepositorio.buscarPorIdentificador(endId);
		executarCapturando(() -> enderecoClienteServico.alterar(new UsuarioIdentificador(usuarioAtual), endId,
				atual.getDestinatario(), cep, logradouro, numero, atual.getComplemento(), atual.getBairro(),
				atual.getCidade(), atual.getUf(), atual.isPrincipal()));
	}

	@Entao("o endereço de entrega preservado no pedido {string} permanece com logradouro {string}, número {string} e CEP {string}")
	public void o_endereco_de_entrega_preservado_no_pedido_permanece_com_logradouro_numero_e_cep(String aliasPed,
			String logradouro, String numero, String cep) {
		assertNull(ultimaExcecao);
		var pedido = compraServico.consultarPedidoUsuario(new UsuarioIdentificador(usuarioAtual),
				aliasPedidos.get(aliasPed));
		assertEquals(logradouro, pedido.getEnderecoEntrega().getLogradouro());
		assertEquals(numero, pedido.getEnderecoEntrega().getNumero());
		assertEquals(cep, pedido.getEnderecoEntrega().getCep());
	}

	@Dado("que criei o pedido pendente {string} com {string} unidades de {string}, total {string} e tentativa vigente {string} no método {string}")
	public void que_criei_o_pedido_pendente_com_unidades_de_total_e_tentativa_vigente_no_metodo(String aliasPed,
			String qtd, String nomeProduto, String total, String aliasTent, String metodo) {
		var metodoEnum = MetodoPagamento.deTexto(metodo);
		int quantidade = Integer.parseInt(qtd);
		var totalEsperado = new BigDecimal(total);
		var precoUnitario = new BigDecimal("50.00");
		configurarEstoqueProduto(nomeProduto, 5, 0, Optional.of(precoUnitario), Optional.of(10));
		var subtotal = precoUnitario.multiply(BigDecimal.valueOf(quantidade));
		var desconto = Pedido.calcularDesconto(metodoEnum, subtotal);
		var freteValor = totalEsperado.subtract(subtotal).add(desconto);

		bancoTarifas.entrySet().removeIf(e -> e.getValue().getModalidade() == ModalidadeFrete.PAC);
		registrarTarifa("00000-000", "99999-999", 50000, ModalidadeFrete.PAC, freteValor, 5);

		var prodId = garantirProdutoAtivo(nomeProduto);
		var usuarioId = new UsuarioIdentificador(usuarioAtual);
		carrinhoServico.adicionarProduto(usuarioId, prodId, quantidade);
		var end = new EnderecoEntrega("01310-100", "Av. Paulista", "1000", Optional.empty(), "Bela Vista", "São Paulo",
				"SP");
		var pedido = compraServico.criarPedido(usuarioId, end, ModalidadeFrete.PAC, metodoEnum);
		var pedId = pedido.getIdentificador().orElseThrow();
		aliasPedidos.put(aliasPed, pedId);
		aliasTentativas.put(aliasTent, pedido.getTentativaVigente().orElseThrow());
		ultimoPedido = pedido;
	}

	@Quando("o gateway envia confirmação válida para a tentativa {string} no valor de {string} e método {string} dentro dos {int} minutos")
	public void o_gateway_envia_confirmacao_valida_para_a_tentativa_no_valor_de_e_metodo_dentro_dos_minutos(
			String aliasTent, String valor, String metodo, Integer minutos) {
		var tentId = aliasTentativas.get(aliasTent);
		var pedId = localizarPedidoPorTentativa(tentId);
		relogio.definir(bancoPedidos.get(pedId).getCriadoEm().plusSeconds(Math.min(10L, minutos.longValue()) * 60));
		executarCapturando(() -> ultimoPedido = compraServico.confirmarPagamento(pedId, Optional.of(tentId),
				MetodoPagamento.deTexto(metodo), new BigDecimal(valor), Optional.of("GW-" + aliasTent)));
	}

	@Entao("o pedido {string} passa para o status {string} com data de pagamento registrada")
	public void o_pedido_passa_para_o_status_com_data_de_pagamento_registrada(String aliasPed, String status) {
		assertNull(ultimaExcecao);
		var ped = bancoPedidos.get(aliasPedidos.get(aliasPed));
		assertEquals(StatusPedido.valueOf(status), ped.getStatus());
		assertTrue(ped.getPagoEm().isPresent());
		verify(pedidoEventoObserver, times(1)).notificarPagamentoAprovado(ped.getIdentificador().orElseThrow());
	}

	@Entao("a tentativa {string} passa para o status {string}")
	public void a_tentativa_passa_para_o_status(String aliasTent, String status) {
		var tentId = aliasTentativas.get(aliasTent);
		var ped = bancoPedidos.get(localizarPedidoPorTentativa(tentId));
		var tent = ped.buscarTentativa(tentId).orElseThrow();
		assertEquals(StatusTentativaPagamento.valueOf(status), tent.getStatus());
	}

	@Entao("a reserva de estoque do pedido {string} passa para {string}")
	public void a_reserva_de_estoque_do_pedido_passa_para(String aliasPed, String statusReserva) {
		var pedId = aliasPedidos.get(aliasPed);
		var ped = bancoPedidos.get(pedId);
		for (var item : ped.getItens()) {
			var disp = disponibilidadeRepositorio.buscarPorProduto(item.getProduto());
			var reserva = disp.buscarReservaPorPedido(pedId).orElseThrow();
			assertEquals(StatusReservaEstoque.valueOf(statusReserva), reserva.getStatus());
		}
	}

	@Entao("o produto {string} passa a ter estoque total {string}, reservado {string} e disponível {string}")
	public void o_produto_passa_a_ter_estoque_total_reservado_e_disponivel(String nomeProduto, String total,
			String reservado, String disponivel) {
		var prodId = aliasProdutoPorNome.get(normalizarChave(nomeProduto));
		var disp = disponibilidadeRepositorio.buscarPorProduto(prodId);
		assertEquals(Integer.parseInt(total), disp.getQuantidadeTotal());
		assertEquals(Integer.parseInt(reservado), disp.quantidadeReservada());
		assertEquals(Integer.parseInt(disponivel), disp.quantidadeDisponivel());
	}

	@Quando("o gateway reenvia a mesma confirmação para a tentativa {string}")
	public void o_gateway_reenvia_a_mesma_confirmacao_para_a_tentativa(String aliasTent) {
		var tentId = aliasTentativas.get(aliasTent);
		var pedId = localizarPedidoPorTentativa(tentId);
		var tent = bancoPedidos.get(pedId).buscarTentativa(tentId).orElseThrow();
		executarCapturando(() -> ultimoPedido = compraServico.confirmarPagamento(pedId, Optional.of(tentId),
				tent.getMetodo(), tent.getValor(), Optional.of("GW-" + aliasTent)));
	}

	@Entao("a movimentação de estoque não é duplicada e o produto {string} permanece com estoque total {string} e reservado {string}")
	public void a_movimentacao_de_estoque_nao_e_duplicada_e_o_produto_permanece_com_estoque_total_e_reservado(
			String nomeProduto, String total, String reservado) {
		assertNull(ultimaExcecao);
		var prodId = aliasProdutoPorNome.get(normalizarChave(nomeProduto));
		var disp = disponibilidadeRepositorio.buscarPorProduto(prodId);
		assertEquals(Integer.parseInt(total), disp.getQuantidadeTotal());
		assertEquals(Integer.parseInt(reservado), disp.quantidadeReservada());
		verify(pedidoEventoObserver, times(1)).notificarPagamentoAprovado(any());
	}

	@Dado("que criei o pedido pendente {string} às {string} com expiração às {string}, subtotal {string}, frete {string} e tentativa vigente {string} no método {string} no valor de {string}")
	public void que_criei_o_pedido_pendente_as_com_expiracao_as_subtotal_frete_e_tentativa_vigente_no_metodo_no_valor_de(
			String aliasPed, String horaCriacao, String horaExpiracao, String subtotal, String frete, String aliasTent,
			String metodo, String valorTentativa) {
		relogio.definir(parseHoraHoje(horaCriacao));
		var metodoEnum = MetodoPagamento.deTexto(metodo);
		configurarEstoqueProduto("Carta Retry", 5, 0, Optional.of(new BigDecimal(subtotal)), Optional.of(10));
		bancoTarifas.entrySet().removeIf(e -> e.getValue().getModalidade() == ModalidadeFrete.PAC);
		registrarTarifa("00000-000", "99999-999", 50000, ModalidadeFrete.PAC, new BigDecimal(frete), 5);

		var prodId = garantirProdutoAtivo("Carta Retry");
		var usuarioId = new UsuarioIdentificador(usuarioAtual);
		carrinhoServico.adicionarProduto(usuarioId, prodId, 1);
		var end = new EnderecoEntrega("01310-100", "Av. Paulista", "1000", Optional.empty(), "Bela Vista", "São Paulo",
				"SP");
		var pedido = compraServico.criarPedido(usuarioId, end, ModalidadeFrete.PAC, metodoEnum);
		assertEquals(parseHoraHoje(horaExpiracao), pedido.getExpiraEm());
		assertEquals(0, new BigDecimal(valorTentativa).compareTo(pedido.getValorTotal()));

		var pedId = pedido.getIdentificador().orElseThrow();
		aliasPedidos.put(aliasPed, pedId);
		aliasTentativas.put(aliasTent, pedido.getTentativaVigente().orElseThrow());
		ultimoPedido = pedido;
	}

	@Quando("a tentativa {string} é recusada às {string}")
	public void a_tentativa_e_recusada_as(String aliasTent, String hora) {
		relogio.definir(parseHoraHoje(hora));
		var tentId = aliasTentativas.get(aliasTent);
		var pedId = localizarPedidoPorTentativa(tentId);
		executarCapturando(() -> ultimoPedido = compraServico.recusarPagamento(pedId, tentId, Optional.of("Recusada")));
	}

	@Entao("a tentativa {string} fica registrada como {string}")
	public void a_tentativa_fica_registrada_como(String aliasTent, String status) {
		assertNull(ultimaExcecao);
		a_tentativa_passa_para_o_status(aliasTent, status);
	}

	@Entao("o pedido {string} permanece {string} com expiração mantida às {string} e estoque ainda reservado")
	public void o_pedido_permanece_com_expiracao_mantida_as_e_estoque_ainda_reservado(String aliasPed, String status,
			String horaExpiracao) {
		var pedId = aliasPedidos.get(aliasPed);
		var ped = bancoPedidos.get(pedId);
		assertEquals(StatusPedido.valueOf(status), ped.getStatus());
		assertEquals(parseHoraHoje(horaExpiracao), ped.getExpiraEm());
		for (var item : ped.getItens()) {
			var disp = disponibilidadeRepositorio.buscarPorProduto(item.getProduto());
			assertTrue(disp.quantidadeReservada() > 0);
		}
	}

	@Quando("eu inicio uma nova tentativa {string} às {string} escolhendo o método {string}")
	public void eu_inicio_uma_nova_tentativa_as_escolhendo_o_metodo(String aliasTent, String hora, String metodo) {
		relogio.definir(parseHoraHoje(hora));
		var pedId = ultimoPedido.getIdentificador().orElseThrow();
		executarCapturando(() -> {
			ultimoPedido = compraServico.iniciarNovaTentativa(new UsuarioIdentificador(usuarioAtual), pedId,
					MetodoPagamento.deTexto(metodo));
			aliasTentativas.put(aliasTent, ultimoPedido.getTentativaVigente().orElseThrow());
		});
	}

	@Entao("o valor autorizado da tentativa {string} é recalculado para {string}")
	public void o_valor_autorizado_da_tentativa_e_recalculado_para(String aliasTent, String valorEsperado) {
		assertNull(ultimaExcecao);
		var tentId = aliasTentativas.get(aliasTent);
		var ped = bancoPedidos.get(localizarPedidoPorTentativa(tentId));
		var tent = ped.buscarTentativa(tentId).orElseThrow();
		assertEquals(0, new BigDecimal(valorEsperado).compareTo(tent.getValor()));
	}

	@Entao("a expiração do pedido {string} continua às {string} sem reinício de prazo")
	public void a_expiracao_do_pedido_continua_as_sem_reinicio_de_prazo(String aliasPed, String horaExpiracao) {
		var ped = bancoPedidos.get(aliasPedidos.get(aliasPed));
		assertEquals(parseHoraHoje(horaExpiracao), ped.getExpiraEm());
	}

	@Dado("que o cliente {string} criou o pedido pendente {string} às {string} com expiração às {string} e {string} unidades reservadas de {string}")
	public void que_o_cliente_criou_o_pedido_pendente_as_com_expiracao_as_e_unidades_reservadas_de(String cliente,
			String aliasPed, String horaCriacao, String horaExpiracao, String qtd, String nomeProduto) {
		var anterior = this.usuarioAtual;
		this.usuarioAtual = cliente;
		relogio.definir(parseHoraHoje(horaCriacao));
		var prodId = garantirProdutoAtivo(nomeProduto);
		var usuarioId = new UsuarioIdentificador(cliente);
		carrinhoServico.adicionarProduto(usuarioId, prodId, Integer.parseInt(qtd));
		var end = new EnderecoEntrega("01310-100", "Av. Paulista", "1000", Optional.empty(), "Bela Vista", "São Paulo",
				"SP");
		var pedido = compraServico.criarPedido(usuarioId, end, ModalidadeFrete.PAC, MetodoPagamento.CARTAO);
		assertEquals(parseHoraHoje(horaExpiracao), pedido.getExpiraEm());

		var pedId = pedido.getIdentificador().orElseThrow();
		aliasPedidos.put(aliasPed, pedId);
		aliasTentativas.put("tent-1", pedido.getTentativaVigente().orElseThrow());
		ultimoPedido = pedido;
		this.usuarioAtual = anterior;
	}

	@Dado("que a tentativa {string} falhou às {string} e nenhuma nova tentativa foi aprovada até {string}")
	public void que_a_tentativa_falhou_as_e_nenhuma_nova_tentativa_foi_aprovada_ate(String aliasTent, String horaFalha,
			String horaLimite) {
		relogio.definir(parseHoraHoje(horaFalha));
		var tentId = aliasTentativas.get(aliasTent);
		var pedId = localizarPedidoPorTentativa(tentId);
		ultimoPedido = compraServico.recusarPagamento(pedId, tentId, Optional.of("Falha"));
		assertEquals(parseHoraHoje(horaLimite), ultimoPedido.getExpiraEm());
	}

	@Quando("o processamento de expiração é executado às {string}")
	public void o_processamento_de_expiracao_e_executado_as(String hora) {
		relogio.definir(parseHoraHoje(hora));
		executarCapturando(() -> compraServico.expirarPedidosPendentes());
	}

	@Entao("o pedido {string} passa para o status {string}")
	public void o_pedido_passa_para_o_status(String aliasPed, String status) {
		assertNull(ultimaExcecao);
		var ped = bancoPedidos.get(aliasPedidos.get(aliasPed));
		assertEquals(StatusPedido.valueOf(status), ped.getStatus());
	}

	@Entao("o produto {string} volta a ter estoque total {string}, reservado {string} e disponível {string}")
	public void o_produto_volta_a_ter_estoque_total_reservado_e_disponivel(String nomeProduto, String total,
			String reservado, String disponivel) {
		o_produto_passa_a_ter_estoque_total_reservado_e_disponivel(nomeProduto, total, reservado, disponivel);
	}

	@Dado("que o pedido {string} criado às {string} expirou às {string}")
	public void que_o_pedido_criado_as_expirou_as(String aliasPed, String horaCriacao, String horaExpiracao) {
		que_criei_o_pedido_pendente_as_com_expiracao_as_subtotal_frete_e_tentativa_vigente_no_metodo_no_valor_de(
				aliasPed, horaCriacao, horaExpiracao, "100.00", "20.00", "tent-1", "CARTAO", "120.00");
	}

	@Quando("eu tento iniciar uma nova tentativa de pagamento para {string} às {string}")
	public void eu_tento_iniciar_uma_nova_tentativa_de_pagamento_para_as(String aliasPed, String hora) {
		relogio.definir(parseHoraHoje(hora));
		var pedId = aliasPedidos.get(aliasPed);
		executarCapturando(() -> compraServico.iniciarNovaTentativa(new UsuarioIdentificador(usuarioAtual), pedId,
				MetodoPagamento.PIX));
	}

	@Entao("a nova tentativa é rejeitada porque o pedido {string} está expirado ou cancelado")
	public void a_nova_tentativa_e_rejeitada_porque_o_pedido_esta_expirado_ou_cancelado(String aliasPed) {
		assertInstanceOf(IllegalStateException.class, ultimaExcecao);
		assertTrue(ultimaExcecao.getMessage().toLowerCase(Locale.ROOT).contains("expirado"));
		assertNotNull(aliasPedidos.get(aliasPed));
	}

	@Dado("que o pedido pendente {string} possui a tentativa vigente {string} no método {string} e valor {string}")
	public void que_o_pedido_pendente_possui_a_tentativa_vigente_no_metodo_e_valor(String aliasPed, String aliasTent,
			String metodo, String valor) {
		var metodoEnum = MetodoPagamento.deTexto(metodo);
		var subtotal = new BigDecimal("100.00");
		var desconto = Pedido.calcularDesconto(metodoEnum, subtotal);
		var freteValor = new BigDecimal(valor).subtract(subtotal).add(desconto);

		configurarEstoqueProduto("Carta Conciliacao", 5, 0, Optional.of(subtotal), Optional.of(10));
		bancoTarifas.entrySet().removeIf(e -> e.getValue().getModalidade() == ModalidadeFrete.PAC);
		registrarTarifa("00000-000", "99999-999", 50000, ModalidadeFrete.PAC, freteValor, 5);

		var prodId = garantirProdutoAtivo("Carta Conciliacao");
		var usuarioId = new UsuarioIdentificador(usuarioAtual);
		carrinhoServico.adicionarProduto(usuarioId, prodId, 1);
		var end = new EnderecoEntrega("01310-100", "Av. Paulista", "1000", Optional.empty(), "Bela Vista", "São Paulo",
				"SP");
		var pedido = compraServico.criarPedido(usuarioId, end, ModalidadeFrete.PAC, metodoEnum);
		assertEquals(0, new BigDecimal(valor).compareTo(pedido.getValorTotal()));
		aliasPedidos.put(aliasPed, pedido.getIdentificador().orElseThrow());
		aliasTentativas.put(aliasTent, pedido.getTentativaVigente().orElseThrow());
		ultimoPedido = pedido;
	}

	@Quando("eu crio uma nova tentativa {string} no método {string} no valor de {string} dentro do prazo")
	public void eu_crio_uma_nova_tentativa_no_metodo_no_valor_de_dentro_do_prazo(String aliasTent, String metodo,
			String valor) {
		var pedId = ultimoPedido.getIdentificador().orElseThrow();
		executarCapturando(() -> {
			ultimoPedido = compraServico.iniciarNovaTentativa(new UsuarioIdentificador(usuarioAtual), pedId,
					MetodoPagamento.deTexto(metodo));
			var tentId = ultimoPedido.getTentativaVigente().orElseThrow();
			assertEquals(0, new BigDecimal(valor).compareTo(ultimoPedido.buscarTentativa(tentId).orElseThrow().getValor()));
			aliasTentativas.put(aliasTent, tentId);
		});
	}

	@Entao("a tentativa {string} é marcada como {string} e apenas {string} fica vigente")
	public void a_tentativa_e_marcada_como_e_apenas_fica_vigente(String aliasTentAnterior, String status,
			String aliasTentNova) {
		assertNull(ultimaExcecao);
		var ped = bancoPedidos.get(ultimoPedido.getIdentificador().orElseThrow());
		var tentAnterior = ped.buscarTentativa(aliasTentativas.get(aliasTentAnterior)).orElseThrow();
		assertEquals(StatusTentativaPagamento.valueOf(status), tentAnterior.getStatus());
		assertEquals(Optional.of(aliasTentativas.get(aliasTentNova)), ped.getTentativaVigente());
	}

	@Quando("chega uma confirmação tardia referente à tentativa invalidada {string}")
	public void chega_uma_confirmacao_tardia_referente_a_tentativa_invalidada(String aliasTent) {
		var tentId = aliasTentativas.get(aliasTent);
		var pedId = localizarPedidoPorTentativa(tentId);
		var tent = bancoPedidos.get(pedId).buscarTentativa(tentId).orElseThrow();
		executarCapturando(() -> ultimoPedido = compraServico.confirmarPagamento(pedId, Optional.of(tentId),
				tent.getMetodo(), tent.getValor(), Optional.of("LATE-" + aliasTent)));
	}

	@Entao("o pedido {string} não é aprovado automaticamente pela tentativa {string}")
	public void o_pedido_nao_e_aprovado_automaticamente_pela_tentativa(String aliasPed, String aliasTent) {
		assertNull(ultimaExcecao);
		var ped = bancoPedidos.get(aliasPedidos.get(aliasPed));
		assertEquals(StatusPedido.PENDENTE, ped.getStatus());
		assertNotNull(aliasTentativas.get(aliasTent));
	}

	@Entao("o recebimento é registrado para conciliação ou estorno")
	public void o_recebimento_e_registrado_para_conciliacao_ou_estorno() {
		assertNotNull(ultimoPedido);
		assertFalse(ultimoPedido.getConciliacoes().isEmpty());
	}

	@Dado("que o pedido {string} possui tentativa vigente {string} autorizada no valor de {string} e método {string}")
	public void que_o_pedido_possui_tentativa_vigente_autorizada_no_valor_de_e_metodo(String aliasPed, String aliasTent,
			String valor, String metodo) {
		que_o_pedido_pendente_possui_a_tentativa_vigente_no_metodo_e_valor(aliasPed, aliasTent, metodo, valor);
	}

	@Quando("chega uma confirmação para {string} com valor divergente de {string}")
	public void chega_uma_confirmacao_para_com_valor_divergente_de(String aliasTent, String valorDivergente) {
		var tentId = aliasTentativas.get(aliasTent);
		var pedId = localizarPedidoPorTentativa(tentId);
		var tent = bancoPedidos.get(pedId).buscarTentativa(tentId).orElseThrow();
		executarCapturando(() -> ultimoPedido = compraServico.confirmarPagamento(pedId, Optional.of(tentId),
				tent.getMetodo(), new BigDecimal(valorDivergente), Optional.of("DIV-" + aliasTent)));
	}

	@Entao("o pedido {string} não é aprovado automaticamente e o pagamento é encaminhado para conciliação")
	public void o_pedido_nao_e_aprovado_automaticamente_e_o_pagamento_e_encaminhado_para_conciliacao(String aliasPed) {
		assertNull(ultimaExcecao);
		var ped = bancoPedidos.get(aliasPedidos.get(aliasPed));
		assertEquals(StatusPedido.PENDENTE, ped.getStatus());
		assertFalse(ped.getConciliacoes().isEmpty());
		assertEquals(StatusConciliacao.PENDENTE_ANALISE, ped.getConciliacoes().get(0).getStatus());
	}

	@Dado("que o pedido {string} foi cancelado por expiração")
	public void que_o_pedido_foi_cancelado_por_expiracao(String aliasPed) {
		que_o_pedido_criado_as_expirou_as(aliasPed, "10:00", "10:30");
		relogio.definir(parseHoraHoje("10:31"));
		compraServico.expirarPedidosPendentes();
		ultimoPedido = bancoPedidos.get(aliasPedidos.get(aliasPed));
	}

	@Quando("chega uma confirmação tardia para o pedido {string}")
	public void chega_uma_confirmacao_tardia_para_o_pedido(String aliasPed) {
		var pedId = aliasPedidos.get(aliasPed);
		var ped = bancoPedidos.get(pedId);
		executarCapturando(() -> ultimoPedido = compraServico.confirmarPagamento(pedId, Optional.empty(),
				ped.getMetodoPagamentoAtual(), ped.getValorTotal(), Optional.of("LATE-" + aliasPed)));
	}

	@Entao("o pedido {string} permanece {string} sem reativação automática e o pagamento é encaminhado para conciliação ou estorno")
	public void o_pedido_permanece_sem_reativacao_automatica_e_o_pagamento_e_encaminhado_para_conciliacao_ou_estorno(
			String aliasPed, String status) {
		assertNull(ultimaExcecao);
		var ped = bancoPedidos.get(aliasPedidos.get(aliasPed));
		assertEquals(StatusPedido.valueOf(status), ped.getStatus());
		assertFalse(ped.getConciliacoes().isEmpty());
		assertEquals(StatusConciliacao.ESTORNO_REGISTRADO, ped.getConciliacoes().get(0).getStatus());
	}

	@Dado("que possuo o pedido pago {string} com envio postado e código de rastreio {string}")
	public void que_possuo_o_pedido_pago_com_envio_postado_e_codigo_de_rastreio(String aliasPed,
			String codigoRastreio) {
		var prodId = garantirProdutoAtivo("Monkey.D.Luffy NM");
		var usuarioId = new UsuarioIdentificador(usuarioAtual);
		carrinhoServico.adicionarProduto(usuarioId, prodId, 1);
		var end = new EnderecoEntrega("01310-100", "Av. Paulista", "1000", Optional.empty(), "Bela Vista", "São Paulo",
				"SP");
		var pedido = compraServico.criarPedido(usuarioId, end, ModalidadeFrete.PAC, MetodoPagamento.CARTAO);
		var pedId = pedido.getIdentificador().orElseThrow();
		compraServico.confirmarPagamento(pedId, pedido.getTentativaVigente(), MetodoPagamento.CARTAO,
				pedido.getValorTotal(), Optional.of("GW-OK"));
		compraServico.postarEnvio(pedId, codigoRastreio);
		aliasPedidos.put(aliasPed, pedId);
	}

	@Dado("que o cliente {string} possui o pedido {string}")
	public void que_o_cliente_possui_o_pedido(String outroCliente, String aliasPed) {
		var anterior = this.usuarioAtual;
		this.usuarioAtual = outroCliente;
		var prodId = garantirProdutoAtivo("Box OP-01");
		var usuarioId = new UsuarioIdentificador(outroCliente);
		carrinhoServico.adicionarProduto(usuarioId, prodId, 1);
		var end = new EnderecoEntrega("01310-100", "Rua B", "20", Optional.empty(), "Centro", "São Paulo", "SP");
		var pedido = compraServico.criarPedido(usuarioId, end, ModalidadeFrete.PAC, MetodoPagamento.CARTAO);
		aliasPedidos.put(aliasPed, pedido.getIdentificador().orElseThrow());
		this.usuarioAtual = anterior;
	}

	@Quando("eu listo o meu histórico de pedidos")
	public void eu_listo_o_meu_historico_de_pedidos() {
		executarCapturando(
				() -> ultimoHistoricoPedidos = compraServico.listarPedidosUsuario(new UsuarioIdentificador(usuarioAtual)));
	}

	@Entao("são retornados apenas os pedidos vinculados a {string}, incluindo {string} e omitindo {string}")
	public void sao_retornados_apenas_os_pedidos_vinculados_a_incluindo_e_omitindo(String cliente,
			String aliasPedIncluido, String aliasPedOmitido) {
		assertNull(ultimaExcecao);
		var idIncluido = aliasPedidos.get(aliasPedIncluido);
		var idOmitido = aliasPedidos.get(aliasPedOmitido);
		assertTrue(ultimoHistoricoPedidos.stream().allMatch(p -> p.getComprador().toString().equals(cliente)));
		assertTrue(ultimoHistoricoPedidos.stream().anyMatch(p -> p.getIdentificador().equals(Optional.of(idIncluido))));
		assertFalse(ultimoHistoricoPedidos.stream().anyMatch(p -> p.getIdentificador().equals(Optional.of(idOmitido))));
	}

	@Quando("eu consulto os detalhes e o rastreamento do pedido {string}")
	public void eu_consulto_os_detalhes_e_o_rastreamento_do_pedido(String aliasPed) {
		var pedId = aliasPedidos.get(aliasPed);
		executarCapturando(() -> ultimoPedido = compraServico
				.consultarPedidoUsuario(new UsuarioIdentificador(usuarioAtual), pedId));
	}

	@Entao("são exibidos os itens, os valores e o código de rastreio {string}")
	public void sao_exibidos_os_itens_os_valores_e_o_codigo_de_rastreio(String codigoRastreio) {
		assertNull(ultimaExcecao);
		assertNotNull(ultimoPedido);
		assertFalse(ultimoPedido.getItens().isEmpty());
		assertTrue(ultimoPedido.getValorTotal().compareTo(BigDecimal.ZERO) > 0);
		assertEquals(Optional.of(codigoRastreio), ultimoPedido.getEnvio().getCodigoRastreio());
	}

	@Quando("eu tento consultar os detalhes ou o rastreamento do pedido {string}")
	public void eu_tento_consultar_os_detalhes_ou_o_rastreamento_do_pedido(String aliasPed) {
		eu_consulto_os_detalhes_e_o_rastreamento_do_pedido(aliasPed);
	}

	@Entao("a consulta é rejeitada por falta de autorização")
	public void a_consulta_e_rejeitada_por_falta_de_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, ultimaExcecao);
	}

	private ProdutoIdentificador registrarProdutoComEstoque(String nome, Optional<String> carta,
			Optional<String> colecao, TipoProdutoLoja tipo, Optional<String> condicao, Optional<String> cor,
			Optional<String> raridade, Optional<String> tipoCarta, BigDecimal preco, int pesoGramas, int estoqueTotal,
			int estoqueReservado) {
		var chave = normalizarChave(nome);
		var id = aliasProdutoPorNome.computeIfAbsent(chave,
				k -> new ProdutoIdentificador("PRD-" + seqProduto.incrementAndGet()));
		var produto = new ProdutoLoja(Optional.of(id), carta.map(CartaIdentificador::new),
				colecao.map(ColecaoIdentificador::new), nome, tipo, condicao, cor, raridade, tipoCarta, preco,
				pesoGramas, true);
		bancoProdutos.put(id, produto);
		salvarDisponibilidade(id, estoqueTotal, estoqueReservado);
		return id;
	}

	private void configurarEstoqueProduto(String nomeProduto, int total, int reservado, Optional<BigDecimal> preco,
			Optional<Integer> pesoGramas) {
		var chave = normalizarChave(nomeProduto);
		var existenteId = aliasProdutoPorNome.get(chave);
		if (existenteId == null) {
			registrarProdutoComEstoque(nomeProduto, Optional.empty(), Optional.of("OP-01"),
					TipoProdutoLoja.CARTA_AVULSA, Optional.of("Near Mint"), Optional.of("Red"), Optional.of("SR"),
					Optional.of("Character"), preco.orElse(new BigDecimal("45.00")), pesoGramas.orElse(10), total,
					reservado);
			return;
		}
		var existente = bancoProdutos.get(existenteId);
		var atualizado = new ProdutoLoja(existente.getIdentificador(), existente.getCarta(), existente.getColecao(),
				existente.getNome(), existente.getTipoProduto(), existente.getCondicao(), existente.getCor(),
				existente.getRaridade(), existente.getTipoCarta(), preco.orElse(existente.getPrecoAtual()),
				pesoGramas.orElse(existente.getPesoGramas()), existente.isAtivo());
		bancoProdutos.put(existenteId, atualizado);
		salvarDisponibilidade(existenteId, total, reservado);
	}

	private void salvarDisponibilidade(ProdutoIdentificador produtoId, int total, int reservado) {
		var existenteOpt = bancoDisponibilidades.values().stream()
				.filter(d -> d.getProduto().equals(produtoId))
				.findFirst();
		var dispId = existenteOpt.flatMap(DisponibilidadeProduto::getIdentificador)
				.orElseGet(() -> new DisponibilidadeProdutoIdentificador("EST-" + seqDisp.incrementAndGet()));
		List<ReservaEstoque> reservas = reservado > 0
				? List.of(new ReservaEstoque(new PedidoIdentificador("PED-SEED-" + dispId), reservado,
						StatusReservaEstoque.ATIVA, relogio.instant().plusSeconds(1800)))
				: List.of();
		bancoDisponibilidades.put(dispId, new DisponibilidadeProduto(Optional.of(dispId), produtoId, total, reservas));
	}

	private ProdutoIdentificador garantirProdutoAtivo(String nomeProduto) {
		var chave = normalizarChave(nomeProduto);
		var existente = aliasProdutoPorNome.get(chave);
		if (existente != null) {
			return existente;
		}
		return registrarProdutoComEstoque(nomeProduto, Optional.empty(), Optional.of("OP-01"),
				TipoProdutoLoja.CARTA_AVULSA, Optional.of("Near Mint"), Optional.of("Red"), Optional.of("SR"),
				Optional.of("Character"), new BigDecimal("50.00"), 10, 10, 0);
	}

	private void adicionarAoCarrinhoNoSetup(String nomeProduto, int quantidade) {
		var produtoId = garantirProdutoAtivo(nomeProduto);
		var disp = disponibilidadeRepositorio.buscarPorProduto(produtoId);
		if (disp.quantidadeDisponivel() < quantidade) {
			salvarDisponibilidade(produtoId, disp.quantidadeReservada() + quantidade, disp.quantidadeReservada());
		}
		carrinhoServico.adicionarProduto(new UsuarioIdentificador(usuarioAtual), produtoId, quantidade);
	}

	private void registrarTarifa(String cepInicio, String cepFim, int pesoMaximoGramas, ModalidadeFrete modalidade,
			BigDecimal valor, int prazoDias) {
		var id = new RegraTarifaFreteIdentificador("TRF-" + seqTarifa.incrementAndGet());
		bancoTarifas.put(id, new RegraTarifaFrete(Optional.of(id), cepInicio, cepFim, pesoMaximoGramas, modalidade,
				valor, prazoDias, true));
	}

	private int calcularPesoCarrinhoUsuario(UsuarioIdentificador usuario) {
		var carrinho = carrinhoServico.consultarOuCriar(usuario);
		int peso = 0;
		for (var item : carrinho.getItens()) {
			var produto = produtoRepositorio.buscarPorIdentificador(item.getProduto());
			peso = Math.addExact(peso, Math.multiplyExact(produto.getPesoGramas(), item.getQuantidade()));
		}
		return peso;
	}

	private CartaIdentificador resolverCartaPorNome(String nome, String codigoPadrao) {
		return aliasCartaPorNome.computeIfAbsent(normalizarChave(nome), k -> new CartaIdentificador(codigoPadrao));
	}

	private PedidoIdentificador localizarPedidoPorTentativa(TentativaPagamentoIdentificador tentId) {
		return bancoPedidos.values().stream()
				.filter(p -> p.buscarTentativa(tentId).isPresent())
				.map(p -> p.getIdentificador().orElseThrow())
				.findFirst()
				.orElseThrow(() -> new AgregadoInexistenteExcecao("Pedido não encontrado para tentativa " + tentId));
	}

	private static Instant parseHoraHoje(String hhmm) {
		return DATA_BASE.atTime(LocalTime.parse(hhmm)).toInstant(ZoneOffset.UTC);
	}

	private static String normalizarChave(String valor) {
		return valor.trim().toLowerCase(Locale.ROOT);
	}

	private void executarCapturando(Runnable acao) {
		this.ultimaExcecao = null;
		try {
			acao.run();
		} catch (Throwable erro) {
			this.ultimaExcecao = erro;
		}
	}

	private static final class MutableClock extends Clock {
		private Instant agora;
		private final ZoneId zona;

		private MutableClock(Instant inicial) {
			this.agora = inicial;
			this.zona = ZoneOffset.UTC;
		}

		private void definir(Instant novoInstante) {
			this.agora = novoInstante;
		}

		@Override
		public ZoneId getZone() {
			return zona;
		}

		@Override
		public Clock withZone(ZoneId zone) {
			return new MutableClock(agora);
		}

		@Override
		public Instant instant() {
			return agora;
		}
	}
}

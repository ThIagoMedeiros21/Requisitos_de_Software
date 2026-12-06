package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.ContextoUsuarioAdm;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carteira.CarteiraVendedor;
import com.cesar.tgchub.tcghub.dominio.adm.carteira.CarteiraVendedorServico;
import com.cesar.tgchub.tcghub.dominio.adm.carteira.CodigoCarteira;
import com.cesar.tgchub.tcghub.dominio.adm.carteira.spi.ICarteiraVendedorRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoAdmRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoLojaConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoLojaSincronizacao;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.MovimentacaoEstoqueServico;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IVitrineLojaSincronizacao;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.Before;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

/**
 * Step Definitions de gestao-de-pedidos.feature (T2 — Thiago Medeiros). Os
 * serviços de domínio são reais (inclusive o {@link MovimentacaoEstoqueServico}
 * da T1, que devolve o estoque); as SPIs (repositórios, loja e registro de
 * eventos) são simuladas com Mockito sobre mapas em memória.
 */
public final class GestaoDePedidosStepDefinitions {
	private static final Instant AGORA_PADRAO = Instant.parse("2026-11-21T10:00:00Z");
	private static final ZoneId ZONA = ZoneOffset.UTC;
	private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
	private static final String ADMINISTRADOR = "admin";
	private static final String CLIENTE_PADRAO = "Nami";
	private static final String PRODUTO_PADRAO = "Zoro Líder NM";
	private static final BigDecimal FRETE_PADRAO = new BigDecimal("18.00");

	private final Map<NumeroPedido, PedidoAdm> pedidos = new LinkedHashMap<>();
	private final Map<NumeroPedido, ResumoPedidoLoja> pedidosLoja = new HashMap<>();
	private final Map<String, ClientePedido> clientes = new HashMap<>();
	private final Map<String, BigDecimal> precosPorProduto = new HashMap<>();
	private final Map<String, Integer> estoqueDesejado = new HashMap<>();
	private final Map<Sku, Produto> produtos = new HashMap<>();
	private final Map<CodigoCarteira, CarteiraVendedor> carteiras = new HashMap<>();
	private final List<EventoPedidoAdm> eventos = new ArrayList<>();
	private final List<String> chamadasLoja = new ArrayList<>();
	private final List<PedidoAdm> gravacoesNaAcao = new ArrayList<>();
	private final AtomicInteger sequencia = new AtomicInteger(500);
	private final RelogioAjustavel relogio = new RelogioAjustavel(AGORA_PADRAO);

	private PedidoAdmServico pedidoServico;
	private EncerramentoFinanceiroPedidoServico encerramentoServico;
	private MovimentacaoEstoqueServico movimentacaoServico;

	private Throwable ultimaExcecao;
	private DetalhePedidoAdm detalhe;
	private PesquisaPedidosAdm pesquisa;
	private Map<Sku, Integer> estoqueAntesDaAcao = Map.of();
	private Map<NumeroPedido, Optional<Custodia>> custodiaAntesDaAcao = Map.of();
	private int eventosAntesDaAcao;

	@Before
	public void configurarCenario() {
		ContextoUsuarioAdm.definirAdministrador(true);

		var segurancaServico = mock(ISegurancaServico.class);
		when(segurancaServico.getUsuario()).thenReturn(ADMINISTRADOR);
		when(segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name()))
				.thenAnswer(inv -> ContextoUsuarioAdm.ehAdministrador());
		when(segurancaServico.possuiAutorizacao(Autorizacao.USUARIO.name())).thenReturn(true);

		var pedidoRepositorio = simularPedidoRepositorio();
		var lojaConsulta = simularLojaConsulta();
		var lojaSincronizacao = new IPedidoLojaSincronizacao() {
			@Override
			public void postarEnvio(NumeroPedido numero, String codigoRastreio) {
				chamadasLoja.add("postarEnvio " + numero + " " + codigoRastreio);
			}

			@Override
			public void registrarTransito(NumeroPedido numero, EventoRastreio evento) {
				chamadasLoja.add("registrarTransito " + numero + " " + evento.descricao());
			}

			@Override
			public void marcarEntregue(NumeroPedido numero) {
				chamadasLoja.add("marcarEntregue " + numero);
			}

			@Override
			public void encerrar(NumeroPedido numero, TipoEncerramentoFinanceiro tipo, boolean estavaPago) {
				chamadasLoja.add("encerrar " + numero + " " + tipo);
			}
		};
		var carteiraServico = new CarteiraVendedorServico(simularCarteiraRepositorio());
		movimentacaoServico = new MovimentacaoEstoqueServico(simularProdutoRepositorio(), evento -> {
		}, new IVitrineLojaSincronizacao() {
			@Override
			public void sincronizar(Produto produto) {
			}

			@Override
			public void retirar(Sku sku) {
			}
		}, relogio);

		pedidoServico = new PedidoAdmServico(segurancaServico, pedidoRepositorio, lojaConsulta, lojaSincronizacao,
				eventos::add, carteiraServico, relogio);
		var estrategias = List.<IEncerramentoFinanceiroPedidoStrategy>of(new CancelamentoPedidoStrategy(),
				new ReembolsoPedidoStrategy(), new EstornoPedidoStrategy());
		encerramentoServico = new EncerramentoFinanceiroPedidoServico(segurancaServico, pedidoRepositorio,
				estrategias, lojaConsulta, lojaSincronizacao, eventos::add, carteiraServico, movimentacaoServico,
				relogio);
	}

	// ---------------------------------------------------------------- SPIs simuladas

	private IPedidoAdmRepositorio simularPedidoRepositorio() {
		var repositorio = mock(IPedidoAdmRepositorio.class);
		when(repositorio.existePorIdentificador(any())).thenAnswer(inv -> pedidos.containsKey(inv.getArgument(0)));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(inv -> {
			NumeroPedido numero = inv.getArgument(0);
			var pedido = pedidos.get(numero);
			if (pedido == null) {
				throw new AgregadoInexistenteExcecao(
						PedidoAdmServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(numero));
			}
			return pedido;
		});
		when(repositorio.incluir(any())).thenAnswer(inv -> {
			PedidoAdm pedido = inv.getArgument(0);
			pedidos.put(pedido.getNumero(), pedido);
			return pedido;
		});
		doAnswer(inv -> {
			PedidoAdm pedido = inv.getArgument(0);
			pedidos.put(pedido.getNumero(), pedido);
			gravacoesNaAcao.add(pedido);
			return null;
		}).when(repositorio).alterar(any());
		when(repositorio.listarCriadosEntre(any(), any())).thenAnswer(inv -> {
			Optional<Instant> inicio = inv.getArgument(0);
			Optional<Instant> fim = inv.getArgument(1);
			return pedidos.values().stream()
					.filter(p -> inicio.map(i -> !p.getCriadoEm().isBefore(i)).orElse(true))
					.filter(p -> fim.map(f -> p.getCriadoEm().isBefore(f)).orElse(true)).toList();
		});
		return repositorio;
	}

	private IPedidoLojaConsulta simularLojaConsulta() {
		var consulta = mock(IPedidoLojaConsulta.class);
		when(consulta.consultar(any())).thenAnswer(inv -> Optional.ofNullable(pedidosLoja.get(inv.getArgument(0))));
		when(consulta.clientes(any())).thenAnswer(inv -> {
			Collection<NumeroPedido> numeros = inv.getArgument(0);
			var resultado = new HashMap<NumeroPedido, ClientePedido>();
			numeros.forEach(numero -> Optional.ofNullable(pedidosLoja.get(numero))
					.ifPresent(loja -> resultado.put(numero, loja.cliente())));
			return resultado;
		});
		when(consulta.buscarPorCliente(anyString())).thenAnswer(inv -> {
			String termo = ((String) inv.getArgument(0)).toLowerCase(Locale.ROOT);
			var encontrados = new LinkedHashSet<NumeroPedido>();
			pedidosLoja.forEach((numero, loja) -> {
				if (loja.cliente().nome().toLowerCase(Locale.ROOT).contains(termo)
						|| loja.cliente().email().toLowerCase(Locale.ROOT).contains(termo)) {
					encontrados.add(numero);
				}
			});
			return encontrados;
		});
		return consulta;
	}

	private ICarteiraVendedorRepositorio simularCarteiraRepositorio() {
		var repositorio = mock(ICarteiraVendedorRepositorio.class);
		when(repositorio.existePorIdentificador(any())).thenAnswer(inv -> carteiras.containsKey(inv.getArgument(0)));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(inv -> carteiras.get(inv.getArgument(0)));
		when(repositorio.incluir(any())).thenAnswer(inv -> {
			CarteiraVendedor carteira = inv.getArgument(0);
			carteiras.put(carteira.getCodigo(), carteira);
			return carteira;
		});
		doAnswer(inv -> {
			CarteiraVendedor carteira = inv.getArgument(0);
			carteiras.put(carteira.getCodigo(), carteira);
			return null;
		}).when(repositorio).alterar(any());
		return repositorio;
	}

	private IProdutoRepositorio simularProdutoRepositorio() {
		var repositorio = mock(IProdutoRepositorio.class);
		when(repositorio.buscarPorSku(any())).thenAnswer(inv -> Optional.ofNullable(produtos.get(inv.getArgument(0))));
		doAnswer(inv -> {
			Produto produto = inv.getArgument(0);
			produtos.put(produto.getSku(), produto);
			return null;
		}).when(repositorio).alterar(any());
		return repositorio;
	}

	// ---------------------------------------------------------------- construção dos pedidos

	private static Sku sku(String nomeProduto) {
		var semAcento = Normalizer.normalize(nomeProduto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return new Sku(semAcento.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "-").replaceAll("(^-|-$)", ""));
	}

	private void cadastrarProduto(String nome, BigDecimal preco, int estoque) {
		precosPorProduto.put(nome, preco);
		var produto = Produto.cadastrar(sku(nome), nome, Optional.empty(), CategoriaProduto.CARTA_AVULSA,
				Optional.empty(), new ColecaoIdentificador("OP-01"), Optional.of(new CodigoCarta("OP01-001")),
				Optional.empty(), preco, preco, estoque, Visibilidade.ATIVO, new UsuarioIdentificador(ADMINISTRADOR),
				relogio.instant());
		produtos.put(produto.getSku(), produto);
	}

	private ClientePedido cliente(String nome) {
		return clientes.computeIfAbsent(nome,
				n -> new ClientePedido(n, n.toLowerCase(Locale.ROOT) + "@tcghub.com"));
	}

	/** Parâmetros de um pedido de cenário; os ausentes usam os valores padrão do Contexto. */
	private final class NovoPedido {
		private final String numero;
		private String cliente = CLIENTE_PADRAO;
		private int unidades = 2;
		private String produto = PRODUTO_PADRAO;
		private BigDecimal frete = FRETE_PADRAO;
		private Optional<BigDecimal> total = Optional.empty();
		private StatusPedidoAdm status = StatusPedidoAdm.PAGO;
		private Optional<Instant> criadoEm = Optional.empty();
		private Optional<Instant> pagoEm = Optional.empty();

		private NovoPedido(String numero) {
			this.numero = numero;
		}

		private PedidoAdm criar() {
			var numeroPedido = new NumeroPedido(numero);
			var preco = precosPorProduto.computeIfAbsent(produto, p -> new BigDecimal("25.00"));
			if (!produtos.containsKey(sku(produto))) {
				cadastrarProduto(produto, preco, 10);
			}
			var subtotal = preco.multiply(BigDecimal.valueOf(unidades));
			var valorTotal = total.orElse(subtotal.add(frete));
			var dadosCliente = cliente(cliente);
			pedidosLoja.put(numeroPedido, new ResumoPedidoLoja(numeroPedido, dadosCliente,
					List.of(new ResumoPedidoLoja.Item(sku(produto).toString(), produto, unidades, preco)), subtotal,
					frete, BigDecimal.ZERO, valorTotal, new ResumoPedidoLoja.Endereco("Rua das Laranjeiras", "100",
							Optional.empty(), "Centro", "Recife", "PE", "50000-000")));

			var pago = pagoEm.orElse(relogio.instant().minusSeconds(3600));
			var criacao = criadoEm.orElse(pago.minusSeconds(600));
			var pedido = PedidoAdm.criar(numeroPedido, new UsuarioIdentificador(cliente.toLowerCase(Locale.ROOT)),
					"PIX", valorTotal, criacao);
			if (status == StatusPedidoAdm.CRIADO) {
				return guardar(pedido);
			}
			if (status == StatusPedidoAdm.CANCELADO) {
				return guardar(pedido.encerrar(new CancelamentoPedidoStrategy(), Optional.empty(), Optional.empty(),
						criacao).pedido());
			}
			pedido = pedido.aprovarPagamento(pago);
			baixarEstoque(numeroPedido);
			if (status == StatusPedidoAdm.REEMBOLSADO || status == StatusPedidoAdm.ESTORNADO) {
				IEncerramentoFinanceiroPedidoStrategy estrategia = status == StatusPedidoAdm.REEMBOLSADO
						? new ReembolsoPedidoStrategy()
						: new EstornoPedidoStrategy();
				return guardar(pedido.encerrar(estrategia, Optional.of("Arrependimento do cliente"),
						Optional.empty(), pago).pedido());
			}
			if (status == StatusPedidoAdm.PAGO) {
				return guardar(pedido);
			}
			pedido = pedido.despachar(new Despacho("Correios", "BR000000000BR", LocalDate.parse("2026-11-20"),
					LocalDate.parse("2026-11-27")));
			if (status == StatusPedidoAdm.ENVIADO) {
				return guardar(pedido);
			}
			return guardar(pedido.confirmarEntrega(new ComprovanteEntrega(cliente, pago.plusSeconds(3600),
					"assinatura.png")));
		}

		/** A venda já baixou o estoque: o produto fica com o estoque informado no cenário, ou 10 − unidades. */
		private void baixarEstoque(NumeroPedido numeroPedido) {
			var depoisDaVenda = Optional.ofNullable(estoqueDesejado.get(produto));
			var atual = produtos.get(sku(produto)).getEstoque();
			cadastrarProduto(produto, precosPorProduto.get(produto), depoisDaVenda.map(e -> e + unidades).orElse(atual));
			movimentacaoServico.baixarPorVenda(numeroPedido.toString(), Map.of(sku(produto), unidades));
		}
	}

	private PedidoAdm guardar(PedidoAdm pedido) {
		pedidos.put(pedido.getNumero(), pedido);
		return pedido;
	}

	private NovoPedido pedido(String numero) {
		return new NovoPedido(numero);
	}

	private PedidoAdm pedidoAtual(String numero) {
		var pedido = pedidos.get(new NumeroPedido(numero));
		assertNotNull(pedido, "O pedido " + numero + " não existe no cenário");
		return pedido;
	}

	private PedidoAdm reconstruir(PedidoAdm p, String metodo, Optional<Despacho> despacho,
			List<EventoRastreio> rastreio) {
		return new PedidoAdm(p.getNumero(), p.getComprador(), metodo, p.getValorTotal(), p.getCriadoEm(),
				p.getStatus(), p.getStatusPagamento(), p.getPagoEm(), p.getCustodia(), despacho, rastreio,
				p.getComprovante(), p.getEncerramento());
	}

	private static Instant instante(String dataHora) {
		return LocalDateTime.parse(dataHora, DATA_HORA).atZone(ZONA).toInstant();
	}

	private static BigDecimal valor(String texto) {
		return new BigDecimal(texto).setScale(2);
	}

	private static String vazioComoNulo(String texto) {
		return texto == null || texto.isBlank() ? null : texto;
	}

	private void executar(Runnable acao) {
		estoqueAntesDaAcao = new HashMap<>();
		produtos.forEach((sku, produto) -> estoqueAntesDaAcao.put(sku, produto.getEstoque()));
		custodiaAntesDaAcao = new HashMap<>();
		pedidos.forEach((numero, pedido) -> custodiaAntesDaAcao.put(numero, pedido.getCustodia()));
		eventosAntesDaAcao = eventos.size();
		gravacoesNaAcao.clear();
		ultimaExcecao = null;
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			ultimaExcecao = excecao;
		}
	}

	private void assertRejeitadoCom(String trecho) {
		assertNotNull(ultimaExcecao, "Era esperada uma rejeição contendo: " + trecho);
		var mensagem = String.valueOf(ultimaExcecao.getMessage()).toLowerCase(Locale.ROOT);
		assertTrue(mensagem.contains(trecho.toLowerCase(Locale.ROOT)),
				() -> "Mensagem \"" + ultimaExcecao.getMessage() + "\" não contém \"" + trecho + "\"");
	}

	private void assertSemExcecao() {
		assertNull(ultimaExcecao, () -> "Exceção inesperada: " + ultimaExcecao);
	}

	// ---------------------------------------------------------------- Contexto

	@Dado("que existe o cliente {string} com e-mail {string}")
	public void que_existe_o_cliente_com_e_mail(String nome, String email) {
		clientes.put(nome, new ClientePedido(nome, email));
	}

	@Dado("que existe o produto de pedido {string} com preço {string} e estoque {string}")
	public void que_existe_o_produto_de_pedido_com_preco_e_estoque(String nome, String preco, String estoque) {
		cadastrarProduto(nome, valor(preco), Integer.parseInt(estoque));
	}

	// ---------------------------------------------------------------- RN001

	@Dado("que existe o pedido {string} do cliente {string} com {string} unidades de {string}, frete {string}, total {string} e status {string}")
	public void que_existe_o_pedido_do_cliente_com_unidades(String numero, String cliente, String unidades,
			String produto, String frete, String total, String status) {
		var novo = pedido(numero);
		novo.cliente = cliente;
		novo.unidades = Integer.parseInt(unidades);
		novo.produto = produto;
		novo.frete = valor(frete);
		novo.total = Optional.of(valor(total));
		novo.status = StatusPedidoAdm.valueOf(status);
		novo.criar();
	}

	@Dado("que o pedido {string} possui pagamento {string} com status {string} e custódia {string}")
	public void que_o_pedido_possui_pagamento(String numero, String metodo, String statusPagamento,
			String custodia) {
		var pedido = pedidoAtual(numero);
		assertEquals(StatusPagamentoAdm.valueOf(statusPagamento), pedido.getStatusPagamento());
		assertEquals(StatusCustodia.valueOf(custodia), pedido.getCustodia().orElseThrow().status());
		guardar(reconstruir(pedido, metodo, pedido.getDespacho(), pedido.getRastreio()));
	}

	@Dado("que o pedido {string} foi despachado pela transportadora {string} com código de rastreio {string} e possui {string} eventos de rastreio")
	public void que_o_pedido_foi_despachado(String numero, String transportadora, String rastreio,
			String quantidade) {
		var pedido = pedidoAtual(numero);
		var despacho = new Despacho(transportadora, rastreio, LocalDate.parse("2026-11-20"),
				LocalDate.parse("2026-11-27"));
		var eventosRastreio = new ArrayList<EventoRastreio>();
		for (int i = 1; i <= Integer.parseInt(quantidade); i++) {
			eventosRastreio.add(new EventoRastreio("Evento " + i, "Curitiba - PR",
					instante("2026-11-2" + i + " 09:00")));
		}
		guardar(reconstruir(pedido, pedido.getMetodoPagamento(), Optional.of(despacho), eventosRastreio));
	}

	@Quando("eu consulto os detalhes do pedido {string}")
	public void eu_consulto_os_detalhes_do_pedido(String numero) {
		executar(() -> detalhe = pedidoServico.detalhar(new NumeroPedido(numero)));
		assertSemExcecao();
	}

	@Entao("são exibidos o cliente {string}, os itens, os valores, o frete {string} e o endereço de entrega do pedido {string}")
	public void sao_exibidos_o_cliente_os_itens(String cliente, String frete, String numero) {
		assertEquals(numero, detalhe.pedido().getNumero().toString());
		var loja = detalhe.loja().orElseThrow();
		assertEquals(cliente, loja.cliente().nome());
		assertFalse(loja.itens().isEmpty());
		assertEquals(valor(frete), loja.frete().setScale(2));
		assertEquals(loja.total().setScale(2), detalhe.pedido().getValorTotal());
		assertFalse(loja.endereco().logradouro().isBlank());
	}

	@Entao("são exibidos a situação do pagamento {string} e a situação da custódia {string}")
	public void sao_exibidos_a_situacao_do_pagamento(String pagamento, String custodia) {
		assertEquals(StatusPagamentoAdm.valueOf(pagamento), detalhe.pedido().getStatusPagamento());
		assertEquals(StatusCustodia.valueOf(custodia), detalhe.pedido().getCustodia().orElseThrow().status());
	}

	@Entao("são exibidos a transportadora {string}, o código de rastreio {string} e o histórico com {string} eventos de rastreio")
	public void sao_exibidos_a_transportadora(String transportadora, String rastreio, String quantidade) {
		var despacho = detalhe.pedido().getDespacho().orElseThrow();
		assertEquals(transportadora, despacho.transportadora());
		assertEquals(rastreio, despacho.codigoRastreio());
		assertEquals(Integer.parseInt(quantidade), detalhe.pedido().getRastreio().size());
	}

	@Quando("eu tento consultar os detalhes do pedido {string}")
	public void eu_tento_consultar_os_detalhes_do_pedido(String numero) {
		executar(() -> detalhe = pedidoServico.detalhar(new NumeroPedido(numero)));
	}

	@Entao("a consulta do pedido é rejeitada porque não existe pedido com o número {string}")
	public void a_consulta_do_pedido_e_rejeitada(String numero) {
		assertInstanceOf(AgregadoInexistenteExcecao.class, ultimaExcecao);
		assertRejeitadoCom("não existe pedido com o número " + numero);
	}

	@Entao("o acesso ao ambiente de pedidos é rejeitado por falta de autorização")
	public void o_acesso_ao_ambiente_de_pedidos_e_rejeitado() {
		assertInstanceOf(NaoAutorizadoExcecao.class, ultimaExcecao);
	}

	// ---------------------------------------------------------------- RN002

	@Dado("que existem {string} pedidos com status {string}, {string} com status {string}, {string} com status {string} e {string} com status {string}")
	public void que_existem_pedidos_com_status(String q1, String s1, String q2, String s2, String q3, String s3,
			String q4, String s4) {
		criarVarios(q1, s1);
		criarVarios(q2, s2);
		criarVarios(q3, s3);
		criarVarios(q4, s4);
	}

	private void criarVarios(String quantidade, String status) {
		for (int i = 0; i < Integer.parseInt(quantidade); i++) {
			var novo = pedido("PED-" + sequencia.incrementAndGet());
			novo.status = StatusPedidoAdm.valueOf(status);
			novo.criar();
		}
	}

	@Quando("eu abro a aba de pedidos com status {string}")
	public void eu_abro_a_aba_de_pedidos_com_status(String status) {
		executar(() -> pesquisa = pedidoServico.pesquisar(new FiltroPedidoAdm(
				Optional.of(StatusPedidoAdm.valueOf(status)), Optional.empty(), Optional.empty(), Optional.empty())));
		assertSemExcecao();
	}

	@Entao("a listagem retorna apenas os {string} pedidos com status {string}")
	public void a_listagem_retorna_apenas_os_pedidos_com_status(String quantidade, String status) {
		assertEquals(Integer.parseInt(quantidade), pesquisa.itens().size());
		assertTrue(pesquisa.itens().stream()
				.allMatch(item -> item.pedido().getStatus() == StatusPedidoAdm.valueOf(status)));
	}

	@Entao("as abas exibem as quantidades {string} pagos, {string} enviados, {string} entregues e {string} reembolsado")
	public void as_abas_exibem_as_quantidades(String pagos, String enviados, String entregues, String reembolsados) {
		assertEquals(Long.parseLong(pagos), pesquisa.quantidade(StatusPedidoAdm.PAGO));
		assertEquals(Long.parseLong(enviados), pesquisa.quantidade(StatusPedidoAdm.ENVIADO));
		assertEquals(Long.parseLong(entregues), pesquisa.quantidade(StatusPedidoAdm.ENTREGUE));
		assertEquals(Long.parseLong(reembolsados), pesquisa.quantidade(StatusPedidoAdm.REEMBOLSADO));
	}

	@Dado("que existe o pedido {string} criado em {string} com status {string}")
	public void que_existe_o_pedido_criado_em(String numero, String data, String status) {
		var novo = pedido(numero);
		var criacao = LocalDate.parse(data).atTime(12, 0).atZone(ZONA).toInstant();
		novo.criadoEm = Optional.of(criacao);
		novo.pagoEm = Optional.of(criacao.plusSeconds(600));
		novo.status = StatusPedidoAdm.valueOf(status);
		novo.criar();
	}

	@Quando("eu filtro os pedidos com status {string} no período de {string} a {string}")
	public void eu_filtro_os_pedidos_com_status_no_periodo(String status, String inicio, String fim) {
		executar(() -> pesquisa = pedidoServico.pesquisar(new FiltroPedidoAdm(
				Optional.of(StatusPedidoAdm.valueOf(status)), Optional.of(LocalDate.parse(inicio)),
				Optional.of(LocalDate.parse(fim)), Optional.empty())));
		assertSemExcecao();
	}

	@Entao("a listagem retorna apenas o pedido {string}")
	public void a_listagem_retorna_apenas_o_pedido(String numero) {
		assertEquals(List.of(numero), pesquisa.itens().stream().map(i -> i.pedido().getNumero().toString()).toList());
	}

	@Dado("que existe o pedido {string} do cliente {string} com e-mail {string}")
	public void que_existe_o_pedido_do_cliente_com_e_mail(String numero, String cliente, String email) {
		clientes.put(cliente, new ClientePedido(cliente, email));
		var novo = pedido(numero);
		novo.cliente = cliente;
		novo.criar();
	}

	@Quando("eu busco pedidos pelo termo {string}")
	public void eu_busco_pedidos_pelo_termo(String termo) {
		executar(() -> pesquisa = pedidoServico.pesquisar(new FiltroPedidoAdm(Optional.empty(), Optional.empty(),
				Optional.empty(), Optional.of(termo))));
		assertSemExcecao();
	}

	// ---------------------------------------------------------------- RN003

	@Dado("que existe o pedido {string} com status {string}")
	public void que_existe_o_pedido_com_status(String numero, String status) {
		var novo = pedido(numero);
		novo.status = StatusPedidoAdm.valueOf(status);
		novo.criar();
	}

	@Quando("eu despacho o pedido {string} pela transportadora {string}, código de rastreio {string}, data de envio {string} e previsão de entrega {string}")
	public void eu_despacho_o_pedido(String numero, String transportadora, String rastreio, String envio,
			String previsao) {
		eu_tento_despachar_o_pedido(numero, transportadora, rastreio, envio, previsao);
		assertSemExcecao();
	}

	@Quando("eu tento despachar o pedido {string} pela transportadora {string}, código de rastreio {string}, data de envio {string} e previsão de entrega {string}")
	public void eu_tento_despachar_o_pedido(String numero, String transportadora, String rastreio, String envio,
			String previsao) {
		executar(() -> pedidoServico.despachar(new NumeroPedido(numero),
				Despacho.informar(vazioComoNulo(transportadora), vazioComoNulo(rastreio),
						Optional.ofNullable(vazioComoNulo(envio)).map(LocalDate::parse).orElse(null),
						Optional.ofNullable(vazioComoNulo(previsao)).map(LocalDate::parse).orElse(null))));
	}

	@Entao("o pedido {string} passa para o status {string}")
	public void o_pedido_passa_para_o_status(String numero, String status) {
		assertSemExcecao();
		assertEquals(StatusPedidoAdm.valueOf(status), pedidoAtual(numero).getStatus());
	}

	@Entao("o envio do pedido {string} registra a transportadora {string} e o código de rastreio {string}")
	public void o_envio_do_pedido_registra(String numero, String transportadora, String rastreio) {
		var despacho = pedidoAtual(numero).getDespacho().orElseThrow();
		assertEquals(transportadora, despacho.transportadora());
		assertEquals(rastreio, despacho.codigoRastreio());
		assertTrue(chamadasLoja.contains("postarEnvio " + numero + " " + rastreio),
				"O envio deveria ser postado na loja");
	}

	@Entao("o despacho é rejeitado porque apenas pedidos com status {string} podem ser despachados")
	public void o_despacho_e_rejeitado_porque_apenas_pedidos_com_status(String status) {
		assertRejeitadoCom("apenas pedidos com status " + status + " podem ser despachados");
	}

	@Entao("o pedido {string} permanece com o status {string}")
	public void o_pedido_permanece_com_o_status(String numero, String status) {
		assertEquals(StatusPedidoAdm.valueOf(status), pedidoAtual(numero).getStatus());
		assertTrue(gravacoesNaAcao.isEmpty(), "Nenhuma alteração deveria ter sido gravada");
	}

	@Entao("o despacho é rejeitado porque transportadora, código de rastreio, data de envio e previsão de entrega são obrigatórios")
	public void o_despacho_e_rejeitado_por_dados_obrigatorios() {
		assertRejeitadoCom("transportadora, código de rastreio, data de envio e previsão de entrega são obrigatórios");
	}

	@Quando("eu tento marcar o pedido {string} como entregue com recebedor {string}, data e hora {string} e assinatura digital {string}")
	public void eu_tento_marcar_o_pedido_como_entregue(String numero, String recebedor, String dataHora,
			String assinatura) {
		executar(() -> pedidoServico.confirmarEntrega(new NumeroPedido(numero),
				ComprovanteEntrega.informar(vazioComoNulo(recebedor),
						Optional.ofNullable(vazioComoNulo(dataHora)).map(GestaoDePedidosStepDefinitions::instante)
								.orElse(null),
						vazioComoNulo(assinatura))));
	}

	@Entao("a transição é rejeitada porque o pedido deve seguir CRIADO, PAGO, ENVIADO e ENTREGUE sem pular etapas")
	public void a_transicao_e_rejeitada_sem_pular_etapas() {
		assertRejeitadoCom("o pedido deve seguir CRIADO, PAGO, ENVIADO e ENTREGUE sem pular etapas");
	}

	@Quando("eu registro no pedido {string} o evento de rastreio {string} em {string} na cidade {string}")
	public void eu_registro_o_evento_de_rastreio(String numero, String descricao, String dataHora, String cidade) {
		executar(() -> pedidoServico.registrarRastreio(new NumeroPedido(numero),
				new EventoRastreio(descricao, cidade, instante(dataHora))));
		assertSemExcecao();
	}

	@Entao("o histórico de rastreio do pedido {string} passa a conter o evento {string}")
	public void o_historico_de_rastreio_passa_a_conter(String numero, String descricao) {
		assertTrue(pedidoAtual(numero).getRastreio().stream().anyMatch(e -> e.descricao().equals(descricao)));
	}

	// ---------------------------------------------------------------- RN004

	@Dado("que existe o pedido {string} com status {string} e custódia {string} no valor de {string}")
	public void que_existe_o_pedido_com_status_e_custodia(String numero, String status, String custodia,
			String valorCustodia) {
		var novo = pedido(numero);
		novo.status = StatusPedidoAdm.valueOf(status);
		novo.total = Optional.of(valor(valorCustodia));
		var pedido = novo.criar();
		assertEquals(StatusCustodia.valueOf(custodia), pedido.getCustodia().orElseThrow().status());
		assertEquals(valor(valorCustodia), pedido.getCustodia().orElseThrow().valor());
	}

	@Quando("eu marco o pedido {string} como entregue com recebedor {string}, data e hora {string} e assinatura digital {string}")
	public void eu_marco_o_pedido_como_entregue(String numero, String recebedor, String dataHora,
			String assinatura) {
		eu_tento_marcar_o_pedido_como_entregue(numero, recebedor, dataHora, assinatura);
		assertSemExcecao();
	}

	@Entao("o comprovante de entrega do pedido {string} registra o recebedor {string}, a data e hora {string} e a assinatura digital")
	public void o_comprovante_de_entrega_registra(String numero, String recebedor, String dataHora) {
		var comprovante = pedidoAtual(numero).getComprovante().orElseThrow();
		assertEquals(recebedor, comprovante.recebedor());
		assertEquals(instante(dataHora), comprovante.entregueEm());
		assertFalse(comprovante.assinatura().isBlank());
		assertTrue(chamadasLoja.contains("marcarEntregue " + numero), "A entrega deveria ser marcada na loja");
	}

	@Entao("a confirmação de entrega é rejeitada porque o comprovante exige recebedor, data e hora e assinatura digital")
	public void a_confirmacao_de_entrega_e_rejeitada_por_comprovante() {
		assertRejeitadoCom("o comprovante exige recebedor, data e hora e assinatura digital");
	}

	@Entao("a confirmação de entrega é rejeitada porque apenas pedidos com status {string} podem ser entregues")
	public void a_confirmacao_de_entrega_e_rejeitada_por_status(String status) {
		assertRejeitadoCom("apenas pedidos com status " + status + " podem ser entregues");
	}

	@Dado("que sou o cliente {string} autenticado sem autorização de administrador")
	public void que_sou_o_cliente_autenticado_sem_autorizacao(String cliente) {
		cliente(cliente);
		ContextoUsuarioAdm.definirAdministrador(false);
	}

	// ---------------------------------------------------------------- RN005 e RN006

	@Dado("que o produto de pedido {string} possui estoque {string}")
	public void que_o_produto_de_pedido_possui_estoque(String produto, String estoque) {
		estoqueDesejado.put(produto, Integer.parseInt(estoque));
		cadastrarProduto(produto, precosPorProduto.getOrDefault(produto, new BigDecimal("25.00")),
				Integer.parseInt(estoque));
	}

	@Dado("que existe o pedido {string} com {string} unidades de {string}, status {string} e custódia {string} no valor de {string}")
	public void que_existe_o_pedido_com_unidades_status_e_custodia(String numero, String unidades, String produto,
			String status, String custodia, String valorCustodia) {
		var novo = pedido(numero);
		novo.unidades = Integer.parseInt(unidades);
		novo.produto = produto;
		novo.status = StatusPedidoAdm.valueOf(status);
		novo.total = Optional.of(valor(valorCustodia));
		var pedido = novo.criar();
		assertEquals(StatusCustodia.valueOf(custodia), pedido.getCustodia().orElseThrow().status());
	}

	@Quando("eu reembolso o pedido {string} informando o motivo {string}")
	public void eu_reembolso_o_pedido(String numero, String motivo) {
		eu_tento_reembolsar_o_pedido(numero, motivo);
		assertSemExcecao();
	}

	@Quando("eu tento reembolsar o pedido {string} informando o motivo {string}")
	public void eu_tento_reembolsar_o_pedido(String numero, String motivo) {
		executar(() -> encerramentoServico.reembolsar(new NumeroPedido(numero), Optional.of(motivo)));
	}

	@Entao("o pagamento do pedido {string} passa para o status {string}")
	public void o_pagamento_do_pedido_passa_para_o_status(String numero, String status) {
		assertEquals(StatusPagamentoAdm.valueOf(status), pedidoAtual(numero).getStatusPagamento());
	}

	@Entao("a custódia do pedido {string} passa para {string} com {string} devolvidos ao comprador")
	public void a_custodia_passa_para_com_devolvidos(String numero, String status, String valorDevolvido) {
		var custodia = pedidoAtual(numero).getCustodia().orElseThrow();
		assertEquals(StatusCustodia.valueOf(status), custodia.status());
		assertEquals(valor(valorDevolvido), custodia.valor());
	}

	@Entao("o produto de pedido {string} volta a ter estoque {string}")
	public void o_produto_volta_a_ter_estoque(String produto, String estoque) {
		assertEquals(Integer.parseInt(estoque), produtos.get(sku(produto)).getEstoque());
	}

	@Entao("é disparado o evento de pedido {string} para o pedido {string}")
	public void e_disparado_o_evento_de_pedido(String nomeEvento, String numero) {
		assertTrue(eventos.stream().anyMatch(
				e -> e.tipo().getNome().equals(nomeEvento) && e.pedido().equals(new NumeroPedido(numero))),
				() -> "Evento " + nomeEvento + " não registrado: " + eventos);
	}

	@Quando("o meio de pagamento informa que a transação do pedido {string} foi revogada")
	public void o_meio_de_pagamento_informa_que_a_transacao_foi_revogada(String numero) {
		ContextoUsuarioAdm.definirAdministrador(false);
		executar(() -> encerramentoServico.registrarTransacaoRevogada(new NumeroPedido(numero)));
		assertSemExcecao();
	}

	@Entao("o reembolso é rejeitado porque o pedido {string} já foi reembolsado")
	public void o_reembolso_e_rejeitado_porque_ja_foi_reembolsado(String numero) {
		assertRejeitadoCom("o pedido " + numero + " já foi reembolsado");
	}

	@Entao("o estoque e a custódia do pedido {string} não são alterados novamente")
	public void o_estoque_e_a_custodia_nao_sao_alterados(String numero) {
		var estoqueAtual = new HashMap<Sku, Integer>();
		produtos.forEach((sku, produto) -> estoqueAtual.put(sku, produto.getEstoque()));
		assertEquals(estoqueAntesDaAcao, estoqueAtual);
		assertEquals(custodiaAntesDaAcao.get(new NumeroPedido(numero)), pedidoAtual(numero).getCustodia());
		assertEquals(eventosAntesDaAcao, eventos.size());
		assertTrue(gravacoesNaAcao.isEmpty());
	}

	@Quando("eu tento cancelar o pedido {string}")
	public void eu_tento_cancelar_o_pedido(String numero) {
		executar(() -> encerramentoServico.cancelar(new NumeroPedido(numero), Optional.empty()));
	}

	@Entao("o cancelamento é rejeitado porque pedido entregue só pode ser reembolsado")
	public void o_cancelamento_e_rejeitado_porque_entregue_so_reembolsa() {
		assertRejeitadoCom("pedido entregue só pode ser reembolsado");
	}

	@Entao("o valor de {string} é devolvido ao comprador do pedido {string}")
	public void o_valor_e_devolvido_ao_comprador(String valorDevolvido, String numero) {
		var custodia = pedidoAtual(numero).getCustodia().orElseThrow();
		assertEquals(StatusCustodia.DEVOLVIDA, custodia.status());
		assertEquals(valor(valorDevolvido), custodia.valor());
		assertTrue(eventos.stream().anyMatch(e -> e.tipo() == TipoEventoPedidoAdm.PEDIDO_REEMBOLSADO
				&& e.valor().compareTo(valor(valorDevolvido)) == 0));
		var carteira = carteiras.get(CodigoCarteira.PRINCIPAL);
		assertNotNull(carteira, "O valor liberado deveria sair da carteira do vendedor (RN006)");
		assertEquals(valor(valorDevolvido).negate(), carteira.getSaldo());
	}

	// ---------------------------------------------------------------- RN007

	@Dado("que existe o pedido {string} com status {string} e total {string}")
	public void que_existe_o_pedido_com_status_e_total(String numero, String status, String total) {
		var novo = pedido(numero);
		novo.status = StatusPedidoAdm.valueOf(status);
		novo.total = Optional.of(valor(total));
		novo.criar();
	}

	@Quando("o pagamento do pedido {string} é aprovado")
	public void o_pagamento_do_pedido_e_aprovado(String numero) {
		executar(() -> pedidoServico.aprovarPagamento(new NumeroPedido(numero)));
		assertSemExcecao();
	}

	@Entao("a custódia do pedido {string} passa para {string} com o valor de {string}")
	public void a_custodia_passa_para_com_o_valor(String numero, String status, String valorCustodia) {
		var custodia = pedidoAtual(numero).getCustodia().orElseThrow();
		assertEquals(StatusCustodia.valueOf(status), custodia.status());
		assertEquals(valor(valorCustodia), custodia.valor());
	}

	@Dado("que a carteira do vendedor possui saldo {string}")
	public void que_a_carteira_do_vendedor_possui_saldo(String saldo) {
		carteiras.put(CodigoCarteira.PRINCIPAL, new CarteiraVendedor(CodigoCarteira.PRINCIPAL, valor(saldo), List.of()));
	}

	@Entao("a custódia do pedido {string} passa para {string}")
	public void a_custodia_do_pedido_passa_para(String numero, String status) {
		assertEquals(StatusCustodia.valueOf(status), pedidoAtual(numero).getCustodia().orElseThrow().status());
	}

	@Entao("a carteira do vendedor passa a ter saldo {string}")
	public void a_carteira_do_vendedor_passa_a_ter_saldo(String saldo) {
		assertEquals(valor(saldo), carteiras.get(CodigoCarteira.PRINCIPAL).getSaldo());
	}

	@Quando("eu cancelo o pedido {string}")
	public void eu_cancelo_o_pedido(String numero) {
		eu_tento_cancelar_o_pedido(numero);
		assertSemExcecao();
	}

	@Entao("a alteração do pedido e da custódia é gravada na mesma transação")
	public void a_alteracao_do_pedido_e_da_custodia_e_gravada_na_mesma_transacao() {
		assertEquals(1, gravacoesNaAcao.size(), "O pedido e a custódia devem ser gravados em uma única operação");
		var gravado = gravacoesNaAcao.get(0);
		assertEquals(StatusPedidoAdm.CANCELADO, gravado.getStatus());
		assertEquals(StatusCustodia.DEVOLVIDA, gravado.getCustodia().orElseThrow().status());
	}

	// ---------------------------------------------------------------- RN008

	@Dado("que o pedido {string} foi pago em {string} e ainda não foi despachado")
	public void que_o_pedido_foi_pago_em(String numero, String dataHora) {
		var novo = pedido(numero);
		novo.pagoEm = Optional.of(instante(dataHora));
		novo.status = StatusPedidoAdm.PAGO;
		novo.criar();
	}

	@Dado("que o horário atual é {string}")
	public void que_o_horario_atual_e(String dataHora) {
		relogio.ajustar(instante(dataHora));
	}

	@Entao("o pedido {string} é exibido com prioridade {string} por prazo de despacho vencido")
	public void o_pedido_e_exibido_com_prioridade(String numero, String prioridade) {
		assertEquals(PrioridadeDespacho.valueOf(prioridade), prioridadeNaListagem(numero));
	}

	@Entao("o pedido {string} é exibido sem prioridade alta")
	public void o_pedido_e_exibido_sem_prioridade_alta(String numero) {
		assertEquals(PrioridadeDespacho.NORMAL, prioridadeNaListagem(numero));
	}

	private PrioridadeDespacho prioridadeNaListagem(String numero) {
		return pesquisa.itens().stream().filter(i -> i.pedido().getNumero().toString().equals(numero)).findFirst()
				.orElseThrow().prioridade();
	}

	/** Relógio do cenário, ajustável pelo passo "que o horário atual é". */
	private static final class RelogioAjustavel extends Clock {
		private Instant agora;

		private RelogioAjustavel(Instant agora) {
			this.agora = agora;
		}

		private void ajustar(Instant novo) {
			agora = novo;
		}

		@Override
		public ZoneId getZone() {
			return ZONA;
		}

		@Override
		public Clock withZone(ZoneId zona) {
			return this;
		}

		@Override
		public Instant instant() {
			return agora;
		}
	}
}

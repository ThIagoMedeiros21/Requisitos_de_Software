package com.cesar.tgchub.tcghub.dominio.loja.recomendacao;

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
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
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
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.spi.ICarrinhoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.CatalogoLojaServico;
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
import com.cesar.tgchub.tcghub.dominio.loja.estoque.ReservaEstoque;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.StatusReservaEstoque;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.TarifaFrete;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.ICartaPopularRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IEventoPerfilRecomendacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IPerfilConsumoCartaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IPreferenciasUsuarioRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import io.cucumber.java.Before;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class RecomendacaoDeCartasStepDefinitions {
	private static final Instant INSTANTE_BASE = LocalDate.of(2026, 12, 1).atTime(12, 0).toInstant(ZoneOffset.UTC);

	private final Map<PreferenciasUsuarioIdentificador, PreferenciasUsuario> bancoPreferencias = new LinkedHashMap<>();
	private final Map<CartaPopularIdentificador, CartaPopular> bancoCartasPopulares = new LinkedHashMap<>();
	private final Map<PerfilConsumoCartaIdentificador, PerfilConsumoCarta> bancoPerfisConsumo = new LinkedHashMap<>();
	private final Map<EventoPerfilRecomendacaoIdentificador, EventoPerfilRecomendacao> bancoEventosPerfil = new LinkedHashMap<>();
	private final Map<ProdutoIdentificador, ProdutoLoja> bancoProdutos = new LinkedHashMap<>();
	private final Map<DisponibilidadeProdutoIdentificador, DisponibilidadeProduto> bancoDisponibilidades = new LinkedHashMap<>();
	private final Map<CarrinhoIdentificador, Carrinho> bancoCarrinhos = new LinkedHashMap<>();
	private final Map<PedidoIdentificador, Pedido> bancoPedidos = new LinkedHashMap<>();

	private final Map<String, CartaIdentificador> aliasCartaPorNome = new LinkedHashMap<>();
	private final Map<String, Runnable> acoesEventos = new LinkedHashMap<>();

	private final AtomicInteger seqPreferencias = new AtomicInteger(0);
	private final AtomicInteger seqPopular = new AtomicInteger(0);
	private final AtomicInteger seqPerfil = new AtomicInteger(0);
	private final AtomicInteger seqEvento = new AtomicInteger(0);
	private final AtomicInteger seqProduto = new AtomicInteger(0);
	private final AtomicInteger seqDisp = new AtomicInteger(0);
	private final AtomicInteger seqCarrinho = new AtomicInteger(0);
	private final AtomicInteger seqCarta = new AtomicInteger(0);

	private Clock relogio;
	private ISegurancaServico segurancaServico;
	private IPreferenciasUsuarioRepositorio preferenciasRepositorio;
	private ICartaPopularRepositorio cartaPopularRepositorio;
	private IPerfilConsumoCartaRepositorio perfilConsumoRepositorio;
	private IEventoPerfilRecomendacaoRepositorio eventoRepositorio;
	private IProdutoLojaRepositorio produtoRepositorio;
	private IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio;
	private ICarrinhoRepositorio carrinhoRepositorio;
	private IPedidoRepositorio pedidoRepositorio;

	private PreferenciasUsuarioServico preferenciasUsuarioServico;
	private RecomendacaoServico recomendacaoServico;
	private RecomendacaoPerfilObserver recomendacaoPerfilObserver;
	private CarrinhoServico carrinhoServico;

	private String usuarioAtual;
	private PreferenciasUsuario ultimaPreferencia;
	private ResultadoRecomendacao ultimoResultado;
	private ProdutoIdentificador produtoIdDisputado;
	private ProdutoLoja produtoMulticolorido;
	private CartaIdentificador ultimaCartaEvento;
	private Throwable ultimaExcecao;

	@Before
	public void configurarCenario() {
		bancoPreferencias.clear();
		bancoCartasPopulares.clear();
		bancoPerfisConsumo.clear();
		bancoEventosPerfil.clear();
		bancoProdutos.clear();
		bancoDisponibilidades.clear();
		bancoCarrinhos.clear();
		bancoPedidos.clear();
		aliasCartaPorNome.clear();
		acoesEventos.clear();

		seqPreferencias.set(0);
		seqPopular.set(0);
		seqPerfil.set(0);
		seqEvento.set(0);
		seqProduto.set(0);
		seqDisp.set(0);
		seqCarrinho.set(0);
		seqCarta.set(0);

		relogio = Clock.fixed(INSTANTE_BASE, ZoneOffset.UTC);
		usuarioAtual = "cliente-1";
		ultimaPreferencia = null;
		ultimoResultado = null;
		produtoIdDisputado = null;
		produtoMulticolorido = null;
		ultimaCartaEvento = null;
		ultimaExcecao = null;

		segurancaServico = mock(ISegurancaServico.class);
		when(segurancaServico.getUsuario()).thenAnswer(inv -> usuarioAtual);
		when(segurancaServico.possuiAutorizacao(Autorizacao.USUARIO.name())).thenReturn(true);
		when(segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenReturn(false);

		configurarRepositorios();

		preferenciasUsuarioServico = new PreferenciasUsuarioServico(segurancaServico, preferenciasRepositorio, relogio);
		recomendacaoServico = new RecomendacaoServico(segurancaServico, produtoRepositorio, disponibilidadeRepositorio,
				preferenciasRepositorio, perfilConsumoRepositorio, cartaPopularRepositorio);
		recomendacaoPerfilObserver = new RecomendacaoPerfilObserver(pedidoRepositorio, produtoRepositorio,
				perfilConsumoRepositorio, eventoRepositorio, relogio);
		carrinhoServico = new CarrinhoServico(segurancaServico, carrinhoRepositorio, produtoRepositorio,
				disponibilidadeRepositorio);
	}

	private void configurarRepositorios() {
		preferenciasRepositorio = mock(IPreferenciasUsuarioRepositorio.class);
		when(preferenciasRepositorio.existePorIdentificador(any(PreferenciasUsuarioIdentificador.class)))
				.thenAnswer(inv -> bancoPreferencias.containsKey(inv.getArgument(0)));
		when(preferenciasRepositorio.buscarPorIdentificador(any(PreferenciasUsuarioIdentificador.class)))
				.thenAnswer(inv -> {
					PreferenciasUsuarioIdentificador id = inv.getArgument(0);
					var pref = bancoPreferencias.get(id);
					if (pref == null) {
						throw new AgregadoInexistenteExcecao(
								PreferenciasUsuarioServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(id));
					}
					return pref;
				});
		when(preferenciasRepositorio.existePorUsuario(any(UsuarioIdentificador.class))).thenAnswer(inv -> {
			UsuarioIdentificador u = inv.getArgument(0);
			return bancoPreferencias.values().stream().anyMatch(p -> p.getUsuario().equals(u));
		});
		when(preferenciasRepositorio.buscarPorUsuario(any(UsuarioIdentificador.class))).thenAnswer(inv -> {
			UsuarioIdentificador u = inv.getArgument(0);
			return bancoPreferencias.values().stream()
					.filter(p -> p.getUsuario().equals(u))
					.findFirst()
					.orElseThrow(() -> new AgregadoInexistenteExcecao(
							"Preferências inexistentes para o usuário " + u));
		});
		when(preferenciasRepositorio.incluir(any(PreferenciasUsuario.class))).thenAnswer(inv -> {
			PreferenciasUsuario entrada = inv.getArgument(0);
			var id = entrada.getIdentificador()
					.orElseGet(() -> new PreferenciasUsuarioIdentificador("PRE-" + seqPreferencias.incrementAndGet()));
			var salvo = new PreferenciasUsuario(Optional.of(id), entrada.getUsuario(), entrada.getColecoes(),
					entrada.getCores(), entrada.getTipos(), entrada.getRaridades(), entrada.getFaixaPreco(),
					entrada.getCriadoEm(), entrada.getAtualizadoEm());
			bancoPreferencias.put(id, salvo);
			return salvo;
		});
		doAnswer(inv -> {
			PreferenciasUsuario alt = inv.getArgument(0);
			bancoPreferencias.put(alt.getIdentificador().orElseThrow(), alt);
			return null;
		}).when(preferenciasRepositorio).alterar(any(PreferenciasUsuario.class));
		doAnswer(inv -> {
			PreferenciasUsuarioIdentificador id = inv.getArgument(0);
			bancoPreferencias.remove(id);
			return null;
		}).when(preferenciasRepositorio).excluir(any(PreferenciasUsuarioIdentificador.class));

		cartaPopularRepositorio = mock(ICartaPopularRepositorio.class);
		when(cartaPopularRepositorio.existePorIdentificador(any(CartaPopularIdentificador.class)))
				.thenAnswer(inv -> bancoCartasPopulares.containsKey(inv.getArgument(0)));
		when(cartaPopularRepositorio.buscarPorIdentificador(any(CartaPopularIdentificador.class))).thenAnswer(inv -> {
			CartaPopularIdentificador id = inv.getArgument(0);
			var cp = bancoCartasPopulares.get(id);
			if (cp == null) {
				throw new AgregadoInexistenteExcecao("Carta popular inexistente: " + id);
			}
			return cp;
		});
		when(cartaPopularRepositorio.incluir(any(CartaPopular.class))).thenAnswer(inv -> {
			CartaPopular entrada = inv.getArgument(0);
			var id = entrada.getIdentificador()
					.orElseGet(() -> new CartaPopularIdentificador("CPO-" + seqPopular.incrementAndGet()));
			var salvo = new CartaPopular(Optional.of(id), entrada.getCarta(), entrada.getPosicao(), entrada.isAtivo(),
					entrada.getAtualizadoEm());
			bancoCartasPopulares.put(id, salvo);
			return salvo;
		});
		when(cartaPopularRepositorio.listarAtivasOrdenadas()).thenAnswer(inv -> bancoCartasPopulares.values().stream()
				.filter(CartaPopular::isAtivo)
				.sorted(Comparator.comparingInt(CartaPopular::getPosicao))
				.toList());
		when(cartaPopularRepositorio.existePorCarta(any(CartaIdentificador.class))).thenAnswer(inv -> {
			CartaIdentificador carta = inv.getArgument(0);
			return bancoCartasPopulares.values().stream().anyMatch(c -> c.getCarta().equals(carta));
		});

		perfilConsumoRepositorio = mock(IPerfilConsumoCartaRepositorio.class);
		when(perfilConsumoRepositorio.existePorIdentificador(any(PerfilConsumoCartaIdentificador.class)))
				.thenAnswer(inv -> bancoPerfisConsumo.containsKey(inv.getArgument(0)));
		when(perfilConsumoRepositorio.buscarPorIdentificador(any(PerfilConsumoCartaIdentificador.class)))
				.thenAnswer(inv -> {
					PerfilConsumoCartaIdentificador id = inv.getArgument(0);
					var p = bancoPerfisConsumo.get(id);
					if (p == null) {
						throw new AgregadoInexistenteExcecao("Perfil de consumo inexistente: " + id);
					}
					return p;
				});
		when(perfilConsumoRepositorio.incluir(any(PerfilConsumoCarta.class))).thenAnswer(inv -> {
			PerfilConsumoCarta entrada = inv.getArgument(0);
			var id = entrada.getIdentificador()
					.orElseGet(() -> new PerfilConsumoCartaIdentificador("PCC-" + seqPerfil.incrementAndGet()));
			var salvo = new PerfilConsumoCarta(Optional.of(id), entrada.getUsuario(), entrada.getPedido(),
					entrada.getCarta(), entrada.getColecao(), entrada.getCor(), entrada.getTipoCarta(),
					entrada.getRaridade(), entrada.getPrecoUnitario(), entrada.getQuantidadeLiquida(),
					entrada.getAtualizadoEm());
			bancoPerfisConsumo.put(id, salvo);
			return salvo;
		});
		doAnswer(inv -> {
			PerfilConsumoCarta alt = inv.getArgument(0);
			bancoPerfisConsumo.put(alt.getIdentificador().orElseThrow(), alt);
			return null;
		}).when(perfilConsumoRepositorio).alterar(any(PerfilConsumoCarta.class));
		when(perfilConsumoRepositorio.listarPorUsuario(any(UsuarioIdentificador.class))).thenAnswer(inv -> {
			UsuarioIdentificador u = inv.getArgument(0);
			return bancoPerfisConsumo.values().stream().filter(p -> p.getUsuario().equals(u)).toList();
		});
		when(perfilConsumoRepositorio.existePorChave(any(UsuarioIdentificador.class), any(PedidoIdentificador.class),
				any(CartaIdentificador.class))).thenAnswer(inv -> {
					UsuarioIdentificador u = inv.getArgument(0);
					PedidoIdentificador ped = inv.getArgument(1);
					CartaIdentificador c = inv.getArgument(2);
					return bancoPerfisConsumo.values().stream()
							.anyMatch(p -> p.getUsuario().equals(u) && p.getPedido().equals(ped)
									&& p.getCarta().equals(c));
				});
		when(perfilConsumoRepositorio.buscarPorChave(any(UsuarioIdentificador.class), any(PedidoIdentificador.class),
				any(CartaIdentificador.class))).thenAnswer(inv -> {
					UsuarioIdentificador u = inv.getArgument(0);
					PedidoIdentificador ped = inv.getArgument(1);
					CartaIdentificador c = inv.getArgument(2);
					return bancoPerfisConsumo.values().stream()
							.filter(p -> p.getUsuario().equals(u) && p.getPedido().equals(ped)
									&& p.getCarta().equals(c))
							.findFirst()
							.orElseThrow(() -> new AgregadoInexistenteExcecao(
									"Perfil de consumo inexistente para chave"));
				});

		eventoRepositorio = mock(IEventoPerfilRecomendacaoRepositorio.class);
		when(eventoRepositorio.incluir(any(EventoPerfilRecomendacao.class))).thenAnswer(inv -> {
			EventoPerfilRecomendacao entrada = inv.getArgument(0);
			var id = entrada.getIdentificador()
					.orElseGet(() -> new EventoPerfilRecomendacaoIdentificador("EPR-" + seqEvento.incrementAndGet()));
			var salvo = new EventoPerfilRecomendacao(Optional.of(id), entrada.getEventoId(), entrada.getTipoEvento(),
					entrada.getUsuario(), entrada.getPedido(), entrada.getCarta(), entrada.getQuantidade(),
					entrada.getProcessadoEm());
			bancoEventosPerfil.put(id, salvo);
			return salvo;
		});
		when(eventoRepositorio.existePorEventoId(anyString())).thenAnswer(inv -> {
			String eventoId = inv.getArgument(0);
			return bancoEventosPerfil.values().stream().anyMatch(e -> e.getEventoId().equals(eventoId));
		});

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
		when(produtoRepositorio.listarTodosAtivos())
				.thenAnswer(inv -> bancoProdutos.values().stream().filter(ProdutoLoja::isAtivo).toList());
		when(produtoRepositorio.listarPorCarta(any(CartaIdentificador.class))).thenAnswer(inv -> {
			CartaIdentificador carta = inv.getArgument(0);
			return bancoProdutos.values().stream()
					.filter(p -> p.isAtivo() && p.getCarta().map(c -> c.equals(carta)).orElse(false))
					.toList();
		});

		disponibilidadeRepositorio = mock(IDisponibilidadeProdutoRepositorio.class);
		when(disponibilidadeRepositorio.existePorProduto(any(ProdutoIdentificador.class))).thenAnswer(inv -> {
			ProdutoIdentificador prod = inv.getArgument(0);
			return bancoDisponibilidades.values().stream().anyMatch(d -> d.getProduto().equals(prod));
		});
		when(disponibilidadeRepositorio.buscarPorProduto(any(ProdutoIdentificador.class))).thenAnswer(inv -> {
			ProdutoIdentificador prod = inv.getArgument(0);
			return bancoDisponibilidades.values().stream()
					.filter(d -> d.getProduto().equals(prod))
					.findFirst()
					.orElseThrow(() -> new AgregadoInexistenteExcecao("Disponibilidade inexistente para " + prod));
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

		pedidoRepositorio = mock(IPedidoRepositorio.class);
		when(pedidoRepositorio.existePorIdentificador(any(PedidoIdentificador.class)))
				.thenAnswer(inv -> bancoPedidos.containsKey(inv.getArgument(0)));
		when(pedidoRepositorio.buscarPorIdentificador(any(PedidoIdentificador.class))).thenAnswer(inv -> {
			PedidoIdentificador id = inv.getArgument(0);
			var p = bancoPedidos.get(id);
			if (p == null) {
				throw new AgregadoInexistenteExcecao("Pedido inexistente: " + id);
			}
			return p;
		});
	}

	@Dado("que existem coleções, cores, tipos de carta e raridades catalogados no sistema")
	public void que_existem_colecoes_cores_tipos_de_carta_e_raridades_catalogados_no_sistema() {
		assertNotNull(preferenciasUsuarioServico);
		assertNotNull(recomendacaoServico);
	}

	@Dado("que sou o cliente {string} autenticado sem preferências cadastradas")
	public void que_sou_o_cliente_autenticado_sem_preferencias_cadastradas(String cliente) {
		this.usuarioAtual = cliente;
		limparPreferencias(usuarioAtualId());
	}

	@Quando("eu cadastro preferências com coleções {string} e {string}, cores {string} e {string}, tipos {string} e {string}, raridades {string} e {string} e faixa de preço de {string} a {string}")
	public void eu_cadastro_preferencias_com_colecoes_e_cores_e_tipos_e_raridades_e_e_faixa_de_preco_de_a(
			String col1, String col2, String cor1, String cor2, String tipo1, String tipo2, String rar1, String rar2,
			String precoMin, String precoMax) {
		executarCapturando(() -> ultimaPreferencia = preferenciasUsuarioServico.salvar(usuarioAtualId(),
				List.of(new ColecaoIdentificador(col1), new ColecaoIdentificador(col2)),
				List.of(new CorId(cor1), new CorId(cor2)),
				List.of(new TipoCartaId(tipo1), new TipoCartaId(tipo2)),
				List.of(new RaridadeId(rar1), new RaridadeId(rar2)),
				Optional.of(new FaixaPreco(new BigDecimal(precoMin), new BigDecimal(precoMax)))));
	}

	@Entao("as preferências de {string} são salvas e retornadas na consulta")
	public void as_preferencias_de_sao_salvas_e_retornadas_na_consulta(String cliente) {
		assertNull(ultimaExcecao);
		var uid = new UsuarioIdentificador(cliente);
		assertTrue(preferenciasRepositorio.existePorUsuario(uid));
		var consultada = preferenciasUsuarioServico.consultarOuInstanciar(uid);
		assertTrue(consultada.getIdentificador().isPresent());
		assertTrue(consultada.possuiCriterios());
		assertEquals(ultimaPreferencia, consultada);
	}

	@Quando("eu altero minhas preferências removendo a coleção {string}, alterando a faixa de preço para {string} a {string}")
	public void eu_altero_minhas_preferencias_removendo_a_colecao_alterando_a_faixa_de_preco_para_a(
			String colecaoRemover, String precoMin, String precoMax) {
		executarCapturando(() -> {
			var atual = preferenciasUsuarioServico.consultarOuInstanciar(usuarioAtualId());
			var colecoesRestantes = atual.getColecoes().stream()
					.filter(c -> !c.equals(new ColecaoIdentificador(colecaoRemover)))
					.toList();
			ultimaPreferencia = preferenciasUsuarioServico.salvar(usuarioAtualId(), colecoesRestantes,
					atual.getCores(), atual.getTipos(), atual.getRaridades(),
					Optional.of(new FaixaPreco(new BigDecimal(precoMin), new BigDecimal(precoMax))));
		});
	}

	@Entao("as preferências de {string} passam a refletir apenas a coleção {string} e faixa de {string} a {string}")
	public void as_preferencias_de_passam_a_refletir_apenas_a_colecao_e_faixa_de_a(String cliente,
			String colecaoEsperada, String precoMin, String precoMax) {
		assertNull(ultimaExcecao);
		var consultada = preferenciasUsuarioServico.consultarOuInstanciar(new UsuarioIdentificador(cliente));
		assertEquals(List.of(new ColecaoIdentificador(colecaoEsperada)), consultada.getColecoes());
		assertEquals(Optional.of(new FaixaPreco(new BigDecimal(precoMin), new BigDecimal(precoMax))),
				consultada.getFaixaPreco());
	}

	@Quando("eu removo todas as minhas preferências personalizadas")
	public void eu_removo_todas_as_minhas_preferencias_personalizadas() {
		executarCapturando(() -> preferenciasUsuarioServico.remover(usuarioAtualId()));
	}

	@Entao("o cliente {string} deixa de possuir preferências cadastradas")
	public void o_cliente_deixa_de_possuir_preferencias_cadastradas(String cliente) {
		assertNull(ultimaExcecao);
		var uid = new UsuarioIdentificador(cliente);
		assertFalse(preferenciasRepositorio.existePorUsuario(uid));
		assertFalse(preferenciasUsuarioServico.consultarOuInstanciar(uid).possuiCriterios());
	}

	@Quando("eu tento cadastrar uma faixa de preço com mínimo {string} e máximo {string}")
	public void eu_tento_cadastrar_uma_faixa_de_preco_com_minimo_e_maximo(String precoMin, String precoMax) {
		executarCapturando(() -> preferenciasUsuarioServico.salvar(usuarioAtualId(), List.of(), List.of(), List.of(),
				List.of(), FaixaPreco.deOpcionais(new BigDecimal(precoMin), new BigDecimal(precoMax))));
	}

	@Entao("o cadastro da preferência é rejeitado por faixa de preço inválida")
	public void o_cadastro_da_preferencia_e_rejeitado_por_faixa_de_preco_invalida() {
		assertInstanceOf(IllegalArgumentException.class, ultimaExcecao);
	}

	@Dado("que sou o cliente {string} autenticado sem histórico de compras pagas e sem preferências cadastradas")
	public void que_sou_o_cliente_autenticado_sem_historico_de_compras_pagas_e_sem_preferencias_cadastradas(
			String cliente) {
		this.usuarioAtual = cliente;
		limparHistorico(usuarioAtualId());
		limparPreferencias(usuarioAtualId());
	}

	@Dado("que a lista manual de cartas populares tem na posição {int} a carta {string} com variante ativa e estoque {string}")
	public void que_a_lista_manual_de_cartas_populares_tem_na_posicao_a_carta_com_variante_ativa_e_estoque(
			Integer posicao, String cartaNome, String estoque) {
		registrarCartaPopularComVariante(posicao, cartaNome, Integer.parseInt(estoque));
	}

	@Dado("na posição {int} a carta {string} sem estoque disponível")
	public void na_posicao_a_carta_sem_estoque_disponivel(Integer posicao, String cartaNome) {
		var cartaId = resolverCartaPorNome(cartaNome);
		registrarCartaPopular(cartaId, posicao, true);
		registrarVarianteProduto(cartaNome, cartaId, Optional.of(new ColecaoIdentificador("OP-01")), "Near Mint",
				Optional.of("Azul"), Optional.of("Character"), Optional.of("R"), new BigDecimal("20.00"), true, 0, 0);
	}

	@Dado("na posição {int} a carta {string} com variante ativa e estoque {string}")
	public void na_posicao_a_carta_com_variante_ativa_e_estoque(Integer posicao, String cartaNome, String estoque) {
		registrarCartaPopularComVariante(posicao, cartaNome, Integer.parseInt(estoque));
	}

	@Quando("eu solicito minhas recomendações de cartas")
	public void eu_solicito_minhas_recomendacoes_de_cartas() {
		executarCapturando(() -> ultimoResultado = recomendacaoServico.recomendar(usuarioAtualId()));
	}

	@Entao("são recomendadas em ordem apenas {string} e {string}")
	public void sao_recomendadas_em_ordem_apenas_e(String carta1, String carta2) {
		assertNull(ultimaExcecao);
		assertNotNull(ultimoResultado);
		assertEquals(RecomendacaoServico.FONTE_POPULARES, ultimoResultado.getFonte());
		assertEquals(2, ultimoResultado.getItens().size());
		assertEquals(resolverCartaPorNome(carta1), ultimoResultado.getItens().get(0).getCarta());
		assertEquals(resolverCartaPorNome(carta2), ultimoResultado.getItens().get(1).getCarta());
		assertNull(ultimoResultado.getItens().get(0).getPontuacao());
		assertNull(ultimoResultado.getItens().get(1).getPontuacao());
	}

	@Entao("a carta indisponível {string} não é exibida nas recomendações")
	public void a_carta_indisponivel_nao_e_exibida_nas_recomendacoes(String cartaNome) {
		var cartaId = resolverCartaPorNome(cartaNome);
		assertTrue(ultimoResultado.getItens().stream().noneMatch(i -> i.getCarta().equals(cartaId)));
	}

	@Dado("que meu histórico de pedidos pagos tem preferência predominante por coleção {string}, cor {string}, tipo {string}, raridade {string} e faixa de {string} a {string}")
	public void que_meu_historico_de_pedidos_pagos_tem_preferencia_predominante_por_colecao_cor_tipo_raridade_e_faixa_de_a(
			String colecao, String cor, String tipo, String raridade, String precoMin, String precoMax) {
		registrarPerfilConsumo("PED-HIST-1", resolverCartaPorNome("HIST-MIN"), colecao, cor, tipo, raridade,
				new BigDecimal(precoMin), 1);
		registrarPerfilConsumo("PED-HIST-2", resolverCartaPorNome("HIST-MAX"), colecao, cor, tipo, raridade,
				new BigDecimal(precoMax), 1);
	}

	@Dado("que minhas preferências explícitas informam apenas coleção {string} e cor {string}")
	public void que_minhas_preferencias_explicitas_informam_apenas_colecao_e_cor(String colecao, String cor) {
		preferenciasUsuarioServico.salvar(usuarioAtualId(), List.of(new ColecaoIdentificador(colecao)),
				List.of(new CorId(cor)), List.of(), List.of(), Optional.empty());
	}

	@Dado("que a carta candidata {string} possui coleção {string}, cor {string}, tipo {string}, raridade {string}, variante ativa por {string} com estoque {string}")
	public void que_a_carta_candidata_possui_colecao_cor_tipo_raridade_variante_ativa_por_com_estoque(String cartaNome,
			String colecao, String cor, String tipo, String raridade, String preco, String estoque) {
		var cartaId = resolverCartaPorNome(cartaNome);
		registrarVarianteProduto(cartaNome, cartaId, Optional.of(new ColecaoIdentificador(colecao)), "Near Mint",
				Optional.of(cor), Optional.of(tipo), Optional.of(raridade), new BigDecimal(preco), true,
				Integer.parseInt(estoque), 0);
	}

	@Entao("a pontuação considera {int} por cento do histórico e {int} por cento das preferências usando os pesos {int} de coleção, {int} de cor, {int} de tipo, {int} de raridade e {int} de preço")
	public void a_pontuacao_considera_por_cento_do_historico_e_por_cento_das_preferencias_usando_os_pesos_de_colecao_de_cor_de_tipo_de_raridade_e_de_preco(
			Integer pesoHistPct, Integer pesoPrefPct, Integer pesoColPct, Integer pesoCorPct, Integer pesoTipoPct,
			Integer pesoRarPct, Integer pesoPrecoPct) {
		assertNull(ultimaExcecao);
		assertNotNull(ultimoResultado);
		assertEquals(RecomendacaoServico.FONTE_COMBINADO, ultimoResultado.getFonte());
		assertEquals(0, RecomendacaoServico.PESO_HISTORICO.multiply(BigDecimal.valueOf(100))
				.compareTo(BigDecimal.valueOf(pesoHistPct)));
		assertEquals(0, RecomendacaoServico.PESO_PREFERENCIAS.multiply(BigDecimal.valueOf(100))
				.compareTo(BigDecimal.valueOf(pesoPrefPct)));
		assertEquals(0, RecomendacaoServico.PESO_COLECAO.multiply(BigDecimal.valueOf(100))
				.compareTo(BigDecimal.valueOf(pesoColPct)));
		assertEquals(0, RecomendacaoServico.PESO_COR.multiply(BigDecimal.valueOf(100))
				.compareTo(BigDecimal.valueOf(pesoCorPct)));
		assertEquals(0, RecomendacaoServico.PESO_TIPO.multiply(BigDecimal.valueOf(100))
				.compareTo(BigDecimal.valueOf(pesoTipoPct)));
		assertEquals(0, RecomendacaoServico.PESO_RARIDADE.multiply(BigDecimal.valueOf(100))
				.compareTo(BigDecimal.valueOf(pesoRarPct)));
		assertEquals(0, RecomendacaoServico.PESO_PRECO.multiply(BigDecimal.valueOf(100))
				.compareTo(BigDecimal.valueOf(pesoPrecoPct)));

		var recA = buscarRecomendacaoPorCarta("Carta A");
		assertNotNull(recA.getPontuacaoHistorico());
		assertNotNull(recA.getPontuacaoPreferencias());
		assertNotNull(recA.getPontuacao());
		assertEquals(0, new BigDecimal("0.78").compareTo(recA.getPontuacao()));
	}

	@Entao("os atributos não informados nas preferências não reduzem a nota de preferências da {string}")
	public void os_atributos_nao_informados_nas_preferencias_nao_reduzem_a_nota_de_preferencias_da(String cartaNome) {
		var rec = buscarRecomendacaoPorCarta(cartaNome);
		assertNotNull(rec.getPontuacaoPreferencias());
		assertEquals(0, BigDecimal.ONE.compareTo(rec.getPontuacaoPreferencias()));
	}

	@Entao("{string} é ranqueada acima de {string}")
	public void e_ranqueada_acima_de(String carta1, String carta2) {
		int idx1 = indiceRecomendacao(carta1);
		int idx2 = indiceRecomendacao(carta2);
		assertTrue(idx1 >= 0 && idx2 >= 0 && idx1 < idx2);
		var score1 = buscarRecomendacaoPorCarta(carta1).getPontuacao();
		var score2 = buscarRecomendacaoPorCarta(carta2).getPontuacao();
		assertNotNull(score1);
		assertNotNull(score2);
		assertTrue(score1.compareTo(score2) > 0);
	}

	@Dado("que sou o cliente {string} autenticado sem histórico de compras pagas")
	public void que_sou_o_cliente_autenticado_sem_historico_de_compras_pagas(String cliente) {
		this.usuarioAtual = cliente;
		limparHistorico(usuarioAtualId());
	}

	@Dado("que cadastrei preferências para coleção {string}, cor {string}, tipo {string}, raridade {string} e faixa de preço de {string} a {string}")
	public void que_cadastrei_preferencias_para_colecao_cor_tipo_raridade_e_faixa_de_preco_de_a(String colecao,
			String cor, String tipo, String raridade, String precoMin, String precoMax) {
		preferenciasUsuarioServico.salvar(usuarioAtualId(), List.of(new ColecaoIdentificador(colecao)),
				List.of(new CorId(cor)), List.of(new TipoCartaId(tipo)), List.of(new RaridadeId(raridade)),
				Optional.of(new FaixaPreco(new BigDecimal(precoMin), new BigDecimal(precoMax))));
	}

	@Dado("que a carta {string} atende a todos os cinco critérios e possui variante ativa com estoque {string}")
	public void que_a_carta_atende_a_todos_os_cinco_criterios_e_possui_variante_ativa_com_estoque(String cartaNome,
			String estoque) {
		var prefs = preferenciasUsuarioServico.consultarOuInstanciar(usuarioAtualId());
		var colecao = prefs.getColecoes().get(0);
		var cor = prefs.getCores().get(0).toString();
		var tipo = prefs.getTipos().get(0).toString();
		var raridade = prefs.getRaridades().get(0).toString();
		var faixa = prefs.getFaixaPreco().orElseThrow();
		var precoMedio = faixa.getMinimo().add(faixa.getMaximo()).divide(BigDecimal.valueOf(2), 2,
				RoundingMode.HALF_UP);

		var cartaId = resolverCartaPorNome(cartaNome);
		registrarVarianteProduto(cartaNome, cartaId, Optional.of(colecao), "Near Mint", Optional.of(cor),
				Optional.of(tipo), Optional.of(raridade), precoMedio, true, Integer.parseInt(estoque), 0);
	}

	@Entao("as preferências explícitas recebem {int} por cento do peso e {string} atinge pontuação máxima de compatibilidade")
	public void as_preferencias_explicitas_recebem_por_cento_do_peso_e_atinge_pontuacao_maxima_de_compatibilidade(
			Integer pesoPct, String cartaNome) {
		assertNull(ultimaExcecao);
		assertEquals(100, pesoPct);
		assertEquals(RecomendacaoServico.FONTE_PREFERENCIAS, ultimoResultado.getFonte());
		var rec = buscarRecomendacaoPorCarta(cartaNome);
		assertNull(rec.getPontuacaoHistorico());
		assertNotNull(rec.getPontuacaoPreferencias());
		assertNotNull(rec.getPontuacao());
		assertEquals(0, BigDecimal.ONE.compareTo(rec.getPontuacaoPreferencias()));
		assertEquals(0, BigDecimal.ONE.compareTo(rec.getPontuacao()));
	}

	@Dado("que sou o cliente {string} autenticado com preferências compatíveis com {string} e {string}")
	public void que_sou_o_cliente_autenticado_com_preferencias_compativeis_com_e(String cliente, String carta1,
			String carta2) {
		this.usuarioAtual = cliente;
		preferenciasUsuarioServico.salvar(usuarioAtualId(), List.of(new ColecaoIdentificador("OP-01")),
				List.of(new CorId("Vermelho")), List.of(new TipoCartaId("Character")),
				List.of(new RaridadeId("SR")),
				Optional.of(new FaixaPreco(new BigDecimal("10.00"), new BigDecimal("100.00"))));
	}

	@Dado("que {string} possui variante {string} ativa com estoque {string} por {string} e variante {string} ativa com estoque {string} por {string}")
	public void que_possui_variante_ativa_com_estoque_por_e_variante_ativa_com_estoque_por(String cartaNome,
			String cond1, String est1, String preco1, String cond2, String est2, String preco2) {
		var cartaId = resolverCartaPorNome(cartaNome);
		registrarVarianteProduto(cartaNome + " (" + cond1 + ")", cartaId, Optional.of(new ColecaoIdentificador("OP-01")),
				cond1, Optional.of("Vermelho"), Optional.of("Character"), Optional.of("SR"), new BigDecimal(preco1),
				true, Integer.parseInt(est1), 0);
		registrarVarianteProduto(cartaNome + " (" + cond2 + ")", cartaId, Optional.of(new ColecaoIdentificador("OP-01")),
				cond2, Optional.of("Vermelho"), Optional.of("Character"), Optional.of("SR"), new BigDecimal(preco2),
				true, Integer.parseInt(est2), 0);
	}

	@Dado("que {string} possui variante ativa com estoque total {string} e estoque reservado {string}")
	public void que_possui_variante_ativa_com_estoque_total_e_estoque_reservado(String cartaNome, String total,
			String reservado) {
		var cartaId = resolverCartaPorNome(cartaNome);
		registrarVarianteProduto(cartaNome, cartaId, Optional.of(new ColecaoIdentificador("OP-01")), "Near Mint",
				Optional.of("Vermelho"), Optional.of("Character"), Optional.of("SR"), new BigDecimal("40.00"), true,
				Integer.parseInt(total), Integer.parseInt(reservado));
	}

	@Dado("que {string} possui variante inativa com estoque disponível {string}")
	public void que_possui_variante_inativa_com_estoque_disponivel(String cartaNome, String estoque) {
		var cartaId = resolverCartaPorNome(cartaNome);
		registrarVarianteProduto(cartaNome, cartaId, Optional.of(new ColecaoIdentificador("OP-01")), "Near Mint",
				Optional.of("Vermelho"), Optional.of("Character"), Optional.of("SR"), new BigDecimal("40.00"), false,
				Integer.parseInt(estoque), 0);
	}

	@Entao("a carta {string} aparece uma única vez na lista de recomendações")
	public void a_carta_aparece_uma_unica_vez_na_lista_de_recomendacoes(String cartaNome) {
		assertNull(ultimaExcecao);
		var cartaId = resolverCartaPorNome(cartaNome);
		long ocorrencias = ultimoResultado.getItens().stream().filter(i -> i.getCarta().equals(cartaId)).count();
		assertEquals(1, ocorrencias);
	}

	@Entao("as cartas {string} e {string} não aparecem nas recomendações")
	public void as_cartas_e_nao_aparecem_nas_recomendacoes(String carta1, String carta2) {
		var id1 = resolverCartaPorNome(carta1);
		var id2 = resolverCartaPorNome(carta2);
		assertTrue(ultimoResultado.getItens().stream()
				.noneMatch(i -> i.getCarta().equals(id1) || i.getCarta().equals(id2)));
	}

	@Dado("que a carta recomendada {string} foi exibida com estoque disponível {string}")
	public void que_a_carta_recomendada_foi_exibida_com_estoque_disponivel(String cartaNome, String estoque) {
		var cartaId = resolverCartaPorNome(cartaNome);
		registrarCartaPopular(cartaId, 1, true);
		var produto = registrarVarianteProduto(cartaNome, cartaId, Optional.of(new ColecaoIdentificador("OP-01")),
				"Near Mint", Optional.of("Vermelho"), Optional.of("Character"), Optional.of("SR"),
				new BigDecimal("45.00"), true, Integer.parseInt(estoque), 0);
		ultimoResultado = recomendacaoServico.recomendar(usuarioAtualId());
		produtoIdDisputado = buscarRecomendacaoPorCarta(cartaNome).getProduto();
		assertEquals(produto.getIdentificador().orElseThrow(), produtoIdDisputado);
	}

	@Dado("que outro cliente comprou a última unidade de {string} antes da minha ação")
	public void que_outro_cliente_comprou_a_ultima_unidade_de_antes_da_minha_acao(String cartaNome) {
		var atual = disponibilidadeRepositorio.buscarPorProduto(produtoIdDisputado);
		disponibilidadeRepositorio.alterar(
				new DisponibilidadeProduto(atual.getIdentificador(), produtoIdDisputado, 0, List.of()));
	}

	@Quando("eu tento adicionar {string} ao carrinho a partir das recomendações")
	public void eu_tento_adicionar_ao_carrinho_a_partir_das_recomendacoes(String cartaNome) {
		executarCapturando(() -> carrinhoServico.adicionarProduto(usuarioAtualId(), produtoIdDisputado, 1));
	}

	@Entao("a operação é rejeitada por insuficiência de estoque disponível na revalidação")
	public void a_operacao_e_rejeitada_por_insuficiencia_de_estoque_disponivel_na_revalidacao() {
		assertInstanceOf(IllegalArgumentException.class, ultimaExcecao);
		assertEquals(DisponibilidadeProduto.ESTOQUE_INSUFICIENTE_MENSAGEM, ultimaExcecao.getMessage());
	}

	@Dado("que sou o cliente {string} autenticado com preferência pelas cores {string} e {string}")
	public void que_sou_o_cliente_autenticado_com_preferencia_pelas_cores_e(String cliente, String cor1, String cor2) {
		this.usuarioAtual = cliente;
		preferenciasUsuarioServico.salvar(usuarioAtualId(), List.of(), List.of(new CorId(cor1), new CorId(cor2)),
				List.of(), List.of(), Optional.empty());
	}

	@Dado("que a carta {string} possui as cores {string} e {string} e variante ativa com estoque {string}")
	public void que_a_carta_possui_as_cores_e_e_variante_ativa_com_estoque(String cartaNome, String cor1, String cor2,
			String estoque) {
		var cartaId = resolverCartaPorNome(cartaNome);
		produtoMulticolorido = registrarVarianteProduto(cartaNome, cartaId,
				Optional.of(new ColecaoIdentificador("OP-01")), "Near Mint", Optional.of(cor1 + "/" + cor2),
				Optional.of("Leader"), Optional.of("L"), new BigDecimal("50.00"), true, Integer.parseInt(estoque), 0);
	}

	@Entao("o critério de cor para {string} contribui no máximo com os {int} por cento definidos para o atributo cor")
	public void o_criterio_de_cor_para_contribui_no_maximo_com_os_por_cento_definidos_para_o_atributo_cor(
			String cartaNome, Integer percentualMaximo) {
		assertNull(ultimaExcecao);
		var prefs = preferenciasUsuarioServico.consultarOuInstanciar(usuarioAtualId());
		var contribuicao = recomendacaoServico.calcularContribuicaoCorPreferencias(prefs, produtoMulticolorido);
		var limite = BigDecimal.valueOf(percentualMaximo).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
		assertTrue(contribuicao.compareTo(limite) <= 0);
		assertEquals(0, RecomendacaoServico.PESO_COR.setScale(2, RoundingMode.HALF_UP).compareTo(contribuicao));
		var rec = buscarRecomendacaoPorCarta(cartaNome);
		assertNotNull(rec.getPontuacao());
		assertEquals(0, BigDecimal.ONE.compareTo(rec.getPontuacao()));
	}

	@Dado("que já comprei anteriormente {string} unidades da carta {string} em pedido pago")
	public void que_ja_comprei_anteriormente_unidades_da_carta_em_pedido_pago(String qtd, String cartaNome) {
		registrarPerfilConsumo("PED-HIST-FRACA", resolverCartaPorNome(cartaNome), "OP-99", "Preto", "Stage", "C",
				new BigDecimal("500.00"), Integer.parseInt(qtd));
	}

	@Dado("que {string} teria compatibilidade bruta de {string}")
	public void que_teria_compatibilidade_bruta_de(String cartaNome, String compatibilidadeBruta) {
		var cartaId = resolverCartaPorNome(cartaNome);
		registrarVarianteProduto(cartaNome, cartaId, Optional.of(new ColecaoIdentificador("OP-99")), "Near Mint",
				Optional.of("Preto"), Optional.of("Stage"), Optional.of("C"), new BigDecimal("5.00"), true, 3, 0);
	}

	@Dado("que {string} já comprada teria compatibilidade bruta de {string} enquanto {string} equivalente teria {string}")
	public void que_ja_comprada_teria_compatibilidade_bruta_de_enquanto_equivalente_teria(String cartaForte,
			String brutoForte, String cartaNova, String brutoNova) {
		var cartaForteId = resolverCartaPorNome(cartaForte);
		var cartaNovaId = resolverCartaPorNome(cartaNova);
		registrarPerfilConsumo("PED-HIST-FORTE", cartaForteId, "OP-01", "Vermelho", "Character", "SR",
				new BigDecimal("50.00"), 17);
		preferenciasUsuarioServico.salvar(usuarioAtualId(), List.of(new ColecaoIdentificador("OP-01")),
				List.of(new CorId("Azul")), List.of(new TipoCartaId("Character")), List.of(new RaridadeId("SR")),
				Optional.of(new FaixaPreco(new BigDecimal("10.00"), new BigDecimal("100.00"))));

		registrarVarianteProduto(cartaForte, cartaForteId, Optional.of(new ColecaoIdentificador("OP-01")), "Near Mint",
				Optional.of("Vermelho"), Optional.of("Character"), Optional.of("SR"), new BigDecimal("50.00"), true, 3,
				0);
		registrarVarianteProduto(cartaNova, cartaNovaId, Optional.of(new ColecaoIdentificador("OP-01")), "Near Mint",
				Optional.of("Vermelho"), Optional.of("Character"), Optional.of("SR"), new BigDecimal("50.00"), true, 3,
				0);
	}

	@Entao("{string} recebe pontuação final de {string} e fica abaixo de {string} com {string}")
	public void recebe_pontuacao_final_de_e_fica_abaixo_de_com(String cartaForte, String pontuacaoForte,
			String cartaNova, String pontuacaoNova) {
		assertNull(ultimaExcecao);
		var recForte = buscarRecomendacaoPorCarta(cartaForte);
		var recNova = buscarRecomendacaoPorCarta(cartaNova);
		assertTrue(recForte.isJaComprada());
		assertFalse(recNova.isJaComprada());
		assertNotNull(recForte.getPontuacao());
		assertNotNull(recNova.getPontuacao());
		assertEquals(0, new BigDecimal(pontuacaoForte).compareTo(recForte.getPontuacao()));
		assertEquals(0, new BigDecimal(pontuacaoNova).compareTo(recNova.getPontuacao()));
		assertTrue(indiceRecomendacao(cartaNova) < indiceRecomendacao(cartaForte));
	}

	@Entao("{string} permanece elegível com pontuação final mínima de {string} e nunca negativa")
	public void permanece_elegivel_com_pontuacao_final_minima_de_e_nunca_negativa(String cartaFraca,
			String pontuacaoMinima) {
		var recFraca = buscarRecomendacaoPorCarta(cartaFraca);
		assertTrue(recFraca.isJaComprada());
		assertNotNull(recFraca.getPontuacao());
		assertEquals(0, new BigDecimal(pontuacaoMinima).compareTo(recFraca.getPontuacao()));
		assertTrue(recFraca.getPontuacao().compareTo(BigDecimal.ZERO) >= 0);
	}

	@Dado("que sou o cliente {string} autenticado sem histórico de compras")
	public void que_sou_o_cliente_autenticado_sem_historico_de_compras(String cliente) {
		this.usuarioAtual = cliente;
		limparHistorico(usuarioAtualId());
		bancoEventosPerfil.clear();
	}

	@Dado("que possuo o pedido pendente {string} com {string} unidades da carta {string} de coleção {string} e cor {string}")
	public void que_possuo_o_pedido_pendente_com_unidades_da_carta_de_colecao_e_cor(String pedidoIdStr,
			String quantidadeStr, String cartaNome, String colecao, String cor) {
		var cartaId = resolverCartaPorNome(cartaNome);
		var produto = registrarVarianteProduto(cartaNome, cartaId, Optional.of(new ColecaoIdentificador(colecao)),
				"Near Mint", Optional.of(cor), Optional.of("Character"), Optional.of("SR"), new BigDecimal("30.00"),
				true, 10, 0);
		var item = new ItemPedido(produto.getIdentificador().orElseThrow(), Optional.of(cartaId), produto.getNome(),
				Integer.parseInt(quantidadeStr), produto.getPrecoAtual());
		var pedidoId = new PedidoIdentificador(pedidoIdStr);
		var criado = Pedido.criar(usuarioAtualId(), Optional.empty(), List.of(item),
				new EnderecoEntrega("50030230", "Rua do Bom Jesus", "100", Optional.empty(), "Recife", "Recife",
						"PE"),
				new TarifaFrete(ModalidadeFrete.PAC, new BigDecimal("15.00"), 5), MetodoPagamento.CARTAO,
				relogio.instant());
		var pedidoPersistido = new Pedido(Optional.of(pedidoId), criado.getComprador(), criado.getDestinatario(),
				criado.getItens(), criado.getEnderecoEntrega(), criado.getFrete(), criado.getEnvio(),
				criado.getTentativas(), criado.getTentativaVigente(), criado.getEventos(), criado.getConciliacoes(),
				criado.getTipo(), criado.getStatus(), criado.getMetodoPagamentoAtual(), criado.getSubtotalProdutos(),
				criado.getValorFrete(), criado.getValorDesconto(), criado.getValorTotal(), criado.getCriadoEm(),
				criado.getExpiraEm(), criado.getPagoEm());
		bancoPedidos.put(pedidoId, pedidoPersistido);
		ultimaCartaEvento = cartaId;
	}

	@Quando("eu consulto meu perfil de consumo antes da aprovação")
	public void eu_consulto_meu_perfil_de_consumo_antes_da_aprovacao() {
		perfilConsumoRepositorio.listarPorUsuario(usuarioAtualId());
	}

	@Entao("o perfil histórico não contabiliza as {string} unidades de {string}")
	public void o_perfil_historico_nao_contabiliza_as_unidades_de(String quantidadeStr, String cartaNome) {
		var cartaId = resolverCartaPorNome(cartaNome);
		assertEquals(0, recomendacaoPerfilObserver.consultarQuantidadeCartaNoPerfil(usuarioAtualId(), cartaId));
		assertTrue(perfilConsumoRepositorio.listarPorUsuario(usuarioAtualId()).isEmpty());
	}

	@Quando("é processado o evento de pagamento aprovado {string} para o pedido {string}")
	public void e_processado_o_evento_de_pagamento_aprovado_para_o_pedido(String eventoId, String pedidoIdStr) {
		var pedidoId = new PedidoIdentificador(pedidoIdStr);
		var pedido = bancoPedidos.get(pedidoId);
		assertNotNull(pedido);
		var resultado = pedido.confirmarPagamento(pedido.getTentativaVigente(), pedido.getMetodoPagamentoAtual(),
				pedido.getValorTotal(), Optional.of("EXT-" + eventoId), relogio.instant());
		bancoPedidos.put(pedidoId, resultado.getPedido());
		Runnable acao = () -> recomendacaoPerfilObserver.aoConfirmarPagamentoEvento(eventoId, pedidoId);
		acoesEventos.put(eventoId, acao);
		acao.run();
	}

	@Entao("o perfil histórico contabiliza {string} unidades da carta {string}")
	public void o_perfil_historico_contabiliza_unidades_da_carta(String quantidadeStr, String cartaNome) {
		var cartaId = resolverCartaPorNome(cartaNome);
		ultimaCartaEvento = cartaId;
		assertEquals(Integer.parseInt(quantidadeStr),
				recomendacaoPerfilObserver.consultarQuantidadeCartaNoPerfil(usuarioAtualId(), cartaId));
	}

	@Quando("o mesmo evento {string} é recebido novamente")
	public void o_mesmo_evento_e_recebido_novamente(String eventoId) {
		var acao = acoesEventos.get(eventoId);
		assertNotNull(acao);
		acao.run();
	}

	@Entao("a contagem no perfil histórico permanece exatamente {string} unidades sem duplicação")
	public void a_contagem_no_perfil_historico_permanece_exatamente_unidades_sem_duplicacao(String quantidadeStr) {
		assertNotNull(ultimaCartaEvento);
		assertEquals(Integer.parseInt(quantidadeStr),
				recomendacaoPerfilObserver.consultarQuantidadeCartaNoPerfil(usuarioAtualId(), ultimaCartaEvento));
	}

	@Quando("é processado o evento de reembolso confirmado {string} de {string} unidade de {string} do pedido {string}")
	public void e_processado_o_evento_de_reembolso_confirmado_de_unidade_de_do_pedido(String eventoId,
			String quantidadeStr, String cartaNome, String pedidoIdStr) {
		var cartaId = resolverCartaPorNome(cartaNome);
		ultimaCartaEvento = cartaId;
		var pedidoId = new PedidoIdentificador(pedidoIdStr);
		int quantidade = Integer.parseInt(quantidadeStr);
		Runnable acao = () -> recomendacaoPerfilObserver.aoConfirmarReembolsoEvento(eventoId, usuarioAtualId(),
				pedidoId, cartaId, quantidade);
		acoesEventos.put(eventoId, acao);
		acao.run();
	}

	@Entao("o perfil histórico passa a contabilizar {string} unidade da carta {string}")
	public void o_perfil_historico_passa_a_contabilizar_unidade_da_carta(String quantidadeStr, String cartaNome) {
		var cartaId = resolverCartaPorNome(cartaNome);
		ultimaCartaEvento = cartaId;
		assertEquals(Integer.parseInt(quantidadeStr),
				recomendacaoPerfilObserver.consultarQuantidadeCartaNoPerfil(usuarioAtualId(), cartaId));
	}

	@Entao("o perfil histórico mantém {string} unidade sem duplicar a reversão")
	public void o_perfil_historico_mantem_unidade_sem_duplicar_a_reversao(String quantidadeStr) {
		assertNotNull(ultimaCartaEvento);
		assertEquals(Integer.parseInt(quantidadeStr),
				recomendacaoPerfilObserver.consultarQuantidadeCartaNoPerfil(usuarioAtualId(), ultimaCartaEvento));
	}

	private UsuarioIdentificador usuarioAtualId() {
		return new UsuarioIdentificador(usuarioAtual);
	}

	private void limparPreferencias(UsuarioIdentificador usuario) {
		bancoPreferencias.entrySet().removeIf(e -> e.getValue().getUsuario().equals(usuario));
	}

	private void limparHistorico(UsuarioIdentificador usuario) {
		bancoPerfisConsumo.entrySet().removeIf(e -> e.getValue().getUsuario().equals(usuario));
	}

	private CartaIdentificador resolverCartaPorNome(String nome) {
		return aliasCartaPorNome.computeIfAbsent(nome.trim().toLowerCase(Locale.ROOT),
				k -> new CartaIdentificador("CARTA-" + seqCarta.incrementAndGet()));
	}

	private void registrarCartaPopularComVariante(int posicao, String cartaNome, int estoque) {
		var cartaId = resolverCartaPorNome(cartaNome);
		registrarCartaPopular(cartaId, posicao, true);
		registrarVarianteProduto(cartaNome, cartaId, Optional.of(new ColecaoIdentificador("OP-01")), "Near Mint",
				Optional.of("Vermelho"), Optional.of("Character"), Optional.of("SR"), new BigDecimal("25.00"), true,
				estoque, 0);
	}

	private CartaPopular registrarCartaPopular(CartaIdentificador cartaId, int posicao, boolean ativo) {
		return cartaPopularRepositorio.incluir(
				new CartaPopular(Optional.empty(), cartaId, posicao, ativo, relogio.instant()));
	}

	private ProdutoLoja registrarVarianteProduto(String nome, CartaIdentificador cartaId,
			Optional<ColecaoIdentificador> colecao, String condicao, Optional<String> cor,
			Optional<String> tipoCarta, Optional<String> raridade, BigDecimal preco, boolean ativo, int estoqueTotal,
			int estoqueReservado) {
		var produto = produtoRepositorio.incluir(new ProdutoLoja(Optional.empty(), Optional.of(cartaId), colecao, nome,
				TipoProdutoLoja.CARTA_AVULSA, Optional.of(condicao), cor, raridade, tipoCarta, preco, 20, ativo));
		var produtoId = produto.getIdentificador().orElseThrow();
		List<ReservaEstoque> reservas = new ArrayList<>();
		if (estoqueReservado > 0) {
			reservas.add(new ReservaEstoque(new PedidoIdentificador("PED-RES-" + seqDisp.get()), estoqueReservado,
					StatusReservaEstoque.ATIVA, relogio.instant().plusSeconds(600)));
		}
		disponibilidadeRepositorio.incluir(
				new DisponibilidadeProduto(Optional.empty(), produtoId, estoqueTotal, reservas));
		return produto;
	}

	private void registrarPerfilConsumo(String pedidoIdStr, CartaIdentificador cartaId, String colecao, String cor,
			String tipoCarta, String raridade, BigDecimal precoUnitario, int quantidade) {
		perfilConsumoRepositorio.incluir(new PerfilConsumoCarta(Optional.empty(), usuarioAtualId(),
				new PedidoIdentificador(pedidoIdStr), cartaId, Optional.of(new ColecaoIdentificador(colecao)),
				Optional.of(cor), Optional.of(tipoCarta), Optional.of(raridade), precoUnitario, quantidade,
				relogio.instant()));
	}

	private Recomendacao buscarRecomendacaoPorCarta(String cartaNome) {
		var cartaId = resolverCartaPorNome(cartaNome);
		return ultimoResultado.getItens().stream()
				.filter(i -> i.getCarta().equals(cartaId))
				.findFirst()
				.orElseThrow(() -> new AssertionError("Recomendação não encontrada para carta " + cartaNome));
	}

	private int indiceRecomendacao(String cartaNome) {
		var cartaId = resolverCartaPorNome(cartaNome);
		for (int i = 0; i < ultimoResultado.getItens().size(); i++) {
			if (ultimoResultado.getItens().get(i).getCarta().equals(cartaId)) {
				return i;
			}
		}
		return -1;
	}

	private void executarCapturando(Runnable acao) {
		this.ultimaExcecao = null;
		try {
			acao.run();
		} catch (Throwable erro) {
			this.ultimaExcecao = erro;
		}
	}
}

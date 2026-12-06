package com.cesar.tgchub.tcghub.ui.backend.adm.pedido;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.EnderecoEntrega;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ItemPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.MetodoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoEventoObserver;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusEnvio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.TarifaFrete;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;

@SpringBootTest
class PedidoAdmControladorTest {
	private static final String BASE = "/backend/adm/pedido/";
	private static final Sku SKU = new Sku("PRD-OP02-120-NM");

	@Autowired
	private WebApplicationContext context;
	@Autowired
	private IPedidoRepositorio pedidoRepositorio;
	@Autowired
	private PedidoEventoObserver pedidoEventoObserver;
	@Autowired
	private IProdutoRepositorio produtoRepositorio;

	private MockMvc mockMvc;
	private final JsonMapper json = JsonMapper.builder().build();

	@BeforeEach
	void configurar() {
		mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
	}

	private JsonNode postAdmin(String rota, String corpo, int statusEsperado) throws Exception {
		var resposta = mockMvc
				.perform(post(rota).with(httpBasic("a", "a")).with(csrf()).contentType(MediaType.APPLICATION_JSON)
						.content(corpo))
				.andExpect(status().is(statusEsperado)).andReturn().getResponse().getContentAsString();
		return json.readTree(resposta.isBlank() ? "{}" : resposta);
	}

	private JsonNode getAdmin(String rota) throws Exception {
		return json.readTree(mockMvc.perform(get(rota).with(httpBasic("a", "a"))).andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString());
	}

	/** Compra na loja (Ricardo) com o assunto do Observer dele; a ponte cria e atualiza o pedido do adm. */
	private String comprar(boolean pagar) {
		var item = new ItemPedido(new ProdutoIdentificador(SKU.toString()),
				Optional.of(new CartaIdentificador("OP02-120")), "Uta (Near Mint)", 1, new BigDecimal("135.00"));
		var pedido = pedidoRepositorio.incluir(Pedido.criar(new UsuarioIdentificador("ricardo"), Optional.empty(),
				List.of(item), new EnderecoEntrega("01310-100", "Av. Paulista", "200", Optional.empty(), "Bela Vista",
						"São Paulo", "SP"),
				new TarifaFrete(ModalidadeFrete.PAC, new BigDecimal("18.00"), 5), MetodoPagamento.CARTAO,
				Instant.now()));
		var identificador = pedido.getIdentificador().orElseThrow();
		pedidoEventoObserver.notificarPedidoCriado(identificador);
		if (pagar) {
			pedidoRepositorio.alterar(pedidoRepositorio.buscarPorIdentificador(identificador)
					.iniciarTentativa(MetodoPagamento.CARTAO, Instant.now()).confirmarPagamento(Optional.empty(), MetodoPagamento.CARTAO,
							pedido.getValorTotal(), Optional.of("TESTE-" + identificador), Instant.now())
					.getPedido());
			pedidoEventoObserver.notificarPagamentoAprovado(identificador);
		}
		return identificador.toString();
	}

	private int estoque() {
		return produtoRepositorio.buscarPorSku(SKU).orElseThrow().getEstoque();
	}

	private StatusPedido statusNaLoja(String numero) {
		return pedidoRepositorio.buscarPorIdentificador(new PedidoIdentificador(numero)).getStatus();
	}

	@Test
	void autenticacaoExpoeFlagsDosPedidosSoParaAdministrador() throws Exception {
		mockMvc.perform(get("/backend/autenticacao").with(httpBasic("a", "a"))).andExpect(status().isOk())
				.andExpect(jsonPath("$.pedidoAdm.buscar").value(true))
				.andExpect(jsonPath("$.pedidoAdm.despachar").value(true))
				.andExpect(jsonPath("$.pedidoAdm.encerrar").value(true));
		mockMvc.perform(get("/backend/autenticacao").with(httpBasic("ricardo", "ricardo"))).andExpect(status().isOk())
				.andExpect(jsonPath("$.pedidoAdm.buscar").value(false))
				.andExpect(jsonPath("$.pedidoAdm.encerrar").value(false));
	}

	@Test
	void usuarioComumNaoAcessaOsPedidosDoAdministrador() throws Exception {
		mockMvc.perform(get(BASE + "pesquisa").with(httpBasic("ricardo", "ricardo"))).andExpect(status().isForbidden());
		mockMvc.perform(post(BASE + "PED-1001/revogar-transacao").with(httpBasic("ricardo", "ricardo")).with(csrf()))
				.andExpect(status().isForbidden());
		mockMvc.perform(post(BASE + "PED-1001/reembolsar").with(httpBasic("ricardo", "ricardo")).with(csrf())
				.contentType(MediaType.APPLICATION_JSON).content("{\"motivo\":\"teste\"}"))
				.andExpect(status().isForbidden());
	}

	@Test
	void cargaRetroativaTrazOPedidoPagoDaSementeDaLoja() throws Exception {
		mockMvc.perform(get(BASE + "pesquisa").param("status", "PAGO").param("tamanho", "100")
				.with(httpBasic("a", "a"))).andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[*].numero", hasItem("PED-1001")));
		var detalhe = getAdmin(BASE + "PED-1001/visualizacao");
		assertEquals("RETIDA", detalhe.get("custodia").asText());
		assertEquals("Av. Paulista", detalhe.get("endereco").get("logradouro").asText());
	}

	@Test
	void cicloCompletoDespachoEntregaEReembolsoComCarteiraEEstoque() throws Exception {
		var antes = estoque();
		var numero = comprar(true);
		assertEquals(antes - 1, estoque());

		var pago = getAdmin(BASE + numero + "/visualizacao");
		assertEquals("PAGO", pago.get("status").asText());
		assertEquals("APROVADO", pago.get("statusPagamento").asText());
		assertEquals("RETIDA", pago.get("custodia").asText());
		assertEquals(true, pago.get("acoes").get("despachar").asBoolean());

		postAdmin(BASE + numero + "/entregar",
				"{\"recebedor\":\"Ricardo\",\"entregueEm\":\"2026-11-28T14:30:00Z\",\"assinatura\":\"data:image/png;base64,AAAA\"}",
				409);
		postAdmin(BASE + numero + "/despachar", "{\"transportadora\":\"Correios\"}", 422);
		var enviado = postAdmin(BASE + numero + "/despachar", """
				{"transportadora":"Correios","codigoRastreio":"BR987654321BR","dataEnvio":"2026-11-21",
				 "previsaoEntrega":"2026-11-28"}
				""", 200);
		assertEquals("ENVIADO", enviado.get("status").asText());
		assertEquals("BR987654321BR", pedidoRepositorio.buscarPorIdentificador(new PedidoIdentificador(numero))
				.getEnvio().getCodigoRastreio().orElseThrow());

		var rastreado = postAdmin(BASE + numero + "/rastreio",
				"{\"descricao\":\"Objeto em trânsito\",\"local\":\"Curitiba - PR\",\"ocorridoEm\":\"2026-11-23T09:00:00Z\"}",
				200);
		assertEquals(1, rastreado.get("rastreio").size());
		var naLoja = pedidoRepositorio.buscarPorIdentificador(new PedidoIdentificador(numero));
		assertEquals(StatusEnvio.EM_TRANSITO, naLoja.getEnvio().getStatus());
		assertEquals("ENVIO_EM_TRANSITO", naLoja.getEventos().getLast().getTipoEvento());
		postAdmin(BASE + numero + "/cancelar", "{}", 409);

		postAdmin(BASE + numero + "/entregar", "{\"recebedor\":\"Ricardo\",\"entregueEm\":\"2026-11-28T14:30:00Z\"}",
				422);
		var entregue = postAdmin(BASE + numero + "/entregar",
				"{\"recebedor\":\"Ricardo\",\"entregueEm\":\"2026-11-28T14:30:00Z\",\"assinatura\":\"data:image/png;base64,AAAA\"}",
				200);
		assertEquals("ENTREGUE", entregue.get("status").asText());
		assertEquals("LIBERADA", entregue.get("custodia").asText());
		var carteira = getAdmin(BASE + "carteira");
		assertEquals("CREDITO_ENTREGA", carteira.get("lancamentos").get(0).get("tipo").asText());
		assertEquals(numero, carteira.get("lancamentos").get(0).get("pedido").asText());
		var saldoAposEntrega = new BigDecimal(carteira.get("saldo").asText());

		postAdmin(BASE + numero + "/reembolsar", "{}", 422);
		var reembolsado = postAdmin(BASE + numero + "/reembolsar", "{\"motivo\":\"Produto com defeito\"}", 200);
		assertEquals("REEMBOLSADO", reembolsado.get("status").asText());
		assertEquals("DEVOLVIDA", reembolsado.get("custodia").asText());
		assertEquals("Produto com defeito", reembolsado.get("encerramento").get("motivo").asText());
		assertEquals(antes, estoque());
		assertEquals(StatusPedido.REEMBOLSADO, statusNaLoja(numero));
		var saldoFinal = new BigDecimal(getAdmin(BASE + "carteira").get("saldo").asText());
		assertEquals(0, saldoAposEntrega.subtract(new BigDecimal(pago.get("total").asText())).compareTo(saldoFinal));

		postAdmin(BASE + numero + "/reembolsar", "{\"motivo\":\"de novo\"}", 409);
	}

	@Test
	void transacaoRevogadaEstornaEDevolveOEstoque() throws Exception {
		var antes = estoque();
		var numero = comprar(true);
		var estornado = postAdmin(BASE + numero + "/revogar-transacao", "{}", 200);
		assertEquals("ESTORNADO", estornado.get("status").asText());
		assertEquals("REVOGADO", estornado.get("statusPagamento").asText());
		assertEquals("ESTORNO", estornado.get("encerramento").get("tipo").asText());
		assertEquals(antes, estoque());
		assertEquals(StatusPedido.REEMBOLSADO, statusNaLoja(numero));
	}

	@Test
	void cancelamentoDePedidoNaoPagoEFiltroPorAbaEBusca() throws Exception {
		var numero = comprar(false);
		mockMvc.perform(get(BASE + "pesquisa").param("status", "CRIADO").param("termo", numero)
				.with(httpBasic("a", "a"))).andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[0].numero").value(numero))
				.andExpect(jsonPath("$.contagemPorStatus.CRIADO").value(1));
		var cancelado = postAdmin(BASE + numero + "/cancelar", "{\"motivo\":\"Cliente desistiu\"}", 200);
		assertEquals("CANCELADO", cancelado.get("status").asText());
		assertEquals(StatusPedido.CANCELADO, statusNaLoja(numero));
		mockMvc.perform(get(BASE + "pesquisa").param("termo", "ricardo").param("tamanho", "100")
				.with(httpBasic("a", "a"))).andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[*].numero", hasItem(numero)));
		mockMvc.perform(get(BASE + "PED-999999/visualizacao").with(httpBasic("a", "a")))
				.andExpect(status().is4xxClientError());
	}
}

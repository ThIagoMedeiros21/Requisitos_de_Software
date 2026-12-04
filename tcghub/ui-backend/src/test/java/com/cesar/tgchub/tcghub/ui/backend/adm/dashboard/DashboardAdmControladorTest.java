package com.cesar.tgchub.tcghub.ui.backend.adm.dashboard;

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
import java.time.LocalDate;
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
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.SincronizacaoAnaliticaServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.EnderecoEntrega;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ItemPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.MetodoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoEventoObserver;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.TarifaFrete;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;

/** BFF do Dashboard de vendas (T3): autorização, painel sobre compras reais e snapshots. */
@SpringBootTest
class DashboardAdmControladorTest {
	private static final String BASE = "/backend/adm/dashboard/";

	@Autowired
	private WebApplicationContext context;
	@Autowired
	private IPedidoRepositorio pedidoRepositorio;
	@Autowired
	private PedidoEventoObserver pedidoEventoObserver;

	private MockMvc mockMvc;
	private final JsonMapper json = JsonMapper.builder().build();

	@BeforeEach
	void configurar() {
		mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
	}

	private JsonNode getAdmin(String rota, String... parametros) throws Exception {
		var requisicao = get(rota).with(httpBasic("a", "a"));
		for (var i = 0; i < parametros.length; i += 2) {
			requisicao = requisicao.param(parametros[i], parametros[i + 1]);
		}
		return json.readTree(mockMvc.perform(requisicao).andExpect(status().isOk()).andReturn().getResponse()
				.getContentAsString());
	}

	private JsonNode postAdmin(String rota, String corpo, int statusEsperado) throws Exception {
		var resposta = mockMvc
				.perform(post(rota).with(httpBasic("a", "a")).with(csrf()).contentType(MediaType.APPLICATION_JSON)
						.content(corpo))
				.andExpect(status().is(statusEsperado)).andReturn().getResponse().getContentAsString();
		return json.readTree(resposta.isBlank() ? "{}" : resposta);
	}

	private JsonNode painelDeHoje() throws Exception {
		var hoje = LocalDate.now(SincronizacaoAnaliticaServico.ZONA).toString();
		return getAdmin(BASE + "painel", "inicio", hoje, "fim", hoje, "granularidade", "SEMANA");
	}

	/** Compra paga na loja (Ricardo); a ponte da T2 cria o pedido do adm e grava o evento PedidoPago. */
	private String comprarEPagar() {
		var item = new ItemPedido(new ProdutoIdentificador("PRD-OP02-120-NM"),
				Optional.of(new CartaIdentificador("OP02-120")), "Uta (Near Mint)", 2, new BigDecimal("135.00"));
		var pedido = pedidoRepositorio.incluir(Pedido.criar(new UsuarioIdentificador("ricardo"), Optional.empty(),
				List.of(item), new EnderecoEntrega("01310-100", "Av. Paulista", "200", Optional.empty(), "Bela Vista",
						"São Paulo", "SP"),
				new TarifaFrete(ModalidadeFrete.PAC, new BigDecimal("18.00"), 5), MetodoPagamento.CARTAO,
				Instant.now()));
		var identificador = pedido.getIdentificador().orElseThrow();
		pedidoEventoObserver.notificarPedidoCriado(identificador);
		pedidoRepositorio.alterar(pedidoRepositorio.buscarPorIdentificador(identificador)
				.iniciarTentativa(MetodoPagamento.CARTAO, Instant.now())
				.confirmarPagamento(Optional.empty(), MetodoPagamento.CARTAO, pedido.getValorTotal(),
						Optional.of("TESTE-" + identificador), Instant.now())
				.getPedido());
		pedidoEventoObserver.notificarPagamentoAprovado(identificador);
		return identificador.toString();
	}

	private static BigDecimal valor(JsonNode no, String campo) {
		return new BigDecimal(no.get(campo).asText());
	}

	@Test
	void autenticacaoExpoeFlagsDoDashboardSoParaAdministrador() throws Exception {
		mockMvc.perform(get("/backend/autenticacao").with(httpBasic("a", "a"))).andExpect(status().isOk())
				.andExpect(jsonPath("$.dashboardAdm.buscar").value(true))
				.andExpect(jsonPath("$.dashboardAdm.exportar").value(true));
		mockMvc.perform(get("/backend/autenticacao").with(httpBasic("ricardo", "ricardo"))).andExpect(status().isOk())
				.andExpect(jsonPath("$.dashboardAdm.buscar").value(false));
	}

	@Test
	void usuarioComumNaoAcessaODashboard() throws Exception {
		mockMvc.perform(get(BASE + "painel").with(httpBasic("ricardo", "ricardo"))).andExpect(status().isForbidden());
		mockMvc.perform(get(BASE + "snapshot/pesquisa").with(httpBasic("ricardo", "ricardo")))
				.andExpect(status().isForbidden());
		mockMvc.perform(post(BASE + "snapshot/exportar").with(httpBasic("ricardo", "ricardo")).with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"tipo\":\"VENDAS_RECEITA\",\"tabelaDestino\":\"analitico.vendas\"}"))
				.andExpect(status().isForbidden());
	}

	@Test
	void periodoInvalidoERejeitado() throws Exception {
		mockMvc.perform(get(BASE + "painel").param("inicio", "2026-11-22").param("fim", "2026-11-16")
				.with(httpBasic("a", "a"))).andExpect(status().isUnprocessableContent());
	}

	@Test
	void compraPagaEReembolsoAparecemNoPainel() throws Exception {
		var antes = painelDeHoje();
		var numero = comprarEPagar();

		var depoisDaVenda = painelDeHoje();
		// D2: 2 × 135,00 de produtos; o frete de 18,00 fica fora da receita.
		assertEquals(valor(antes, "receitaLiquida").add(new BigDecimal("270.00")),
				valor(depoisDaVenda, "receitaLiquida"));
		assertEquals(antes.get("pedidosPagos").asLong() + 1, depoisDaVenda.get("pedidosPagos").asLong());
		assertEquals(antes.get("pedidos").asLong() + 1, depoisDaVenda.get("pedidos").asLong());
		assertEquals(1, depoisDaVenda.get("serie").size(), "Um dia cabe numa só semana");

		postAdmin("/backend/adm/pedido/" + numero + "/reembolsar", "{\"motivo\":\"Teste do dashboard\"}", 200);
		var depoisDoReembolso = painelDeHoje();
		assertEquals(valor(antes, "receitaLiquida"), valor(depoisDoReembolso, "receitaLiquida"));
		assertEquals(depoisDaVenda.get("taxaReembolso").get("ocorrencias").asLong() + 1,
				depoisDoReembolso.get("taxaReembolso").get("ocorrencias").asLong());

		var opcoes = getAdmin(BASE + "opcoes");
		mockMvc.perform(get(BASE + "opcoes").with(httpBasic("a", "a")))
				.andExpect(jsonPath("$.produtos[*].sku", hasItem("PRD-OP02-120-NM")));
		assertEquals(2, opcoes.get("tiposDashboard").size());
	}

	@Test
	void snapshotEhExportadoUmaVezEComparadoSoComOMesmoTipo() throws Exception {
		var corpo = "{\"tipo\":\"%s\",\"inicio\":\"2020-01-06\",\"fim\":\"2020-01-12\",\"granularidade\":\"SEMANA\","
				+ "\"tabelaDestino\":\"analitico.%s\"}";
		var vendas = postAdmin(BASE + "snapshot/exportar", corpo.formatted("VENDAS_RECEITA", "vendas_receita"), 200);
		assertEquals("1.0", vendas.get("versaoEsquema").asText());
		assertEquals(64, vendas.get("hash").asText().length());
		assertEquals("analitico.vendas_receita", vendas.get("tabelaDestino").asText());

		var duplicado = postAdmin(BASE + "snapshot/exportar", corpo.formatted("VENDAS_RECEITA", "outra"), 409);
		assertEquals("já existe um snapshot com o mesmo hash de integridade", duplicado.get("mensagem").asText());
		postAdmin(BASE + "snapshot/exportar", corpo.formatted("VENDAS_RECEITA", "Fora-Do-Banco"), 422);

		var catalogo = postAdmin(BASE + "snapshot/exportar", corpo.formatted("CATALOGO_ESTOQUE", "catalogo"), 200);
		var codigoVendas = vendas.get("codigo").asText();
		var codigoCatalogo = catalogo.get("codigo").asText();

		var detalhe = getAdmin(BASE + "snapshot/" + codigoVendas);
		assertEquals(vendas.get("hash"), detalhe.get("hash"));
		mockMvc.perform(get(BASE + "snapshot/pesquisa").param("tipo", "CATALOGO_ESTOQUE").with(httpBasic("a", "a")))
				.andExpect(jsonPath("$[*].codigo", hasItem(codigoCatalogo)));

		mockMvc.perform(get(BASE + "snapshot/comparacao").param("codigos", codigoVendas, codigoCatalogo)
				.with(httpBasic("a", "a"))).andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.mensagem").value("os snapshots devem ser do mesmo tipo de dashboard"));
		mockMvc.perform(get(BASE + "snapshot/comparacao").param("codigos", codigoVendas).with(httpBasic("a", "a")))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.mensagem").value("devem ser escolhidos exatamente dois snapshots"));
	}
}

package com.cesar.tgchub.tcghub.ui.backend.loja.recomendacao;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.ClassMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;

@SpringBootTest
@DirtiesContext(classMode = ClassMode.AFTER_CLASS)
class RecomendacaoControladorTest {
	@Autowired
	private WebApplicationContext context;

	private MockMvc mockMvc;
	private final JsonMapper json = JsonMapper.builder().build();

	@BeforeEach
	void configurar() {
		mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
	}

	@Test
	void autenticacaoExpoeAutorizacoesR3ERejeitaAnonimos() throws Exception {
		mockMvc.perform(get("/backend/loja/recomendacoes")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/backend/loja/recomendacoes/populares")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/backend/loja/recomendacoes/preferencias")).andExpect(status().isUnauthorized());

		mockMvc.perform(get("/backend/autenticacao").with(httpBasic("ricardo", "ricardo")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.preferenciasUsuario.incluir").value(true))
				.andExpect(jsonPath("$.preferenciasUsuario.buscar").value(true))
				.andExpect(jsonPath("$.preferenciasUsuario.alterar").value(true))
				.andExpect(jsonPath("$.preferenciasUsuario.excluir").value(true))
				.andExpect(jsonPath("$.recomendacao.incluir").value(false))
				.andExpect(jsonPath("$.recomendacao.buscar").value(true))
				.andExpect(jsonPath("$.recomendacao.alterar").value(false))
				.andExpect(jsonPath("$.recomendacao.excluir").value(false));

		mockMvc.perform(get("/backend/autenticacao").with(httpBasic("a", "a")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.preferenciasUsuario.incluir").value(true))
				.andExpect(jsonPath("$.recomendacao.buscar").value(true));
	}

	@Test
	void preferenciasCrudEValidacaoFaixaPreco422IncluindoUnilateral() throws Exception {
		registrarUsuario("vivi_rec", "NefertariViviRec", "vivi_rec@tcghub.com", "alabasta");

		// Estado inicial vazio
		mockMvc.perform(get("/backend/loja/recomendacoes/preferencias").with(httpBasic("vivi_rec", "alabasta")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cadastradas").value(false))
				.andExpect(jsonPath("$.colecoes").isEmpty())
				.andExpect(jsonPath("$.cores").isEmpty())
				.andExpect(jsonPath("$.tipos").isEmpty())
				.andExpect(jsonPath("$.raridades").isEmpty())
				.andExpect(jsonPath("$.precoMinimo").value(nullValue()))
				.andExpect(jsonPath("$.precoMaximo").value(nullValue()));

		// PUT cria preferencias
		mockMvc.perform(put("/backend/loja/recomendacoes/preferencias")
						.with(httpBasic("vivi_rec", "alabasta")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "colecoes": ["OP-01", "OP-02"],
								  "cores": ["Vermelho", "Verde"],
								  "tipos": ["Leader", "Character"],
								  "raridades": ["SR", "SEC"],
								  "precoMinimo": 10.00,
								  "precoMaximo": 80.00
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cadastradas").value(true))
				.andExpect(jsonPath("$.colecoes", hasSize(2)))
				.andExpect(jsonPath("$.cores", hasSize(2)))
				.andExpect(jsonPath("$.precoMinimo").value(10.0))
				.andExpect(jsonPath("$.precoMaximo").value(80.0));

		// POST altera preferencias
		mockMvc.perform(post("/backend/loja/recomendacoes/preferencias")
						.with(httpBasic("vivi_rec", "alabasta")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "colecoes": ["OP-01"],
								  "cores": ["Azul"],
								  "tipos": ["Leader"],
								  "raridades": ["L"],
								  "precoMinimo": 20.00,
								  "precoMaximo": 100.00
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cadastradas").value(true))
				.andExpect(jsonPath("$.colecoes[0]").value("OP-01"))
				.andExpect(jsonPath("$.cores[0]").value("Azul"))
				.andExpect(jsonPath("$.precoMinimo").value(20.0))
				.andExpect(jsonPath("$.precoMaximo").value(100.0));

		// Validacoes 422: negativa, invertida, e unilateral (M1 Guardrail #3)
		for (String payloadInvalido : List.of(
				"""
						{"colecoes":["OP-01"],"cores":[],"tipos":[],"raridades":[],"precoMinimo":-5.00,"precoMaximo":50.00}
						""",
				"""
						{"colecoes":["OP-01"],"cores":[],"tipos":[],"raridades":[],"precoMinimo":100.00,"precoMaximo":50.00}
						""",
				"""
						{"colecoes":["OP-01"],"cores":[],"tipos":[],"raridades":[],"precoMinimo":10.00,"precoMaximo":null}
						""",
				"""
						{"colecoes":["OP-01"],"cores":[],"tipos":[],"raridades":[],"precoMinimo":null,"precoMaximo":80.00}
						""")) {
			mockMvc.perform(put("/backend/loja/recomendacoes/preferencias")
							.with(httpBasic("vivi_rec", "alabasta")).with(csrf())
							.contentType(MediaType.APPLICATION_JSON)
							.content(payloadInvalido))
					.andExpect(status().isUnprocessableContent());
		}

		// DELETE remove preferencias
		mockMvc.perform(delete("/backend/loja/recomendacoes/preferencias")
						.with(httpBasic("vivi_rec", "alabasta")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cadastradas").value(false))
				.andExpect(jsonPath("$.colecoes").isEmpty());

		mockMvc.perform(get("/backend/loja/recomendacoes/preferencias").with(httpBasic("vivi_rec", "alabasta")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cadastradas").value(false));

		// POST .../excluir também remove
		mockMvc.perform(post("/backend/loja/recomendacoes/preferencias")
						.with(httpBasic("vivi_rec", "alabasta")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"colecoes":["OP-01"],"cores":[],"tipos":[],"raridades":[],"precoMinimo":null,"precoMaximo":null}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cadastradas").value(true));

		mockMvc.perform(post("/backend/loja/recomendacoes/preferencias/excluir")
						.with(httpBasic("vivi_rec", "alabasta")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cadastradas").value(false));
	}

	@Test
	void usuarioNovoRecebeFallbackPopularesOrdenadoComPontuacaoNulaECamposOptcgApi() throws Exception {
		registrarUsuario("carrot_rec", "CarrotMinkRec", "carrot_rec@tcghub.com", "sulong");

		var body = mockMvc.perform(get("/backend/loja/recomendacoes").with(httpBasic("carrot_rec", "sulong")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.fonte").value("POPULARES"))
				.andExpect(jsonPath("$.pesoHistorico").value(0.0))
				.andExpect(jsonPath("$.pesoPreferencias").value(0.0))
				.andExpect(jsonPath("$.insights.precoMedioHistorico").value(nullValue()))
				.andExpect(jsonPath("$.preferencias.cadastradas").value(false))
				.andExpect(jsonPath("$.recomendacoes", hasSize(8)))
				.andExpect(jsonPath("$.recomendacoes[0].cartaId").value("OP01-003"))
				.andExpect(jsonPath("$.recomendacoes[0].posicaoPopular").value(1))
				.andExpect(jsonPath("$.recomendacoes[0].fonte").value("POPULARES"))
				.andExpect(jsonPath("$.recomendacoes[0].pontuacao").value(nullValue()))
				.andExpect(jsonPath("$.recomendacoes[0].pontuacaoHistorico").value(nullValue()))
				.andExpect(jsonPath("$.recomendacoes[0].pontuacaoPreferencias").value(nullValue()))
				.andExpect(jsonPath("$.recomendacoes[0].card_set_id").value("OP01-003"))
				.andExpect(jsonPath("$.recomendacoes[0].card_name").isNotEmpty())
				.andExpect(jsonPath("$.recomendacoes[0].set_id").value("OP-01"))
				.andExpect(jsonPath("$.recomendacoes[0].set_name").value("Romance Dawn"))
				.andExpect(jsonPath("$.recomendacoes[0].rarity").value("L"))
				.andExpect(jsonPath("$.recomendacoes[0].card_color").value("Red"))
				.andExpect(jsonPath("$.recomendacoes[0].card_type").value("Leader"))
				.andExpect(jsonPath("$.recomendacoes[0].card_image_id").value("OP01-003"))
				.andExpect(jsonPath("$.recomendacoes[0].card_image")
						.value("https://optcgapi.com/media/static/Card_Images/OP01-003.jpg"))
				.andExpect(jsonPath("$.recomendacoes[*].produtoId", not(hasItem("PRD-BOX-OP01"))))
				.andExpect(jsonPath("$.recomendacoes[*].produtoId", not(hasItem("PRD-DECK-ST01"))))
				.andExpect(jsonPath("$.opcoesFiltro.colecoes", hasItem("OP-01")))
				.andReturn().getResponse().getContentAsString();

		JsonNode recs = json.readTree(body).get("recomendacoes");
		for (int i = 0; i < recs.size(); i++) {
			assertEquals(i + 1, recs.get(i).get("posicaoPopular").asInt());
			assertTrue(recs.get(i).get("pontuacao").isNull());
			assertTrue(recs.get(i).get("pontuacaoHistorico").isNull());
			assertTrue(recs.get(i).get("pontuacaoPreferencias").isNull());
		}

		// Aba Populares direta
		mockMvc.perform(get("/backend/loja/recomendacoes/populares").with(httpBasic("carrot_rec", "sulong")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(8)))
				.andExpect(jsonPath("$[0].cartaId").value("OP01-003"))
				.andExpect(jsonPath("$[0].posicaoPopular").value(1))
				.andExpect(jsonPath("$[7].cartaId").value("OP07-038"))
				.andExpect(jsonPath("$[7].posicaoPopular").value(8));
	}

	@Test
	void ricardoRecebeHistoricoCombinadoPenalizacaoUnicidadeERevalidacaoEstoque422() throws Exception {
		// 1. Ricardo possui PED-1001 seedado (OP01-003, R$ 45,00) e nenhuma preferência
		var histBody = mockMvc.perform(get("/backend/loja/recomendacoes").with(httpBasic("ricardo", "ricardo")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.fonte").value("HISTORICO"))
				.andExpect(jsonPath("$.pesoHistorico").value(1.0))
				.andExpect(jsonPath("$.pesoPreferencias").value(0.0))
				.andExpect(jsonPath("$.insights.colecaoFavorita").value("OP-01"))
				.andExpect(jsonPath("$.insights.categoriaMaisComprada").value("Leader"))
				.andExpect(jsonPath("$.insights.precoMedioHistorico").value(45.0))
				.andExpect(jsonPath("$.recomendacoes", hasSize(greaterThan(5))))
				.andReturn().getResponse().getContentAsString();

		JsonNode histRecs = json.readTree(histBody).get("recomendacoes");
		var cartasVistas = new HashSet<String>();
		JsonNode op01003 = null;
		JsonNode op01001 = null;
		for (JsonNode item : histRecs) {
			var cartaId = item.get("cartaId").asText();
			assertTrue(cartasVistas.add(cartaId), "Carta duplicada nas recomendações: " + cartaId);
			assertTrue(item.get("quantidadeDisponivel").asInt() > 0);
			if ("OP01-003".equals(cartaId)) {
				op01003 = item;
			} else if ("OP01-001".equals(cartaId)) {
				op01001 = item;
			}
		}
		assertNotNull(op01003);
		assertNotNull(op01001);
		assertEquals("PRD-OP01-003-PL", op01003.get("produtoId").asText());
		assertEquals("PRD-OP01-001-PL", op01001.get("produtoId").asText());
		assertTrue(op01003.get("jaComprada").asBoolean());
		assertFalse(op01001.get("jaComprada").asBoolean());
		assertEquals(0, new BigDecimal("0.85")
				.compareTo(op01003.get("pontuacaoHistorico").decimalValue()));
		assertEquals(0, new BigDecimal("0.75")
				.compareTo(op01003.get("pontuacao").decimalValue()));
		assertEquals(0, new BigDecimal("1.00")
				.compareTo(op01001.get("pontuacao").decimalValue()));
		assertTrue(op01001.get("pontuacao").decimalValue()
				.compareTo(op01003.get("pontuacao").decimalValue()) > 0);

		// 2. Ricardo cadastra preferências -> COMBINADO (40% H + 60% P)
		mockMvc.perform(put("/backend/loja/recomendacoes/preferencias")
						.with(httpBasic("ricardo", "ricardo")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "colecoes": ["OP-01"],
								  "cores": ["Vermelho"],
								  "tipos": ["Character"],
								  "raridades": ["SR"],
								  "precoMinimo": 20.00,
								  "precoMaximo": 60.00
								}
								"""))
				.andExpect(status().isOk());

		mockMvc.perform(get("/backend/loja/recomendacoes?colecao=OP-01&cor=Red&raridade=SR&tipo=Character&ordenacao=MENOR_PRECO")
						.with(httpBasic("ricardo", "ricardo")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.fonte").value("COMBINADO"))
				.andExpect(jsonPath("$.pesoHistorico").value(0.4))
				.andExpect(jsonPath("$.pesoPreferencias").value(0.6))
				.andExpect(jsonPath("$.insights.precoMedioHistorico").value(45.0))
				.andExpect(jsonPath("$.recomendacoes", hasSize(1)))
				.andExpect(jsonPath("$.recomendacoes[0].cartaId").value("OP01-025"))
				.andExpect(jsonPath("$.recomendacoes[0].pontuacaoPreferencias").value(1.0))
				.andExpect(jsonPath("$.recomendacoes[0].pontuacaoHistorico").isNumber());

		// Limpa preferências de ricardo
		mockMvc.perform(delete("/backend/loja/recomendacoes/preferencias")
						.with(httpBasic("ricardo", "ricardo")).with(csrf()))
				.andExpect(status().isOk());

		// 3. Revalidação de estoque ao vivo ao tentar adicionar carta cujo estoque acabou (RN005 -> 422)
		registrarUsuario("ace_rec", "PortgasAceRec", "ace_rec@tcghub.com", "meramera");
		registrarUsuario("sabo_rec", "SaboRevoRec", "sabo_rec@tcghub.com", "ryusoken");

		var endJson = mockMvc.perform(post("/backend/loja/enderecos/incluir")
						.with(httpBasic("ace_rec", "meramera")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"destinatario":"Ace","cep":"01310-100","logradouro":"Av. Paulista","numero":"100","bairro":"Bela Vista","cidade":"São Paulo","uf":"SP","principal":true}
								"""))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		var enderecoId = json.readTree(endJson).get("enderecoId").asText();

		// PRD-OP01-120-NM (Shanks) possui 2 unidades no seed
		mockMvc.perform(post("/backend/loja/carrinho/itens/incluir")
						.with(httpBasic("ace_rec", "meramera")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId":"PRD-OP01-120-NM","quantidade":2}
								"""))
				.andExpect(status().isOk());

		mockMvc.perform(post("/backend/loja/pedidos/incluir")
						.with(httpBasic("ace_rec", "meramera")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"enderecoId":"%s","modalidadeFrete":"PAC","metodoPagamento":"CARTAO"}
								""".formatted(enderecoId)))
				.andExpect(status().isOk());

		// Outro usuário não vê mais OP01-120 nas recomendações e recebe 422 ao tentar adicionar ao carrinho
		mockMvc.perform(get("/backend/loja/recomendacoes").with(httpBasic("sabo_rec", "ryusoken")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.recomendacoes[*].cartaId", not(hasItem("OP01-120"))));

		mockMvc.perform(post("/backend/loja/carrinho/itens/incluir")
						.with(httpBasic("sabo_rec", "ryusoken")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId":"PRD-OP01-120-NM","quantidade":1}
								"""))
				.andExpect(status().isUnprocessableContent());
	}

	@Test
	void pagamentoEReembolsoAoVivoAtualizamERevertemPerfilViaObserverIdempotentemente() throws Exception {
		registrarUsuario("brook_rec", "SoulKingBrookRec", "brook_rec@tcghub.com", "yohohoho");

		var endJson = mockMvc.perform(post("/backend/loja/enderecos/incluir")
						.with(httpBasic("brook_rec", "yohohoho")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"destinatario":"Brook","cep":"01310-100","logradouro":"Av. Paulista","numero":"900","bairro":"Bela Vista","cidade":"São Paulo","uf":"SP","principal":true}
								"""))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		var enderecoId = json.readTree(endJson).get("enderecoId").asText();

		mockMvc.perform(post("/backend/loja/carrinho/itens/incluir")
						.with(httpBasic("brook_rec", "yohohoho")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId":"PRD-OP01-017-NM","quantidade":2}
								"""))
				.andExpect(status().isOk());

		var pedidoJson = mockMvc.perform(post("/backend/loja/pedidos/incluir")
						.with(httpBasic("brook_rec", "yohohoho")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"enderecoId":"%s","modalidadeFrete":"PAC","metodoPagamento":"CARTAO"}
								""".formatted(enderecoId)))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		var pedidoTree = json.readTree(pedidoJson);
		var pedidoId = pedidoTree.get("pedidoId").asText();
		var valorTotal = pedidoTree.get("valorTotal").decimalValue();

		// Pedido PENDENTE é ignorado pelo perfil de consumo -> ainda POPULARES
		mockMvc.perform(get("/backend/loja/recomendacoes").with(httpBasic("brook_rec", "yohohoho")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.fonte").value("POPULARES"))
				.andExpect(jsonPath("$.insights.precoMedioHistorico").value(nullValue()));

		// Pagamento aprovado dispara PedidoEventoObserver -> RecomendacaoPerfilObserver
		mockMvc.perform(post("/backend/loja/pedidos/{id}/confirmar-pagamento", pedidoId)
						.with(httpBasic("brook_rec", "yohohoho")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"tentativaId":"TENT-1","metodo":"CARTAO","valor":%s,"referenciaExterna":"GW-BROOK-1"}
								""".formatted(valorTotal)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("PAGO"));

		// Reenvio idempotente não duplica contagem
		mockMvc.perform(post("/backend/loja/pedidos/{id}/confirmar-pagamento", pedidoId)
						.with(httpBasic("brook_rec", "yohohoho")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"tentativaId":"TENT-1","metodo":"CARTAO","valor":%s,"referenciaExterna":"GW-BROOK-1"}
								""".formatted(valorTotal)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("PAGO"));

		mockMvc.perform(get("/backend/loja/recomendacoes").with(httpBasic("brook_rec", "yohohoho")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.fonte").value("HISTORICO"))
				.andExpect(jsonPath("$.insights.colecaoFavorita").value("OP-01"))
				.andExpect(jsonPath("$.insights.categoriaMaisComprada").value("Character"))
				.andExpect(jsonPath("$.insights.precoMedioHistorico").value(24.9))
				.andExpect(jsonPath("$.recomendacoes[?(@.cartaId=='OP01-017')].jaComprada", hasItem(true)));

		// Reembolso reverte perfil de consumo via Observer
		mockMvc.perform(post("/backend/loja/pedidos/{id}/reembolsar", pedidoId)
						.with(httpBasic("brook_rec", "yohohoho")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("REEMBOLSADO"));

		mockMvc.perform(get("/backend/loja/recomendacoes").with(httpBasic("brook_rec", "yohohoho")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.fonte").value("POPULARES"))
				.andExpect(jsonPath("$.insights.precoMedioHistorico").value(nullValue()));
	}

	private void registrarUsuario(String usuario, String apelido, String email, String senha) throws Exception {
		mockMvc.perform(post("/backend/autenticacao/cadastro")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"usuario":"%s","apelido":"%s","email":"%s","senha":"%s"}
								""".formatted(usuario, apelido, email, senha)))
				.andExpect(status().isOk());
	}
}

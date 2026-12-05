package com.cesar.tgchub.tcghub.ui.backend.loja.wishlist;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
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
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.ClassMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.CatalogoLojaServico;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.TipoProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProduto;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProdutoServico;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;

@SpringBootTest
@DirtiesContext(classMode = ClassMode.AFTER_CLASS)
class WishlistControladorTest {
	@Autowired
	private WebApplicationContext context;

	@Autowired
	private CatalogoLojaServico catalogoLojaServico;

	@Autowired
	private DisponibilidadeProdutoServico disponibilidadeProdutoServico;

	@Autowired
	private IProdutoLojaRepositorio produtoLojaRepositorio;

	@Autowired
	private IDisponibilidadeProdutoRepositorio disponibilidadeProdutoRepositorio;

	private MockMvc mockMvc;
	private final JsonMapper json = JsonMapper.builder().build();

	@BeforeEach
	void configurar() {
		mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
	}

	@Test
	void autenticacaoExpoeWishlistSeedRicardoEAcessoPublicoAnonimo() throws Exception {
		mockMvc.perform(get("/backend/loja/wishlist")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/backend/loja/wishlist/alertas")).andExpect(status().isUnauthorized());
		mockMvc.perform(post("/backend/loja/wishlist/publica/tok-ricardo-wishlist/presentes").with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"itemWishlistId":"IWL-1","produtoId":"PRD-OP01-016-NM","quantidade":1,"modalidadeFrete":"PAC","metodoPagamento":"PIX"}
								"""))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(get("/backend/autenticacao").with(httpBasic("ricardo", "ricardo")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.wishlist.incluir").value(true))
				.andExpect(jsonPath("$.wishlist.buscar").value(true))
				.andExpect(jsonPath("$.wishlist.alterar").value(true))
				.andExpect(jsonPath("$.wishlist.excluir").value(true));

		mockMvc.perform(get("/backend/autenticacao").with(httpBasic("a", "a")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.wishlist.incluir").value(true))
				.andExpect(jsonPath("$.wishlist.buscar").value(true));

		// Wishlist pública seedada de Ricardo acessível anonimamente sem vazar endereço
		var publicaJson = mockMvc.perform(get("/backend/loja/wishlist/publica/tok-ricardo-wishlist"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.proprietarioUsuario").value("ricardo"))
				.andExpect(jsonPath("$.tokenPublico").value("tok-ricardo-wishlist"))
				.andExpect(jsonPath("$.destinatarioPossuiEnderecoValido").value(true))
				.andExpect(jsonPath("$.totalDesejos").value(3))
				.andExpect(jsonPath("$.itens[0].cartaId").value("OP01-016"))
				.andExpect(jsonPath("$.itens[0].card_set_id").value("OP01-016"))
				.andExpect(jsonPath("$.itens[0].card_name").value("Nami"))
				.andExpect(jsonPath("$.itens[0].set_id").value("OP-01"))
				.andExpect(jsonPath("$.itens[0].card_image")
						.value("https://optcgapi.com/media/static/Card_Images/OP01-016.jpg"))
				.andExpect(jsonPath("$.itens[0].disponivel").value(true))
				.andExpect(jsonPath("$.itens[0].podePresentear").value(true))
				.andExpect(jsonPath("$.itens[2].cartaId").value("OP01-047"))
				.andExpect(jsonPath("$.itens[2].condicaoDesejada").value("Played"))
				.andExpect(jsonPath("$.itens[2].disponivel").value(false))
				.andExpect(jsonPath("$.itens[2].podePresentear").value(false))
				.andReturn().getResponse().getContentAsString();

		assertFalse(publicaJson.contains("01310-100"));
		assertFalse(publicaJson.contains("Paulista"));

		// R1 RN007: ricardo possui OP01-001 na ColecaoPessoal
		mockMvc.perform(get("/backend/loja/wishlist").with(httpBasic("ricardo", "ricardo")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[?(@.cartaId=='OP01-001')].quantidadePossuidaColecao", hasItem(1)))
				.andExpect(jsonPath("$.itens[?(@.cartaId=='OP01-001')].avisoPosseColecao",
						hasItem("Você já possui 1 exemplar desta carta na sua coleção pessoal")));

		mockMvc.perform(get("/backend/loja/wishlist/posse/OP01-001").with(httpBasic("ricardo", "ricardo")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cartaId").value("OP01-001"))
				.andExpect(jsonPath("$.possuiExemplares").value(true))
				.andExpect(jsonPath("$.totalExemplares").value(1));
	}

	@Test
	void crudUnicidadeValidacoes422ERotacaoRevogacaoTokenRN003() throws Exception {
		registrarUsuario("robin_wis", "NicoRobinWis", "robin_wis@tcghub.com", "ohara");

		// Privada por padrão
		mockMvc.perform(get("/backend/loja/wishlist").with(httpBasic("robin_wis", "ohara")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.publica").value(false))
				.andExpect(jsonPath("$.tokenPublico").value(nullValue()))
				.andExpect(jsonPath("$.itens").isEmpty());

		// Incluir OP01-016 Near Mint
		var aposInclusao = mockMvc.perform(post("/backend/loja/wishlist/itens/incluir")
						.with(httpBasic("robin_wis", "ohara")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP01-016","condicaoDesejada":"Near Mint","quantidadeDesejada":2,"precoAlvo":40.00,"alertaPrecoAtivo":true,"alertaEstoqueAtivo":true}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalItens").value(1))
				.andExpect(jsonPath("$.itens[0].cartaId").value("OP01-016"))
				.andExpect(jsonPath("$.itens[0].condicaoDesejada").value("Near Mint"))
				.andExpect(jsonPath("$.itens[0].quantidadeRestante").value(2))
				.andExpect(jsonPath("$.itens[0].card_set_id").value("OP01-016"))
				.andReturn().getResponse().getContentAsString();
		var itemNmId = json.readTree(aposInclusao).get("itens").get(0).get("itemWishlistId").asText();

		// Duplicata (OP01-016, Near Mint) rejeitada com 422; Played aceita
		mockMvc.perform(post("/backend/loja/wishlist/itens/incluir")
						.with(httpBasic("robin_wis", "ohara")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP01-016","condicaoDesejada":"Near Mint","quantidadeDesejada":1,"precoAlvo":null,"alertaPrecoAtivo":false,"alertaEstoqueAtivo":true}
								"""))
				.andExpect(status().isUnprocessableContent());

		mockMvc.perform(post("/backend/loja/wishlist/itens/incluir")
						.with(httpBasic("robin_wis", "ohara")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP01-016","condicaoDesejada":"Played","quantidadeDesejada":1,"precoAlvo":null,"alertaPrecoAtivo":false,"alertaEstoqueAtivo":true}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalItens").value(2));

		// Quantidade <= 0 e preço <= 0 rejeitados com 422
		mockMvc.perform(post("/backend/loja/wishlist/itens/incluir")
						.with(httpBasic("robin_wis", "ohara")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP01-003","condicaoDesejada":"Near Mint","quantidadeDesejada":0,"precoAlvo":30.00,"alertaPrecoAtivo":true,"alertaEstoqueAtivo":true}
								"""))
				.andExpect(status().isUnprocessableContent());

		mockMvc.perform(post("/backend/loja/wishlist/itens/incluir")
						.with(httpBasic("robin_wis", "ohara")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP01-003","condicaoDesejada":"Near Mint","quantidadeDesejada":1,"precoAlvo":0.00,"alertaPrecoAtivo":true,"alertaEstoqueAtivo":true}
								"""))
				.andExpect(status().isUnprocessableContent());

		// Editar via PUT e POST
		mockMvc.perform(put("/backend/loja/wishlist/itens/{id}", itemNmId)
						.with(httpBasic("robin_wis", "ohara")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"quantidadeDesejada":3,"precoAlvo":35.00,"alertaPrecoAtivo":true,"alertaEstoqueAtivo":false}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[0].quantidadeDesejada").value(3))
				.andExpect(jsonPath("$.itens[0].precoAlvo").value(35.0));

		// Compartilhamento: habilitar, acessar anônimo, rotacionar e revogar
		var habJson = mockMvc.perform(post("/backend/loja/wishlist/compartilhamento/habilitar")
						.with(httpBasic("robin_wis", "ohara")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.publica").value(true))
				.andExpect(jsonPath("$.tokenPublico").isNotEmpty())
				.andReturn().getResponse().getContentAsString();
		var token1 = json.readTree(habJson).get("tokenPublico").asText();

		mockMvc.perform(get("/backend/loja/wishlist/publica/{token}", token1))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.proprietarioUsuario").value("robin_wis"));

		var rotJson = mockMvc.perform(post("/backend/loja/wishlist/compartilhamento/rotacionar")
						.with(httpBasic("robin_wis", "ohara")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.publica").value(true))
				.andReturn().getResponse().getContentAsString();
		var token2 = json.readTree(rotJson).get("tokenPublico").asText();
		assertNotEquals(token1, token2);

		mockMvc.perform(get("/backend/loja/wishlist/publica/{token}", token1)).andExpect(status().isNotFound());
		mockMvc.perform(get("/backend/loja/wishlist/publica/{token}", token2)).andExpect(status().isOk());

		mockMvc.perform(post("/backend/loja/wishlist/compartilhamento/desabilitar")
						.with(httpBasic("robin_wis", "ohara")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.publica").value(false))
				.andExpect(jsonPath("$.tokenPublico").value(nullValue()));
		mockMvc.perform(get("/backend/loja/wishlist/publica/{token}", token2)).andExpect(status().isNotFound());

		// Excluir item via DELETE
		mockMvc.perform(delete("/backend/loja/wishlist/itens/{id}", itemNmId)
						.with(httpBasic("robin_wis", "ohara")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalItens").value(1));
	}

	@Test
	void observadorDisparaAlertasPrecoEReposicaoComHistereseEMarcaComoLido() throws Exception {
		registrarUsuario("chopper_wis", "ChopperWis", "chopper_wis@tcghub.com", "cotton");

		// OP01-015 (PRD-OP01-015-NM) começa em R$ 4.20 e estoque 10
		mockMvc.perform(post("/backend/loja/wishlist/itens/incluir")
						.with(httpBasic("chopper_wis", "cotton")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP01-015","condicaoDesejada":"Near Mint","quantidadeDesejada":1,"precoAlvo":3.80,"alertaPrecoAtivo":true,"alertaEstoqueAtivo":true}
								"""))
				.andExpect(status().isOk());

		// Marca condição inicial de estoque como atendida via verificação pontual
		mockMvc.perform(post("/backend/loja/wishlist/alertas/verificar")
						.with(httpBasic("chopper_wis", "cotton")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalNotificacoesNaoLidas").value(1));

		// Marca notificação inicial de estoque como lida
		var alertasIniciaisJson = mockMvc.perform(get("/backend/loja/wishlist/alertas")
						.with(httpBasic("chopper_wis", "cotton")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].tipo").value("ESTOQUE"))
				.andReturn().getResponse().getContentAsString();
		var notifInicialId = json.readTree(alertasIniciaisJson).get(0).get("notificacaoId").asText();

		mockMvc.perform(post("/backend/loja/wishlist/alertas/{id}/ler", notifInicialId)
						.with(httpBasic("chopper_wis", "cotton")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalNotificacoesNaoLidas").value(0));

		var prodId = new ProdutoIdentificador("PRD-OP01-015-NM");
		executarComoAdmin(() -> {
			// Queda para 3.50 (<= 3.80) gera 1 alerta de PRECO
			catalogoLojaServico.atualizarPreco(prodId, new BigDecimal("3.50"));
			// Nova queda para 3.00 não duplica alerta
			catalogoLojaServico.atualizarPreco(prodId, new BigDecimal("3.00"));
			// Sobe para 4.50 (rearma) e cai para 3.60 -> gera 1 novo alerta de PRECO
			catalogoLojaServico.atualizarPreco(prodId, new BigDecimal("4.50"));
			catalogoLojaServico.atualizarPreco(prodId, new BigDecimal("3.60"));
			// Restaura preço para 4.20 (> meta 3.80) antes de testar reposição de estoque
			catalogoLojaServico.atualizarPreco(prodId, new BigDecimal("4.20"));

			// Zera estoque (rearma) e repõe para 5 -> gera 1 alerta de ESTOQUE; aumentar para 8/10 não duplica
			disponibilidadeProdutoServico.atualizarQuantidadeTotal(prodId, 0);
			disponibilidadeProdutoServico.atualizarQuantidadeTotal(prodId, 5);
			disponibilidadeProdutoServico.atualizarQuantidadeTotal(prodId, 8);
			disponibilidadeProdutoServico.atualizarQuantidadeTotal(prodId, 10);
		});

		var alertasFinaisJson = mockMvc.perform(get("/backend/loja/wishlist/alertas")
						.with(httpBasic("chopper_wis", "cotton")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(4)))
				.andReturn().getResponse().getContentAsString();

		JsonNode alertasTree = json.readTree(alertasFinaisJson);
		long precoCount = 0;
		long estoqueCount = 0;
		for (JsonNode a : alertasTree) {
			if ("PRECO".equals(a.get("tipo").asText())) {
				precoCount++;
			} else if ("ESTOQUE".equals(a.get("tipo").asText())) {
				estoqueCount++;
			}
		}
		assertEquals(2, precoCount);
		assertEquals(2, estoqueCount);
	}

	@Test
	void fluxoPresenteRN004RN007RN008RN009RN010ComMascaramentoIntegral() throws Exception {
		registrarUsuario("dono_sem_end", "DonoSemEnd", "dono_sem_end@tcghub.com", "semend");
		registrarUsuario("dono_presente", "DonoPresente", "dono_presente@tcghub.com", "donopass");
		registrarUsuario("amigo_1", "AmigoUm", "amigo_1@tcghub.com", "amigo1");
		registrarUsuario("amigo_2", "AmigoDois", "amigo_2@tcghub.com", "amigo2");

		// 1. RN008: dono sem endereço bloqueia compra de presente com 422
		var semEndJson = mockMvc.perform(post("/backend/loja/wishlist/itens/incluir")
						.with(httpBasic("dono_sem_end", "semend")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP01-013","condicaoDesejada":"Near Mint","quantidadeDesejada":1,"precoAlvo":null,"alertaPrecoAtivo":false,"alertaEstoqueAtivo":true}
								"""))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		var itemSemEndId = json.readTree(semEndJson).get("itens").get(0).get("itemWishlistId").asText();
		var tokSemEnd = json.readTree(mockMvc.perform(post("/backend/loja/wishlist/compartilhamento/habilitar")
						.with(httpBasic("dono_sem_end", "semend")).with(csrf()))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString()).get("tokenPublico").asText();

		mockMvc.perform(post("/backend/loja/wishlist/publica/{token}/presentes", tokSemEnd)
						.with(httpBasic("amigo_1", "amigo1")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"itemWishlistId":"%s","produtoId":"PRD-OP01-013-NM","quantidade":1,"modalidadeFrete":"PAC","metodoPagamento":"PIX"}
								""".formatted(itemSemEndId)))
				.andExpect(status().isUnprocessableContent());

		// 2. RN004: item indisponível na wishlist de Ricardo rejeita resumo e compra com 422
		var ricardoPublica = json.readTree(mockMvc.perform(get("/backend/loja/wishlist/publica/tok-ricardo-wishlist"))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString());
		var ricardoLawPlayedId = ricardoPublica.get("itens").get(2).get("itemWishlistId").asText();
		mockMvc.perform(post("/backend/loja/wishlist/publica/tok-ricardo-wishlist/presentes/resumo")
						.with(httpBasic("amigo_1", "amigo1")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"itemWishlistId":"%s","produtoId":"PRD-OP01-047-NM","quantidade":1,"modalidadeFrete":"PAC","metodoPagamento":"PIX"}
								""".formatted(ricardoLawPlayedId)))
				.andExpect(status().isUnprocessableContent());

		// 3. Dono com endereço cadastra wishlist pública com OP01-013 (qtd 2) e faz compra pessoal (RN009)
		var endDonoJson = mockMvc.perform(post("/backend/loja/enderecos/incluir")
						.with(httpBasic("dono_presente", "donopass")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"destinatario":"Dono Presente","cep":"01310-100","logradouro":"Rua Secreta do Presente","numero":"777","complemento":"Casa 9","bairro":"Bela Vista","cidade":"São Paulo","uf":"SP","principal":true}
								"""))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		var endDonoId = json.readTree(endDonoJson).get("enderecoId").asText();

		mockMvc.perform(post("/backend/loja/carrinho/itens/incluir")
						.with(httpBasic("dono_presente", "donopass")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId":"PRD-OP01-013-NM","quantidade":1}
								"""))
				.andExpect(status().isOk());

		mockMvc.perform(post("/backend/loja/pedidos/incluir")
						.with(httpBasic("dono_presente", "donopass")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"enderecoId":"%s","modalidadeFrete":"PAC","metodoPagamento":"PIX"}
								""".formatted(endDonoId)))
				.andExpect(status().isOk());

		var itemPresenteJson = mockMvc.perform(post("/backend/loja/wishlist/itens/incluir")
						.with(httpBasic("dono_presente", "donopass")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP01-013","condicaoDesejada":"Near Mint","quantidadeDesejada":2,"precoAlvo":null,"alertaPrecoAtivo":false,"alertaEstoqueAtivo":true}
								"""))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		var itemPresenteId = json.readTree(itemPresenteJson).get("itens").get(0).get("itemWishlistId").asText();
		var tokDono = json.readTree(mockMvc.perform(post("/backend/loja/wishlist/compartilhamento/habilitar")
						.with(httpBasic("dono_presente", "donopass")).with(csrf()))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString()).get("tokenPublico").asText();

		// Compra pessoal do dono não reduz a cota de presentes da wishlist (RN009)
		mockMvc.perform(get("/backend/loja/wishlist/publica/{token}", tokDono))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[0].quantidadeRestante").value(2));

		// Auto-presente é rejeitado com 422
		mockMvc.perform(post("/backend/loja/wishlist/publica/{token}/presentes", tokDono)
						.with(httpBasic("dono_presente", "donopass")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"itemWishlistId":"%s","produtoId":"PRD-OP01-013-NM","quantidade":1,"modalidadeFrete":"PAC","metodoPagamento":"PIX"}
								""".formatted(itemPresenteId)))
				.andExpect(status().isUnprocessableContent());

		// 4. Resumo de presente calcula frete sem vazar endereço (RN007)
		var resumoBody = mockMvc.perform(post("/backend/loja/wishlist/publica/{token}/presentes/resumo", tokDono)
						.with(httpBasic("amigo_1", "amigo1")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"itemWishlistId":"%s","produtoId":"PRD-OP01-013-NM","quantidade":1,"modalidadeFrete":"PAC","metodoPagamento":"PIX"}
								""".formatted(itemPresenteId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.subtotalProdutos").value(12.0))
				.andExpect(jsonPath("$.valorFrete").value(18.0))
				.andExpect(jsonPath("$.destinoMascarado").value("Endereço protegido do destinatário"))
				.andReturn().getResponse().getContentAsString();
		assertFalse(resumoBody.contains("01310-100"));
		assertFalse(resumoBody.contains("Rua Secreta"));
		assertFalse(resumoBody.contains("777"));

		// 5. Compra de presente cria pedido PRESENTE com endereço integralmente mascarado
		var ped1Json = mockMvc.perform(post("/backend/loja/wishlist/publica/{token}/presentes", tokDono)
						.with(httpBasic("amigo_1", "amigo1")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"itemWishlistId":"%s","produtoId":"PRD-OP01-013-NM","quantidade":1,"modalidadeFrete":"PAC","metodoPagamento":"PIX"}
								""".formatted(itemPresenteId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tipo").value("PRESENTE"))
				.andExpect(jsonPath("$.comprador").value("amigo_1"))
				.andExpect(jsonPath("$.destinatario").value("dono_presente"))
				.andReturn().getResponse().getContentAsString();
		assertEnderecoMascarado(ped1Json);

		var ped1Tree = json.readTree(ped1Json);
		var ped1Id = ped1Tree.get("pedidoId").asText();
		var ped1Valor = ped1Tree.get("valorTotal").decimalValue();

		// Listagem e detalhamento preservam destinatário e mascaramento
		mockMvc.perform(get("/backend/loja/pedidos").with(httpBasic("amigo_1", "amigo1")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].pedidoId").value(ped1Id))
				.andExpect(jsonPath("$[0].destinatario").value("dono_presente"))
				.andExpect(jsonPath("$[0].tipo").value("PRESENTE"));

		var detJson = mockMvc.perform(get("/backend/loja/pedidos/{id}", ped1Id)
						.with(httpBasic("amigo_1", "amigo1")))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		assertEnderecoMascarado(detJson);

		// Recusar pagamento mantém reserva ativa e endereço mascarado (RN010)
		var recusaJson = mockMvc.perform(post("/backend/loja/pedidos/{id}/recusar-pagamento", ped1Id)
						.with(httpBasic("amigo_1", "amigo1")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"tentativaId":"TENT-1","motivo":"Saldo insuficiente"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("PENDENTE"))
				.andReturn().getResponse().getContentAsString();
		assertEnderecoMascarado(recusaJson);

		var tentJson = mockMvc.perform(post("/backend/loja/pedidos/{id}/tentativas", ped1Id)
						.with(httpBasic("amigo_1", "amigo1")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"metodo":"CARTAO"}
								"""))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		assertEnderecoMascarado(tentJson);

		// Cota atual: 1 reservada, 1 restante -> amigo_2 tentando 2 recebe 422
		mockMvc.perform(get("/backend/loja/wishlist/publica/{token}", tokDono))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[0].quantidadeReservada").value(1))
				.andExpect(jsonPath("$.itens[0].quantidadeRestante").value(1));

		mockMvc.perform(post("/backend/loja/wishlist/publica/{token}/presentes", tokDono)
						.with(httpBasic("amigo_2", "amigo2")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"itemWishlistId":"%s","produtoId":"PRD-OP01-013-NM","quantidade":2,"modalidadeFrete":"PAC","metodoPagamento":"PIX"}
								""".formatted(itemPresenteId)))
				.andExpect(status().isUnprocessableContent());

		// Cancelamento libera reserva para LIBERADA e restaura restante para 2 (RN010)
		var cancelJson = mockMvc.perform(post("/backend/loja/pedidos/{id}/cancelar", ped1Id)
						.with(httpBasic("amigo_1", "amigo1")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CANCELADO"))
				.andReturn().getResponse().getContentAsString();
		assertEnderecoMascarado(cancelJson);

		mockMvc.perform(get("/backend/loja/wishlist/publica/{token}", tokDono))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[0].quantidadeReservada").value(0))
				.andExpect(jsonPath("$.itens[0].quantidadeRestante").value(2));

		// amigo_2 compra 1 e aprova pagamento -> ADQUIRIDA (RN010)
		var ped2Json = mockMvc.perform(post("/backend/loja/wishlist/publica/{token}/presentes", tokDono)
						.with(httpBasic("amigo_2", "amigo2")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"itemWishlistId":"%s","produtoId":"PRD-OP01-013-NM","quantidade":1,"modalidadeFrete":"PAC","metodoPagamento":"PIX"}
								""".formatted(itemPresenteId)))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		assertEnderecoMascarado(ped2Json);
		var ped2Tree = json.readTree(ped2Json);
		var ped2Id = ped2Tree.get("pedidoId").asText();
		var ped2Valor = ped2Tree.get("valorTotal").decimalValue();

		var pagoJson = mockMvc.perform(post("/backend/loja/pedidos/{id}/confirmar-pagamento", ped2Id)
						.with(httpBasic("amigo_2", "amigo2")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"tentativaId":"TENT-1","metodo":"PIX","valor":%s,"referenciaExterna":"PIX-PRES-2"}
								""".formatted(ped2Valor)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("PAGO"))
				.andReturn().getResponse().getContentAsString();
		assertEnderecoMascarado(pagoJson);

		mockMvc.perform(get("/backend/loja/wishlist/publica/{token}", tokDono))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[0].quantidadeReservada").value(0))
				.andExpect(jsonPath("$.itens[0].quantidadeAdquirida").value(1))
				.andExpect(jsonPath("$.itens[0].quantidadeRestante").value(1));
		assertNotNull(ped1Valor);
	}

	@Test
	void incluirEAlterarItemSemFlagsBooleanasAssumeFalsePorPadrao() throws Exception {
		registrarUsuario("franky_wis", "FrankyWis", "franky_wis@tcghub.com", "cola");

		var inclusaoJson = mockMvc.perform(post("/backend/loja/wishlist/itens/incluir")
						.with(httpBasic("franky_wis", "cola")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP01-016","condicaoDesejada":"Near Mint","quantidadeDesejada":1}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalItens").value(1))
				.andExpect(jsonPath("$.itens[0].alertaPrecoAtivo").value(false))
				.andExpect(jsonPath("$.itens[0].alertaEstoqueAtivo").value(false))
				.andExpect(jsonPath("$.itens[0].precoAlvo").value(nullValue()))
				.andReturn().getResponse().getContentAsString();
		var itemId = json.readTree(inclusaoJson).get("itens").get(0).get("itemWishlistId").asText();

		mockMvc.perform(put("/backend/loja/wishlist/itens/{id}", itemId)
						.with(httpBasic("franky_wis", "cola")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"quantidadeDesejada":2}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[0].quantidadeDesejada").value(2))
				.andExpect(jsonPath("$.itens[0].alertaPrecoAtivo").value(false))
				.andExpect(jsonPath("$.itens[0].alertaEstoqueAtivo").value(false));

		mockMvc.perform(post("/backend/loja/wishlist/itens/incluir")
						.with(httpBasic("franky_wis", "cola")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"   ","condicaoDesejada":"Near Mint","quantidadeDesejada":1}
								"""))
				.andExpect(status().isUnprocessableContent());
	}

	@Test
	void esgotamentoPorPedidoEDepoisReposicaoRearmaAlertasEstoqueEPrecoEmTodasAsVariantes() throws Exception {
		registrarUsuario("brook_wis", "BrookWis", "brook_wis@tcghub.com", "yohoho");
		registrarUsuario("jinbe_wis", "JinbeWis", "jinbe_wis@tcghub.com", "karate");
		registrarUsuario("vivi_wis", "ViviWis", "vivi_wis@tcghub.com", "alabasta");
		registrarUsuario("comprador_hyst", "CompradorHyst", "comprador_hyst@tcghub.com", "comp1");
		registrarUsuario("presenteador_hyst", "PresenteadorHyst", "presenteador_hyst@tcghub.com", "pres1");

		var endCompradorJson = mockMvc.perform(post("/backend/loja/enderecos/incluir")
						.with(httpBasic("comprador_hyst", "comp1")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"destinatario":"Comprador Hyst","cep":"01310-100","logradouro":"Av. Paulista","numero":"100","complemento":null,"bairro":"Bela Vista","cidade":"São Paulo","uf":"SP","principal":true}
								"""))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		var endCompradorId = json.readTree(endCompradorJson).get("enderecoId").asText();

		mockMvc.perform(post("/backend/loja/enderecos/incluir")
						.with(httpBasic("vivi_wis", "alabasta")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"destinatario":"Vivi Alabasta","cep":"01310-100","logradouro":"Rua Real Alabasta","numero":"50","complemento":null,"bairro":"Bela Vista","cidade":"São Paulo","uf":"SP","principal":true}
								"""))
				.andExpect(status().isOk());

		// Parte A: 1 variante (OP03-123 / PRD-OP03-123-NM, preço 110.00, estoque 3) esgota por pedido e é reposta
		mockMvc.perform(post("/backend/loja/wishlist/itens/incluir")
						.with(httpBasic("brook_wis", "yohoho")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP03-123","condicaoDesejada":"Near Mint","quantidadeDesejada":1,"precoAlvo":120.00,"alertaPrecoAtivo":true,"alertaEstoqueAtivo":true}
								"""))
				.andExpect(status().isOk());

		mockMvc.perform(post("/backend/loja/wishlist/alertas/verificar")
						.with(httpBasic("brook_wis", "yohoho")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[0].estoqueCondicaoAtendida").value(true))
				.andExpect(jsonPath("$.itens[0].precoCondicaoAtendida").value(true))
				.andExpect(jsonPath("$.totalNotificacoesNaoLidas").value(2));

		mockMvc.perform(post("/backend/loja/carrinho/itens/incluir")
						.with(httpBasic("comprador_hyst", "comp1")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId":"PRD-OP03-123-NM","quantidade":3}
								"""))
				.andExpect(status().isOk());

		var ped1Json = mockMvc.perform(post("/backend/loja/pedidos/incluir")
						.with(httpBasic("comprador_hyst", "comp1")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"enderecoId":"%s","modalidadeFrete":"PAC","metodoPagamento":"PIX"}
								""".formatted(endCompradorId)))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		var ped1Tree = json.readTree(ped1Json);

		mockMvc.perform(get("/backend/loja/wishlist").with(httpBasic("brook_wis", "yohoho")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[0].disponivel").value(false))
				.andExpect(jsonPath("$.itens[0].estoqueCondicaoAtendida").value(false))
				.andExpect(jsonPath("$.itens[0].precoCondicaoAtendida").value(false));

		mockMvc.perform(post("/backend/loja/pedidos/{id}/confirmar-pagamento", ped1Tree.get("pedidoId").asText())
						.with(httpBasic("comprador_hyst", "comp1")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"tentativaId":"TENT-1","metodo":"PIX","valor":%s,"referenciaExterna":"PIX-HYST-1"}
								""".formatted(ped1Tree.get("valorTotal").decimalValue())))
				.andExpect(status().isOk());

		executarComoAdmin(() -> disponibilidadeProdutoServico
				.atualizarQuantidadeTotal(new ProdutoIdentificador("PRD-OP03-123-NM"), 5));

		var brookAlertasJson = mockMvc.perform(get("/backend/loja/wishlist/alertas")
						.with(httpBasic("brook_wis", "yohoho")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(4)))
				.andReturn().getResponse().getContentAsString();
		assertContagemAlertas(brookAlertasJson, 2, 2);

		// Parte B: 2 variantes (OP07-038: PRD-OP07-038-NM 95.00 est 4 + PRD-OP07-038-NM-CHEAP 50.00 est 1)
		var prodBaratoId = new ProdutoIdentificador("PRD-OP07-038-NM-CHEAP");
		produtoLojaRepositorio.incluir(new ProdutoLoja(Optional.of(prodBaratoId),
				Optional.of(new CartaIdentificador("OP07-038")), Optional.of(new ColecaoIdentificador("OP-07")),
				"Boa Hancock Promo (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, Optional.of("Near Mint"),
				Optional.of("Azul"), Optional.of("L"), Optional.of("Leader"), new BigDecimal("50.00"), 10, true));
		disponibilidadeProdutoRepositorio.incluir(new DisponibilidadeProduto(Optional.empty(), prodBaratoId, 1, List.of()));

		mockMvc.perform(post("/backend/loja/wishlist/itens/incluir")
						.with(httpBasic("jinbe_wis", "karate")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP07-038","condicaoDesejada":"Near Mint","quantidadeDesejada":1,"precoAlvo":60.00,"alertaPrecoAtivo":true,"alertaEstoqueAtivo":false}
								"""))
				.andExpect(status().isOk());

		mockMvc.perform(post("/backend/loja/wishlist/alertas/verificar")
						.with(httpBasic("jinbe_wis", "karate")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[0].precoCondicaoAtendida").value(true))
				.andExpect(jsonPath("$.totalNotificacoesNaoLidas").value(1));

		mockMvc.perform(post("/backend/loja/carrinho/itens/incluir")
						.with(httpBasic("comprador_hyst", "comp1")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId":"PRD-OP07-038-NM-CHEAP","quantidade":1}
								"""))
				.andExpect(status().isOk());

		var ped2Json = mockMvc.perform(post("/backend/loja/pedidos/incluir")
						.with(httpBasic("comprador_hyst", "comp1")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"enderecoId":"%s","modalidadeFrete":"PAC","metodoPagamento":"PIX"}
								""".formatted(endCompradorId)))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		var ped2Tree = json.readTree(ped2Json);

		mockMvc.perform(get("/backend/loja/wishlist").with(httpBasic("jinbe_wis", "karate")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[0].disponivel").value(true))
				.andExpect(jsonPath("$.itens[0].precoCondicaoAtendida").value(false));

		mockMvc.perform(post("/backend/loja/pedidos/{id}/confirmar-pagamento", ped2Tree.get("pedidoId").asText())
						.with(httpBasic("comprador_hyst", "comp1")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"tentativaId":"TENT-1","metodo":"PIX","valor":%s,"referenciaExterna":"PIX-HYST-2"}
								""".formatted(ped2Tree.get("valorTotal").decimalValue())))
				.andExpect(status().isOk());

		executarComoAdmin(() -> disponibilidadeProdutoServico.atualizarQuantidadeTotal(prodBaratoId, 2));

		var jinbeAlertasJson = mockMvc.perform(get("/backend/loja/wishlist/alertas")
						.with(httpBasic("jinbe_wis", "karate")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andReturn().getResponse().getContentAsString();
		assertContagemAlertas(jinbeAlertasJson, 2, 0);

		// Parte C: presente esgotando última unidade preserva flags rearmadas e registra ReservaPresente
		var viviItemJson = mockMvc.perform(post("/backend/loja/wishlist/itens/incluir")
						.with(httpBasic("vivi_wis", "alabasta")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP02-013","condicaoDesejada":"Near Mint","quantidadeDesejada":5,"precoAlvo":80.00,"alertaPrecoAtivo":true,"alertaEstoqueAtivo":true}
								"""))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		var viviItemId = json.readTree(viviItemJson).get("itens").get(0).get("itemWishlistId").asText();
		var tokVivi = json.readTree(mockMvc.perform(post("/backend/loja/wishlist/compartilhamento/habilitar")
						.with(httpBasic("vivi_wis", "alabasta")).with(csrf()))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString()).get("tokenPublico").asText();

		mockMvc.perform(post("/backend/loja/wishlist/alertas/verificar")
						.with(httpBasic("vivi_wis", "alabasta")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[0].estoqueCondicaoAtendida").value(true))
				.andExpect(jsonPath("$.itens[0].precoCondicaoAtendida").value(true))
				.andExpect(jsonPath("$.totalNotificacoesNaoLidas").value(2));

		var pedPresJson = mockMvc.perform(post("/backend/loja/wishlist/publica/{token}/presentes", tokVivi)
						.with(httpBasic("presenteador_hyst", "pres1")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"itemWishlistId":"%s","produtoId":"PRD-OP02-013-NM","quantidade":4,"modalidadeFrete":"PAC","metodoPagamento":"PIX"}
								""".formatted(viviItemId)))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		var pedPresTree = json.readTree(pedPresJson);

		mockMvc.perform(get("/backend/loja/wishlist").with(httpBasic("vivi_wis", "alabasta")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[0].quantidadeReservada").value(4))
				.andExpect(jsonPath("$.itens[0].quantidadeRestante").value(1))
				.andExpect(jsonPath("$.itens[0].estoqueCondicaoAtendida").value(false))
				.andExpect(jsonPath("$.itens[0].precoCondicaoAtendida").value(false));

		mockMvc.perform(post("/backend/loja/pedidos/{id}/confirmar-pagamento", pedPresTree.get("pedidoId").asText())
						.with(httpBasic("presenteador_hyst", "pres1")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"tentativaId":"TENT-1","metodo":"PIX","valor":%s,"referenciaExterna":"PIX-HYST-3"}
								""".formatted(pedPresTree.get("valorTotal").decimalValue())))
				.andExpect(status().isOk());

		executarComoAdmin(() -> disponibilidadeProdutoServico
				.atualizarQuantidadeTotal(new ProdutoIdentificador("PRD-OP02-013-NM"), 2));

		var viviAlertasJson = mockMvc.perform(get("/backend/loja/wishlist/alertas")
						.with(httpBasic("vivi_wis", "alabasta")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(4)))
				.andReturn().getResponse().getContentAsString();
		assertContagemAlertas(viviAlertasJson, 2, 2);

		mockMvc.perform(get("/backend/loja/wishlist").with(httpBasic("vivi_wis", "alabasta")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[0].quantidadeAdquirida").value(4))
				.andExpect(jsonPath("$.itens[0].quantidadeReservada").value(0))
				.andExpect(jsonPath("$.itens[0].estoqueCondicaoAtendida").value(true))
				.andExpect(jsonPath("$.itens[0].precoCondicaoAtendida").value(true));
	}

	private void assertContagemAlertas(String alertasJson, long esperadoPreco, long esperadoEstoque) throws Exception {
		JsonNode tree = json.readTree(alertasJson);
		long precoCount = 0;
		long estoqueCount = 0;
		for (JsonNode a : tree) {
			if ("PRECO".equals(a.get("tipo").asText())) {
				precoCount++;
			} else if ("ESTOQUE".equals(a.get("tipo").asText())) {
				estoqueCount++;
			}
		}
		assertEquals(esperadoPreco, precoCount);
		assertEquals(esperadoEstoque, estoqueCount);
	}

	private void assertEnderecoMascarado(String body) throws Exception {
		JsonNode tree = json.readTree(body);
		JsonNode end = tree.get("enderecoEntrega");
		assertNotNull(end);
		assertEquals("*****-***", end.get("cep").asText());
		assertEquals("Endereço protegido do destinatário", end.get("logradouro").asText());
		assertEquals("***", end.get("numero").asText());
		assertTrue(end.get("complemento").isNull());
		assertEquals("Protegido", end.get("bairro").asText());
		assertEquals("Protegida", end.get("cidade").asText());
		assertEquals("**", end.get("uf").asText());
		assertFalse(body.contains("01310-100"));
		assertFalse(body.contains("Rua Secreta"));
		assertFalse(body.contains("Casa 9"));
	}

	private void executarComoAdmin(Runnable acao) {
		var anterior = SecurityContextHolder.getContext().getAuthentication();
		try {
			var adminAuth = new UsernamePasswordAuthenticationToken("a", "a",
					List.of(new SimpleGrantedAuthority(Autorizacao.ADMINISTRADOR.name()),
							new SimpleGrantedAuthority(Autorizacao.USUARIO.name())));
			SecurityContextHolder.getContext().setAuthentication(adminAuth);
			acao.run();
		} finally {
			SecurityContextHolder.getContext().setAuthentication(anterior);
		}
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

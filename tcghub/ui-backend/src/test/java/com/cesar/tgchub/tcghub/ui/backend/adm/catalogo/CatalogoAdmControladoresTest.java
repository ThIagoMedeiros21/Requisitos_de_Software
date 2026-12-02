package com.cesar.tgchub.tcghub.ui.backend.adm.catalogo;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
import com.cesar.tgchub.tcghub.dominio.adm.produto.TipoAjusteEstoque;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.EnderecoEntrega;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ItemPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.MetodoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoEventoObserver;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.TarifaFrete;
import com.fasterxml.jackson.databind.json.JsonMapper;

@SpringBootTest
class CatalogoAdmControladoresTest {
	private static final String BASE = "/backend/adm/produto/";

	@Autowired
	private WebApplicationContext context;
	@Autowired
	private IProdutoRepositorio produtoRepositorio;
	@Autowired
	private IProdutoLojaRepositorio produtoLojaRepositorio;
	@Autowired
	private IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio;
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

	private String postAdmin(String rota, String corpo, int statusEsperado) throws Exception {
		return mockMvc
				.perform(post(rota).with(httpBasic("a", "a")).with(csrf()).contentType(MediaType.APPLICATION_JSON)
						.content(corpo))
				.andExpect(status().is(statusEsperado)).andReturn().getResponse().getContentAsString();
	}

	@Test
	void autenticacaoExpoeFlagsDoCatalogoSoParaAdministrador() throws Exception {
		mockMvc.perform(get("/backend/autenticacao").with(httpBasic("a", "a"))).andExpect(status().isOk())
				.andExpect(jsonPath("$.catalogoAdm.incluir").value(true))
				.andExpect(jsonPath("$.catalogoAdm.esgotar").value(true))
				.andExpect(jsonPath("$.catalogoAdm.repor").value(true));
		mockMvc.perform(get("/backend/autenticacao").with(httpBasic("ricardo", "ricardo"))).andExpect(status().isOk())
				.andExpect(jsonPath("$.catalogoAdm.incluir").value(false))
				.andExpect(jsonPath("$.catalogoAdm.esgotar").value(false));
	}

	@Test
	void sementeEspelhaAVitrineEPesquisaFiltraEPagina() throws Exception {
		mockMvc.perform(get(BASE + "pesquisa").param("termo", "OP01-001").param("tamanho", "5")
				.with(httpBasic("a", "a"))).andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[*].sku", hasItem("PRD-OP01-001-NM")))
				.andExpect(jsonPath("$.tamanho").value(5));
		mockMvc.perform(get(BASE + "pesquisa").param("categoria", "DECK").with(httpBasic("a", "a")))
				.andExpect(status().isOk()).andExpect(jsonPath("$.itens[*].sku", hasItem("PRD-DECK-ST01")));
		mockMvc.perform(get(BASE + "indicadores").with(httpBasic("a", "a"))).andExpect(status().isOk())
				.andExpect(jsonPath("$.totalCadastrado", greaterThanOrEqualTo(20)));
		mockMvc.perform(get("/backend/adm/deck/pesquisa").with(httpBasic("a", "a"))).andExpect(status().isOk())
				.andExpect(jsonPath("$[*].totalCartas", hasItem(50)));
	}

	@Test
	void usuarioComumNaoEscreveNoCatalogo() throws Exception {
		mockMvc.perform(post(BASE + "incluir").with(httpBasic("ricardo", "ricardo")).with(csrf())
				.contentType(MediaType.APPLICATION_JSON).content("""
						{"nome":"Booster","categoria":"BOOSTER_BOX","colecao":"OP-02","preco":"300.00",
						 "precoMinimo":"200.00","estoque":2}
						""")).andExpect(status().isForbidden());
	}

	@Test
	void cicloCompletoDoProdutoComSincronizacaoDaVitrine() throws Exception {
		postAdmin("/backend/adm/carta/incluir", """
				{"codigo":"OP09-004","nome":"Shanks","tipo":"LIDER","raridade":"L","cores":["VERMELHO"],
				 "colecao":"OP-01"}
				""", 200);
		postAdmin("/backend/adm/carta/incluir", """
				{"codigo":"OP09-004","nome":"Duplicada","tipo":"LIDER","raridade":"L","cores":["VERMELHO"],
				 "colecao":"OP-01"}
				""", 409);

		var criado = json.readTree(postAdmin(BASE + "incluir", """
				{"nome":"Shanks (Near Mint)","categoria":"CARTA_AVULSA","carta":"OP09-004","acabamento":"Near Mint",
				 "preco":"150.00","precoMinimo":"100.00","estoque":3,"visibilidade":"ATIVO"}
				""", 200));
		var id = criado.get("id").asText();
		assertEquals("PRD-OP09-004-NM", criado.get("sku").asText());
		var naLoja = new ProdutoIdentificador("PRD-OP09-004-NM");
		assertTrue(produtoLojaRepositorio.buscarPorIdentificador(naLoja).isAtivo());
		assertEquals(3, disponibilidadeRepositorio.buscarPorProduto(naLoja).getQuantidadeTotal());

		postAdmin(BASE + id + "/alterar-preco", "{\"preco\":\"90.00\"}", 422);
		postAdmin(BASE + id + "/alterar-preco", "{\"preco\":\"180.00\"}", 200);
		assertEquals(0, new BigDecimal("180.00")
				.compareTo(produtoLojaRepositorio.buscarPorIdentificador(naLoja).getPrecoAtual()));

		postAdmin(BASE + id + "/esgotar", "{\"aviseMeHabilitado\":true}", 422);
		var esgotado = json.readTree(postAdmin(BASE + id + "/esgotar",
				"{\"motivo\":\"DEFEITO_AVARIA\",\"aviseMeHabilitado\":true}", 200));
		assertEquals("ESGOTADO", esgotado.get("visibilidade").asText());
		assertTrue(esgotado.get("ultimoCodigoAuditoria").asText().startsWith("AUD-"));
		assertEquals(0, disponibilidadeRepositorio.buscarPorProduto(naLoja).getQuantidadeTotal());

		postAdmin(BASE + id + "/repor", "{\"quantidade\":5}", 200);
		mockMvc.perform(get(BASE + id + "/ajustes-estoque").with(httpBasic("a", "a"))).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].tipo").value("REPOSICAO"))
				.andExpect(jsonPath("$[0].codigoAuditoria", startsWith("AUD-")));
		mockMvc.perform(get(BASE + id + "/historico-precos").with(httpBasic("a", "a"))).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].precoNovo").value("180.00"));

		postAdmin(BASE + id + "/ocultar", "{}", 200);
		assertFalse(produtoLojaRepositorio.buscarPorIdentificador(naLoja).isAtivo());
		postAdmin(BASE + id + "/reexibir", "{}", 200);
		assertTrue(produtoLojaRepositorio.buscarPorIdentificador(naLoja).isAtivo());

		var exclusao = json.readTree(postAdmin(BASE + id + "/excluir", "{}", 200));
		assertEquals("EXCLUIDO", exclusao.get("resultado").asText());
		assertTrue(produtoRepositorio.buscarPorSku(new Sku("PRD-OP09-004-NM")).isEmpty());
		assertFalse(produtoLojaRepositorio.buscarPorIdentificador(naLoja).isAtivo());
	}

	@Test
	void pagamentoBaixaEReembolsoDevolveOEstoqueDoCatalogo() throws Exception {
		var sku = new Sku("PRD-OP02-120-NM");
		var produtoLoja = new ProdutoIdentificador(sku.toString());
		var antes = produtoRepositorio.buscarPorSku(sku).orElseThrow().getEstoque();

		var item = new ItemPedido(produtoLoja, Optional.of(new CartaIdentificador("OP02-120")), "Uta (Near Mint)", 2,
				new BigDecimal("135.00"));
		var pedido = pedidoRepositorio.incluir(Pedido.criar(new UsuarioIdentificador("ricardo"), Optional.empty(),
				List.of(item), new EnderecoEntrega("01310-100", "Av. Paulista", "200", Optional.empty(), "Bela Vista",
						"São Paulo", "SP"),
				new TarifaFrete(ModalidadeFrete.PAC, new BigDecimal("18.00"), 5), MetodoPagamento.CARTAO,
				Instant.now()));
		var pedidoId = pedido.getIdentificador().orElseThrow();
		pedidoEventoObserver.notificarPedidoCriado(pedidoId);
		pedidoEventoObserver.notificarPagamentoAprovado(pedidoId);
		pedidoEventoObserver.notificarPagamentoAprovado(pedidoId);

		var vendido = produtoRepositorio.buscarPorSku(sku).orElseThrow();
		assertEquals(antes - 2, vendido.getEstoque());
		assertEquals(TipoAjusteEstoque.VENDA, vendido.ultimoAjuste().orElseThrow().tipo());
		assertEquals(antes - 2, disponibilidadeRepositorio.buscarPorProduto(produtoLoja).getQuantidadeTotal());

		pedidoEventoObserver.notificarPedidoReembolsado(pedidoId);
		pedidoEventoObserver.notificarPedidoReembolsado(pedidoId);
		assertEquals(antes, produtoRepositorio.buscarPorSku(sku).orElseThrow().getEstoque());
		assertEquals(antes, disponibilidadeRepositorio.buscarPorProduto(produtoLoja).getQuantidadeTotal());

		var idVendido = vendido.getIdentificador().orElseThrow().toString();
		mockMvc.perform(post(BASE + idVendido + "/excluir").with(httpBasic("a", "a")).with(csrf()))
				.andExpect(status().isOk()).andExpect(jsonPath("$.resultado").value("OCULTADO"));
		assertFalse(produtoLojaRepositorio.buscarPorIdentificador(produtoLoja).isAtivo());

		// O contexto Spring é compartilhado com os testes da loja: devolve a vitrine ao estado da semente.
		postAdmin(BASE + idVendido + "/reexibir", "{}", 200);
		assertTrue(produtoLojaRepositorio.buscarPorIdentificador(produtoLoja).isAtivo());
	}
}

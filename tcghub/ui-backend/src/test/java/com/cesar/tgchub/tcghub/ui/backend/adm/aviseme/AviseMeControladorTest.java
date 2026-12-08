package com.cesar.tgchub.tcghub.ui.backend.adm.aviseme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.EnderecoEntrega;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ItemPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.MetodoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoEventoObserver;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.TarifaFrete;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;

/** BFF do Avise-me (T4): inscrição, disparo na reposição, reserva, notificações, painel e conversão. */
@SpringBootTest
class AviseMeControladorTest {
	private static final String CLIENTE = "/backend/aviseme/";
	private static final String ADM = "/backend/adm/aviseme/";
	private static final String PRODUTO = "/backend/adm/produto/";

	@Autowired
	private WebApplicationContext context;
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

	private JsonNode ler(String conteudo) throws Exception {
		return json.readTree(conteudo.isBlank() ? "{}" : conteudo);
	}

	private JsonNode getComo(String usuario, String rota, String... parametros) throws Exception {
		var requisicao = get(rota).with(httpBasic(usuario, usuario));
		for (var i = 0; i < parametros.length; i += 2) {
			requisicao = requisicao.param(parametros[i], parametros[i + 1]);
		}
		return ler(mockMvc.perform(requisicao).andExpect(status().isOk()).andReturn().getResponse()
				.getContentAsString());
	}

	private JsonNode postComo(String usuario, String rota, String corpo, int statusEsperado) throws Exception {
		return ler(mockMvc
				.perform(post(rota).with(httpBasic(usuario, usuario)).with(csrf())
						.contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().is(statusEsperado)).andReturn().getResponse().getContentAsString());
	}

	/** Cadastra pelo catálogo da T1 uma carta avulsa esgotada com o Avise-me habilitado; devolve [id, sku]. */
	private String[] produtoEsgotado(String codigoCarta, String nome) throws Exception {
		postComo("a", "/backend/adm/carta/incluir", """
				{"codigo":"%s","nome":"%s","tipo":"PERSONAGEM","raridade":"SR","cores":["AZUL"],"colecao":"OP-01"}
				""".formatted(codigoCarta, nome), 200);
		var criado = postComo("a", PRODUTO + "incluir", """
				{"nome":"%s (Near Mint)","categoria":"CARTA_AVULSA","carta":"%s","acabamento":"Near Mint",
				 "preco":"80.00","precoMinimo":"50.00","estoque":1,"visibilidade":"ATIVO"}
				""".formatted(nome, codigoCarta), 200);
		var id = criado.get("id").asText();
		postComo("a", PRODUTO + id + "/esgotar", "{\"motivo\":\"DEFEITO_AVARIA\",\"aviseMeHabilitado\":true}", 200);
		return new String[] { id, criado.get("sku").asText() };
	}

	private int naVitrine(String sku) {
		return disponibilidadeRepositorio.buscarPorProduto(new ProdutoIdentificador(sku)).getQuantidadeTotal();
	}

	/** Compra paga na loja (Ricardo); a ponte da T2 registra a conversão do Avise-me (RN006). */
	private void comprarEPagar(String comprador, String sku, String codigoCarta) {
		var item = new ItemPedido(new ProdutoIdentificador(sku), Optional.of(new CartaIdentificador(codigoCarta)),
				"Carta do Avise-me", 1, new BigDecimal("80.00"));
		var pedido = pedidoRepositorio.incluir(Pedido.criar(new UsuarioIdentificador(comprador), Optional.empty(),
				List.of(item), new EnderecoEntrega("50030-230", "Rua do Bom Jesus", "10", Optional.empty(),
						"Recife Antigo", "Recife", "PE"),
				new TarifaFrete(ModalidadeFrete.PAC, new BigDecimal("18.00"), 5), MetodoPagamento.CARTAO,
				Instant.now()));
		var identificador = pedido.getIdentificador().orElseThrow();
		pedidoEventoObserver.notificarPedidoCriado(identificador);
		pedidoRepositorio.alterar(pedidoRepositorio.buscarPorIdentificador(identificador)
				.iniciarTentativa(MetodoPagamento.CARTAO, Instant.now())
				.confirmarPagamento(Optional.empty(), MetodoPagamento.CARTAO, pedido.getValorTotal(),
						Optional.of("AVISEME-" + identificador), Instant.now())
				.getPedido());
		pedidoEventoObserver.notificarPagamentoAprovado(identificador);
	}

	@Test
	void autenticacaoExpoeFlagsDoAviseMe() throws Exception {
		mockMvc.perform(get("/backend/autenticacao").with(httpBasic("a", "a"))).andExpect(status().isOk())
				.andExpect(jsonPath("$.aviseMe.inscrever").value(true))
				.andExpect(jsonPath("$.aviseMeAdm.buscar").value(true));
		mockMvc.perform(get("/backend/autenticacao").with(httpBasic("ricardo", "ricardo"))).andExpect(status().isOk())
				.andExpect(jsonPath("$.aviseMe.inscrever").value(true))
				.andExpect(jsonPath("$.aviseMeAdm.buscar").value(false));
	}

	@Test
	void alertaDeReposicaoDaWishlistInscreveECancelaNoAviseMe() throws Exception {
		var sku = produtoEsgotado("OP09-601", "Carrot Wishlist")[1];
		var situacao = CLIENTE + "produto/" + sku;
		var wishlist = "/backend/loja/wishlist/itens/";
		var incluida = postComo("u", wishlist + "incluir", """
				{"cartaId":"OP09-601","condicaoDesejada":"Near Mint","quantidadeDesejada":1,
				 "alertaPrecoAtivo":false,"alertaEstoqueAtivo":true}
				""", 200);
		assertTrue(getComo("u", situacao).get("inscrito").asBoolean(), "ligar o alerta inscreve no Avise-me");

		String itemId = null;
		for (var item : incluida.get("itens")) {
			if ("OP09-601".equals(item.get("cartaId").asText())) {
				itemId = item.get("itemWishlistId").asText();
			}
		}
		var alterar = wishlist + itemId + "/alterar";
		postComo("u", alterar, "{\"quantidadeDesejada\":1,\"alertaEstoqueAtivo\":false}", 200);
		assertFalse(getComo("u", situacao).get("inscrito").asBoolean(), "desligar o alerta cancela a inscrição");

		postComo("u", alterar, "{\"quantidadeDesejada\":1,\"alertaEstoqueAtivo\":true}", 200);
		assertTrue(getComo("u", situacao).get("inscrito").asBoolean());

		postComo("u", wishlist + itemId + "/excluir", "", 200);
		assertFalse(getComo("u", situacao).get("inscrito").asBoolean(), "excluir o item cancela a inscrição");
	}

	@Test
	void produtoQueEsgotaColocaNaFilaQuemTemACartaNaWishlistComAlerta() throws Exception {
		postComo("a", "/backend/adm/carta/incluir", """
				{"codigo":"OP09-602","nome":"Wanda Wishlist","tipo":"PERSONAGEM","raridade":"SR","cores":["AZUL"],"colecao":"OP-01"}
				""", 200);
		var criado = postComo("a", PRODUTO + "incluir", """
				{"nome":"Wanda Wishlist (Near Mint)","categoria":"CARTA_AVULSA","carta":"OP09-602","acabamento":"Near Mint",
				 "preco":"80.00","precoMinimo":"50.00","estoque":1,"visibilidade":"ATIVO"}
				""", 200);
		var situacao = CLIENTE + "produto/" + criado.get("sku").asText();
		postComo("ricardo", "/backend/loja/wishlist/itens/incluir", """
				{"cartaId":"OP09-602","condicaoDesejada":"Near Mint","quantidadeDesejada":1,
				 "alertaPrecoAtivo":false,"alertaEstoqueAtivo":true}
				""", 200);
		assertFalse(getComo("ricardo", situacao).get("inscrito").asBoolean(), "com estoque, ainda não há fila");

		postComo("a", PRODUTO + criado.get("id").asText() + "/esgotar",
				"{\"motivo\":\"ESTOQUE_FISICO_ZERADO\",\"aviseMeHabilitado\":true}", 200);
		assertTrue(getComo("ricardo", situacao).get("inscrito").asBoolean(), "ao esgotar, entra na fila");
	}

	@Test
	void usuarioComumNaoAcessaAGestaoDoAviseMe() throws Exception {
		for (var rota : List.of("painel", "filas", "lotes", "previa/PRD-OP02-120-NM?quantidade=1")) {
			mockMvc.perform(get(ADM + rota).with(httpBasic("ricardo", "ricardo"))).andExpect(status().isForbidden());
		}
	}

	@Test
	void produtoComEstoqueNaoAceitaInscricao() throws Exception {
		mockMvc.perform(get(CLIENTE + "produto/PRD-OP02-120-NM")).andExpect(status().isOk())
				.andExpect(jsonPath("$.exibirBotao").value(false));
		var erro = postComo("ricardo", CLIENTE + "produto/PRD-OP02-120-NM/inscricao", "", 422);
		assertEquals("o produto não está esgotado", erro.get("mensagem").asText());
	}

	@Test
	void reposicaoAtendeAFilaReservaEConverte() throws Exception {
		var produto = produtoEsgotado("OP09-201", "Nico Robin");
		var id = produto[0];
		var sku = produto[1];

		// RN001/RN002: o visitante vê o botão; clientes entram na fila em ordem; não há inscrição dupla.
		mockMvc.perform(get(CLIENTE + "produto/" + sku)).andExpect(status().isOk())
				.andExpect(jsonPath("$.exibirBotao").value(true)).andExpect(jsonPath("$.inscrito").value(false));
		assertEquals(1, postComo("lucas", CLIENTE + "produto/" + sku + "/inscricao", "", 200).get("posicao").asInt());
		assertEquals(2, postComo("thiago", CLIENTE + "produto/" + sku + "/inscricao", "", 200).get("posicao").asInt());
		assertEquals(3, postComo("ricardo", CLIENTE + "produto/" + sku + "/inscricao", "", 200).get("posicao").asInt());
		assertEquals("o cliente já possui aviso para este produto",
				postComo("lucas", CLIENTE + "produto/" + sku + "/inscricao", "", 409).get("mensagem").asText());
		assertEquals(2, getComo("thiago", CLIENTE + "produto/" + sku).get("posicao").asInt());
		assertEquals(3, getComo("a", ADM + "filas/" + sku).size());

		var painelAntes = getComo("a", ADM + "painel");
		var previa = getComo("a", ADM + "previa/" + sku, "quantidade", "2");
		assertEquals(List.of("lucas", "thiago"), json.convertValue(previa.get("atendidos"), List.class));
		assertEquals(1, previa.get("restantes").asInt());

		// RN003: a reposição de 2 unidades atende os 2 primeiros da fila e reserva 1 unidade para cada.
		postComo("a", PRODUTO + id + "/repor", "{\"quantidade\":2}", 200);
		assertEquals(0, naVitrine(sku), "As 2 unidades estão reservadas para os avisados");
		var lotes = getComo("a", ADM + "lotes", "sku", sku);
		assertEquals(1, lotes.size());
		assertEquals(2, lotes.get(0).get("atendidos").asInt());
		assertEquals(1, lotes.get(0).get("restantesNaFila").asInt());
		var detalhe = getComo("a", ADM + "lotes/" + lotes.get(0).get("id").asText());
		assertEquals(2, detalhe.get("notificacoes").size());
		for (var notificacao : detalhe.get("notificacoes")) {
			assertEquals(3, notificacao.get("envios").size(), "Plataforma, e-mail e push para cada avisado");
			assertEquals("ATIVA", notificacao.get("reservaStatus").asText());
		}
		var fila = getComo("a", ADM + "filas/" + sku);
		assertEquals(1, fila.size());
		assertEquals("ricardo", fila.get(0).get("cliente").asText());

		// RN004: notificação na plataforma; só o dono a lê.
		var resumo = getComo("lucas", CLIENTE + "notificacoes/resumo");
		assertTrue(resumo.get("naoLidas").asInt() >= 1);
		var daLucas = getComo("lucas", CLIENTE + "notificacoes").get(0);
		assertEquals(sku, daLucas.get("produtoSku").asText());
		assertEquals("/catalogo/" + sku, daLucas.get("link").asText());
		var idLucas = daLucas.get("id").asText();
		postComo("ricardo", CLIENTE + "notificacoes/" + idLucas + "/lida", "", 403);

		// D2: usar a reserva devolve a unidade à loja e a coloca no carrinho do cliente.
		var usada = postComo("lucas", CLIENTE + "notificacoes/" + idLucas + "/usar-reserva", "", 200);
		assertEquals("USADA", usada.get("reservaStatus").asText());
		assertEquals("LIDA", usada.get("leitura").asText());
		assertEquals(1, naVitrine(sku));
		postComo("lucas", CLIENTE + "notificacoes/" + idLucas + "/usar-reserva", "", 409);
		assertTrue(getComo("lucas", "/backend/loja/carrinho").toString().contains(sku), "A unidade foi para o carrinho");

		// RN006: a compra paga em até 24 h converte a notificação e aparece no painel.
		comprarEPagar("lucas", sku, "OP09-201");
		var painelDepois = getComo("a", ADM + "painel");
		assertEquals(painelAntes.get("convertidas").asLong() + 1, painelDepois.get("convertidas").asLong());
		assertEquals(painelAntes.get("enviadas").asLong() + 2, painelDepois.get("enviadas").asLong());
		assertTrue(getComo("lucas", CLIENTE + "notificacoes").get(0).get("convertida").asBoolean());

		// RN005: o cliente restante cancela o aviso.
		mockMvc.perform(delete(CLIENTE + "produto/" + sku + "/inscricao").with(httpBasic("ricardo", "ricardo"))
				.with(csrf())).andExpect(status().isNoContent());
		assertFalse(getComo("ricardo", CLIENTE + "produto/" + sku).get("inscrito").asBoolean());
	}

	@Test
	void ocultarProdutoCancelaAvisosSemNotificar() throws Exception {
		var produto = produtoEsgotado("OP09-202", "Franky");
		var sku = produto[1];
		postComo("thiago", CLIENTE + "produto/" + sku + "/inscricao", "", 200);
		var antes = getComo("thiago", CLIENTE + "notificacoes").size();

		postComo("a", PRODUTO + produto[0] + "/ocultar", "{}", 200);

		assertEquals(0, getComo("a", ADM + "filas/" + sku).size());
		assertEquals(0, getComo("a", ADM + "lotes", "sku", sku).size());
		assertEquals(antes, getComo("thiago", CLIENTE + "notificacoes").size());
	}
}

package com.cesar.tgchub.tcghub.ui.backend.loja.compra;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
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
import java.time.temporal.ChronoUnit;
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
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.TarifaFrete;
import com.fasterxml.jackson.databind.json.JsonMapper;

@SpringBootTest
class LojaControladoresTest {
	@Autowired
	private WebApplicationContext context;

	@Autowired
	private IPedidoRepositorio pedidoRepositorio;

	@Autowired
	private IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio;

	@Autowired
	private PedidoEventoObserver pedidoEventoObserver;

	private MockMvc mockMvc;
	private final JsonMapper json = JsonMapper.builder().build();

	@BeforeEach
	void configurar() {
		mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
	}

	@Test
	void autenticacaoExpoeAutorizacoesLojaERejeitaAnonimos() throws Exception {
		mockMvc.perform(get("/backend/autenticacao")).andExpect(status().isUnauthorized());

		mockMvc.perform(get("/backend/autenticacao").with(httpBasic("ricardo", "ricardo")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.produtoLoja.buscar").value(true))
				.andExpect(jsonPath("$.produtoLoja.incluir").value(false))
				.andExpect(jsonPath("$.disponibilidadeProduto.buscar").value(true))
				.andExpect(jsonPath("$.carrinho.incluir").value(true))
				.andExpect(jsonPath("$.carrinho.buscar").value(true))
				.andExpect(jsonPath("$.carrinho.alterar").value(true))
				.andExpect(jsonPath("$.carrinho.excluir").value(true))
				.andExpect(jsonPath("$.enderecoCliente.incluir").value(true))
				.andExpect(jsonPath("$.enderecoCliente.buscar").value(true))
				.andExpect(jsonPath("$.enderecoCliente.alterar").value(true))
				.andExpect(jsonPath("$.enderecoCliente.excluir").value(true))
				.andExpect(jsonPath("$.pedido.incluir").value(true))
				.andExpect(jsonPath("$.pedido.buscar").value(true))
				.andExpect(jsonPath("$.pedido.alterar").value(true))
				.andExpect(jsonPath("$.pedido.excluir").value(false))
				.andExpect(jsonPath("$.pedido.reembolsar").value(true))
				.andExpect(jsonPath("$.perfilComunitario.buscar").value(true))
				.andExpect(jsonPath("$.colecaoPessoal.buscar").value(true));

		mockMvc.perform(get("/backend/loja/catalogo/produtos")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/backend/loja/carrinho")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/backend/loja/enderecos")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/backend/loja/frete/simular?cep=01310-100&pesoGramas=400"))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/backend/loja/pedidos")).andExpect(status().isUnauthorized());
	}

	@Test
	void catalogoFiltraBilingueEExibeVariantesIndependentes() throws Exception {
		mockMvc.perform(get("/backend/loja/catalogo/produtos?colecao=OP-01&cor=Vermelho&raridade=L&tipo=Leader&precoMin=25.00&precoMax=50.00")
						.with(httpBasic("ricardo", "ricardo")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.produtos[*].produtoId", hasItem("PRD-OP01-003-NM")))
				.andExpect(jsonPath("$.produtos[*].produtoId", hasItem("PRD-OP01-003-PL")))
				.andExpect(jsonPath("$.filtrosDisponiveis.colecoes", hasItem("OP-01")))
				.andExpect(jsonPath("$.filtrosDisponiveis.cores", hasItem("Vermelho")));

		mockMvc.perform(get("/backend/loja/catalogo/produtos?colecao=OP-01&cor=Red&raridade=L&tipo=Leader&precoMin=25.00&precoMax=50.00")
						.with(httpBasic("ricardo", "ricardo")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.produtos[*].produtoId", hasItem("PRD-OP01-003-NM")))
				.andExpect(jsonPath("$.produtos[*].produtoId", hasItem("PRD-OP01-003-PL")));

		mockMvc.perform(get("/backend/loja/catalogo/produtos/PRD-OP01-003-NM")
						.with(httpBasic("ricardo", "ricardo")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.produtoId").value("PRD-OP01-003-NM"))
				.andExpect(jsonPath("$.card_set_id").value("OP01-003"))
				.andExpect(jsonPath("$.card_image")
						.value("https://optcgapi.com/media/static/Card_Images/OP01-003.jpg"))
				.andExpect(jsonPath("$.variantes", hasSize(2)))
				.andExpect(jsonPath("$.variantes[*].condicao", hasItem("Near Mint")))
				.andExpect(jsonPath("$.variantes[*].condicao", hasItem("Played")));
	}

	@Test
	void carrinhoCrudValidacoesRN001ESemReservaAntecipadaRN002() throws Exception {
		registrarUsuario("sanji_loja", "BlackLegSanji", "sanji_loja@tcghub.com", "allblue");

		mockMvc.perform(post("/backend/loja/carrinho/itens/incluir")
						.with(httpBasic("sanji_loja", "allblue")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId":"PRD-OP01-003-NM","quantidade":2}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.quantidadeTotalItens").value(2))
				.andExpect(jsonPath("$.pesoTotalGramas").value(20))
				.andExpect(jsonPath("$.subtotalProdutos").value(90.0))
				.andExpect(jsonPath("$.itens", hasSize(1)));

		// Sem reserva no estoque pelo carrinho
		mockMvc.perform(get("/backend/loja/catalogo/produtos/PRD-OP01-003-NM")
						.with(httpBasic("sanji_loja", "allblue")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.quantidadeReservada").value(0))
				.andExpect(jsonPath("$.quantidadeDisponivel").value(5));

		// Consolidação 2 + 1 = 3
		mockMvc.perform(post("/backend/loja/carrinho/itens/incluir")
						.with(httpBasic("sanji_loja", "allblue")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId":"PRD-OP01-003-NM","quantidade":1}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[0].quantidade").value(3));

		// Quantidade <= 0 e > disponível rejeitadas com 422
		mockMvc.perform(post("/backend/loja/carrinho/itens/incluir")
						.with(httpBasic("sanji_loja", "allblue")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId":"PRD-OP01-003-NM","quantidade":0}
								"""))
				.andExpect(status().isUnprocessableContent());

		mockMvc.perform(post("/backend/loja/carrinho/itens/alterar")
						.with(httpBasic("sanji_loja", "allblue")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId":"PRD-OP01-003-NM","quantidade":6}
								"""))
				.andExpect(status().isUnprocessableContent());

		// Alterar para 2 e remover item
		mockMvc.perform(post("/backend/loja/carrinho/itens/alterar")
						.with(httpBasic("sanji_loja", "allblue")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId":"PRD-OP01-003-NM","quantidade":2}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[0].quantidade").value(2));

		mockMvc.perform(post("/backend/loja/carrinho/itens/excluir")
						.with(httpBasic("sanji_loja", "allblue")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId":"PRD-OP01-003-NM"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens").isEmpty());
	}

	@Test
	void freteSimulacaoEEnderecosComPrivacidadeRN003eRN009() throws Exception {
		registrarUsuario("zoro_loja", "PirateHunterZoro", "zoro_loja@tcghub.com", "santoryu");
		registrarUsuario("nami_loja", "CatBurglarNami", "nami_loja@tcghub.com", "tangerine");

		mockMvc.perform(get("/backend/loja/frete/simular?cep=01310-100&produtoId=PRD-OP01-003-NM&quantidade=2")
						.with(httpBasic("zoro_loja", "santoryu")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.opcoes", hasSize(2)))
				.andExpect(jsonPath("$.opcoes[0].modalidade").value("PAC"))
				.andExpect(jsonPath("$.opcoes[0].valor").value(18.0))
				.andExpect(jsonPath("$.opcoes[0].prazoDias").value(5))
				.andExpect(jsonPath("$.opcoes[1].modalidade").value("SEDEX"))
				.andExpect(jsonPath("$.opcoes[1].valor").value(32.0))
				.andExpect(jsonPath("$.opcoes[1].prazoDias").value(2));

		mockMvc.perform(get("/backend/loja/frete/simular?cep=99999-999&pesoGramas=400")
						.with(httpBasic("zoro_loja", "santoryu")))
				.andExpect(status().isUnprocessableContent());

		mockMvc.perform(get("/backend/loja/frete/simular?cep=01310-100&pesoGramas=50000")
						.with(httpBasic("zoro_loja", "santoryu")))
				.andExpect(status().isUnprocessableContent());

		var endJson = mockMvc.perform(post("/backend/loja/enderecos/incluir")
						.with(httpBasic("zoro_loja", "santoryu")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"destinatario":"Roronoa Zoro","cep":"01310-100","logradouro":"Av. Paulista","numero":"1000","complemento":"Apto 42","bairro":"Bela Vista","cidade":"São Paulo","uf":"SP","principal":true}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.principal").value(true))
				.andReturn().getResponse().getContentAsString();
		var enderecoId = json.readTree(endJson).get("enderecoId").asText();

		// Outro usuário não pode alterar/excluir endereço de zoro_loja (403)
		mockMvc.perform(post("/backend/loja/enderecos/{id}/alterar", enderecoId)
						.with(httpBasic("nami_loja", "tangerine")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"destinatario":"Hack","cep":"01310-100","logradouro":"Rua X","numero":"1","bairro":"Centro","cidade":"São Paulo","uf":"SP","principal":true}
								"""))
				.andExpect(status().isForbidden());

		mockMvc.perform(post("/backend/loja/enderecos/{id}/excluir", enderecoId)
						.with(httpBasic("nami_loja", "tangerine")).with(csrf()))
				.andExpect(status().isForbidden());
	}

	@Test
	void checkoutPixDescontoSnapshotPagamentoIdempotenteConciliacaoECompraVerificadaF003() throws Exception {
		registrarUsuario("usopp_loja", "GodUsopp", "usopp_loja@tcghub.com", "sogeking");
		registrarUsuario("chopper_loja", "DrChopper", "chopper_loja@tcghub.com", "cottoncandy");

		var endJson = mockMvc.perform(post("/backend/loja/enderecos/incluir")
						.with(httpBasic("usopp_loja", "sogeking")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"destinatario":"Usopp","cep":"01310-100","logradouro":"Av. Paulista","numero":"1000","bairro":"Bela Vista","cidade":"São Paulo","uf":"SP","principal":true}
								"""))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		var enderecoId = json.readTree(endJson).get("enderecoId").asText();

		mockMvc.perform(post("/backend/loja/carrinho/itens/incluir")
						.with(httpBasic("usopp_loja", "sogeking")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId":"PRD-OP01-013-NM","quantidade":1}
								"""))
				.andExpect(status().isOk());

		// RN004: CARTAO vs PIX (5% apenas sobre subtotal 12.00 = 0.60, frete 18.00 -> total 29.40)
		mockMvc.perform(post("/backend/loja/pedidos/resumo")
						.with(httpBasic("usopp_loja", "sogeking")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"enderecoId":"%s","modalidadeFrete":"PAC","metodoPagamento":"CARTAO"}
								""".formatted(enderecoId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.subtotalProdutos").value(12.0))
				.andExpect(jsonPath("$.valorFrete").value(18.0))
				.andExpect(jsonPath("$.valorDesconto").value(0.0))
				.andExpect(jsonPath("$.valorTotal").value(30.0));

		mockMvc.perform(post("/backend/loja/pedidos/resumo")
						.with(httpBasic("usopp_loja", "sogeking")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"enderecoId":"%s","modalidadeFrete":"PAC","metodoPagamento":"PIX"}
								""".formatted(enderecoId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.valorDesconto").value(0.6))
				.andExpect(jsonPath("$.valorTotal").value(29.4));

		// RN002: criação atômica do pedido (CARTAO -> 30.00), limpa carrinho e reserva estoque (7 -> disp 6)
		var pedidoJson = mockMvc.perform(post("/backend/loja/pedidos/incluir")
						.with(httpBasic("usopp_loja", "sogeking")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"enderecoId":"%s","modalidadeFrete":"PAC","metodoPagamento":"CARTAO"}
								""".formatted(enderecoId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("PENDENTE"))
				.andExpect(jsonPath("$.valorTotal").value(30.0))
				.andExpect(jsonPath("$.tentativaVigenteId").value("TENT-1"))
				.andExpect(jsonPath("$.destinatario").value("usopp_loja"))
				.andReturn().getResponse().getContentAsString();
		var pedidoTree = json.readTree(pedidoJson);
		var pedidoId = pedidoTree.get("pedidoId").asText();
		var expiraEmInicial = pedidoTree.get("expiraEm").asText();

		mockMvc.perform(get("/backend/loja/carrinho").with(httpBasic("usopp_loja", "sogeking")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens").isEmpty());

		// Outro cliente não pode comprar quantidade reservada (7 > 6 disponível)
		mockMvc.perform(post("/backend/loja/carrinho/itens/incluir")
						.with(httpBasic("chopper_loja", "cottoncandy")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId":"PRD-OP01-013-NM","quantidade":7}
								"""))
				.andExpect(status().isUnprocessableContent());

		// RN005: alterar endereço salvo preserva snapshot do pedido
		mockMvc.perform(post("/backend/loja/enderecos/{id}/alterar", enderecoId)
						.with(httpBasic("usopp_loja", "sogeking")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"destinatario":"Usopp","cep":"01305-000","logradouro":"Rua Augusta","numero":"500","bairro":"Consolação","cidade":"São Paulo","uf":"SP","principal":true}
								"""))
				.andExpect(status().isOk());

		mockMvc.perform(get("/backend/loja/pedidos/{id}", pedidoId).with(httpBasic("usopp_loja", "sogeking")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.enderecoEntrega.logradouro").value("Av. Paulista"))
				.andExpect(jsonPath("$.enderecoEntrega.cep").value("01310-100"));

		// RN009: outro usuário não pode consultar pedido (403)
		mockMvc.perform(get("/backend/loja/pedidos/{id}", pedidoId).with(httpBasic("chopper_loja", "cottoncandy")))
				.andExpect(status().isForbidden());

		// RN007: recusar TENT-1 e abrir TENT-2 via PIX mantém expiraEm original e recalcula 29.40
		mockMvc.perform(post("/backend/loja/pedidos/{id}/recusar-pagamento", pedidoId)
						.with(httpBasic("usopp_loja", "sogeking")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"tentativaId":"TENT-1","motivo":"Saldo insuficiente"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("PENDENTE"))
				.andExpect(jsonPath("$.tentativas[0].status").value("RECUSADA"))
				.andExpect(jsonPath("$.expiraEm").value(expiraEmInicial));

		mockMvc.perform(post("/backend/loja/pedidos/{id}/tentativas", pedidoId)
						.with(httpBasic("usopp_loja", "sogeking")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"metodo":"PIX"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tentativaVigenteId").value("TENT-2"))
				.andExpect(jsonPath("$.valorTotal").value(29.4))
				.andExpect(jsonPath("$.expiraEm").value(expiraEmInicial));

		// RN010: valor divergente e tentativa recusada geram conciliação sem aprovar
		mockMvc.perform(post("/backend/loja/pedidos/{id}/confirmar-pagamento", pedidoId)
						.with(httpBasic("usopp_loja", "sogeking")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"tentativaId":"TENT-2","metodo":"PIX","valor":20.00,"referenciaExterna":"GW-DIV"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("PENDENTE"))
				.andExpect(jsonPath("$.conciliacoes[0].status").value("PENDENTE_ANALISE"));

		mockMvc.perform(post("/backend/loja/pedidos/{id}/confirmar-pagamento", pedidoId)
						.with(httpBasic("usopp_loja", "sogeking")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"tentativaId":"TENT-1","metodo":"CARTAO","valor":30.00,"referenciaExterna":"GW-LATE"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("PENDENTE"))
				.andExpect(jsonPath("$.conciliacoes[1].status").value("ESTORNO_REGISTRADO"));

		// RN006: confirmação válida + idempotência + CompraVerificada em F003
		mockMvc.perform(post("/backend/loja/pedidos/{id}/confirmar-pagamento", pedidoId)
						.with(httpBasic("usopp_loja", "sogeking")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"tentativaId":"TENT-2","metodo":"PIX","valor":29.40,"referenciaExterna":"GW-OK"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("PAGO"))
				.andExpect(jsonPath("$.pagoEm").isNotEmpty())
				.andExpect(jsonPath("$.envio.status").value("EM_PREPARACAO"));

		// Reenvio idempotente não duplica baixa (estoque total permanece 6)
		mockMvc.perform(post("/backend/loja/pedidos/{id}/confirmar-pagamento", pedidoId)
						.with(httpBasic("usopp_loja", "sogeking")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"tentativaId":"TENT-2","metodo":"PIX","valor":29.40,"referenciaExterna":"GW-OK"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("PAGO"));

		mockMvc.perform(get("/backend/loja/catalogo/produtos/PRD-OP01-013-NM")
						.with(httpBasic("usopp_loja", "sogeking")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.quantidadeTotal").value(6))
				.andExpect(jsonPath("$.quantidadeReservada").value(0));

		// Ponte F003: usuário agora pode avaliar OP01-013
		mockMvc.perform(get("/backend/comunidade/avaliacao-produto/OP01-013/pesquisa")
						.with(httpBasic("usopp_loja", "sogeking")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.podeAvaliar").value(true));

		mockMvc.perform(post("/backend/comunidade/avaliacao-produto/OP01-013/avaliar")
						.with(httpBasic("usopp_loja", "sogeking")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nota":5,"comentario":"Comprada na loja TCGHub!"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.selo").value("compra verificada"));

		// Reembolso em loja invalida CompraVerificada e AvaliacaoProduto em F003
		mockMvc.perform(post("/backend/loja/pedidos/{id}/reembolsar", pedidoId)
						.with(httpBasic("usopp_loja", "sogeking")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("REEMBOLSADO"));

		mockMvc.perform(get("/backend/comunidade/avaliacao-produto/OP01-013/pesquisa")
						.with(httpBasic("usopp_loja", "sogeking")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.podeAvaliar").value(false))
				.andExpect(jsonPath("$.resumo.quantidadeValida").value(0));
	}

	@Test
	void cancelamentoExpiracaoEHistoricoComRastreioRN008eRN009() throws Exception {
		registrarUsuario("robin_loja", "NicoRobinLoja", "robin_loja@tcghub.com", "ohara");

		var endJson = mockMvc.perform(post("/backend/loja/enderecos/incluir")
						.with(httpBasic("robin_loja", "ohara")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"destinatario":"Nico Robin","cep":"01310-100","logradouro":"Av. Paulista","numero":"200","bairro":"Bela Vista","cidade":"São Paulo","uf":"SP","principal":true}
								"""))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		var enderecoId = json.readTree(endJson).get("enderecoId").asText();

		mockMvc.perform(post("/backend/loja/carrinho/itens/incluir")
						.with(httpBasic("robin_loja", "ohara")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId":"PRD-OP01-015-NM","quantidade":2}
								"""))
				.andExpect(status().isOk());

		var pedidoJson = mockMvc.perform(post("/backend/loja/pedidos/incluir")
						.with(httpBasic("robin_loja", "ohara")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"enderecoId":"%s","modalidadeFrete":"PAC","metodoPagamento":"CARTAO"}
								""".formatted(enderecoId)))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		var pedidoId = json.readTree(pedidoJson).get("pedidoId").asText();

		// Cancelar libera reserva
		mockMvc.perform(post("/backend/loja/pedidos/{id}/cancelar", pedidoId)
						.with(httpBasic("robin_loja", "ohara")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CANCELADO"));

		mockMvc.perform(get("/backend/loja/catalogo/produtos/PRD-OP01-015-NM")
						.with(httpBasic("robin_loja", "ohara")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.quantidadeReservada").value(0))
				.andExpect(jsonPath("$.quantidadeDisponivel").value(10));

		// Confirmação tardia em pedido CANCELADO registra conciliação e mantém CANCELADO
		mockMvc.perform(post("/backend/loja/pedidos/{id}/confirmar-pagamento", pedidoId)
						.with(httpBasic("robin_loja", "ohara")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"tentativaId":"TENT-1","metodo":"CARTAO","valor":26.40,"referenciaExterna":"GW-CANCEL"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CANCELADO"))
				.andExpect(jsonPath("$.conciliacoes[0].status").value("ESTORNO_REGISTRADO"));

		// Expiração em lote de pedido pendente vencido libera estoque (RN008)
		var criadoExpirado = Instant.now().minus(45, ChronoUnit.MINUTES);
		var itemExp = new ItemPedido(new ProdutoIdentificador("PRD-OP01-015-NM"),
				Optional.of(new CartaIdentificador("OP01-015")), "Tony Tony.Chopper (Near Mint)", 2,
				new BigDecimal("4.20"));
		var pedExpirado = pedidoRepositorio.incluir(Pedido.criar(new UsuarioIdentificador("robin_loja"),
				Optional.empty(), List.of(itemExp),
				new EnderecoEntrega("01310-100", "Av. Paulista", "200", Optional.empty(), "Bela Vista", "São Paulo",
						"SP"),
				new TarifaFrete(ModalidadeFrete.PAC, new BigDecimal("18.00"), 5), MetodoPagamento.CARTAO,
				criadoExpirado));
		var pedExpId = pedExpirado.getIdentificador().orElseThrow();
		pedidoEventoObserver.notificarPedidoCriado(pedExpId);

		assertEquals(2,
				disponibilidadeRepositorio.buscarPorProduto(new ProdutoIdentificador("PRD-OP01-015-NM"))
						.quantidadeReservada());

		mockMvc.perform(post("/backend/loja/pedidos/expirar")
						.with(httpBasic("robin_loja", "ohara")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].pedidoId", hasItem(pedExpId.toString())))
				.andExpect(jsonPath("$[*].status", hasItem("CANCELADO")));

		assertEquals(0,
				disponibilidadeRepositorio.buscarPorProduto(new ProdutoIdentificador("PRD-OP01-015-NM"))
						.quantidadeReservada());

		// Histórico seedado de ricardo possui PED-1001 POSTADO BR123456789
		mockMvc.perform(get("/backend/loja/pedidos").with(httpBasic("ricardo", "ricardo")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
				.andExpect(jsonPath("$[*].pedidoId", hasItem("PED-1001")))
				.andExpect(jsonPath("$[?(@.pedidoId=='PED-1001')].codigoRastreio", hasItem("BR123456789")));
	}

	@Test
	void previneOverflowInteiroERejeitaExposicaoCruzadaNaExpiracaoRN001RN003RN009() throws Exception {
		registrarUsuario("luffy_loja", "StrawHatLuffyLoja", "luffy_loja@tcghub.com", "gomugomu");
		registrarUsuario("franky_loja", "CyborgFrankyLoja", "franky_loja@tcghub.com", "supercola");

		// 1. Overflow de inteiro em CarrinhoServico.adicionarProduto quando item já existe no carrinho -> 422
		mockMvc.perform(post("/backend/loja/carrinho/itens/incluir")
						.with(httpBasic("luffy_loja", "gomugomu")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId":"PRD-OP01-003-NM","quantidade":2}
								"""))
				.andExpect(status().isOk());

		mockMvc.perform(post("/backend/loja/carrinho/itens/incluir")
						.with(httpBasic("luffy_loja", "gomugomu")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId":"PRD-OP01-003-NM","quantidade":2147483647}
								"""))
				.andExpect(status().isUnprocessableContent());

		// 2. Overflow de inteiro em FreteControlador.resolverPesoTotal -> 422
		mockMvc.perform(get("/backend/loja/frete/simular?cep=01310-100&produtoId=PRD-OP01-003-NM&quantidade=2147483647")
						.with(httpBasic("luffy_loja", "gomugomu")))
				.andExpect(status().isUnprocessableContent());

		mockMvc.perform(get("/backend/loja/frete/simular?cep=01310-100&produtoId=PRD-OP01-003-NM&quantidade=0")
						.with(httpBasic("luffy_loja", "gomugomu")))
				.andExpect(status().isUnprocessableContent());

		// 3. RN009: POST /backend/loja/pedidos/expirar chamado por outro usuário não expõe pedidos de terceiros
		var criadoExpirado = Instant.now().minus(45, ChronoUnit.MINUTES);
		var itemLuffy = new ItemPedido(new ProdutoIdentificador("PRD-OP01-016-NM"),
				Optional.of(new CartaIdentificador("OP01-016")), "Nami (Near Mint)", 1, new BigDecimal("18.50"));
		var itemFranky = new ItemPedido(new ProdutoIdentificador("PRD-OP01-016-NM"),
				Optional.of(new CartaIdentificador("OP01-016")), "Nami (Near Mint)", 1, new BigDecimal("18.50"));
		var endereco = new EnderecoEntrega("01310-100", "Av. Paulista", "300", Optional.empty(), "Bela Vista",
				"São Paulo", "SP");
		var tarifa = new TarifaFrete(ModalidadeFrete.PAC, new BigDecimal("18.00"), 5);

		var pedLuffy = pedidoRepositorio.incluir(Pedido.criar(new UsuarioIdentificador("luffy_loja"),
				Optional.empty(), List.of(itemLuffy), endereco, tarifa, MetodoPagamento.CARTAO, criadoExpirado));
		var pedLuffyId = pedLuffy.getIdentificador().orElseThrow();
		pedidoEventoObserver.notificarPedidoCriado(pedLuffyId);

		var pedFranky = pedidoRepositorio.incluir(Pedido.criar(new UsuarioIdentificador("franky_loja"),
				Optional.empty(), List.of(itemFranky), endereco, tarifa, MetodoPagamento.CARTAO, criadoExpirado));
		var pedFrankyId = pedFranky.getIdentificador().orElseThrow();
		pedidoEventoObserver.notificarPedidoCriado(pedFrankyId);

		// franky_loja vê apenas seu próprio pedido expirado; pedido de luffy_loja não é retornado (mas é expirado)
		mockMvc.perform(post("/backend/loja/pedidos/expirar")
						.with(httpBasic("franky_loja", "supercola")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[*].pedidoId", hasItem(pedFrankyId.toString())))
				.andExpect(jsonPath("$[*].pedidoId", not(hasItem(pedLuffyId.toString()))))
				.andExpect(jsonPath("$[*].comprador", not(hasItem("luffy_loja"))));

		assertEquals(StatusPedido.CANCELADO, pedidoRepositorio.buscarPorIdentificador(pedLuffyId).getStatus());

		// Se nenhum pedido expirado pertence ao solicitante USUARIO, retorna array vazio sem expor pedidos de luffy_loja
		var pedLuffy2 = pedidoRepositorio.incluir(Pedido.criar(new UsuarioIdentificador("luffy_loja"),
				Optional.empty(), List.of(itemLuffy), endereco, tarifa, MetodoPagamento.CARTAO, criadoExpirado));
		var pedLuffy2Id = pedLuffy2.getIdentificador().orElseThrow();
		pedidoEventoObserver.notificarPedidoCriado(pedLuffy2Id);

		mockMvc.perform(post("/backend/loja/pedidos/expirar")
						.with(httpBasic("franky_loja", "supercola")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		assertEquals(StatusPedido.CANCELADO, pedidoRepositorio.buscarPorIdentificador(pedLuffy2Id).getStatus());

		// ADMINISTRADOR visualiza pedidos expirados operacionais normalmente
		var pedLuffy3 = pedidoRepositorio.incluir(Pedido.criar(new UsuarioIdentificador("luffy_loja"),
				Optional.empty(), List.of(itemLuffy), endereco, tarifa, MetodoPagamento.CARTAO, criadoExpirado));
		var pedLuffy3Id = pedLuffy3.getIdentificador().orElseThrow();
		pedidoEventoObserver.notificarPedidoCriado(pedLuffy3Id);

		mockMvc.perform(post("/backend/loja/pedidos/expirar")
						.with(httpBasic("a", "a")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].pedidoId", hasItem(pedLuffy3Id.toString())));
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

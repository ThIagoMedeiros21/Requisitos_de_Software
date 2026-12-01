package com.cesar.tgchub.tcghub.ui.backend.comunidade.colecaopessoal;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class ColecaoPessoalControladorTest {
	@Autowired
	private WebApplicationContext context;

	private MockMvc mockMvc;

	@BeforeEach
	void configurar() {
		mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
	}

	@Test
	void autenticacaoExpoeAutorizacoesDeColecaoPessoal() throws Exception {
		mockMvc.perform(get("/backend/autenticacao")).andExpect(status().isUnauthorized());

		mockMvc.perform(get("/backend/autenticacao").with(httpBasic("lucas", "lucas")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.colecaoPessoal.incluir").value(true))
				.andExpect(jsonPath("$.colecaoPessoal.buscar").value(true))
				.andExpect(jsonPath("$.colecaoPessoal.alterar").value(true))
				.andExpect(jsonPath("$.colecaoPessoal.excluir").value(true))
				.andExpect(jsonPath("$.colecaoPessoal.alterarVisibilidade").value(true));

		mockMvc.perform(get("/backend/autenticacao").with(httpBasic("a", "a")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.colecaoPessoal.buscar").value(true))
				.andExpect(jsonPath("$.colecaoPessoal.incluir").value(false))
				.andExpect(jsonPath("$.colecaoPessoal.alterar").value(false))
				.andExpect(jsonPath("$.colecaoPessoal.excluir").value(false))
				.andExpect(jsonPath("$.colecaoPessoal.alterarVisibilidade").value(false));

		mockMvc.perform(get("/backend/comunidade/colecao-pessoal/pesquisa")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/backend/comunidade/colecao-pessoal/catalogo")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/backend/comunidade/colecao-pessoal/perfil/lucas/resumo"))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/backend/comunidade/colecao-pessoal/posse/OP01-001")).andExpect(status().isUnauthorized());
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/incluir").with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP07-038","idioma":"Português","condicao":"Near Mint","quantidade":1}
								"""))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/alterar").with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP07-038","idioma":"Português","condicao":"Near Mint","quantidade":1}
								"""))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/excluir").with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP07-038","idioma":"Português","condicao":"Near Mint"}
								"""))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/visibilidade").with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"resumoPublico":true}
								"""))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void catalogoEPesquisaInicialPorColecao() throws Exception {
		mockMvc.perform(get("/backend/comunidade/colecao-pessoal/catalogo?termo=Boa&colecao=OP-07")
						.with(httpBasic("lucas", "lucas")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cartas", hasSize(1)))
				.andExpect(jsonPath("$.cartas[0].cartaId").value("OP07-038"))
				.andExpect(jsonPath("$.cartas[0].card_set_id").value("OP07-038"))
				.andExpect(jsonPath("$.cartas[0].card_name").value("Boa Hancock"))
				.andExpect(jsonPath("$.cartas[0].set_id").value("OP-07"))
				.andExpect(jsonPath("$.cartas[0].set_name").value("500 Years in the Future"))
				.andExpect(jsonPath("$.cartas[0].rarity").value("L"))
				.andExpect(jsonPath("$.cartas[0].card_color").value("Blue"))
				.andExpect(jsonPath("$.cartas[0].card_type").value("Leader"))
				.andExpect(jsonPath("$.cartas[0].card_cost").value("0"))
				.andExpect(jsonPath("$.cartas[0].card_power").value("5000"))
				.andExpect(jsonPath("$.cartas[0].sub_types").value("The Seven Warlords of the Sea Kuja Pirates"))
				.andExpect(jsonPath("$.cartas[0].counter_amount").value(0))
				.andExpect(jsonPath("$.cartas[0].attribute").value("Special"))
				.andExpect(jsonPath("$.cartas[0].market_price").value(95.0))
				.andExpect(jsonPath("$.cartas[0].inventory_price").value(85.0))
				.andExpect(jsonPath("$.cartas[0].card_image_id").value("OP07-038"))
				.andExpect(jsonPath("$.cartas[0].card_image")
						.value("https://optcgapi.com/media/static/Card_Images/OP07-038.jpg"))
				.andExpect(jsonPath("$.colecoes", hasSize(5)))
				.andExpect(jsonPath("$.idiomas", hasSize(3)))
				.andExpect(jsonPath("$.condicoes", hasSize(5)))
				.andExpect(jsonPath("$.cotacoes", hasSize(15)));

		mockMvc.perform(get("/backend/comunidade/colecao-pessoal/pesquisa").with(httpBasic("lucas", "lucas")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.usuario").value("lucas"))
				.andExpect(jsonPath("$.resumoPublico").value(false))
				.andExpect(jsonPath("$.totalCartasDistintas").value(5))
				.andExpect(jsonPath("$.totalExemplares").value(5))
				.andExpect(jsonPath("$.valuation.valorEstimado").value(762.4))
				.andExpect(jsonPath("$.valuation.parcial").value(false))
				.andExpect(jsonPath("$.valuation.quantidadeItensSemCotacao").value(0))
				.andExpect(jsonPath("$.progressos", hasSize(5)))
				.andExpect(jsonPath("$.progressos[0].colecao").value("OP-01"))
				.andExpect(jsonPath("$.progressos[0].cartasDistintasPossuidas").value(2))
				.andExpect(jsonPath("$.progressos[0].totalCatalogado").value(11))
				.andExpect(jsonPath("$.progressos[0].percentual").value(18.2))
				.andExpect(jsonPath("$.progressos[0].valorEstimado").value(87.4))
				.andExpect(jsonPath("$.progressos[1].colecao").value("OP-05"))
				.andExpect(jsonPath("$.progressos[1].percentual").value(100.0))
				.andExpect(jsonPath("$.progressos[1].valorEstimado").value(490.0))
				.andExpect(jsonPath("$.progressos[4].colecao").value("OP-07"))
				.andExpect(jsonPath("$.progressos[4].cartasDistintasPossuidas").value(0))
				.andExpect(jsonPath("$.progressos[4].percentual").value(0.0))
				.andExpect(jsonPath("$.progressos[4].valorEstimado").value(0.0));
	}

	@Test
	void cadastroConsolidacaoEdicaoRemocaoEValidacoesRN001aRN003() throws Exception {
		registrarUsuario("franky", "CyborgFranky", "franky@tcghub.com", "cola123");

		// Admin sem papel USUARIO não pode executar nenhuma operação de escrita (403)
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/incluir")
						.with(httpBasic("a", "a")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP07-038","idioma":"Português","condicao":"Near Mint","quantidade":1}
								"""))
				.andExpect(status().isForbidden());

		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/alterar")
						.with(httpBasic("a", "a")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP07-038","idioma":"Português","condicao":"Near Mint","quantidade":1}
								"""))
				.andExpect(status().isForbidden());

		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/excluir")
						.with(httpBasic("a", "a")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP07-038","idioma":"Português","condicao":"Near Mint"}
								"""))
				.andExpect(status().isForbidden());

		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/visibilidade")
						.with(httpBasic("a", "a")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"resumoPublico":true}
								"""))
				.andExpect(status().isForbidden());

		// cartaId em branco e observacoes > 500 rejeitados com 422
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/incluir")
						.with(httpBasic("franky", "cola123")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"   ","idioma":"Português","condicao":"Near Mint","quantidade":1}
								"""))
				.andExpect(status().isUnprocessableContent());

		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/incluir")
						.with(httpBasic("franky", "cola123")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP07-038","idioma":"Português","condicao":"Near Mint","quantidade":1,"observacoes":"%s"}
								""".formatted("x".repeat(501))))
				.andExpect(status().isUnprocessableContent());

		// RN002: quantidade <= 0 rejeitada no cadastro (422)
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/incluir")
						.with(httpBasic("franky", "cola123")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP07-038","idioma":"Português","condicao":"Near Mint","quantidade":0}
								"""))
				.andExpect(status().isUnprocessableContent());

		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/incluir")
						.with(httpBasic("franky", "cola123")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP07-038","idioma":"Português","condicao":"Near Mint","quantidade":-1}
								"""))
				.andExpect(status().isUnprocessableContent());

		// RN001: cadastro válido
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/incluir")
						.with(httpBasic("franky", "cola123")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP07-038","idioma":"Português","condicao":"Near Mint","quantidade":2,"observacoes":"Sleeved"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens", hasSize(1)))
				.andExpect(jsonPath("$.itens[0].card_set_id").value("OP07-038"))
				.andExpect(jsonPath("$.itens[0].idioma").value("Português"))
				.andExpect(jsonPath("$.itens[0].condicao").value("Near Mint"))
				.andExpect(jsonPath("$.itens[0].quantidade").value(2))
				.andExpect(jsonPath("$.itens[0].observacoes").value("Sleeved"))
				.andExpect(jsonPath("$.itens[0].valorReferencia").value(95.0))
				.andExpect(jsonPath("$.itens[0].subtotal").value(190.0))
				.andExpect(jsonPath("$.itens[0].possuiCotacao").value(true));

		// RN003: consolidação de mesma (carta, idioma, condicao)
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/incluir")
						.with(httpBasic("franky", "cola123")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP07-038","idioma":"PT-BR","condicao":"NM","quantidade":3}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens", hasSize(1)))
				.andExpect(jsonPath("$.itens[0].quantidade").value(5))
				.andExpect(jsonPath("$.itens[0].observacoes").value("Sleeved"));

		// RN003: variante distinta permanece separada
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/incluir")
						.with(httpBasic("franky", "cola123")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP07-038","idioma":"Inglês","condicao":"Near Mint","quantidade":1}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens", hasSize(2)))
				.andExpect(jsonPath("$.totalCartasDistintas").value(1))
				.andExpect(jsonPath("$.totalExemplares").value(6));

		// Filtros em GET /pesquisa e rejeição de filtro inválido (422)
		mockMvc.perform(get("/backend/comunidade/colecao-pessoal/pesquisa?colecao=OP-07&termo=Boa&idioma=Inglês&condicao=Near Mint")
						.with(httpBasic("franky", "cola123")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens", hasSize(1)))
				.andExpect(jsonPath("$.itens[0].idioma").value("Inglês"));

		mockMvc.perform(get("/backend/comunidade/colecao-pessoal/pesquisa?idioma=Desconhecido")
						.with(httpBasic("franky", "cola123")))
				.andExpect(status().isUnprocessableContent());

		mockMvc.perform(get("/backend/comunidade/colecao-pessoal/pesquisa?condicao=INVALIDA")
						.with(httpBasic("franky", "cola123")))
				.andExpect(status().isUnprocessableContent());

		// Reflexo real em IColecaoCartaConsulta no perfil comunitário
		mockMvc.perform(get("/backend/comunidade/perfil-comunitario/visualizacao")
						.with(httpBasic("franky", "cola123")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cartasColecaoDisponiveis", hasSize(1)))
				.andExpect(jsonPath("$.cartasColecaoDisponiveis[0].card_set_id").value("OP07-038"));

		// RN002: alteração negativa -> 422; alteração para 0 remove automaticamente
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/alterar")
						.with(httpBasic("franky", "cola123")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP07-038","idioma":"Inglês","condicao":"Near Mint","quantidade":-1}
								"""))
				.andExpect(status().isUnprocessableContent());

		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/alterar")
						.with(httpBasic("franky", "cola123")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP07-038","idioma":"Inglês","condicao":"Near Mint","quantidade":0}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens", hasSize(1)));

		// RN001: remoção explícita via /itens/excluir
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/excluir")
						.with(httpBasic("franky", "cola123")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP07-038","idioma":"Português","condicao":"Near Mint"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens").isEmpty())
				.andExpect(jsonPath("$.totalExemplares").value(0));
	}

	@Test
	void progressoValuationParcialResumoPublicoEPosseWishlistRN004aRN007() throws Exception {
		registrarUsuario("brook", "SoulKingBrook", "brook@tcghub.com", "yohoho");

		// RN004 & RN005: 2x OP01-001 PT/NM (68.90), 1x OP01-001 JP/Played (sem cotação), 1x OP01-016 PT/NM (18.50)
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/incluir")
						.with(httpBasic("brook", "yohoho")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP01-001","idioma":"Português","condicao":"Near Mint","quantidade":2,"observacoes":"Nota privada"}
								"""))
				.andExpect(status().isOk());

		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/incluir")
						.with(httpBasic("brook", "yohoho")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP01-001","idioma":"Japonês","condicao":"Played","quantidade":1}
								"""))
				.andExpect(status().isOk());

		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/incluir")
						.with(httpBasic("brook", "yohoho")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP01-016","idioma":"Português","condicao":"Near Mint","quantidade":1}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.progressos[0].colecao").value("OP-01"))
				.andExpect(jsonPath("$.progressos[0].cartasDistintasPossuidas").value(2))
				.andExpect(jsonPath("$.progressos[0].percentual").value(18.2))
				.andExpect(jsonPath("$.valuation.valorEstimado").value(156.3))
				.andExpect(jsonPath("$.valuation.parcial").value(true))
				.andExpect(jsonPath("$.valuation.quantidadeItensSemCotacao").value(1))
				.andExpect(jsonPath("$.valuation.itensSemCotacao[0].cartaId").value("OP01-001"));

		// Remover apenas variante JP/Played mantém progresso 2/11 (18.2%) e torna valuation completo (156.30)
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/excluir")
						.with(httpBasic("brook", "yohoho")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP01-001","idioma":"Japonês","condicao":"Played"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.progressos[0].cartasDistintasPossuidas").value(2))
				.andExpect(jsonPath("$.progressos[0].percentual").value(18.2))
				.andExpect(jsonPath("$.valuation.valorEstimado").value(156.3))
				.andExpect(jsonPath("$.valuation.parcial").value(false));

		// Incluir carta sem cotação (OP01-015) torna valuation parcial preservando 156.30
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/incluir")
						.with(httpBasic("brook", "yohoho")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP01-015","idioma":"Português","condicao":"Near Mint","quantidade":1,"observacoes":"Chopper sem cotação"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.valuation.valorEstimado").value(156.3))
				.andExpect(jsonPath("$.valuation.parcial").value(true))
				.andExpect(jsonPath("$.valuation.quantidadeItensSemCotacao").value(1))
				.andExpect(jsonPath("$.valuation.itensSemCotacao[0].cartaId").value("OP01-015"))
				.andExpect(jsonPath("$.valuation.itensSemCotacao[0].card_name").value("Tony Tony.Chopper"))
				.andExpect(jsonPath("$.itens[?(@.cartaId=='OP01-015')].possuiCotacao", hasItem(false)));

		// RN006: Resumo público oculto por padrão para visitante
		mockMvc.perform(get("/backend/comunidade/colecao-pessoal/perfil/brook/resumo")
						.with(httpBasic("lucas", "lucas")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.visivel").value(false))
				.andExpect(jsonPath("$.resumoPublico").value(false))
				.andExpect(jsonPath("$.progressos").isEmpty())
				.andExpect(jsonPath("$.valuation.valorEstimado").value(0.0));

		// Ativar visibilidade pública -> visitante vê progresso e valuation sem expor itens, itensSemCotacao ou observacoes
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/visibilidade")
						.with(httpBasic("brook", "yohoho")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"resumoPublico":true}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.resumoPublico").value(true));

		mockMvc.perform(get("/backend/comunidade/colecao-pessoal/perfil/brook/resumo")
						.with(httpBasic("lucas", "lucas")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.usuario").value("brook"))
				.andExpect(jsonPath("$.visivel").value(true))
				.andExpect(jsonPath("$.resumoPublico").value(true))
				.andExpect(jsonPath("$.progressos", hasSize(5)))
				.andExpect(jsonPath("$.progressos[0].cartasDistintasPossuidas").value(3))
				.andExpect(jsonPath("$.valuation.valorEstimado").value(156.3))
				.andExpect(jsonPath("$.valuation.parcial").value(true))
				.andExpect(jsonPath("$.valuation.quantidadeItensSemCotacao").value(1))
				.andExpect(jsonPath("$.itens").doesNotExist())
				.andExpect(jsonPath("$.observacoes").doesNotExist())
				.andExpect(jsonPath("$.valuation.itensSemCotacao").doesNotExist());

		// Desativar visibilidade volta a ocultar
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/visibilidade")
						.with(httpBasic("brook", "yohoho")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"resumoPublico":false}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.resumoPublico").value(false));

		mockMvc.perform(get("/backend/comunidade/colecao-pessoal/perfil/brook/resumo")
						.with(httpBasic("lucas", "lucas")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.visivel").value(false))
				.andExpect(jsonPath("$.progressos").isEmpty());

		// RN007: Aviso informativo de posse na wishlist somando idiomas e condições
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/incluir")
						.with(httpBasic("brook", "yohoho")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP01-013","idioma":"Português","condicao":"Near Mint","quantidade":2}
								"""))
				.andExpect(status().isOk());

		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/incluir")
						.with(httpBasic("brook", "yohoho")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP01-013","idioma":"Japonês","condicao":"Played","quantidade":1}
								"""))
				.andExpect(status().isOk());

		mockMvc.perform(get("/backend/comunidade/colecao-pessoal/posse/OP01-013")
						.with(httpBasic("brook", "yohoho")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cartaId").value("OP01-013"))
				.andExpect(jsonPath("$.totalExemplares").value(3))
				.andExpect(jsonPath("$.possuiExemplares").value(true))
				.andExpect(jsonPath("$.mensagem", containsString("3 exemplares")));

		mockMvc.perform(get("/backend/comunidade/colecao-pessoal/posse/OP01-003")
						.with(httpBasic("brook", "yohoho")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cartaId").value("OP01-003"))
				.andExpect(jsonPath("$.totalExemplares").value(0))
				.andExpect(jsonPath("$.possuiExemplares").value(false))
				.andExpect(jsonPath("$.mensagem").doesNotExist());
	}

	@Test
	void limitesObservacoesOverflowECriacaoDeVisibilidadeSemAcervoPrevio() throws Exception {
		registrarUsuario("jinbe", "KnightJinbe", "jinbe@tcghub.com", "fishman");

		// Usuário novo sem ColecaoPessoal prévia consegue ativar resumo público (200 OK)
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/visibilidade")
						.with(httpBasic("jinbe", "fishman")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"resumoPublico":true}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.resumoPublico").value(true))
				.andExpect(jsonPath("$.totalExemplares").value(0));

		mockMvc.perform(get("/backend/comunidade/colecao-pessoal/perfil/jinbe/resumo")
						.with(httpBasic("lucas", "lucas")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.visivel").value(true))
				.andExpect(jsonPath("$.resumoPublico").value(true))
				.andExpect(jsonPath("$.progressos", hasSize(5)))
				.andExpect(jsonPath("$.valuation.valorEstimado").value(0.0));

		// Limite exato de 500 caracteres em observações (200 OK)
		String observacaoLimite = "a".repeat(500);
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/incluir")
						.with(httpBasic("jinbe", "fishman")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP01-016","idioma":"Português","condicao":"Near Mint","quantidade":2147483647,"observacoes":"%s"}
								""".formatted(observacaoLimite)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[0].observacoes").value(observacaoLimite))
				.andExpect(jsonPath("$.itens[0].quantidade").value(Integer.MAX_VALUE));

		// Consolidação acima de Integer.MAX_VALUE deve retornar 422 (não 500)
		mockMvc.perform(post("/backend/comunidade/colecao-pessoal/itens/incluir")
						.with(httpBasic("jinbe", "fishman")).with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"cartaId":"OP01-016","idioma":"Português","condicao":"Near Mint","quantidade":1}
								"""))
				.andExpect(status().isUnprocessableContent());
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

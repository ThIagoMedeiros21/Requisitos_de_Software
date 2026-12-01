package com.cesar.tgchub.tcghub.ui.backend.loja.compra;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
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
class VitrinePublicaControladorTest {
	@Autowired
	private WebApplicationContext context;

	private MockMvc mockMvc;

	@BeforeEach
	void configurar() {
		mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
	}

	@Test
	void vitrinePublicaRetornaBannerSlidesESecoesTematicasParaVisitanteAnonimo() throws Exception {
		mockMvc.perform(get("/backend/loja/vitrine"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.bannerSlides.length()").value(4))
				.andExpect(jsonPath("$.bannerSlides[0].tipo").value("PROMOCAO"))
				.andExpect(jsonPath("$.bannerSlides[0].imagemFundo").value("/banners/promo-grand-line.png"))
				.andExpect(jsonPath("$.bannerSlides[0].ctaLink").value("/catalogo/PRD-OP05-119-NM"))
				.andExpect(jsonPath("$.bannerSlides[1].tipo").value("ABERTURA_VIDEO"))
				.andExpect(jsonPath("$.bannerSlides[1].videoUrl").isNotEmpty())
				.andExpect(jsonPath("$.secoesTematicas.length()").value(4))
				.andExpect(jsonPath("$.secoesTematicas[0].id").value("mais-bem-avaliadas"))
				.andExpect(jsonPath("$.secoesTematicas[2].id").value("waifus"))
				.andExpect(jsonPath("$.secoesTematicas[2].produtos.length()").value(5))
				.andExpect(jsonPath("$.secoesTematicas[3].id").value("selados-e-decks"));
	}

	@Test
	void catalogoFreteEAvaliacoesLeituraSaoPublicosEMutacoesContinuamAutenticadas() throws Exception {
		mockMvc.perform(get("/backend/loja/catalogo/produtos?termo=OP05-119"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.produtos[0].mediaAvaliacao").value(4.5))
				.andExpect(jsonPath("$.produtos[0].quantidadeAvaliacoes").value(2));

		// Resolve tanto PRD-... quanto código da carta OP05-119
		mockMvc.perform(get("/backend/loja/catalogo/produtos/OP05-119"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.produtoId").value("PRD-OP05-119-NM"))
				.andExpect(jsonPath("$.mediaAvaliacao").value(4.5))
				.andExpect(jsonPath("$.quantidadeAvaliacoes").value(2));

		mockMvc.perform(get("/backend/loja/frete/simular?cep=01310-100&pesoGramas=50"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.opcoes").isNotEmpty());

		mockMvc.perform(get("/backend/comunidade/avaliacao-produto/OP05-119/pesquisa"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.resumo.media").value(4.5))
				.andExpect(jsonPath("$.podeAvaliar").value(false))
				.andExpect(jsonPath("$.comprasDoUsuario").isEmpty())
				.andExpect(jsonPath("$.avaliacoes").isNotEmpty());

		// Mutação continua bloqueada para visitante anônimo
		mockMvc.perform(post("/backend/comunidade/avaliacao-produto/OP05-119/avaliar")
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nota\":5}"))
				.andExpect(status().isUnauthorized());
	}
}

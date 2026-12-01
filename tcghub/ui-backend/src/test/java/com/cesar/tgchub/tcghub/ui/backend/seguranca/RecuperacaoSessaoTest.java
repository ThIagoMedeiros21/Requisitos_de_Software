package com.cesar.tgchub.tcghub.ui.backend.seguranca;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class RecuperacaoSessaoTest {
	@Autowired
	private WebApplicationContext contexto;

	private MockMvc mockMvc;

	@BeforeEach
	void configurar() {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(contexto)
				.apply(SecurityMockMvcConfigurers.springSecurity()).build();
	}

	@Test
	void emiteCookieAssinadoERecuperaSessaoAutomaticamenteAposExpiracaoDeJsessionId() throws Exception {
		var resultadoLogin = mockMvc.perform(get("/backend/autenticacao").with(httpBasic("lucas", "lucas")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.usuario").value("lucas"))
				.andReturn();

		var cookieRecuperacao = resultadoLogin.getResponse().getCookie(SegurancaConfiguracao.COOKIE_RECUPERACAO_SESSAO);
		assertThat(cookieRecuperacao).isNotNull();
		assertThat(cookieRecuperacao.isHttpOnly()).isTrue();
		assertThat(cookieRecuperacao.getValue()).isNotBlank();

		// Sem JSESSIONID (simulando expiração ou reinício do servidor), apenas o cookie assinado recupera a sessão.
		mockMvc.perform(get("/backend/autenticacao").cookie(cookieRecuperacao))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.usuario").value("lucas"));

		mockMvc.perform(get("/backend/comunidade/perfil-comunitario/visualizacao").cookie(cookieRecuperacao))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.usuario").value("lucas"));

		// Logout explícito revoga o cookie de recuperação.
		var resultadoLogout = mockMvc.perform(post("/backend/sair").cookie(cookieRecuperacao).with(csrf()))
				.andExpect(status().is2xxSuccessful())
				.andReturn();
		var cookieRevogado = resultadoLogout.getResponse().getCookie(SegurancaConfiguracao.COOKIE_RECUPERACAO_SESSAO);
		assertThat(cookieRevogado).isNotNull();
		assertThat(cookieRevogado.getMaxAge()).isZero();
	}
}

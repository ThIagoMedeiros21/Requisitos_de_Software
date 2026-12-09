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
import org.springframework.mock.web.MockHttpSession;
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

	@Test
	void trocaDeContaViaHttpBasicSubstituiSessaoAnteriorERejeitaSenhaInvalida() throws Exception {
		var loginLucas = mockMvc.perform(get("/backend/autenticacao").with(httpBasic("lucas", "lucas")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.usuario").value("lucas"))
				.andReturn();
		var sessaoLucas = (MockHttpSession) loginLucas.getRequest().getSession(false);
		assertThat(sessaoLucas).isNotNull();

		// Senha errada sobre sessão existente nunca pode reutilizar a autenticação anterior.
		mockMvc.perform(get("/backend/autenticacao").session(sessaoLucas).with(httpBasic("lucas", "senha-errada")))
				.andExpect(status().isUnauthorized());

		// Nova sessão para Lucas seguida de troca direta para Ricardo sem logout prévio.
		var loginLucas2 = mockMvc.perform(get("/backend/autenticacao").with(httpBasic("lucas", "lucas")))
				.andExpect(status().isOk())
				.andReturn();
		var sessaoLucas2 = (MockHttpSession) loginLucas2.getRequest().getSession(false);
		assertThat(sessaoLucas2).isNotNull();

		var trocaRicardo = mockMvc
				.perform(get("/backend/autenticacao").session(sessaoLucas2).with(httpBasic("ricardo", "ricardo")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.usuario").value("ricardo"))
				.andReturn();
		var sessaoRicardo = (MockHttpSession) trocaRicardo.getRequest().getSession(false);
		assertThat(sessaoRicardo).isNotNull();

		mockMvc.perform(get("/backend/comunidade/perfil-comunitario/visualizacao").session(sessaoRicardo))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.usuario").value("ricardo"));

		// Conta administrativa também pode operar ações comunitárias próprias (ex.: amizade).
		mockMvc.perform(get("/backend/autenticacao").with(httpBasic("a", "a")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.usuario").value("a"))
				.andExpect(jsonPath("$.amizade.incluir").value(true))
				.andExpect(jsonPath("$.perfilComunitario.alterar").value(true));
	}
}

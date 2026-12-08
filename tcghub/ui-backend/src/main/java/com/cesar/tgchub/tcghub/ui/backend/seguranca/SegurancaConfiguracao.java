package com.cesar.tgchub.tcghub.ui.backend.seguranca;

import java.io.IOException;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.RememberMeAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.rememberme.RememberMeAuthenticationFilter;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.filter.OncePerRequestFilter;

import com.cesar.tgchub.tcghub.dominio.IUsuarioContaRepositorio;

import dev.sauloaraujo.d5.framework.ui.Backend;
import dev.sauloaraujo.d5.framework.ui.seguranca.SegurancaConfiguracaoAbstrata;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class SegurancaConfiguracao extends SegurancaConfiguracaoAbstrata {
	public static final String COOKIE_RECUPERACAO_SESSAO = "TCGHUB_RECOVERY";
	private static final int VALIDADE_RECUPERACAO_SEGUNDOS = 60 * 60 * 24 * 14;
	private static final String AUTENTICACAO = "/" + Backend.PREFIXO + "autenticacao";
	private static final String CADASTRO = "/" + Backend.PREFIXO + "autenticacao/cadastro";

	private final IUsuarioContaRepositorio contaRepositorio;
	private final String chaveRecuperacao;

	public SegurancaConfiguracao(IUsuarioContaRepositorio contaRepositorio,
			@Value("${tcghub.seguranca.recuperacao-chave:tcghub-session-recovery-2026}") String chaveRecuperacao) {
		this.contaRepositorio = Objects.requireNonNull(contaRepositorio);
		this.chaveRecuperacao = Objects.requireNonNull(chaveRecuperacao);
	}

	@Override
	@Bean
	public SecurityFilterChain filtroSeguranca(HttpSecurity http) {
		Objects.requireNonNull(http);
		var userDetailsService = usuarios();
		var rememberMeServices = criarServicosRecuperacao(userDetailsService);
		var securityContextRepository = new HttpSessionSecurityContextRepository();

		http.csrf(csrf -> csrf.ignoringRequestMatchers(CADASTRO));
		http.rememberMe(rm -> rm.key(chaveRecuperacao).rememberMeServices(rememberMeServices));
		http.logout(logout -> logout.addLogoutHandler(rememberMeServices).deleteCookies("JSESSIONID", "XSRF-TOKEN",
				COOKIE_RECUPERACAO_SESSAO));
		http.addFilterBefore(new LimpezaContextoBasicLoginFiltro(), BasicAuthenticationFilter.class);
		http.addFilterAfter(new EmissorCookieRecuperacaoFiltro(rememberMeServices, securityContextRepository),
				BasicAuthenticationFilter.class);
		http.addFilterAfter(new PersistenciaSessaoRecuperadaFiltro(securityContextRepository),
				RememberMeAuthenticationFilter.class);
		return super.filtroSeguranca(http);
	}

	@Override
	protected void autorizar(
			AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorizacao) {
		Objects.requireNonNull(autorizacao);
		autorizacao.requestMatchers(CADASTRO).permitAll();
		autorizacao.requestMatchers(HttpMethod.GET,
				"/" + Backend.PREFIXO + "loja/vitrine",
				"/" + Backend.PREFIXO + "loja/catalogo/produtos",
				"/" + Backend.PREFIXO + "loja/catalogo/produtos/**",
				"/" + Backend.PREFIXO + "loja/frete/simular",
				"/" + Backend.PREFIXO + "loja/wishlist/publica/*",
				"/" + Backend.PREFIXO + "aviseme/produto/*",
				"/" + Backend.PREFIXO + "comunidade/avaliacao-produto/catalogo",
				"/" + Backend.PREFIXO + "comunidade/avaliacao-produto/*/pesquisa").permitAll();
		autorizacao.requestMatchers(BACKEND).authenticated();
	}

	@Bean
	UserDetailsService usuarios() {
		return identificador -> {
			var conta = contaRepositorio.buscarPorUsuarioOuEmailIgnoreCase(identificador)
					.orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + identificador));
			return User.withUsername(conta.getUsuario().toString()).password(conta.getSenhaHash())
					.authorities(conta.getAutorizacao().name()).build();
		};
	}

	private TokenBasedRememberMeServices criarServicosRecuperacao(UserDetailsService userDetailsService) {
		var services = new TokenBasedRememberMeServices(chaveRecuperacao, userDetailsService);
		services.setCookieName(COOKIE_RECUPERACAO_SESSAO);
		services.setAlwaysRemember(true);
		services.setTokenValiditySeconds(VALIDADE_RECUPERACAO_SEGUNDOS);
		services.setUseSecureCookie(false);
		return services;
	}

	private static boolean ehCabecalhoBasic(HttpServletRequest request) {
		var authHeader = request.getHeader("Authorization");
		return authHeader != null && authHeader.regionMatches(true, 0, "Basic ", 0, 6);
	}

	private static final class LimpezaContextoBasicLoginFiltro extends OncePerRequestFilter {
		@Override
		protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
				FilterChain filterChain) throws ServletException, IOException {
			if (AUTENTICACAO.equals(request.getRequestURI()) && ehCabecalhoBasic(request)) {
				// Garante que uma tentativa explícita de login HTTP Basic sempre valide a credencial
				// enviada e substitua integralmente eventual sessão anterior (troca de conta limpa).
				SecurityContextHolder.clearContext();
				var sessaoAnterior = request.getSession(false);
				if (sessaoAnterior != null) {
					sessaoAnterior.invalidate();
				}
			}
			filterChain.doFilter(request, response);
		}
	}

	private static final class EmissorCookieRecuperacaoFiltro extends OncePerRequestFilter {
		private final TokenBasedRememberMeServices rememberMeServices;
		private final HttpSessionSecurityContextRepository securityContextRepository;

		private EmissorCookieRecuperacaoFiltro(TokenBasedRememberMeServices rememberMeServices,
				HttpSessionSecurityContextRepository securityContextRepository) {
			this.rememberMeServices = Objects.requireNonNull(rememberMeServices);
			this.securityContextRepository = Objects.requireNonNull(securityContextRepository);
		}

		@Override
		protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
				FilterChain filterChain) throws ServletException, IOException {
			var context = SecurityContextHolder.getContext();
			var auth = context.getAuthentication();
			if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)
					&& !(auth instanceof RememberMeAuthenticationToken)
					&& AUTENTICACAO.equals(request.getRequestURI())) {
				if (ehCabecalhoBasic(request)) {
					// Persiste o novo usuário autenticado via HTTP Basic na sessão HTTP atual para que
					// trocas de conta sem logout prévio reflitam imediatamente nas requisições seguintes.
					request.getSession(true);
					securityContextRepository.saveContext(context, request, response);
				} else if (!possuiCookieRecuperacao(request)) {
					// Sessões abertas antes da recuperação existir: o login HTTP Basic já emite o cookie via
					// BasicAuthenticationFilter, então aqui só cobrimos sessões JSESSIONID válidas sem cookie.
					rememberMeServices.loginSuccess(request, response, auth);
				}
			}
			filterChain.doFilter(request, response);
		}

		private static boolean possuiCookieRecuperacao(HttpServletRequest request) {
			var cookies = request.getCookies();
			if (cookies == null) {
				return false;
			}
			for (Cookie cookie : cookies) {
				if (COOKIE_RECUPERACAO_SESSAO.equals(cookie.getName()) && cookie.getValue() != null
						&& !cookie.getValue().isBlank()) {
					return true;
				}
			}
			return false;
		}
	}

	private static final class PersistenciaSessaoRecuperadaFiltro extends OncePerRequestFilter {
		private final HttpSessionSecurityContextRepository securityContextRepository;

		private PersistenciaSessaoRecuperadaFiltro(HttpSessionSecurityContextRepository securityContextRepository) {
			this.securityContextRepository = Objects.requireNonNull(securityContextRepository);
		}

		@Override
		protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
				FilterChain filterChain) throws ServletException, IOException {
			var context = SecurityContextHolder.getContext();
			var auth = context.getAuthentication();
			if (auth instanceof RememberMeAuthenticationToken && auth.isAuthenticated()) {
				// Garante que a sessão HTTP restaurada a partir do cookie assinado persista o contexto.
				request.getSession(true);
				securityContextRepository.saveContext(context, request, response);
			}
			filterChain.doFilter(request, response);
		}
	}
}

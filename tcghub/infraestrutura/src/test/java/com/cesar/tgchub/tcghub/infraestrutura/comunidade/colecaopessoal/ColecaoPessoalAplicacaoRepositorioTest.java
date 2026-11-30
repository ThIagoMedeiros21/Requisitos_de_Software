package com.cesar.tgchub.tcghub.infraestrutura.comunidade.colecaopessoal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.support.GenericBeanDefinition;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.PlatformTransactionManager;

import com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal.ColecaoPessoalAplicacaoServico;
import com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal.ColecaoPessoalConsulta;
import com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal.ColecaoPessoalOrdenacao;
import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoalObserver;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoalServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CondicaoCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.IdiomaCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ItemColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutenticadoExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.SegurancaServico;

@DataJpaTest
class ColecaoPessoalAplicacaoRepositorioTest {
	@Autowired
	private IColecaoPessoalRepositorioJpa repositorioJpa;

	@Autowired
	private ICotacaoReferenciaRepositorioJpa cotacaoRepositorioJpa;

	@Autowired
	private PlatformTransactionManager transactionManager;

	private ColecaoPessoalRepositorio repositorio;
	private ColecaoPessoalAplicacaoRepositorio aplicacaoRepositorio;

	@BeforeEach
	void configurar() {
		repositorio = new ColecaoPessoalRepositorio(repositorioJpa, transactionManager);
		aplicacaoRepositorio = new ColecaoPessoalAplicacaoRepositorio(repositorioJpa);
		SecurityContextHolder.clearContext();
	}

	@AfterEach
	void limparContextoSeguranca() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void pesquisaPorUsuarioVisibilidadeOrdenacaoPaginacaoEQuantidadeItens() {
		var t1 = Instant.parse("2026-10-01T10:00:00Z");
		var t2 = Instant.parse("2026-10-02T10:00:00Z");
		var t3 = Instant.parse("2026-10-03T10:00:00Z");

		repositorio.incluir(ColecaoPessoal.nova(new UsuarioIdentificador("ricardo"), t2)
				.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP01-001"), IdiomaCarta.PORTUGUES,
						CondicaoCarta.MINT, 2, Optional.empty(), t2, t2))
				.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP07-038"), IdiomaCarta.INGLES,
						CondicaoCarta.NEAR_MINT, 1, Optional.empty(), t2, t2))
				.alterarVisibilidade(true, t2));

		repositorio.incluir(ColecaoPessoal.nova(new UsuarioIdentificador("lucas"), t1)
				.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP01-016"), IdiomaCarta.PORTUGUES,
						CondicaoCarta.NEAR_MINT, 1, Optional.empty(), t1, t1))
				.alterarVisibilidade(false, t1));

		repositorio.incluir(ColecaoPessoal.nova(new UsuarioIdentificador("rihanna"), t3).alterarVisibilidade(true, t3));

		var filtrada = aplicacaoRepositorio.pesquisar(
				new ColecaoPessoalConsulta(Optional.of(ColecaoPessoalOrdenacao.USUARIO), Optional.of(false),
						Optional.of(0), Optional.of(10), Optional.of("ri"), Optional.of(true)));

		assertEquals(2, filtrada.getTotal());
		assertEquals("ricardo", filtrada.getProjecoes().get(0).getUsuario().toString());
		assertEquals(2, filtrada.getProjecoes().get(0).getQuantidadeItens());
		assertTrue(filtrada.getProjecoes().get(0).isResumoPublico());
		assertEquals("rihanna", filtrada.getProjecoes().get(1).getUsuario().toString());
		assertEquals(0, filtrada.getProjecoes().get(1).getQuantidadeItens());

		var paginada = aplicacaoRepositorio.pesquisar(
				new ColecaoPessoalConsulta(Optional.of(ColecaoPessoalOrdenacao.ATUALIZADO_EM), Optional.of(true),
						Optional.of(0), Optional.of(1), Optional.empty(), Optional.empty()));
		assertEquals(3, paginada.getTotal());
		assertEquals(1, paginada.getProjecoes().size());
		assertEquals("rihanna", paginada.getProjecoes().get(0).getUsuario().toString());
	}

	@Test
	void escapaCaracteresEspeciaisNoFiltroLikeDeUsuario() {
		var agora = Instant.parse("2026-10-01T10:00:00Z");
		repositorio.incluir(ColecaoPessoal.nova(new UsuarioIdentificador("user_100%"), agora));
		repositorio.incluir(ColecaoPessoal.nova(new UsuarioIdentificador("userA1000"), agora));

		var resultado = aplicacaoRepositorio.pesquisar(new ColecaoPessoalConsulta(
				Optional.of(ColecaoPessoalOrdenacao.IDENTIFICADOR), Optional.empty(), Optional.empty(),
				Optional.empty(), Optional.of("user_100%"), Optional.empty()));

		assertEquals(1, resultado.getTotal());
		assertEquals("user_100%", resultado.getProjecoes().get(0).getUsuario().toString());
	}

	@Test
	void restringeProjecoesPrivadasDeTerceirosQuandoProprietarioVisivelInformado() {
		var agora = Instant.parse("2026-10-01T10:00:00Z");
		repositorio.incluir(ColecaoPessoal.nova(new UsuarioIdentificador("ricardo"), agora).alterarVisibilidade(false, agora));
		repositorio.incluir(ColecaoPessoal.nova(new UsuarioIdentificador("lucas"), agora).alterarVisibilidade(false, agora));
		repositorio.incluir(ColecaoPessoal.nova(new UsuarioIdentificador("rafael"), agora).alterarVisibilidade(false, agora));
		repositorio.incluir(ColecaoPessoal.nova(new UsuarioIdentificador("ana"), agora).alterarVisibilidade(true, agora));

		var semFiltroPublico = aplicacaoRepositorio.pesquisar(new ColecaoPessoalConsulta(
				Optional.of(ColecaoPessoalOrdenacao.USUARIO), Optional.of(false), Optional.of(0), Optional.of(10),
				Optional.empty(), Optional.empty()).comProprietarioVisivel("ricardo"));
		assertEquals(2, semFiltroPublico.getTotal());
		assertEquals("ana", semFiltroPublico.getProjecoes().get(0).getUsuario().toString());
		assertEquals("ricardo", semFiltroPublico.getProjecoes().get(1).getUsuario().toString());

		var apenasPrivadasSemUsuario = aplicacaoRepositorio.pesquisar(new ColecaoPessoalConsulta(
				Optional.of(ColecaoPessoalOrdenacao.USUARIO), Optional.of(false), Optional.of(0), Optional.of(10),
				Optional.empty(), Optional.of(false)).comProprietarioVisivel("ricardo"));
		assertEquals(1, apenasPrivadasSemUsuario.getTotal());
		assertEquals("ricardo", apenasPrivadasSemUsuario.getProjecoes().get(0).getUsuario().toString());

		var privadaDeTerceiro = aplicacaoRepositorio.pesquisar(new ColecaoPessoalConsulta(
				Optional.of(ColecaoPessoalOrdenacao.USUARIO), Optional.of(false), Optional.of(0), Optional.of(10),
				Optional.of("lucas"), Optional.of(false)).comProprietarioVisivel("ricardo"));
		assertEquals(0, privadaDeTerceiro.getTotal());

		var filtroSubstring = aplicacaoRepositorio.pesquisar(new ColecaoPessoalConsulta(
				Optional.of(ColecaoPessoalOrdenacao.USUARIO), Optional.of(false), Optional.of(0), Optional.of(10),
				Optional.of("r"), Optional.empty()).comProprietarioVisivel("ricardo"));
		assertEquals(1, filtroSubstring.getTotal());
		assertEquals("ricardo", filtroSubstring.getProjecoes().get(0).getUsuario().toString());

		var consultaIrrestrita = aplicacaoRepositorio.pesquisar(new ColecaoPessoalConsulta(
				Optional.of(ColecaoPessoalOrdenacao.USUARIO), Optional.of(false), Optional.of(0), Optional.of(10),
				Optional.empty(), Optional.empty()).semRestricaoVisibilidade());
		assertEquals(4, consultaIrrestrita.getTotal());
	}

	@Test
	void aplicacaoServicoIntegradoComSegurancaEAutowireConstructor() {
		var agora = Instant.parse("2026-10-01T10:00:00Z");
		repositorio.incluir(ColecaoPessoal.nova(new UsuarioIdentificador("ricardo"), agora).alterarVisibilidade(false, agora));
		repositorio.incluir(ColecaoPessoal.nova(new UsuarioIdentificador("lucas"), agora).alterarVisibilidade(false, agora));
		repositorio.incluir(ColecaoPessoal.nova(new UsuarioIdentificador("ana"), agora).alterarVisibilidade(true, agora));

		try (var contexto = new GenericApplicationContext()) {
			contexto.registerBean(IColecaoPessoalRepositorioJpa.class, () -> repositorioJpa);
			contexto.registerBean(ICotacaoReferenciaRepositorioJpa.class, () -> cotacaoRepositorioJpa);
			contexto.registerBean(PlatformTransactionManager.class, () -> transactionManager);
			contexto.registerBean(SegurancaServico.class, () -> new SegurancaServico());
			contexto.registerBean(CatalogoCartaInfra.class, () -> new CatalogoCartaInfra());
			contexto.registerBean(ColecaoPessoalObserver.class, () -> new ColecaoPessoalObserver());

			for (var classe : List.of(ColecaoPessoalRepositorio.class, CotacaoReferenciaRepositorio.class,
					ColecaoPessoalAplicacaoRepositorio.class, ColecaoPessoalServico.class,
					ColecaoPessoalAplicacaoServico.class)) {
				var bd = new GenericBeanDefinition();
				bd.setBeanClass(classe);
				bd.setAutowireMode(AbstractBeanDefinition.AUTOWIRE_CONSTRUCTOR);
				contexto.registerBeanDefinition(classe.getSimpleName(), bd);
			}
			contexto.refresh();

			var servicoApp = contexto.getBean(ColecaoPessoalAplicacaoServico.class);
			var consultaPrivadas = new ColecaoPessoalConsulta(Optional.of(ColecaoPessoalOrdenacao.USUARIO),
					Optional.of(false), Optional.of(0), Optional.of(10), Optional.empty(), Optional.of(false));
			var consultaTodas = new ColecaoPessoalConsulta(Optional.of(ColecaoPessoalOrdenacao.USUARIO),
					Optional.of(false), Optional.of(0), Optional.of(10), Optional.empty(), Optional.empty());

			// Não autenticado -> NaoAutenticadoExcecao
			SecurityContextHolder.clearContext();
			assertThrows(NaoAutenticadoExcecao.class, () -> servicoApp.pesquisar(consultaTodas));

			// GUEST sem papel USUARIO/ADMINISTRADOR -> NaoAutorizadoExcecao
			SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("guest", "pw",
					List.of(new SimpleGrantedAuthority("GUEST"))));
			assertThrows(NaoAutorizadoExcecao.class, () -> servicoApp.pesquisar(consultaPrivadas));

			// USUARIO -> vê apenas própria privada + públicas de terceiros
			SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("ricardo",
					"pw", List.of(new SimpleGrantedAuthority(Autorizacao.USUARIO.name()))));
			var resultadoUsuario = servicoApp.pesquisar(consultaTodas);
			assertEquals(2, resultadoUsuario.getTotal());
			assertEquals("ana", resultadoUsuario.getProjecoes().get(0).getUsuario().toString());
			assertEquals("ricardo", resultadoUsuario.getProjecoes().get(1).getUsuario().toString());
			assertEquals(0, servicoApp.pesquisar(new ColecaoPessoalConsulta(Optional.of(ColecaoPessoalOrdenacao.USUARIO),
					Optional.of(false), Optional.of(0), Optional.of(10), Optional.of("lucas"), Optional.of(false)))
					.getTotal());

			// ADMINISTRADOR -> vê todas
			SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("admin",
					"pw", List.of(new SimpleGrantedAuthority(Autorizacao.ADMINISTRADOR.name()))));
			assertEquals(3, servicoApp.pesquisar(consultaTodas).getTotal());
			assertEquals(2, servicoApp.pesquisar(consultaPrivadas).getTotal());
		}
	}
}

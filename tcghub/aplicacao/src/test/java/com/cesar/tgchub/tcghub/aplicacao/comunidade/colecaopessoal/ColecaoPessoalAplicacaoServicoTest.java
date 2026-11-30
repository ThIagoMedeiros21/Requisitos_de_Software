package com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal.spi.IColecaoPessoalAplicacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoalIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoalServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICatalogoCartaConsulta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.IColecaoPessoalObserver;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.IColecaoPessoalRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICotacaoReferenciaRepositorio;

import dev.sauloaraujo.d5.framework.aplicacao.impl.ConsultaResultado;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutenticadoExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

class ColecaoPessoalAplicacaoServicoTest {
	private IColecaoPessoalAplicacaoRepositorio aplicacaoRepositorio;
	private ISegurancaServico segurancaServico;
	private ColecaoPessoalAplicacaoServico aplicacaoServico;

	@BeforeEach
	void configurar() {
		aplicacaoRepositorio = mock(IColecaoPessoalAplicacaoRepositorio.class);
		segurancaServico = mock(ISegurancaServico.class);
		when(segurancaServico.possuiAutorizacao(anyString())).thenCallRealMethod();
		var dominioServico = new ColecaoPessoalServico(segurancaServico, mock(IColecaoPessoalRepositorio.class),
				mock(ICotacaoReferenciaRepositorio.class), mock(ICatalogoCartaConsulta.class),
				mock(IColecaoPessoalObserver.class));
		aplicacaoServico = new ColecaoPessoalAplicacaoServico(aplicacaoRepositorio, dominioServico, segurancaServico);
	}

	@Test
	void pesquisarExigeUsuarioAutenticado() {
		when(segurancaServico.getUsuario()).thenThrow(new NaoAutenticadoExcecao("Usuário não autenticado"));
		var consulta = novaConsulta(Optional.empty(), Optional.empty());

		assertThrows(NaoAutenticadoExcecao.class, () -> aplicacaoServico.pesquisar(consulta));
		verifyNoInteractions(aplicacaoRepositorio);
	}

	@Test
	void pesquisarRejeitaPrincipalSemPapelUsuarioOuAdministrador() {
		when(segurancaServico.getUsuario()).thenReturn("guest");
		when(segurancaServico.getAutorizacoes()).thenReturn(List.of("GUEST"));
		var consulta = novaConsulta(Optional.empty(), Optional.of(false));

		assertThrows(NaoAutorizadoExcecao.class, () -> aplicacaoServico.pesquisar(consulta));
		verifyNoInteractions(aplicacaoRepositorio);
	}

	@Test
	void pesquisarRestringeVisibilidadeAoProprietarioParaUsuarioComum() {
		when(segurancaServico.getUsuario()).thenReturn("ricardo");
		when(segurancaServico.getAutorizacoes()).thenReturn(List.of(Autorizacao.USUARIO.name()));
		var projecao = new ColecaoPessoalProjecao(new ColecaoPessoalIdentificador("1"),
				new UsuarioIdentificador("ricardo"), false, 2, Instant.now(), Instant.now());
		when(aplicacaoRepositorio.pesquisar(any())).thenReturn(new ConsultaResultado<>(List.of(projecao), 1L));

		var resultado = aplicacaoServico.pesquisar(novaConsulta(Optional.of("lucas"), Optional.of(false)));

		assertEquals(1, resultado.getTotal());
		var captor = ArgumentCaptor.forClass(ColecaoPessoalConsulta.class);
		verify(aplicacaoRepositorio).pesquisar(captor.capture());
		assertEquals(Optional.of("ricardo"), captor.getValue().getProprietarioVisivel());
		assertEquals(Optional.of("lucas"), captor.getValue().getUsuario());
		assertEquals(Optional.of(false), captor.getValue().getResumoPublico());
	}

	@Test
	void pesquisarPermiteConsultaIrrestritaParaAdministrador() {
		when(segurancaServico.getUsuario()).thenReturn("admin");
		when(segurancaServico.getAutorizacoes()).thenReturn(List.of(Autorizacao.ADMINISTRADOR.name()));
		when(aplicacaoRepositorio.pesquisar(any())).thenReturn(new ConsultaResultado<>(List.of(), 0L));

		var consultaComRestricaoForjada = novaConsulta(Optional.empty(), Optional.of(false))
				.comProprietarioVisivel("outro");
		aplicacaoServico.pesquisar(consultaComRestricaoForjada);

		var captor = ArgumentCaptor.forClass(ColecaoPessoalConsulta.class);
		verify(aplicacaoRepositorio).pesquisar(captor.capture());
		assertEquals(Optional.empty(), captor.getValue().getProprietarioVisivel());
	}

	private static ColecaoPessoalConsulta novaConsulta(Optional<String> usuario, Optional<Boolean> resumoPublico) {
		return new ColecaoPessoalConsulta(Optional.of(ColecaoPessoalOrdenacao.USUARIO), Optional.of(false),
				Optional.of(0), Optional.of(10), usuario, resumoPublico);
	}
}

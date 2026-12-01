package com.cesar.tgchub.tcghub.dominio.adm.abertura;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.adm.abertura.spi.IAnimeThemesConsulta;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

class AnimeThemesCatalogoProxyTest {
	@Test
	void bloqueiaUsuarioSemAutorizacaoDeAdministrador() {
		var seguranca = mock(ISegurancaServico.class);
		when(seguranca.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenReturn(false);
		var consulta = mock(IAnimeThemesConsulta.class);

		var proxy = new AnimeThemesCatalogoProxy(seguranca, consulta);
		assertThrows(NaoAutorizadoExcecao.class, () -> proxy.pesquisar("We Are"));
	}

	@Test
	void fazCacheEFiltraPorNumeroSlugNomeEArtista() {
		var seguranca = mock(ISegurancaServico.class);
		when(seguranca.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenReturn(true);
		var consulta = mock(IAnimeThemesConsulta.class);
		when(consulta.listarAberturasOnePiece()).thenReturn(List.of(
				new AberturaCatalogoExterno(1, "We Are!", "Hiroshi Kitadani", "1 a 47", "https://img/1.jpg",
						"https://v.animethemes.moe/OnePiece-OP1.webm", AberturaCatalogoExterno.ORIGEM_API),
				new AberturaCatalogoExterno(20, "Hope", "Namie Amuro", "807 a 855", "https://img/20.jpg",
						"https://v.animethemes.moe/OnePiece-OP20.webm", AberturaCatalogoExterno.ORIGEM_API)));

		var clock = Clock.fixed(Instant.parse("2026-12-01T12:00:00Z"), ZoneOffset.UTC);
		var proxy = new AnimeThemesCatalogoProxy(seguranca, consulta, clock, Duration.ofMinutes(15));

		var porSlug = proxy.pesquisar("OP20");
		assertEquals(1, porSlug.size());
		assertEquals("Hope", porSlug.getFirst().getNome());

		var porArtista = proxy.pesquisar("Kitadani");
		assertEquals(1, porArtista.size());
		assertEquals(1, porArtista.getFirst().getNumero());

		verify(consulta, times(1)).listarAberturasOnePiece();
	}

	@Test
	void usaFallbackCanonicoQuandoConsultaExternaFalha() {
		var seguranca = mock(ISegurancaServico.class);
		when(seguranca.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenReturn(true);
		var consulta = mock(IAnimeThemesConsulta.class);
		when(consulta.listarAberturasOnePiece()).thenThrow(new RuntimeException("Timeout AnimeThemes"));

		var proxy = new AnimeThemesCatalogoProxy(seguranca, consulta);
		var resultados = proxy.pesquisar("UUUUUS");
		assertFalse(resultados.isEmpty());
		assertEquals(26, resultados.getFirst().getNumero());
		assertEquals(AberturaCatalogoExterno.ORIGEM_FALLBACK, resultados.getFirst().getOrigem());
		assertTrue(resultados.getFirst().getVideo().contains("OnePiece-OP26.webm"));
	}
}

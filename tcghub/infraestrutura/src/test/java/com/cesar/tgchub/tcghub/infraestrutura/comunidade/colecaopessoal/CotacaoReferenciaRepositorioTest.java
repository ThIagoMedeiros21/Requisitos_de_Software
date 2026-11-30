package com.cesar.tgchub.tcghub.infraestrutura.comunidade.colecaopessoal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CondicaoCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CotacaoReferencia;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CotacaoReferenciaIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.IdiomaCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

@DataJpaTest
class CotacaoReferenciaRepositorioTest {
	@Autowired
	private ICotacaoReferenciaRepositorioJpa repositorioJpa;

	private CotacaoReferenciaRepositorio repositorio;

	@BeforeEach
	void configurar() {
		repositorio = new CotacaoReferenciaRepositorio(repositorioJpa);
	}

	@Test
	void incluiBuscaAlteraListaEExcluiCotacao() {
		var t1 = Instant.parse("2026-10-01T10:00:00Z");
		var t2 = Instant.parse("2026-10-01T12:00:00Z");

		var c1 = repositorio.incluir(new CotacaoReferencia(Optional.empty(), new CartaIdentificador("OP07-038"),
				IdiomaCarta.PORTUGUES, CondicaoCarta.NEAR_MINT, new BigDecimal("80.00"), t1));
		var c2 = repositorio.incluir(new CotacaoReferencia(Optional.empty(), new CartaIdentificador("OP01-016"),
				IdiomaCarta.PORTUGUES, CondicaoCarta.NEAR_MINT, new BigDecimal("50.00"), t1));

		var id1 = c1.getIdentificador().orElseThrow();
		assertTrue(repositorio.existePorIdentificador(id1));
		assertTrue(repositorio.existePorChave(new CartaIdentificador("OP07-038"), IdiomaCarta.PORTUGUES,
				CondicaoCarta.NEAR_MINT));

		var buscada = repositorio.buscarPorChave(new CartaIdentificador("OP07-038"), IdiomaCarta.PORTUGUES,
				CondicaoCarta.NEAR_MINT);
		assertEquals(0, new BigDecimal("80.00").compareTo(buscada.getValorReferencia()));
		assertEquals(2, buscada.getValorReferencia().scale());

		var atualizada = buscada.atualizarValor(new BigDecimal("95.5"), t2);
		repositorio.alterar(atualizada);
		repositorioJpa.flush();

		var recarregada = repositorio.buscarPorIdentificador(id1);
		assertEquals(0, new BigDecimal("95.50").compareTo(recarregada.getValorReferencia()));
		assertEquals(2, recarregada.getValorReferencia().scale());
		assertEquals(t2, recarregada.getAtualizadoEm());

		var todas = repositorio.listarTodas();
		assertEquals(2, todas.size());
		assertEquals("OP01-016", todas.get(0).getCarta().toString());
		assertEquals("OP07-038", todas.get(1).getCarta().toString());

		repositorio.excluir(c2.getIdentificador().orElseThrow());
		repositorioJpa.flush();
		assertEquals(1, repositorio.listarTodas().size());
	}

	@Test
	void validaExistenciaIgnorandoIdentificadorEIdentificadoresInvalidos() {
		var agora = Instant.parse("2026-10-01T10:00:00Z");
		var c1 = repositorio.incluir(new CotacaoReferencia(Optional.empty(), new CartaIdentificador("OP01-001"),
				IdiomaCarta.PORTUGUES, CondicaoCarta.MINT, new BigDecimal("70.00"), agora));
		var c2 = repositorio.incluir(new CotacaoReferencia(Optional.empty(), new CartaIdentificador("OP01-003"),
				IdiomaCarta.INGLES, CondicaoCarta.NEAR_MINT, new BigDecimal("140.00"), agora));

		var id1 = c1.getIdentificador().orElseThrow();
		var id2 = c2.getIdentificador().orElseThrow();

		assertFalse(repositorio.existePorChave(new CartaIdentificador("OP01-001"), IdiomaCarta.PORTUGUES,
				CondicaoCarta.MINT, Optional.of(id1)));
		assertTrue(repositorio.existePorChave(new CartaIdentificador("OP01-001"), IdiomaCarta.PORTUGUES,
				CondicaoCarta.MINT, Optional.of(id2)));
		assertTrue(repositorio.existePorChave(new CartaIdentificador("OP01-001"), IdiomaCarta.PORTUGUES,
				CondicaoCarta.MINT, Optional.empty()));

		assertFalse(repositorio.existePorIdentificador(new CotacaoReferenciaIdentificador("nao-numerico")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new CotacaoReferenciaIdentificador("nao-numerico")));
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorChave(
				new CartaIdentificador("OP99-999"), IdiomaCarta.JAPONES, CondicaoCarta.PLAYED));
	}

	@Test
	void rejeitaChaveDuplicadaNoBancoDeDados() {
		var agora = Instant.parse("2026-10-01T10:00:00Z");
		repositorio.incluir(new CotacaoReferencia(Optional.empty(), new CartaIdentificador("OP01-001"),
				IdiomaCarta.PORTUGUES, CondicaoCarta.NEAR_MINT, new BigDecimal("68.90"), agora));

		var duplicada = new CotacaoReferenciaJpa(null, "OP01-001", IdiomaCarta.PORTUGUES, CondicaoCarta.NEAR_MINT,
				new BigDecimal("70.00"), agora);
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa.saveAndFlush(duplicada));
	}
}

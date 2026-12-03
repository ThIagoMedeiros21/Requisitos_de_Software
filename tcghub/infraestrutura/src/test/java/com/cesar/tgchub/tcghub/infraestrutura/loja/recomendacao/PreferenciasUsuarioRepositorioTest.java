package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.CorId;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.FaixaPreco;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PreferenciasUsuario;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PreferenciasUsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.RaridadeId;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.TipoCartaId;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

@DataJpaTest
class PreferenciasUsuarioRepositorioTest {
	@Autowired
	private IPreferenciasUsuarioRepositorioJpa repositorioJpa;

	@Autowired
	private PlatformTransactionManager transactionManager;

	private PreferenciasUsuarioRepositorio repositorio;

	@BeforeEach
	void configurar() {
		repositorio = new PreferenciasUsuarioRepositorio(repositorioJpa, transactionManager);
	}

	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	void persisteAtualizaTodasAsListasLazyEExcluiSemTransacaoExterna() {
		assertFalse(TransactionSynchronizationManager.isActualTransactionActive());

		var usuario = new UsuarioIdentificador("pref_sem_tx");
		if (repositorio.existePorUsuario(usuario)) {
			repositorio.excluir(repositorio.buscarPorUsuario(usuario).getIdentificador().orElseThrow());
		}

		var t0 = Instant.parse("2026-12-01T10:00:00Z");
		var t1 = Instant.parse("2026-12-01T10:15:00Z");
		var t2 = Instant.parse("2026-12-01T10:30:00Z");

		var nova = new PreferenciasUsuario(Optional.empty(), usuario,
				List.of(new ColecaoIdentificador("OP-01"), new ColecaoIdentificador("OP-02")),
				List.of(new CorId("Vermelho"), new CorId("Verde")),
				List.of(new TipoCartaId("Leader"), new TipoCartaId("Character")),
				List.of(new RaridadeId("SR"), new RaridadeId("SEC")),
				Optional.of(new FaixaPreco(new BigDecimal("10.00"), new BigDecimal("80.00"))), t0, t0);

		var salva = repositorio.incluir(nova);
		var id = salva.getIdentificador().orElseThrow();

		try {
			assertTrue(repositorio.existePorIdentificador(id));
			assertTrue(repositorio.existePorUsuario(usuario));

			var recarregadaPorId = repositorio.buscarPorIdentificador(id);
			assertEquals(2, recarregadaPorId.getColecoes().size());
			assertEquals(2, recarregadaPorId.getCores().size());
			assertEquals(2, recarregadaPorId.getTipos().size());
			assertEquals(2, recarregadaPorId.getRaridades().size());
			assertEquals(new BigDecimal("10.00"), recarregadaPorId.getFaixaPreco().orElseThrow().getMinimo());

			var atualizada = recarregadaPorId.atualizar(
					List.of(new ColecaoIdentificador("OP-05"), new ColecaoIdentificador("OP-01")),
					List.of(new CorId("Azul")),
					List.of(new TipoCartaId("Event"), new TipoCartaId("Stage"), new TipoCartaId("Character")),
					List.of(new RaridadeId("L")),
					Optional.of(new FaixaPreco(new BigDecimal("20.00"), new BigDecimal("100.00"))), t1);
			repositorio.alterar(atualizada);

			var recarregadaPorUsuario = repositorio.buscarPorUsuario(usuario);
			assertEquals(List.of(new ColecaoIdentificador("OP-05"), new ColecaoIdentificador("OP-01")),
					recarregadaPorUsuario.getColecoes());
			assertEquals(List.of(new CorId("Azul")), recarregadaPorUsuario.getCores());
			assertEquals(3, recarregadaPorUsuario.getTipos().size());
			assertEquals(List.of(new RaridadeId("L")), recarregadaPorUsuario.getRaridades());
			assertEquals(new BigDecimal("100.00"), recarregadaPorUsuario.getFaixaPreco().orElseThrow().getMaximo());

			var semFaixa = recarregadaPorUsuario.removerFaixaPreco(t2);
			repositorio.alterar(semFaixa);
			assertTrue(repositorio.buscarPorIdentificador(id).getFaixaPreco().isEmpty());

			repositorio.excluir(id);
			assertFalse(repositorio.existePorIdentificador(id));
			assertFalse(repositorio.existePorUsuario(usuario));
			assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(id));
			assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorUsuario(usuario));
		} finally {
			if (repositorio.existePorIdentificador(id)) {
				repositorio.excluir(id);
			}
		}
	}

	@Test
	void garanteRestricaoUnicaUsuarioEIdentificadorInexistente() {
		assertFalse(repositorio.existePorIdentificador(new PreferenciasUsuarioIdentificador("nao-numerico")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new PreferenciasUsuarioIdentificador("nao-numerico")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorUsuario(new UsuarioIdentificador("inexistente")));

		var agora = Instant.parse("2026-12-01T10:00:00Z");
		repositorio.incluir(PreferenciasUsuario.vazia(new UsuarioIdentificador("u_dup"), agora));
		assertThrows(DataIntegrityViolationException.class,
				() -> repositorioJpa.saveAndFlush(new PreferenciasUsuarioJpa(null, "u_dup", null, null, agora, agora)));
	}

	@Test
	void garanteRestricaoUnicaIndiceColecao() {
		var agora = Instant.parse("2026-12-01T10:00:00Z");
		var dupIndiceColecao = new PreferenciasUsuarioJpa(null, "u_idx_col", null, null, agora, agora);
		dupIndiceColecao.getColecoes().add(new PreferenciaColecaoJpa(dupIndiceColecao, 0, "OP-01"));
		dupIndiceColecao.getColecoes().add(new PreferenciaColecaoJpa(dupIndiceColecao, 0, "OP-02"));
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa.saveAndFlush(dupIndiceColecao));
	}

	@Test
	void garanteRestricaoUnicaValorColecao() {
		var agora = Instant.parse("2026-12-01T10:00:00Z");
		var dupValorColecao = new PreferenciasUsuarioJpa(null, "u_val_col", null, null, agora, agora);
		dupValorColecao.getColecoes().add(new PreferenciaColecaoJpa(dupValorColecao, 0, "OP-01"));
		dupValorColecao.getColecoes().add(new PreferenciaColecaoJpa(dupValorColecao, 1, "OP-01"));
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa.saveAndFlush(dupValorColecao));
	}

	@Test
	void garanteRestricaoUnicaIndiceCor() {
		var agora = Instant.parse("2026-12-01T10:00:00Z");
		var dupIndiceCor = new PreferenciasUsuarioJpa(null, "u_idx_cor", null, null, agora, agora);
		dupIndiceCor.getCores().add(new PreferenciaCorJpa(dupIndiceCor, 0, "Vermelho"));
		dupIndiceCor.getCores().add(new PreferenciaCorJpa(dupIndiceCor, 0, "Azul"));
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa.saveAndFlush(dupIndiceCor));
	}

	@Test
	void garanteRestricaoUnicaValorTipo() {
		var agora = Instant.parse("2026-12-01T10:00:00Z");
		var dupValorTipo = new PreferenciasUsuarioJpa(null, "u_val_tipo", null, null, agora, agora);
		dupValorTipo.getTipos().add(new PreferenciaTipoJpa(dupValorTipo, 0, "Leader"));
		dupValorTipo.getTipos().add(new PreferenciaTipoJpa(dupValorTipo, 1, "Leader"));
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa.saveAndFlush(dupValorTipo));
	}

	@Test
	void garanteRestricaoUnicaValorRaridade() {
		var agora = Instant.parse("2026-12-01T10:00:00Z");
		var dupValorRaridade = new PreferenciasUsuarioJpa(null, "u_val_rar", null, null, agora, agora);
		dupValorRaridade.getRaridades().add(new PreferenciaRaridadeJpa(dupValorRaridade, 0, "SR"));
		dupValorRaridade.getRaridades().add(new PreferenciaRaridadeJpa(dupValorRaridade, 1, "SR"));
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa.saveAndFlush(dupValorRaridade));
	}
}

package com.cesar.tgchub.tcghub.infraestrutura.comunidade.colecaopessoal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.support.GenericBeanDefinition;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoalIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CondicaoCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.IdiomaCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ItemColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

@DataJpaTest
class ColecaoPessoalRepositorioTest {
	@Autowired
	private IColecaoPessoalRepositorioJpa repositorioJpa;

	@Autowired
	private PlatformTransactionManager transactionManager;

	private ColecaoPessoalRepositorio repositorio;

	@BeforeEach
	void configurar() {
		repositorio = new ColecaoPessoalRepositorio(repositorioJpa, transactionManager);
	}

	@Test
	void incluiBuscaEExcluiColecaoComItensEObservacoes() {
		var t1 = Instant.parse("2026-10-01T10:00:00Z");
		var t2 = Instant.parse("2026-10-01T11:00:00Z");
		var colecao = ColecaoPessoal.nova(new UsuarioIdentificador("ricardo"), t1)
				.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP01-016"), IdiomaCarta.PORTUGUES,
						CondicaoCarta.NEAR_MINT, 2, Optional.of("Foil sem marcas"), t1, t1))
				.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP07-038"), IdiomaCarta.INGLES,
						CondicaoCarta.MINT, 1, Optional.empty(), t2, t2))
				.alterarVisibilidade(true, t2);

		var salva = repositorio.incluir(colecao);
		var id = salva.getIdentificador().orElseThrow();

		assertTrue(repositorio.existePorIdentificador(id));
		assertTrue(repositorio.existePorUsuario(new UsuarioIdentificador("ricardo")));

		var porId = repositorio.buscarPorIdentificador(id);
		assertEquals("ricardo", porId.getUsuario().toString());
		assertTrue(porId.isResumoPublico());
		assertEquals(2, porId.getItens().size());
		assertEquals(Optional.of("Foil sem marcas"), porId.getItens().get(0).getObservacoes());
		assertEquals(Optional.empty(), porId.getItens().get(1).getObservacoes());

		var porUsuario = repositorio.buscarPorUsuario(new UsuarioIdentificador("ricardo"));
		assertEquals(id, porUsuario.getIdentificador().orElseThrow());
		assertEquals(3, porUsuario.contarTotalExemplares());

		repositorio.excluir(id);
		repositorioJpa.flush();
		assertFalse(repositorio.existePorIdentificador(id));
		assertFalse(repositorio.existePorUsuario(new UsuarioIdentificador("ricardo")));
	}

	@Test
	void trataIdentificadorNaoNumericoEInexistente() {
		assertFalse(repositorio.existePorIdentificador(new ColecaoPessoalIdentificador("abc")));
		assertFalse(repositorio.existePorIdentificador(new ColecaoPessoalIdentificador("999")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new ColecaoPessoalIdentificador("abc")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new ColecaoPessoalIdentificador("999")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorUsuario(new UsuarioIdentificador("inexistente")));
	}

	@Test
	void consolidaAlteraERemoveItensSemViolacaoDeIndicesOuChavesUnicas() {
		var t1 = Instant.parse("2026-10-01T10:00:00Z");
		var t2 = Instant.parse("2026-10-01T10:30:00Z");
		var t3 = Instant.parse("2026-10-01T11:00:00Z");

		var inicial = ColecaoPessoal.nova(new UsuarioIdentificador("lucas"), t1)
				.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP01-016"), IdiomaCarta.PORTUGUES,
						CondicaoCarta.NEAR_MINT, 2, Optional.empty(), t1, t1))
				.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP01-016"), IdiomaCarta.INGLES,
						CondicaoCarta.NEAR_MINT, 1, Optional.empty(), t1, t1))
				.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP01-001"), IdiomaCarta.PORTUGUES,
						CondicaoCarta.MINT, 1, Optional.of("Líder"), t1, t1));

		var salva = repositorio.incluir(inicial);
		var id = salva.getIdentificador().orElseThrow();

		// Consolida OP01-016 PT/NM (2 + 3 = 5), remove o segundo item (IN/NM) zerando, e adiciona novo
		var atualizada = salva
				.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP01-016"), IdiomaCarta.PORTUGUES,
						CondicaoCarta.NEAR_MINT, 3, Optional.of("Consolidada"), t2, t2))
				.alterarItem(new CartaIdentificador("OP01-016"), IdiomaCarta.INGLES, CondicaoCarta.NEAR_MINT, 0,
						Optional.empty(), t2)
				.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP05-119"), IdiomaCarta.JAPONES,
						CondicaoCarta.PLAYED, 1, Optional.empty(), t3, t3));

		repositorio.alterar(atualizada);
		repositorioJpa.flush();

		var recarregada = repositorio.buscarPorIdentificador(id);
		assertEquals(3, recarregada.getItens().size());
		assertEquals(5, recarregada.buscarItem(new CartaIdentificador("OP01-016"), IdiomaCarta.PORTUGUES,
				CondicaoCarta.NEAR_MINT).orElseThrow().getQuantidade());
		assertTrue(recarregada.buscarItem(new CartaIdentificador("OP01-016"), IdiomaCarta.INGLES,
				CondicaoCarta.NEAR_MINT).isEmpty());
		assertEquals(1, recarregada.buscarItem(new CartaIdentificador("OP05-119"), IdiomaCarta.JAPONES,
				CondicaoCarta.PLAYED).orElseThrow().getQuantidade());
	}

	@Test
	void garanteRestricoesUnicasNoBancoDeDados() {
		var agora = Instant.parse("2026-10-01T10:00:00Z");
		repositorio.incluir(ColecaoPessoal.nova(new UsuarioIdentificador("u1"), agora));

		var usuarioDuplicado = new ColecaoPessoalJpa(null, "u1", false, agora, agora);
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa.saveAndFlush(usuarioDuplicado));

		var colecaoComIndiceDuplicado = new ColecaoPessoalJpa(null, "u2", false, agora, agora);
		colecaoComIndiceDuplicado.getItens().add(new ItemColecaoPessoalJpa(colecaoComIndiceDuplicado, 0, "OP01-001",
				IdiomaCarta.PORTUGUES, CondicaoCarta.MINT, 1, null, agora, agora));
		colecaoComIndiceDuplicado.getItens().add(new ItemColecaoPessoalJpa(colecaoComIndiceDuplicado, 0, "OP01-003",
				IdiomaCarta.PORTUGUES, CondicaoCarta.MINT, 1, null, agora, agora));
		assertThrows(DataIntegrityViolationException.class,
				() -> repositorioJpa.saveAndFlush(colecaoComIndiceDuplicado));

		var colecaoComChaveItemDuplicada = new ColecaoPessoalJpa(null, "u3", false, agora, agora);
		colecaoComChaveItemDuplicada.getItens().add(new ItemColecaoPessoalJpa(colecaoComChaveItemDuplicada, 0, "OP01-001",
				IdiomaCarta.PORTUGUES, CondicaoCarta.MINT, 1, null, agora, agora));
		colecaoComChaveItemDuplicada.getItens().add(new ItemColecaoPessoalJpa(colecaoComChaveItemDuplicada, 1, "OP01-001",
				IdiomaCarta.PORTUGUES, CondicaoCarta.MINT, 2, null, agora, agora));
		assertThrows(DataIntegrityViolationException.class,
				() -> repositorioJpa.saveAndFlush(colecaoComChaveItemDuplicada));
	}

	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	void alteraEConsolidaColecaoNaoVaziaSemTransacaoExternaSemColisaoDeIndice() {
		assertFalse(TransactionSynchronizationManager.isActualTransactionActive());

		var t1 = Instant.parse("2026-10-01T10:00:00Z");
		var t2 = Instant.parse("2026-10-01T10:30:00Z");
		var t3 = Instant.parse("2026-10-01T11:00:00Z");

		var usuario = new UsuarioIdentificador("sem_tx_externa");
		if (repositorio.existePorUsuario(usuario)) {
			repositorio.excluir(repositorio.buscarPorUsuario(usuario).getIdentificador().orElseThrow());
		}

		var inicial = ColecaoPessoal.nova(usuario, t1)
				.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP01-016"), IdiomaCarta.PORTUGUES,
						CondicaoCarta.NEAR_MINT, 2, Optional.empty(), t1, t1))
				.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP01-016"), IdiomaCarta.INGLES,
						CondicaoCarta.NEAR_MINT, 1, Optional.empty(), t1, t1))
				.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP01-001"), IdiomaCarta.PORTUGUES,
						CondicaoCarta.MINT, 1, Optional.of("Líder"), t1, t1));

		var salva = repositorio.incluir(inicial);
		var id = salva.getIdentificador().orElseThrow();

		try {
			// Remove índices 0 e 1 (desloca índice 2 -> 0) e adiciona novo item no índice 1 sem transação externa
			var aposDeslocamento = salva
					.removerCarta(new CartaIdentificador("OP01-016"), IdiomaCarta.PORTUGUES, CondicaoCarta.NEAR_MINT, t2)
					.removerCarta(new CartaIdentificador("OP01-016"), IdiomaCarta.INGLES, CondicaoCarta.NEAR_MINT, t2)
					.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP05-119"), IdiomaCarta.JAPONES,
							CondicaoCarta.PLAYED, 1, Optional.empty(), t2, t2));

			repositorio.alterar(aposDeslocamento);

			var recarregada1 = repositorio.buscarPorIdentificador(id);
			assertEquals(2, recarregada1.getItens().size());
			assertEquals("OP01-001", recarregada1.getItens().get(0).getCarta().toString());
			assertEquals("OP05-119", recarregada1.getItens().get(1).getCarta().toString());

			// Consolida item existente e alterna visibilidade em coleção não vazia sem transação externa
			var aposConsolidacaoEVisibilidade = recarregada1
					.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP01-001"), IdiomaCarta.PORTUGUES,
							CondicaoCarta.MINT, 2, Optional.of("Atualizada"), t3, t3))
					.alterarVisibilidade(true, t3);

			repositorio.alterar(aposConsolidacaoEVisibilidade);

			var recarregada2 = repositorio.buscarPorIdentificador(id);
			assertTrue(recarregada2.isResumoPublico());
			assertEquals(3, recarregada2.buscarItem(new CartaIdentificador("OP01-001"), IdiomaCarta.PORTUGUES,
					CondicaoCarta.MINT).orElseThrow().getQuantidade());
		} finally {
			if (repositorio.existePorIdentificador(id)) {
				repositorio.excluir(id);
			}
		}
	}

	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	void autowireConstructorSelecionaConstrutorTransacionalEAtualizaSemTransacaoExterna() {
		assertFalse(TransactionSynchronizationManager.isActualTransactionActive());

		try (var contexto = new GenericApplicationContext()) {
			contexto.registerBean(IColecaoPessoalRepositorioJpa.class, () -> repositorioJpa);
			contexto.registerBean(PlatformTransactionManager.class, () -> transactionManager);

			var bd = new GenericBeanDefinition();
			bd.setBeanClass(ColecaoPessoalRepositorio.class);
			bd.setAutowireMode(AbstractBeanDefinition.AUTOWIRE_CONSTRUCTOR);
			contexto.registerBeanDefinition("colecaoPessoalRepositorio", bd);
			contexto.refresh();

			var beanRepo = contexto.getBean(ColecaoPessoalRepositorio.class);
			var t1 = Instant.parse("2026-10-01T10:00:00Z");
			var t2 = Instant.parse("2026-10-01T10:30:00Z");
			var usuario = new UsuarioIdentificador("autowire_sem_tx");
			if (beanRepo.existePorUsuario(usuario)) {
				beanRepo.excluir(beanRepo.buscarPorUsuario(usuario).getIdentificador().orElseThrow());
			}

			var salva = beanRepo.incluir(ColecaoPessoal.nova(usuario, t1)
					.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP01-001"), IdiomaCarta.PORTUGUES,
							CondicaoCarta.MINT, 1, Optional.empty(), t1, t1)));
			var id = salva.getIdentificador().orElseThrow();
			try {
				beanRepo.alterar(salva.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP01-001"),
						IdiomaCarta.PORTUGUES, CondicaoCarta.MINT, 2, Optional.of("DI"), t2, t2)));
				var recarregada = beanRepo.buscarPorIdentificador(id);
				assertEquals(3, recarregada.buscarItem(new CartaIdentificador("OP01-001"), IdiomaCarta.PORTUGUES,
						CondicaoCarta.MINT).orElseThrow().getQuantidade());
			} finally {
				if (beanRepo.existePorIdentificador(id)) {
					beanRepo.excluir(id);
				}
			}
		}
	}
}

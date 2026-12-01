package com.cesar.tgchub.tcghub.infraestrutura.loja.carrinho;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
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
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.Carrinho;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.CarrinhoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

@DataJpaTest
class CarrinhoRepositorioTest {
	@Autowired
	private ICarrinhoRepositorioJpa repositorioJpa;

	@Autowired
	private PlatformTransactionManager transactionManager;

	private CarrinhoRepositorio repositorio;

	@BeforeEach
	void configurar() {
		repositorio = new CarrinhoRepositorio(repositorioJpa, transactionManager);
	}

	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	void incluiConsolidaRemoveELimpaItensSemTransacaoExterna() {
		assertFalse(TransactionSynchronizationManager.isActualTransactionActive());

		var usuario = new UsuarioIdentificador("carrinho_sem_tx");
		if (repositorio.existePorUsuario(usuario)) {
			repositorio.excluir(repositorio.buscarPorUsuario(usuario).getIdentificador().orElseThrow());
		}

		var t1 = Instant.parse("2026-11-30T10:00:00Z");
		var t2 = Instant.parse("2026-11-30T10:10:00Z");
		var salvo = repositorio.incluir(Carrinho.novo(usuario, t1)
				.adicionarProduto(new ProdutoIdentificador("PRD-OP01-003-NM"), 2, t1)
				.adicionarProduto(new ProdutoIdentificador("PRD-OP05-119-NM"), 1, t1));
		var id = salvo.getIdentificador().orElseThrow();

		try {
			var alterado = salvo.adicionarProduto(new ProdutoIdentificador("PRD-OP01-003-NM"), 1, t2)
					.removerProduto(new ProdutoIdentificador("PRD-OP05-119-NM"), t2)
					.adicionarProduto(new ProdutoIdentificador("PRD-DECK-ST01"), 1, t2);
			repositorio.alterar(alterado);

			var recarregado = repositorio.buscarPorUsuario(usuario);
			assertEquals(2, recarregado.getItens().size());
			assertEquals(3, recarregado.quantidadeDoProduto(new ProdutoIdentificador("PRD-OP01-003-NM")));
			assertEquals(1, recarregado.quantidadeDoProduto(new ProdutoIdentificador("PRD-DECK-ST01")));

			repositorio.alterar(recarregado.limpar(t2));
			assertTrue(repositorio.buscarPorIdentificador(id).getItens().isEmpty());
		} finally {
			if (repositorio.existePorIdentificador(id)) {
				repositorio.excluir(id);
			}
		}
	}

	@Test
	void garanteRestricoesUnicasEIdentificadorInexistente() {
		assertFalse(repositorio.existePorIdentificador(new CarrinhoIdentificador("abc")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorUsuario(new UsuarioIdentificador("inexistente")));

		var agora = Instant.parse("2026-11-30T10:00:00Z");
		repositorio.incluir(Carrinho.novo(new UsuarioIdentificador("u_dup"), agora));
		assertThrows(DataIntegrityViolationException.class,
				() -> repositorioJpa.saveAndFlush(new CarrinhoJpa(null, "u_dup", agora)));

		var dupIndice = new CarrinhoJpa(null, "u_idx", agora);
		dupIndice.getItens().add(new ItemCarrinhoJpa(dupIndice, 0, "PRD-1", 1));
		dupIndice.getItens().add(new ItemCarrinhoJpa(dupIndice, 0, "PRD-2", 1));
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa.saveAndFlush(dupIndice));

		var dupProduto = new CarrinhoJpa(null, "u_prod", agora);
		dupProduto.getItens().add(new ItemCarrinhoJpa(dupProduto, 0, "PRD-1", 1));
		dupProduto.getItens().add(new ItemCarrinhoJpa(dupProduto, 1, "PRD-1", 2));
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa.saveAndFlush(dupProduto));
	}
}

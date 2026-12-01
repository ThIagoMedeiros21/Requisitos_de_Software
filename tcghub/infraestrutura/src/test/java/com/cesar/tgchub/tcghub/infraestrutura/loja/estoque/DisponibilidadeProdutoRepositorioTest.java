package com.cesar.tgchub.tcghub.infraestrutura.loja.estoque;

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
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProduto;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.StatusReservaEstoque;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

@DataJpaTest
class DisponibilidadeProdutoRepositorioTest {
	@Autowired
	private IDisponibilidadeProdutoRepositorioJpa repositorioJpa;

	@Autowired
	private PlatformTransactionManager transactionManager;

	private DisponibilidadeProdutoRepositorio repositorio;

	@BeforeEach
	void configurar() {
		repositorio = new DisponibilidadeProdutoRepositorio(repositorioJpa, transactionManager);
	}

	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	void reservaEfetivaELiberaSemTransacaoExternaSemColisaoDeIndice() {
		assertFalse(TransactionSynchronizationManager.isActualTransactionActive());

		var produtoId = new ProdutoIdentificador("PRD-EST-TESTE");
		if (repositorio.existePorProduto(produtoId)) {
			repositorio.excluir(repositorio.buscarPorProduto(produtoId).getIdentificador().orElseThrow());
		}

		var salva = repositorio.incluir(new DisponibilidadeProduto(Optional.empty(), produtoId, 5, List.of()));
		var id = salva.getIdentificador().orElseThrow();

		try {
			var expira1 = Instant.parse("2026-11-30T10:30:00Z");
			var comReservas = salva.reservar(new PedidoIdentificador("PED-1001"), 2, expira1)
					.reservar(new PedidoIdentificador("PED-1002"), 1, expira1);
			repositorio.alterar(comReservas);

			var aposReserva = repositorio.buscarPorProduto(produtoId);
			assertEquals(3, aposReserva.quantidadeReservada());
			assertEquals(2, aposReserva.quantidadeDisponivel());

			var aposEfetivarELiberar = aposReserva.efetivarReserva(new PedidoIdentificador("PED-1001"))
					.liberarReserva(new PedidoIdentificador("PED-1002"));
			repositorio.alterar(aposEfetivarELiberar);

			var finalRecarregado = repositorio.buscarPorIdentificador(id);
			assertEquals(3, finalRecarregado.getQuantidadeTotal());
			assertEquals(0, finalRecarregado.quantidadeReservada());
			assertEquals(3, finalRecarregado.quantidadeDisponivel());
			assertEquals(StatusReservaEstoque.EFETIVADA,
					finalRecarregado.buscarReservaPorPedido(new PedidoIdentificador("PED-1001")).orElseThrow()
							.getStatus());
			assertEquals(StatusReservaEstoque.LIBERADA,
					finalRecarregado.buscarReservaPorPedido(new PedidoIdentificador("PED-1002")).orElseThrow()
							.getStatus());
		} finally {
			if (repositorio.existePorIdentificador(id)) {
				repositorio.excluir(id);
			}
		}
	}

	@Test
	void garanteRestricoesUnicasEIdentificadorInexistente() {
		assertFalse(repositorio.existePorIdentificador(new DisponibilidadeProdutoIdentificador("abc")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new DisponibilidadeProdutoIdentificador("999")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorProduto(new ProdutoIdentificador("PRD-INEXISTENTE")));

		var exp = Instant.parse("2026-11-30T10:30:00Z");
		var duplicadaIndice = new DisponibilidadeProdutoJpa(null, "PRD-UNICO-1", 5);
		duplicadaIndice.getReservas()
				.add(new ReservaEstoqueJpa(duplicadaIndice, 0, "PED-1001", 1, StatusReservaEstoque.ATIVA, exp));
		duplicadaIndice.getReservas()
				.add(new ReservaEstoqueJpa(duplicadaIndice, 0, "PED-1002", 1, StatusReservaEstoque.ATIVA, exp));
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa.saveAndFlush(duplicadaIndice));

		var duplicadaPedido = new DisponibilidadeProdutoJpa(null, "PRD-UNICO-2", 5);
		duplicadaPedido.getReservas()
				.add(new ReservaEstoqueJpa(duplicadaPedido, 0, "PED-1001", 1, StatusReservaEstoque.ATIVA, exp));
		duplicadaPedido.getReservas()
				.add(new ReservaEstoqueJpa(duplicadaPedido, 1, "PED-1001", 2, StatusReservaEstoque.ATIVA, exp));
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa.saveAndFlush(duplicadaPedido));
	}
}

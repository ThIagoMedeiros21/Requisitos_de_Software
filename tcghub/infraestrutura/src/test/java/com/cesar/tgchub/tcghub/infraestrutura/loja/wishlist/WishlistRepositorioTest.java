package com.cesar.tgchub.tcghub.infraestrutura.loja.wishlist;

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
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.NotificacaoWishlist;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.NotificacaoWishlistIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.ReservaPresente;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.StatusReservaPresente;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.TipoNotificacaoWishlist;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.Wishlist;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.WishlistIdentificador;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

@DataJpaTest
class WishlistRepositorioTest {
	@Autowired
	private IWishlistRepositorioJpa repositorioJpa;

	@Autowired
	private PlatformTransactionManager transactionManager;

	private WishlistRepositorio repositorio;

	@BeforeEach
	void configurar() {
		repositorio = new WishlistRepositorio(repositorioJpa, transactionManager);
	}

	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	void persisteAtualizaFilhosNetosERemoveSemTransacaoExterna() {
		assertFalse(TransactionSynchronizationManager.isActualTransactionActive());

		var usuario = new UsuarioIdentificador("wis_sem_tx");
		if (repositorio.existePorUsuario(usuario)) {
			repositorio.excluir(repositorio.buscarPorUsuario(usuario).getIdentificador().orElseThrow());
		}

		var t0 = Instant.parse("2026-12-02T10:00:00Z");
		var t1 = Instant.parse("2026-12-02T10:05:00Z");
		var t2 = Instant.parse("2026-12-02T10:10:00Z");
		var t3 = Instant.parse("2026-12-02T10:15:00Z");

		var salva = repositorio.incluir(Wishlist.nova(usuario, t0));
		var id = salva.getIdentificador().orElseThrow();

		try {
			assertTrue(repositorio.existePorIdentificador(id));
			assertTrue(repositorio.existePorUsuario(usuario));

			var comItens = salva
					.adicionarItem(new CartaIdentificador("OP01-016"), "Near Mint", 2,
							Optional.of(new BigDecimal("20.00")), true, true, t1)
					.adicionarItem(new CartaIdentificador("OP01-016"), "Played", 1, Optional.empty(), false, true, t1)
					.habilitarCompartilhamento("tok-jpa-1", t1);
			repositorio.alterar(comItens);

			var recarregada = repositorio.buscarPorToken("tok-jpa-1");
			assertEquals(id, recarregada.getIdentificador().orElseThrow());
			assertTrue(recarregada.isPublica());
			assertEquals(2, recarregada.getItens().size());
			var itemNm = recarregada.getItens().get(0);
			var itemPl = recarregada.getItens().get(1);
			assertEquals(new BigDecimal("20.00"), itemNm.getPrecoAlvo().orElseThrow());
			assertTrue(itemPl.getPrecoAlvo().isEmpty());

			var ped1 = new PedidoIdentificador("PED-JPA-1");
			var ped2 = new PedidoIdentificador("PED-JPA-2");
			var notifId = new NotificacaoWishlistIdentificador("NWL-JPA-1");
			var notif = new NotificacaoWishlist(notifId, TipoNotificacaoWishlist.PRECO,
					"Nami atingiu R$ 18.50", t2, Optional.empty());

			var comNetos = recarregada
					.editarItem(itemNm.getIdentificador(), 3, Optional.of(new BigDecimal("19.50")), true, true, t2)
					.registrarReservaPresente(itemNm.getIdentificador(),
							new ReservaPresente(ped1, new ProdutoIdentificador("PRD-OP01-016-NM"), 1,
									StatusReservaPresente.RESERVADA, t2, t2),
							t2)
					.registrarReservaPresente(itemNm.getIdentificador(),
							new ReservaPresente(ped2, new ProdutoIdentificador("PRD-OP01-016-NM"), 1,
									StatusReservaPresente.RESERVADA, t2, t2),
							t2)
					.registrarNotificacao(itemNm.getIdentificador(), notif, true, true, t2)
					.rotacionarToken("tok-jpa-2", t2);
			repositorio.alterar(comNetos);

			assertFalse(repositorio.existePorToken("tok-jpa-1"));
			assertTrue(repositorio.existePorToken("tok-jpa-2"));
			assertTrue(repositorio.existePorPedidoPresente(ped1));
			assertTrue(repositorio.existePorPedidoPresente(ped2));

			var porPedido = repositorio.buscarPorPedidoPresente(ped1);
			var itemRec = porPedido.obterItem(itemNm.getIdentificador());
			assertEquals(3, itemRec.getQuantidadeDesejada());
			assertEquals(new BigDecimal("19.50"), itemRec.getPrecoAlvo().orElseThrow());
			assertEquals(2, itemRec.quantidadeReservada());
			assertEquals(1, itemRec.quantidadeRestante());
			assertEquals(1, itemRec.getNotificacoes().size());
			assertFalse(itemRec.getNotificacoes().get(0).isLida());

			var transicionada = porPedido
					.liberarReservaPresente(ped1, t3)
					.efetivarReservaPresente(ped2, t3)
					.marcarNotificacaoComoLida(notifId, t3)
					.removerItem(itemPl.getIdentificador(), t3);
			repositorio.alterar(transicionada);

			var finalRec = repositorio.buscarPorIdentificador(id);
			assertEquals(1, finalRec.getItens().size());
			var itemFinal = finalRec.getItens().get(0);
			assertEquals(0, itemFinal.quantidadeReservada());
			assertEquals(1, itemFinal.quantidadeAdquirida());
			assertEquals(2, itemFinal.quantidadeRestante());
			assertTrue(itemFinal.getNotificacoes().get(0).isLida());
			assertEquals(1, repositorio.listarTodas().stream().filter(w -> w.getUsuario().equals(usuario)).count());

			repositorio.excluir(id);
			assertFalse(repositorio.existePorIdentificador(id));
			assertFalse(repositorio.existePorUsuario(usuario));
			assertFalse(repositorio.existePorPedidoPresente(ped2));
			assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(id));
		} finally {
			if (repositorio.existePorIdentificador(id)) {
				repositorio.excluir(id);
			}
		}
	}

	@Test
	void lancaAgregadoInexistenteQuandoAusente() {
		assertFalse(repositorio.existePorIdentificador(new WishlistIdentificador("WIS-99999")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new WishlistIdentificador("WIS-99999")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorUsuario(new UsuarioIdentificador("usuario_inexistente")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorToken("tok-inexistente"));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorPedidoPresente(new PedidoIdentificador("PED-INEXISTENTE")));
	}

	@Test
	void garanteRestricoesUnicasDeWishlistItemReservaENotificacao() {
		var agora = Instant.parse("2026-12-02T12:00:00Z");

		repositorioJpa.saveAndFlush(new WishlistJpa(null, "WIS-U1", "u_dup_wis", true, "tok-dup-1", agora, agora));
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa
				.saveAndFlush(new WishlistJpa(null, "WIS-U2", "u_dup_wis", false, null, agora, agora)));
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa
				.saveAndFlush(new WishlistJpa(null, "WIS-U3", "u_outro_wis", true, "tok-dup-1", agora, agora)));

		var dupIndiceItem = new WishlistJpa(null, "WIS-IDX-IWL", "u_idx_iwl", false, null, agora, agora);
		dupIndiceItem.getItens().add(new ItemWishlistJpa(dupIndiceItem, 0, "IWL-1", "OP01-016", "Near Mint", 1, null,
				false, false, false, false, agora, agora));
		dupIndiceItem.getItens().add(new ItemWishlistJpa(dupIndiceItem, 0, "IWL-2", "OP01-001", "Near Mint", 1, null,
				false, false, false, false, agora, agora));
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa.saveAndFlush(dupIndiceItem));

		var dupChaveCartaCondicao = new WishlistJpa(null, "WIS-CHV-IWL", "u_chv_iwl", false, null, agora, agora);
		dupChaveCartaCondicao.getItens().add(new ItemWishlistJpa(dupChaveCartaCondicao, 0, "IWL-3", "OP01-016",
				"Near Mint", 1, null, false, false, false, false, agora, agora));
		dupChaveCartaCondicao.getItens().add(new ItemWishlistJpa(dupChaveCartaCondicao, 1, "IWL-4", "OP01-016",
				"Near Mint", 2, null, false, false, false, false, agora, agora));
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa.saveAndFlush(dupChaveCartaCondicao));

		var dupIndiceReserva = new WishlistJpa(null, "WIS-IDX-RPR", "u_idx_rpr", false, null, agora, agora);
		var itemIdxRpr = new ItemWishlistJpa(dupIndiceReserva, 0, "IWL-5", "OP01-016", "Near Mint", 2, null, false,
				false, false, false, agora, agora);
		itemIdxRpr.getReservas().add(new ReservaPresenteJpa(itemIdxRpr, 0, "PED-R1", "PRD-1", 1,
				StatusReservaPresente.RESERVADA, agora, agora));
		itemIdxRpr.getReservas().add(new ReservaPresenteJpa(itemIdxRpr, 0, "PED-R2", "PRD-1", 1,
				StatusReservaPresente.RESERVADA, agora, agora));
		dupIndiceReserva.getItens().add(itemIdxRpr);
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa.saveAndFlush(dupIndiceReserva));

		var dupPedidoReserva = new WishlistJpa(null, "WIS-PED-RPR", "u_ped_rpr", false, null, agora, agora);
		var itemPedRpr = new ItemWishlistJpa(dupPedidoReserva, 0, "IWL-6", "OP01-016", "Near Mint", 2, null, false,
				false, false, false, agora, agora);
		itemPedRpr.getReservas().add(new ReservaPresenteJpa(itemPedRpr, 0, "PED-SAME", "PRD-1", 1,
				StatusReservaPresente.RESERVADA, agora, agora));
		itemPedRpr.getReservas().add(new ReservaPresenteJpa(itemPedRpr, 1, "PED-SAME", "PRD-1", 1,
				StatusReservaPresente.RESERVADA, agora, agora));
		dupPedidoReserva.getItens().add(itemPedRpr);
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa.saveAndFlush(dupPedidoReserva));

		var dupIndiceNotif = new WishlistJpa(null, "WIS-IDX-NWL", "u_idx_nwl", false, null, agora, agora);
		var itemIdxNwl = new ItemWishlistJpa(dupIndiceNotif, 0, "IWL-7", "OP01-016", "Near Mint", 1, null, false,
				false, false, false, agora, agora);
		itemIdxNwl.getNotificacoes().add(new NotificacaoWishlistJpa(itemIdxNwl, 0, "NWL-1",
				TipoNotificacaoWishlist.PRECO, "msg 1", agora, null));
		itemIdxNwl.getNotificacoes().add(new NotificacaoWishlistJpa(itemIdxNwl, 0, "NWL-2",
				TipoNotificacaoWishlist.ESTOQUE, "msg 2", agora, null));
		dupIndiceNotif.getItens().add(itemIdxNwl);
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa.saveAndFlush(dupIndiceNotif));
	}
}

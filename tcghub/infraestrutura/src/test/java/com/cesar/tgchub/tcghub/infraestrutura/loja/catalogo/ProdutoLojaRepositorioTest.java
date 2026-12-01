package com.cesar.tgchub.tcghub.infraestrutura.loja.catalogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;

import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.FiltroCatalogoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.TipoProdutoLoja;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

@DataJpaTest
class ProdutoLojaRepositorioTest {
	@Autowired
	private IProdutoLojaRepositorioJpa repositorioJpa;

	@Autowired
	private PlatformTransactionManager transactionManager;

	private ProdutoLojaRepositorio repositorio;

	@BeforeEach
	void configurar() {
		repositorio = new ProdutoLojaRepositorio(repositorioJpa, transactionManager);
	}

	@Test
	void incluiBuscaAlteraFiltraBilingueEExcluiProdutoPorCodigo() {
		var p1 = new ProdutoLoja(Optional.of(new ProdutoIdentificador("PRD-OP01-003-NM")),
				Optional.of(new CartaIdentificador("OP01-003")), Optional.of(new ColecaoIdentificador("OP-01")),
				"Monkey.D.Luffy (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, Optional.of("Near Mint"),
				Optional.of("Vermelho"), Optional.of("L"), Optional.of("Leader"), new BigDecimal("45.00"), 10, true);
		var p2 = new ProdutoLoja(Optional.of(new ProdutoIdentificador("PRD-OP01-003-PL")),
				Optional.of(new CartaIdentificador("OP01-003")), Optional.of(new ColecaoIdentificador("OP-01")),
				"Monkey.D.Luffy (Played)", TipoProdutoLoja.CARTA_AVULSA, Optional.of("Played"),
				Optional.of("Red"), Optional.of("L"), Optional.of("Leader"), new BigDecimal("30.00"), 10, true);
		var p3 = new ProdutoLoja(Optional.empty(), Optional.empty(), Optional.of(new ColecaoIdentificador("OP-01")),
				"Booster Box Romance Dawn", TipoProdutoLoja.BOOSTER_BOX, Optional.empty(), Optional.empty(),
				Optional.empty(), Optional.empty(), new BigDecimal("480.00"), 450, true);

		repositorio.incluir(p1);
		repositorio.incluir(p2);
		var p3Salvo = repositorio.incluir(p3);
		assertTrue(p3Salvo.getIdentificador().orElseThrow().toString().startsWith("PRD-"));

		assertTrue(repositorio.existePorIdentificador(new ProdutoIdentificador("PRD-OP01-003-NM")));
		assertFalse(repositorio.existePorIdentificador(new ProdutoIdentificador("PRD-INEXISTENTE")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new ProdutoIdentificador("PRD-INEXISTENTE")));

		var variantes = repositorio.listarPorCarta(new CartaIdentificador("OP01-003"));
		assertEquals(2, variantes.size());

		var filtroPortugues = new FiltroCatalogoLoja(Optional.empty(), Optional.of("OP-01"), Optional.of("Vermelho"),
				Optional.of("L"), Optional.of("Leader"), Optional.of(new BigDecimal("25.00")),
				Optional.of(new BigDecimal("50.00")));
		assertEquals(2, repositorio.listarAtivosPorFiltro(filtroPortugues).size());

		var filtroIngles = new FiltroCatalogoLoja(Optional.empty(), Optional.of("OP-01"), Optional.of("Red"),
				Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
		assertEquals(2, repositorio.listarAtivosPorFiltro(filtroIngles).size());

		var atualizado = new ProdutoLoja(Optional.of(new ProdutoIdentificador("PRD-OP01-003-PL")),
				Optional.of(new CartaIdentificador("OP01-003")), Optional.of(new ColecaoIdentificador("OP-01")),
				"Monkey.D.Luffy (Played)", TipoProdutoLoja.CARTA_AVULSA, Optional.of("Played"),
				Optional.of("Red"), Optional.of("L"), Optional.of("Leader"), new BigDecimal("28.50"), 10, false);
		repositorio.alterar(atualizado);

		assertEquals(new BigDecimal("28.50"),
				repositorio.buscarPorIdentificador(new ProdutoIdentificador("PRD-OP01-003-PL")).getPrecoAtual());
		assertEquals(1, repositorio.listarPorCarta(new CartaIdentificador("OP01-003")).size());

		repositorio.excluir(p3Salvo.getIdentificador().orElseThrow());
		assertFalse(repositorio.existePorIdentificador(p3Salvo.getIdentificador().orElseThrow()));
	}

	@Test
	void garanteRestricaoUnicaDeCodigoProduto() {
		repositorioJpa.saveAndFlush(new ProdutoLojaJpa(null, "PRD-DUP-1", "OP01-001", "OP-01", "Zoro",
				TipoProdutoLoja.CARTA_AVULSA, "Near Mint", "Red", "L", "Leader", new BigDecimal("50.00"), 10, true));
		var duplicado = new ProdutoLojaJpa(null, "PRD-DUP-1", "OP01-001", "OP-01", "Zoro 2",
				TipoProdutoLoja.CARTA_AVULSA, "Near Mint", "Red", "L", "Leader", new BigDecimal("50.00"), 10, true);
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa.saveAndFlush(duplicado));
	}
}

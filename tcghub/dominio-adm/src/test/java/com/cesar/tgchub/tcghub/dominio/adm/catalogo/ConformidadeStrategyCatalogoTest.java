package com.cesar.tgchub.tcghub.dominio.adm.catalogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.adm.carta.spi.ICartaRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.spi.IColecaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.deck.DeckIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.deck.spi.IDeckRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.NovoProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;
import com.cesar.tgchub.tcghub.dominio.adm.produto.BoosterBoxValidacaoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CartaAvulsaValidacaoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.DeckValidacaoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.produto.IValidacaoCategoriaProdutoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.produto.ProdutoServico;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IEventoCatalogoRegistro;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IHistoricoVendaConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IVitrineLojaSincronizacao;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Conformidade com a trava GoF do AGENTS.md para a T1 (Strategy de Thiago, sem Observer). */
class ConformidadeStrategyCatalogoTest {
	private static final Path FONTES_PRODUTO = Path
			.of("src/main/java/com/cesar/tgchub/tcghub/dominio/adm/produto");
	private static final Path FONTES_ADM = Path.of("src/main/java/com/cesar/tgchub/tcghub/dominio/adm");

	private static List<IValidacaoCategoriaProdutoStrategy> estrategias() {
		var cartas = mock(ICartaRepositorio.class);
		return List.of(new CartaAvulsaValidacaoStrategy(cartas),
				new BoosterBoxValidacaoStrategy(mock(IColecaoRepositorio.class)),
				new DeckValidacaoStrategy(mock(IDeckRepositorio.class), cartas));
	}

	private static ProdutoServico servico(List<IValidacaoCategoriaProdutoStrategy> estrategias) {
		return new ProdutoServico(mock(ISegurancaServico.class), mock(IProdutoRepositorio.class), estrategias,
				mock(IEventoCatalogoRegistro.class), mock(IHistoricoVendaConsulta.class),
				mock(IVitrineLojaSincronizacao.class), Clock.systemUTC());
	}

	@Test
	void cadaCategoriaTemExatamenteUmaEstrategia() {
		var categorias = estrategias().stream().map(IValidacaoCategoriaProdutoStrategy::categoria)
				.collect(Collectors.toCollection(() -> EnumSet.noneOf(CategoriaProduto.class)));
		assertEquals(EnumSet.allOf(CategoriaProduto.class), categorias);
		assertEquals(CategoriaProduto.values().length, estrategias().size());
	}

	@Test
	void servicoRejeitaDuasEstrategiasParaAMesmaCategoria() {
		var duplicadas = List.<IValidacaoCategoriaProdutoStrategy>of(
				new BoosterBoxValidacaoStrategy(mock(IColecaoRepositorio.class)),
				new BoosterBoxValidacaoStrategy(mock(IColecaoRepositorio.class)));
		assertThrows(IllegalArgumentException.class, () -> servico(duplicadas));
	}

	@Test
	void categoriaSemEstrategiaERejeitadaNoCadastro() {
		var seguranca = mock(ISegurancaServico.class);
		when(seguranca.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenReturn(true);
		when(seguranca.getUsuario()).thenReturn("admin");
		var servico = new ProdutoServico(seguranca, mock(IProdutoRepositorio.class), estrategias().subList(0, 2),
				mock(IEventoCatalogoRegistro.class), mock(IHistoricoVendaConsulta.class),
				mock(IVitrineLojaSincronizacao.class), Clock.systemUTC());
		var dados = new NovoProduto("Starter Deck", Optional.empty(), CategoriaProduto.DECK, Optional.empty(),
				Optional.empty(), Optional.empty(), Optional.of(new DeckIdentificador("1")), new BigDecimal("90.00"),
				new BigDecimal("70.00"), 5, Visibilidade.ATIVO, Optional.empty());
		var erro = assertThrows(IllegalArgumentException.class, () -> servico.cadastrar(dados));
		assertEquals(ProdutoServico.CATEGORIA_SEM_ESTRATEGIA_MODELO.formatted(CategoriaProduto.DECK),
				erro.getMessage());
	}

	@Test
	void produtoServicoNaoDecidePorCategoriaComSwitchOuIf() throws IOException {
		var fonte = Files.readString(FONTES_PRODUTO.resolve("ProdutoServico.java"));
		assertFalse(fonte.matches("(?s).*\\bswitch\\s*\\(.*"), "ProdutoServico não pode usar switch");
		assertFalse(fonte.matches("(?s).*CategoriaProduto\\.(CARTA_AVULSA|BOOSTER_BOX|DECK).*"),
				"ProdutoServico não pode citar categorias concretas");
	}

	@Test
	void dominioAdmNaoUsaObserver() throws IOException {
		try (var arquivos = Files.walk(FONTES_ADM)) {
			var comObserver = arquivos.filter(p -> p.toString().endsWith(".java")).filter(p -> {
				try {
					return Files.readString(p)
							.matches("(?s).*\\b(class|interface|record|implements|extends)\\s+[^{;]*Observer\\b.*");
				} catch (IOException excecao) {
					throw new IllegalStateException(excecao);
				}
			}).toList();
			assertTrue(comObserver.isEmpty(), "Observer é exclusivo de Ricardo Freitas: " + comObserver);
		}
	}
}

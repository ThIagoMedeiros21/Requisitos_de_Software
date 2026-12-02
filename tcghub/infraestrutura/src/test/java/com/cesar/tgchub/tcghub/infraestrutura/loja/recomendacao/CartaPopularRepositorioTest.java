package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.PlatformTransactionManager;

import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.RecomendacaoAplicacaoServico;
import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.RecomendacaoConsulta;
import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.RecomendacaoOrdenacao;
import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.TipoProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProduto;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.ReservaEstoque;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.StatusReservaEstoque;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.CartaPopular;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.CartaPopularIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PerfilConsumoCarta;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PreferenciasUsuarioServico;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.RecomendacaoServico;
import com.cesar.tgchub.tcghub.infraestrutura.loja.catalogo.IProdutoLojaRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.loja.catalogo.ProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.loja.estoque.DisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.loja.estoque.IDisponibilidadeProdutoRepositorioJpa;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.SegurancaServico;

@DataJpaTest
class CartaPopularRepositorioTest {
	@Autowired
	private ICartaPopularRepositorioJpa repositorioJpa;

	@Autowired
	private IPreferenciasUsuarioRepositorioJpa preferenciasRepositorioJpa;

	@Autowired
	private IProdutoLojaRepositorioJpa produtoRepositorioJpa;

	@Autowired
	private IDisponibilidadeProdutoRepositorioJpa disponibilidadeRepositorioJpa;

	@Autowired
	private IPerfilConsumoCartaRepositorioJpa perfilConsumoRepositorioJpa;

	@Autowired
	private PlatformTransactionManager transactionManager;

	private CartaPopularRepositorio repositorio;
	private PreferenciasUsuarioRepositorio preferenciasRepositorio;
	private PerfilConsumoCartaRepositorio perfilConsumoRepositorio;
	private ProdutoLojaRepositorio produtoRepositorio;
	private DisponibilidadeProdutoRepositorio disponibilidadeRepositorio;
	private RecomendacaoAplicacaoRepositorio aplicacaoRepositorio;
	private RecomendacaoAplicacaoServico aplicacaoServico;

	@BeforeEach
	void configurar() {
		repositorio = new CartaPopularRepositorio(repositorioJpa);
		preferenciasRepositorio = new PreferenciasUsuarioRepositorio(preferenciasRepositorioJpa, transactionManager);
		perfilConsumoRepositorio = new PerfilConsumoCartaRepositorio(perfilConsumoRepositorioJpa);
		produtoRepositorio = new ProdutoLojaRepositorio(produtoRepositorioJpa, transactionManager);
		disponibilidadeRepositorio = new DisponibilidadeProdutoRepositorio(disponibilidadeRepositorioJpa,
				transactionManager);
		aplicacaoRepositorio = new RecomendacaoAplicacaoRepositorio(repositorioJpa, preferenciasRepositorioJpa,
				produtoRepositorioJpa, disponibilidadeRepositorioJpa, transactionManager);
		var seguranca = new SegurancaServico();
		var preferenciasServico = new PreferenciasUsuarioServico(seguranca, preferenciasRepositorio);
		var recomendacaoServico = new RecomendacaoServico(seguranca, produtoRepositorio, disponibilidadeRepositorio,
				preferenciasRepositorio, perfilConsumoRepositorio, repositorio);
		aplicacaoServico = new RecomendacaoAplicacaoServico(aplicacaoRepositorio, repositorio, recomendacaoServico,
				preferenciasServico, produtoRepositorio, disponibilidadeRepositorio, seguranca);
		SecurityContextHolder.clearContext();
	}

	@AfterEach
	void limparSeguranca() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void listaCartasAtivasOrdenadasPorPosicaoEEleicaoDisponivelNoAplicacaoRepositorio() {
		var agora = Instant.parse("2026-12-01T10:00:00Z");

		repositorio.incluir(new CartaPopular(Optional.empty(), new CartaIdentificador("OP01-025"), 3, true, agora));
		repositorio.incluir(new CartaPopular(Optional.empty(), new CartaIdentificador("OP01-003"), 1, true, agora));
		repositorio.incluir(new CartaPopular(Optional.empty(), new CartaIdentificador("OP05-119"), 2, false, agora));
		repositorio.incluir(new CartaPopular(Optional.empty(), new CartaIdentificador("OP01-047"), 4, true, agora));

		var ativas = repositorio.listarAtivasOrdenadas();
		assertEquals(3, ativas.size());
		assertEquals("OP01-003", ativas.get(0).getCarta().toString());
		assertEquals(1, ativas.get(0).getPosicao());
		assertEquals("OP01-025", ativas.get(1).getCarta().toString());
		assertEquals(3, ativas.get(1).getPosicao());
		assertEquals("OP01-047", ativas.get(2).getCarta().toString());
		assertEquals(4, ativas.get(2).getPosicao());

		assertTrue(repositorio.existePorCarta(new CartaIdentificador("OP05-119")));
		assertFalse(repositorio.existePorCarta(new CartaIdentificador("OP99-999")));

		// Cadastra produtos e estoques (OP01-047 totalmente reservada -> deve ser omitida nas disponíveis)
		produtoRepositorio.incluir(new ProdutoLoja(Optional.of(new ProdutoIdentificador("PRD-OP01-003-NM")),
				Optional.of(new CartaIdentificador("OP01-003")), Optional.of(new ColecaoIdentificador("OP-01")),
				"Monkey.D.Luffy (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, Optional.of("Near Mint"),
				Optional.of("Vermelho"), Optional.of("L"), Optional.of("Leader"), new BigDecimal("45.00"), 10, true));
		disponibilidadeRepositorio.incluir(new DisponibilidadeProduto(Optional.empty(),
				new ProdutoIdentificador("PRD-OP01-003-NM"), 4, List.of()));

		produtoRepositorio.incluir(new ProdutoLoja(Optional.of(new ProdutoIdentificador("PRD-OP01-025-NM")),
				Optional.of(new CartaIdentificador("OP01-025")), Optional.of(new ColecaoIdentificador("OP-01")),
				"Roronoa Zoro (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, Optional.of("Near Mint"),
				Optional.of("Vermelho"), Optional.of("SR"), Optional.of("Character"), new BigDecimal("54.00"), 10,
				true));
		disponibilidadeRepositorio.incluir(new DisponibilidadeProduto(Optional.empty(),
				new ProdutoIdentificador("PRD-OP01-025-NM"), 2, List.of()));

		produtoRepositorio.incluir(new ProdutoLoja(Optional.of(new ProdutoIdentificador("PRD-OP01-047-NM")),
				Optional.of(new CartaIdentificador("OP01-047")), Optional.of(new ColecaoIdentificador("OP-01")),
				"Trafalgar Law (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, Optional.of("Near Mint"),
				Optional.of("Verde"), Optional.of("SR"), Optional.of("Character"), new BigDecimal("42.00"), 10, true));
		disponibilidadeRepositorio.incluir(new DisponibilidadeProduto(Optional.empty(),
				new ProdutoIdentificador("PRD-OP01-047-NM"), 1, List.of(new ReservaEstoque(
						new PedidoIdentificador("PED-RES-1"), 1, StatusReservaEstoque.ATIVA, agora.plusSeconds(600)))));

		var popularesDisponiveis = aplicacaoRepositorio.listarCartasPopularesDisponiveis();
		assertEquals(2, popularesDisponiveis.size());
		assertEquals("OP01-003", popularesDisponiveis.get(0).getCartaId());
		assertNull(popularesDisponiveis.get(0).getPontuacao());
		assertEquals(1, popularesDisponiveis.get(0).getPosicaoPopular());
		assertEquals("OP01-025", popularesDisponiveis.get(1).getCartaId());
		assertEquals(3, popularesDisponiveis.get(1).getPosicaoPopular());

		var consultaBilingue = new RecomendacaoConsulta(Optional.of(RecomendacaoOrdenacao.MAIOR_PRECO),
				Optional.of(false), Optional.of(0), Optional.of(10), Optional.of("OP-01"), Optional.of("Red"),
				Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
		var pagina = aplicacaoRepositorio.pesquisar(consultaBilingue);
		assertEquals(2, pagina.getTotal());
		assertEquals("OP01-025", pagina.getProjecoes().get(0).getCartaId());

		var opcoes = aplicacaoRepositorio.listarOpcoesFiltroDisponiveis();
		assertEquals(List.of("OP-01"), opcoes.getColecoes());
		assertEquals(List.of("Vermelho"), opcoes.getCores());
	}

	@Test
	void garanteRestricoesUnicasDeCartaEPosicaoEIdentificadorInexistente() {
		assertFalse(repositorio.existePorIdentificador(new CartaPopularIdentificador("abc")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new CartaPopularIdentificador("999")));

		var agora = Instant.parse("2026-12-01T10:00:00Z");
		repositorio.incluir(new CartaPopular(Optional.empty(), new CartaIdentificador("OP01-001"), 1, true, agora));

		assertThrows(DataIntegrityViolationException.class,
				() -> repositorioJpa.saveAndFlush(new CartaPopularJpa(null, "OP01-001", 2, true, agora)));
		assertThrows(DataIntegrityViolationException.class,
				() -> repositorioJpa.saveAndFlush(new CartaPopularJpa(null, "OP01-002", 1, true, agora)));
	}

	@Test
	void integraRecomendacaoAplicacaoServicoComGuardrailsEPreferencias() {
		var agora = Instant.parse("2026-12-01T10:00:00Z");
		produtoRepositorio.incluir(new ProdutoLoja(Optional.of(new ProdutoIdentificador("PRD-APP-003-NM")),
				Optional.of(new CartaIdentificador("OP01-003")), Optional.of(new ColecaoIdentificador("OP-01")),
				"Monkey.D.Luffy (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, Optional.of("Near Mint"),
				Optional.of("Vermelho"), Optional.of("L"), Optional.of("Leader"), new BigDecimal("45.00"), 10, true));
		disponibilidadeRepositorio.incluir(new DisponibilidadeProduto(Optional.empty(),
				new ProdutoIdentificador("PRD-APP-003-NM"), 3, List.of()));
		produtoRepositorio.incluir(new ProdutoLoja(Optional.of(new ProdutoIdentificador("PRD-APP-025-NM")),
				Optional.of(new CartaIdentificador("OP01-025")), Optional.of(new ColecaoIdentificador("OP-01")),
				"Roronoa Zoro (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, Optional.of("Near Mint"),
				Optional.of("Vermelho"), Optional.of("SR"), Optional.of("Character"), new BigDecimal("54.00"), 10,
				true));
		disponibilidadeRepositorio.incluir(new DisponibilidadeProduto(Optional.empty(),
				new ProdutoIdentificador("PRD-APP-025-NM"), 5, List.of()));
		repositorio.incluir(new CartaPopular(Optional.empty(), new CartaIdentificador("OP01-025"), 1, true, agora));

		SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("app_user", "pw",
				List.of(new SimpleGrantedAuthority(Autorizacao.USUARIO.name()))));

		// Sem histórico e sem preferências -> fallback POPULARES com pontuacao == null
		var inicial = aplicacaoServico.recomendarParaUsuarioAutenticado(RecomendacaoConsulta.vazia());
		assertEquals("POPULARES", inicial.getFonte());
		assertEquals(1, inicial.getRecomendacoes().size());
		assertNull(inicial.getRecomendacoes().get(0).getPontuacao());
		assertNull(inicial.getPrecoMedioHistorico());

		// Guardrail #3: faixa unilateral rejeitada
		assertThrows(IllegalArgumentException.class, () -> aplicacaoServico.salvarPreferencias(List.of("OP-01"),
				List.of(), List.of(), List.of(), new BigDecimal("10.00"), null));

		// Salvar preferências + histórico -> COMBINADO + precoMedioHistorico (Guardrail #4)
		var prefSalva = aplicacaoServico.salvarPreferencias(List.of("OP-01"), List.of("Vermelho"), List.of("Character"),
				List.of("SR"), new BigDecimal("20.00"), new BigDecimal("80.00"));
		assertTrue(prefSalva.isCadastradas());

		perfilConsumoRepositorio.incluir(new PerfilConsumoCarta(Optional.empty(),
				new UsuarioIdentificador("app_user"), new PedidoIdentificador("PED-APP-1"),
				new CartaIdentificador("OP01-003"), Optional.of(new ColecaoIdentificador("OP-01")),
				Optional.of("Vermelho"), Optional.of("Leader"), Optional.of("L"), new BigDecimal("45.00"), 2, agora));

		var combinado = aplicacaoServico.recomendarParaUsuarioAutenticado(RecomendacaoConsulta.vazia());
		assertEquals("COMBINADO", combinado.getFonte());
		assertEquals(new BigDecimal("45.00"), combinado.getPrecoMedioHistorico());
		assertEquals("OP01-025", combinado.getRecomendacoes().get(0).getCartaId());
		assertTrue(combinado.getRecomendacoes().get(0).getPontuacao() != null);

		var removida = aplicacaoServico.removerPreferencias();
		assertFalse(removida.isCadastradas());
	}
}

package com.cesar.tgchub.tcghub.infraestrutura.comunidade.perfil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CondicaoCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.IdiomaCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ItemColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.infraestrutura.comunidade.colecaopessoal.CatalogoCartaInfra;
import com.cesar.tgchub.tcghub.infraestrutura.comunidade.colecaopessoal.ColecaoPessoalRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.comunidade.colecaopessoal.IColecaoPessoalRepositorioJpa;

@DataJpaTest
class ColecaoCartaConsultaInfraTest {
	@Autowired
	private IColecaoPessoalRepositorioJpa repositorioJpa;

	private ColecaoPessoalRepositorio colecaoRepositorio;
	private CatalogoCartaInfra catalogo;
	private ColecaoCartaConsultaInfra consulta;

	@BeforeEach
	void configurar() {
		colecaoRepositorio = new ColecaoPessoalRepositorio(repositorioJpa);
		catalogo = new CatalogoCartaInfra();
		consulta = new ColecaoCartaConsultaInfra(colecaoRepositorio, catalogo);
	}

	@Test
	void retornaVazioEFalsoParaUsuarioSemColecaoOuSemItens() {
		var nami = new UsuarioIdentificador("nami");
		assertFalse(consulta.usuarioPossuiCarta(nami, new CartaIdentificador("OP01-001")));
		assertEquals(List.of(), consulta.listarCartasDisponiveis(nami));

		colecaoRepositorio.incluir(ColecaoPessoal.nova(nami, Instant.parse("2026-10-01T10:00:00Z")));
		assertFalse(consulta.usuarioPossuiCarta(nami, new CartaIdentificador("OP01-001")));
		assertEquals(List.of(), consulta.listarCartasDisponiveis(nami));
	}

	@Test
	void consultaItensReaisEnriquecidosEDeduplicadosEAtualizaAposRemocao() {
		var agora = Instant.parse("2026-10-01T10:00:00Z");
		var usuario = new UsuarioIdentificador("lucas");
		var salva = colecaoRepositorio.incluir(ColecaoPessoal.nova(usuario, agora)
				.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP05-119"), IdiomaCarta.PORTUGUES,
						CondicaoCarta.NEAR_MINT, 1, Optional.empty(), agora, agora))
				.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP05-119"), IdiomaCarta.JAPONES,
						CondicaoCarta.MINT, 2, Optional.empty(), agora, agora))
				.adicionarCarta(new ItemColecaoPessoal(new CartaIdentificador("OP99-999"), IdiomaCarta.INGLES,
						CondicaoCarta.PLAYED, 1, Optional.empty(), agora, agora)));

		assertTrue(consulta.usuarioPossuiCarta(usuario, new CartaIdentificador("OP05-119")));
		assertTrue(consulta.usuarioPossuiCarta(usuario, new CartaIdentificador("OP99-999")));
		assertFalse(consulta.usuarioPossuiCarta(usuario, new CartaIdentificador("OP01-001")));

		var disponiveis = consulta.listarCartasDisponiveis(usuario);
		assertEquals(2, disponiveis.size());
		assertEquals("Monkey.D.Luffy Manga", disponiveis.get(0).getNomeCarta());
		assertEquals("OP-05", disponiveis.get(0).getColecao());
		assertEquals("OP99-999", disponiveis.get(1).getNomeCarta());

		var atualizada = salva
				.removerCarta(new CartaIdentificador("OP05-119"), IdiomaCarta.PORTUGUES, CondicaoCarta.NEAR_MINT, agora)
				.removerCarta(new CartaIdentificador("OP05-119"), IdiomaCarta.JAPONES, CondicaoCarta.MINT, agora);
		colecaoRepositorio.alterar(atualizada);
		repositorioJpa.flush();

		assertFalse(consulta.usuarioPossuiCarta(usuario, new CartaIdentificador("OP05-119")));
		assertEquals(1, consulta.listarCartasDisponiveis(usuario).size());
	}

	@Test
	void catalogoPreservaNoveCartasIniciaisMaisCartasR1ETotaisPorColecao() {
		var cartas = catalogo.listarCatalogoCartas();
		assertEquals(16, cartas.size());
		assertEquals(List.of("OP01-001", "OP01-016", "OP01-006", "OP01-025", "OP01-047", "OP01-120", "OP05-119",
				"OP02-013", "OP03-123", "OP01-003", "OP07-038", "OP01-013", "OP01-015", "OP01-121", "OP01-017",
				"OP02-120"),
				cartas.stream().map(c -> c.getCarta().toString()).toList());

		assertEquals(11, catalogo.contarCartasCatalogadasPorColecao(new ColecaoIdentificador("op-01")));
		assertEquals(1, catalogo.contarCartasCatalogadasPorColecao(new ColecaoIdentificador("OP-07")));
		assertEquals("Boa Hancock",
				catalogo.buscarCartaPorIdentificador(new CartaIdentificador("OP07-038")).orElseThrow().getNomeCarta());

		var colecoes = catalogo.listarColecoesCatalogadas();
		assertEquals(5, colecoes.size());
		assertEquals("OP-01", colecoes.get(0).getColecao().toString());
		assertEquals(11, colecoes.get(0).getTotalCatalogado());
	}
}

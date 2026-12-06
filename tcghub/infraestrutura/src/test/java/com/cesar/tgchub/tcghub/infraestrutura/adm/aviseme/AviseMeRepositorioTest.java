package com.cesar.tgchub.tcghub.infraestrutura.adm.aviseme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.AvisoReposicao;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.CanalNotificacao;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.EnvioCanal;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.LoteDisparo;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.Notificacao;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.ProdutoAvisavel;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.SituacaoLeitura;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.StatusReserva;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.Colecao;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.OrigemReposicao;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;
import com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo.ColecaoRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo.ICartaRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo.IColecaoRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo.IDeckRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo.IProdutoCatalogoRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo.ProdutoCatalogoRepositorio;

/** Persistência do Avise-me (F005): fila, lote, notificação, envios por canal, reservas e conversão. */
@DataJpaTest
class AviseMeRepositorioTest {
	private static final Instant AGORA = Instant.parse("2026-11-20T13:00:00Z");
	private static final ColecaoIdentificador COLECAO = new ColecaoIdentificador("TS01");
	private static final Sku SKU = new Sku("PRD-BB-TS01");
	private static final UsuarioIdentificador NAMI = new UsuarioIdentificador("nami");
	private static final UsuarioIdentificador USOPP = new UsuarioIdentificador("usopp");
	private static final UsuarioIdentificador SANJI = new UsuarioIdentificador("sanji");

	@Autowired
	private IColecaoRepositorioJpa colecaoJpa;
	@Autowired
	private ICartaRepositorioJpa cartaJpa;
	@Autowired
	private IDeckRepositorioJpa deckJpa;
	@Autowired
	private IProdutoCatalogoRepositorioJpa produtoJpa;
	@Autowired
	private IAvisoReposicaoRepositorioJpa avisoJpa;
	@Autowired
	private ILoteDisparoRepositorioJpa loteJpa;
	@Autowired
	private INotificacaoRepositorioJpa notificacaoJpa;
	@Autowired
	private PlatformTransactionManager transactionManager;

	private AvisoReposicaoRepositorio avisos;
	private LoteDisparoRepositorio lotes;
	private NotificacaoRepositorio notificacoes;
	private ProdutoAvisavel produto;

	@BeforeEach
	void configurar() {
		new ColecaoRepositorio(colecaoJpa, cartaJpa, produtoJpa).incluir(new Colecao(COLECAO, "Coleção de Teste"));
		var produtos = new ProdutoCatalogoRepositorio(produtoJpa, colecaoJpa, cartaJpa, deckJpa, transactionManager);
		var salvo = produtos.incluir(Produto.cadastrar(SKU, "Booster Box TS-01", Optional.empty(),
				CategoriaProduto.BOOSTER_BOX, Optional.empty(), COLECAO, Optional.empty(), Optional.empty(),
				new BigDecimal("599.90"), new BigDecimal("400.00"), 0, Visibilidade.ATIVO,
				new UsuarioIdentificador("admin"), AGORA));
		produto = new ProdutoAvisavel(salvo.getSku(), salvo.getNome(), 0, Visibilidade.ESGOTADO, true);
		avisos = new AvisoReposicaoRepositorio(avisoJpa, produtoJpa, transactionManager);
		lotes = new LoteDisparoRepositorio(loteJpa, transactionManager);
		notificacoes = new NotificacaoRepositorio(notificacaoJpa, loteJpa, transactionManager);
	}

	@Test
	void filaEmOrdemDeInscricaoComAvisoUnicoPorClienteEProduto() {
		var mesmoInstante = AGORA.minusSeconds(60);
		var usopp = avisos.incluir(AvisoReposicao.inscrever(USOPP, produto, AGORA));
		var nami = avisos.incluir(AvisoReposicao.inscrever(NAMI, produto, mesmoInstante));
		avisos.incluir(AvisoReposicao.inscrever(SANJI, produto, mesmoInstante));

		assertEquals(List.of(NAMI, SANJI, USOPP), avisos.fila(SKU, 10).stream().map(AvisoReposicao::getCliente).toList());
		assertEquals(List.of(NAMI, SANJI), avisos.fila(SKU, 2).stream().map(AvisoReposicao::getCliente).toList());
		assertTrue(avisos.existe(NAMI, SKU));
		assertEquals(nami.getIdentificador(), avisos.buscar(NAMI, SKU).orElseThrow().getIdentificador());
		assertEquals(3, avisos.contar(SKU));
		assertEquals(3, avisos.contarPorProduto().get(SKU));

		assertTrue(avisos.excluir(usopp.getIdentificador().orElseThrow()));
		assertFalse(avisos.excluir(usopp.getIdentificador().orElseThrow()));
		assertEquals(2, avisos.excluirPorProduto(SKU));
		assertTrue(avisos.contarPorProduto().isEmpty());
	}

	@Test
	void bancoRejeitaSegundoAvisoDoMesmoClienteParaOMesmoProduto() {
		avisos.incluir(AvisoReposicao.inscrever(NAMI, produto, AGORA));
		// Última instrução: a violação invalida a sessão da transação do teste.
		assertThrows(DataIntegrityViolationException.class,
				() -> avisos.incluir(AvisoReposicao.inscrever(NAMI, produto, AGORA.plusSeconds(1))));
	}

	@Test
	void notificacaoGuardaEnviosReservaLeituraEConversao() {
		var lote = lotes.incluir(LoteDisparo.registrar(produto, OrigemReposicao.REPOSICAO, 3, 2, 1, AGORA));
		var loteId = lote.getIdentificador().orElseThrow();
		var primeira = Notificacao.criar(NAMI, produto, loteId, AGORA);
		for (var canal : CanalNotificacao.values()) {
			primeira = primeira.comEnvio(new EnvioCanal(canal, "destino-" + canal, AGORA));
		}
		var nami = notificacoes.incluir(primeira);
		var usopp = notificacoes.incluir(Notificacao.criar(USOPP, produto, loteId, AGORA));

		var lida = notificacoes.buscar(nami.getIdentificador().orElseThrow()).orElseThrow();
		assertEquals(3, lida.getEnvios().size());
		assertTrue(lida.enviadaPor(CanalNotificacao.PUSH));
		assertEquals("/catalogo/" + SKU, lida.link());
		assertEquals(List.of(nami.getIdentificador(), usopp.getIdentificador()),
				notificacoes.doLote(loteId).stream().map(Notificacao::getIdentificador).toList());
		assertEquals(3, lotes.buscar(loteId).orElseThrow().getQuantidadeReposta());
		assertEquals(1, lotes.listar(Optional.of(SKU)).size());

		// Reservas: vigentes até o prazo, vencidas no prazo exato (RN003).
		assertEquals(2, notificacoes.contarReservasVigentes(SKU, AGORA.plusSeconds(60)));
		var prazo = AGORA.plus(Duration.ofMinutes(30));
		assertEquals(0, notificacoes.contarReservasVigentes(SKU, prazo));
		assertEquals(2, notificacoes.reservasVencidas(prazo).size());
		notificacoes.alterar(usopp.encerrarReserva());
		assertEquals(1, notificacoes.reservasAtivas(SKU).size());

		// Leitura (RN004).
		assertEquals(1, notificacoes.contarNaoLidas(NAMI));
		notificacoes.alterar(nami.marcarComoLida());
		assertEquals(0, notificacoes.contarNaoLidas(NAMI));
		assertEquals(SituacaoLeitura.LIDA, notificacoes.listarDoCliente(NAMI).getFirst().getLeitura());
		notificacoes.alterar(usopp.encerrarReserva().dispensar());
		assertTrue(notificacoes.listarDoCliente(USOPP).isEmpty());
		assertEquals(StatusReserva.ENCERRADA,
				notificacoes.buscar(usopp.getIdentificador().orElseThrow()).orElseThrow().getReserva().status());

		// Conversão (RN006): janela inclusiva e contagens por período.
		var pagoEm = AGORA.plus(Duration.ofHours(24));
		assertEquals(1, notificacoes.conversiveis(NAMI, SKU, pagoEm.minus(Duration.ofHours(24)), pagoEm).size());
		var atual = notificacoes.buscar(nami.getIdentificador().orElseThrow()).orElseThrow();
		notificacoes.alterar(atual.registrarConversao(pagoEm));
		assertTrue(notificacoes.conversiveis(NAMI, SKU, AGORA, pagoEm).isEmpty());
		assertEquals(2, notificacoes.contarEnviadas(Optional.empty(), Optional.empty()));
		assertEquals(1, notificacoes.contarConvertidas(Optional.empty(), Optional.empty()));
		assertEquals(0, notificacoes.contarEnviadas(Optional.of(AGORA.plusSeconds(1)), Optional.empty()));
		assertEquals(2, notificacoes.contarEnviadas(Optional.of(AGORA), Optional.of(AGORA)));
	}
}

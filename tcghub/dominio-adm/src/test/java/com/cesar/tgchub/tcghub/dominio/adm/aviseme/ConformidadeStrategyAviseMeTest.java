package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.ICaixaSaidaEmail;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.ICaixaSaidaPush;
import com.cesar.tgchub.tcghub.dominio.adm.produto.OrigemReposicao;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IVitrineLojaSincronizacao;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Conformidade com a trava GoF do AGENTS.md para a T4 (Strategy de canais, sem Observer). */
class ConformidadeStrategyAviseMeTest {
	private static final Path FONTES_AVISEME = Path.of("src/main/java/com/cesar/tgchub/tcghub/dominio/adm/aviseme");
	private static final Instant AGORA = Instant.parse("2026-11-20T10:00:00Z");
	private static final ProdutoAvisavel BOOSTER = new ProdutoAvisavel(new Sku("BB-OP01"), "Booster Box OP-01", 0,
			Visibilidade.ESGOTADO, true);

	private static List<ICanalNotificacaoStrategy> estrategias() {
		return List.of(new PlataformaCanalNotificacaoStrategy(),
				new EmailCanalNotificacaoStrategy(mock(ICaixaSaidaEmail.class)),
				new PushCanalNotificacaoStrategy(mock(ICaixaSaidaPush.class)));
	}

	private static ReposicaoAvisoServico servico(RepositoriosAviseMeEmMemoria repositorios,
			List<ICanalNotificacaoStrategy> lista) {
		return new ReposicaoAvisoServico(mock(ISegurancaServico.class), repositorios.avisos(), repositorios.lotes(),
				repositorios.notificacoes(), c -> new ContatoCliente(c, Optional.of(c + "@tcghub.test")), lista,
				repositorios.produtos(), mock(IVitrineLojaSincronizacao.class),
				java.time.Clock.fixed(AGORA, ZoneOffset.UTC));
	}

	private static void inscrever(RepositoriosAviseMeEmMemoria repositorios, String... clientes) {
		var momento = AGORA.minusSeconds(3600);
		for (var cliente : clientes) {
			momento = momento.plusSeconds(60);
			repositorios.avisos().incluir(AvisoReposicao.inscrever(new UsuarioIdentificador(cliente), BOOSTER, momento));
		}
	}

	@Test
	void cadaCanalTemExatamenteUmaEstrategia() {
		var canais = estrategias().stream().map(ICanalNotificacaoStrategy::canal)
				.collect(Collectors.toCollection(() -> EnumSet.noneOf(CanalNotificacao.class)));
		assertEquals(EnumSet.allOf(CanalNotificacao.class), canais);
		var servico = servico(new RepositoriosAviseMeEmMemoria(), estrategias());
		assertEquals(List.of(CanalNotificacao.values()),
				servico.estrategias().stream().map(ICanalNotificacaoStrategy::canal).toList());
	}

	@Test
	void servicoRejeitaEstrategiaDuplicadaOuAusente() {
		var duplicadas = new ArrayList<>(estrategias());
		duplicadas.add(new PlataformaCanalNotificacaoStrategy());
		var erroDuplicada = assertThrows(IllegalArgumentException.class,
				() -> servico(new RepositoriosAviseMeEmMemoria(), duplicadas));
		assertEquals(ReposicaoAvisoServico.ESTRATEGIA_DUPLICADA_MODELO.formatted(CanalNotificacao.PLATAFORMA),
				erroDuplicada.getMessage());
		var erroAusente = assertThrows(IllegalArgumentException.class,
				() -> servico(new RepositoriosAviseMeEmMemoria(), estrategias().subList(0, 2)));
		assertEquals(ReposicaoAvisoServico.CANAL_SEM_ESTRATEGIA_MODELO.formatted(CanalNotificacao.PUSH),
				erroAusente.getMessage());
	}

	@Test
	void reposicaoChamaTodasAsEstrategiasUmaVezPorCliente() {
		var repositorios = new RepositoriosAviseMeEmMemoria();
		inscrever(repositorios, "Nami", "Usopp", "Sanji");
		var dubles = new ArrayList<ICanalNotificacaoStrategy>();
		for (var canal : CanalNotificacao.values()) {
			var duble = mock(ICanalNotificacaoStrategy.class);
			when(duble.canal()).thenReturn(canal);
			when(duble.enviar(any(), any(), any())).thenReturn(Optional.of(new EnvioCanal(canal, "destino", AGORA)));
			dubles.add(duble);
		}
		var lote = servico(repositorios, dubles).atenderReposicao(BOOSTER, 2, OrigemReposicao.REPOSICAO)
				.orElseThrow();
		assertEquals(2, lote.getAtendidos());
		for (var duble : dubles) {
			verify(duble, org.mockito.Mockito.times(2)).enviar(any(), any(), any());
		}
	}

	@Test
	void ocultarNaoChamaNenhumaEstrategia() {
		var repositorios = new RepositoriosAviseMeEmMemoria();
		inscrever(repositorios, "Nami", "Usopp");
		var dubles = new ArrayList<ICanalNotificacaoStrategy>();
		for (var canal : CanalNotificacao.values()) {
			var duble = mock(ICanalNotificacaoStrategy.class);
			when(duble.canal()).thenReturn(canal);
			dubles.add(duble);
		}
		assertEquals(2, servico(repositorios, dubles).cancelarAvisos(BOOSTER.sku()));
		dubles.forEach(duble -> verify(duble, never()).enviar(any(), any(), any()));
		assertEquals(0, repositorios.avisos().contar(BOOSTER.sku()));
	}

	@Test
	void emailSemEnderecoNaoRegistraEnvio() {
		var caixa = mock(ICaixaSaidaEmail.class);
		var notificacao = Notificacao.criar(new UsuarioIdentificador("Nami"), BOOSTER, new LoteDisparoId(1), AGORA);
		var envio = new EmailCanalNotificacaoStrategy(caixa).enviar(notificacao,
				new ContatoCliente(new UsuarioIdentificador("Nami"), Optional.empty()), AGORA);
		assertTrue(envio.isEmpty());
		verify(caixa, never()).enviar(any(), any(), any());
	}

	@Test
	void contextoNaoDecidePorCanalComSwitchOuIf() throws IOException {
		var fonte = Files.readString(FONTES_AVISEME.resolve("ReposicaoAvisoServico.java"));
		assertFalse(fonte.matches("(?s).*\\bswitch\\s*\\(.*"), "O contexto não pode usar switch");
		assertFalse(fonte.matches("(?s).*(==|!=)\\s*CanalNotificacao\\.\\w+.*"),
				"O contexto não pode comparar o canal");
		assertFalse(fonte.matches("(?s).*CanalNotificacao\\.(PLATAFORMA|EMAIL|PUSH).*"),
				"O contexto não pode citar um canal específico");
	}

	@Test
	void aviseMeNaoUsaObserver() throws IOException {
		try (var arquivos = Files.walk(FONTES_AVISEME)) {
			var fontes = arquivos.filter(p -> p.toString().endsWith(".java")).toList();
			assertTrue(fontes.size() > 20);
			for (var fonte : fontes) {
				assertFalse(fonte.getFileName().toString().contains("Observer"), fonte.toString());
				assertFalse(Files.readString(fonte).matches("(?s).*\\b(implements|extends)\\s+\\w*Observer\\b.*"),
						fonte.toString());
			}
		}
	}
}

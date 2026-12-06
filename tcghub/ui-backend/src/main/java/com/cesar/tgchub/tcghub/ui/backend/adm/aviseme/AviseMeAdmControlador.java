package com.cesar.tgchub.tcghub.ui.backend.adm.aviseme;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.jspecify.annotations.Nullable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cesar.tgchub.tcghub.dominio.adm.aviseme.ConversaoAvisoServico;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.EnvioCanal;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.FilaProduto;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.LoteDisparo;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.LoteDisparoId;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.Notificacao;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.ReposicaoAvisoServico;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.SituacaoLeitura;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.StatusReserva;
import com.cesar.tgchub.tcghub.dominio.adm.produto.OrigemReposicao;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;

import dev.sauloaraujo.d5.framework.ui.Backend;

/**
 * BFF do Avise-me para o administrador (T4, RN007): indicadores e conversão,
 * filas, lotes de disparo com os envios por canal e a prévia da reposição.
 * Percentuais vão como texto com duas casas.
 */
@RestController
@RequestMapping(Backend.PREFIXO + "adm/aviseme")
public class AviseMeAdmControlador {
	private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

	private final ReposicaoAvisoServico reposicaoServico;
	private final ConversaoAvisoServico conversaoServico;
	private final Clock relogio;

	public AviseMeAdmControlador(ReposicaoAvisoServico reposicaoServico, ConversaoAvisoServico conversaoServico,
			Clock relogio) {
		this.reposicaoServico = Objects.requireNonNull(reposicaoServico);
		this.conversaoServico = Objects.requireNonNull(conversaoServico);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@GetMapping("painel")
	public PainelRecurso painel(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate inicio,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate fim) {
		Validar.periodo(inicio, fim);
		var desde = Optional.ofNullable(inicio).map(d -> d.atStartOfDay(FUSO).toInstant());
		var ate = Optional.ofNullable(fim).map(d -> d.plusDays(1).atStartOfDay(FUSO).toInstant().minusNanos(1));
		var painel = conversaoServico.painel(desde, ate);
		var taxa = painel.conversao();
		return new PainelRecurso(painel.aguardando(), painel.produtosComFila(), taxa.enviadas(), taxa.convertidas(),
				taxa.percentual().toPlainString());
	}

	@GetMapping("filas")
	public List<FilaRecurso> filas() {
		return reposicaoServico.filas().stream().map(FilaRecurso::de).toList();
	}

	@GetMapping("filas/{sku}")
	public List<AvisoRecurso> fila(@PathVariable String sku) {
		var posicao = new AtomicInteger();
		return reposicaoServico.fila(new Sku(sku)).stream().map(a -> new AvisoRecurso(posicao.incrementAndGet(),
				a.getCliente().toString(), a.getInscritoEm())).toList();
	}

	@GetMapping("lotes")
	public List<LoteRecurso> lotes(@RequestParam(required = false) @Nullable String sku) {
		return reposicaoServico.lotes(Optional.ofNullable(sku).filter(s -> !s.isBlank()).map(Sku::new)).stream()
				.map(LoteRecurso::de).toList();
	}

	@GetMapping("lotes/{id}")
	public LoteDetalheRecurso lote(@PathVariable long id) {
		reposicaoServico.expirarReservasVencidas();
		var detalhe = reposicaoServico.lote(new LoteDisparoId(id));
		var agora = relogio.instant();
		return new LoteDetalheRecurso(LoteRecurso.de(detalhe.lote()),
				detalhe.notificacoes().stream().map(n -> NotificacaoAdmRecurso.de(n, agora)).toList());
	}

	@GetMapping("previa/{sku}")
	public PreviaRecurso previa(@PathVariable String sku, @RequestParam int quantidade) {
		var previa = reposicaoServico.previa(new Sku(sku), quantidade);
		return new PreviaRecurso(previa.quantidade(), previa.atendidos().stream().map(Object::toString).toList(),
				previa.restantes(), previa.livres());
	}

	private static final class Validar {
		static void periodo(@Nullable LocalDate inicio, @Nullable LocalDate fim) {
			if (inicio != null && fim != null && fim.isBefore(inicio)) {
				throw new IllegalArgumentException("a data final não pode ser anterior à data inicial");
			}
		}
	}

	public record PainelRecurso(int aguardando, int produtosComFila, long enviadas, long convertidas,
			String taxaConversao) {
	}

	public record FilaRecurso(String sku, String nome, int estoque, Visibilidade visibilidade,
			boolean aviseMeHabilitado, int inscritos) {
		static FilaRecurso de(FilaProduto fila) {
			var p = fila.produto();
			return new FilaRecurso(p.sku().toString(), p.nome(), p.estoque(), p.visibilidade(), p.aviseMeHabilitado(),
					fila.inscritos());
		}
	}

	public record AvisoRecurso(int posicao, String cliente, Instant inscritoEm) {
	}

	public record LoteRecurso(long id, String sku, String produtoNome, OrigemReposicao origem,
			int quantidadeReposta, int atendidos, int restantesNaFila, int unidadesLivres, Instant disparadoEm) {
		static LoteRecurso de(LoteDisparo lote) {
			return new LoteRecurso(lote.getIdentificador().orElseThrow().valor(), lote.getProduto().toString(),
					lote.getProdutoNome(), lote.getOrigem(), lote.getQuantidadeReposta(), lote.getAtendidos(),
					lote.getRestantesNaFila(), lote.unidadesLivres(), lote.getDisparadoEm());
		}
	}

	public record EnvioRecurso(String canal, String destino, Instant enviadoEm) {
		static EnvioRecurso de(EnvioCanal envio) {
			return new EnvioRecurso(envio.canal().name(), envio.destino(), envio.enviadoEm());
		}
	}

	public record NotificacaoAdmRecurso(long id, String cliente, Instant criadaEm, SituacaoLeitura leitura,
			StatusReserva reservaStatus, Instant reservaExpiraEm, @Nullable Instant convertidaEm,
			List<EnvioRecurso> envios) {
		static NotificacaoAdmRecurso de(Notificacao n, Instant agora) {
			return new NotificacaoAdmRecurso(n.getIdentificador().orElseThrow().valor(), n.getCliente().toString(),
					n.getCriadaEm(), n.getLeitura(), n.getReserva().statusEm(agora), n.getReserva().expiraEm(),
					n.getConvertidaEm().orElse(null), n.getEnvios().stream().map(EnvioRecurso::de).toList());
		}
	}

	public record LoteDetalheRecurso(LoteRecurso lote, List<NotificacaoAdmRecurso> notificacoes) {
	}

	public record PreviaRecurso(int quantidade, List<String> atendidos, int restantes, int livres) {
	}
}

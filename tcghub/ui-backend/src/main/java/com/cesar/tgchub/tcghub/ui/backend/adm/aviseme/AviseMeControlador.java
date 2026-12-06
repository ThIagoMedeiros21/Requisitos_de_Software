package com.cesar.tgchub.tcghub.ui.backend.adm.aviseme;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

import org.jspecify.annotations.Nullable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.AviseMeServico;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.Notificacao;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.NotificacaoId;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.NotificacaoServico;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.ReposicaoAvisoServico;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.SituacaoAviseMe;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.SituacaoLeitura;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.StatusReserva;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.CarrinhoServico;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.ui.Backend;

/**
 * BFF do Avise-me para o cliente (T4): botão na página do produto, inscrição,
 * sino de notificações e uso da reserva. Antes de cada leitura, as reservas
 * vencidas são expiradas (RN003).
 */
@RestController
@RequestMapping(Backend.PREFIXO + "aviseme")
public class AviseMeControlador {
	private final AviseMeServico aviseMeServico;
	private final NotificacaoServico notificacaoServico;
	private final ReposicaoAvisoServico reposicaoServico;
	private final CarrinhoServico carrinhoServico;
	private final ISegurancaServico segurancaServico;
	private final Clock relogio;

	public AviseMeControlador(AviseMeServico aviseMeServico, NotificacaoServico notificacaoServico,
			ReposicaoAvisoServico reposicaoServico, CarrinhoServico carrinhoServico,
			ISegurancaServico segurancaServico, Clock relogio) {
		this.aviseMeServico = Objects.requireNonNull(aviseMeServico);
		this.notificacaoServico = Objects.requireNonNull(notificacaoServico);
		this.reposicaoServico = Objects.requireNonNull(reposicaoServico);
		this.carrinhoServico = Objects.requireNonNull(carrinhoServico);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.relogio = Objects.requireNonNull(relogio);
	}

	/** RN001 a RN003: aberto ao visitante, que só fica sabendo se o botão aparece. */
	@GetMapping("produto/{sku}")
	public SituacaoRecurso situacao(@PathVariable String sku) {
		reposicaoServico.expirarReservasVencidas();
		var produto = new Sku(sku);
		var situacao = aviseMeServico.criarAutorizacoes().inscrever() ? aviseMeServico.situacao(produto)
				: aviseMeServico.situacaoPublica(produto);
		return SituacaoRecurso.de(situacao);
	}

	@PostMapping("produto/{sku}/inscricao")
	public InscricaoRecurso inscrever(@PathVariable String sku) {
		var inscricao = aviseMeServico.inscrever(new Sku(sku));
		return new InscricaoRecurso(inscricao.aviso().getInscritoEm(), inscricao.posicao());
	}

	@DeleteMapping("produto/{sku}/inscricao")
	public ResponseEntity<Void> cancelar(@PathVariable String sku) {
		aviseMeServico.cancelar(new Sku(sku));
		return ResponseEntity.noContent().build();
	}

	@GetMapping("notificacoes/resumo")
	public ResumoRecurso resumo() {
		reposicaoServico.expirarReservasVencidas();
		var resumo = notificacaoServico.resumo();
		return new ResumoRecurso(resumo.naoLidas(), recursos(resumo.recentesNaoLidas()));
	}

	@GetMapping("notificacoes")
	public List<NotificacaoRecurso> listar() {
		reposicaoServico.expirarReservasVencidas();
		return recursos(notificacaoServico.listar());
	}

	@PostMapping("notificacoes/{id}/lida")
	public NotificacaoRecurso marcarComoLida(@PathVariable long id) {
		return recurso(notificacaoServico.marcarComoLida(new NotificacaoId(id)));
	}

	@PostMapping("notificacoes/{id}/dispensar")
	public NotificacaoRecurso dispensar(@PathVariable long id) {
		return recurso(notificacaoServico.dispensar(new NotificacaoId(id)));
	}

	/** RN003 (decisão D2): a unidade reservada volta à loja e vai para o carrinho do cliente. */
	@PostMapping("notificacoes/{id}/usar-reserva")
	public NotificacaoRecurso usarReserva(@PathVariable long id) {
		reposicaoServico.expirarReservasVencidas();
		var usada = notificacaoServico.usarReserva(new NotificacaoId(id));
		carrinhoServico.adicionarProduto(new UsuarioIdentificador(segurancaServico.getUsuario()),
				new ProdutoIdentificador(usada.getProduto().toString()), 1);
		return recurso(usada);
	}

	private List<NotificacaoRecurso> recursos(List<Notificacao> notificacoes) {
		return notificacoes.stream().map(this::recurso).toList();
	}

	private NotificacaoRecurso recurso(Notificacao notificacao) {
		return NotificacaoRecurso.de(notificacao, relogio.instant());
	}

	public record ReservaRecurso(long notificacao, Instant expiraEm) {
	}

	public record SituacaoRecurso(boolean exibirBotao, boolean inscrito, @Nullable Integer posicao,
			@Nullable ReservaRecurso reserva) {
		static SituacaoRecurso de(SituacaoAviseMe situacao) {
			return new SituacaoRecurso(situacao.exibirBotao(), situacao.inscrito(), situacao.posicao().orElse(null),
					situacao.reserva().map(n -> new ReservaRecurso(n.getIdentificador().orElseThrow().valor(),
							n.getReserva().expiraEm())).orElse(null));
		}
	}

	public record InscricaoRecurso(Instant inscritoEm, int posicao) {
	}

	public record ResumoRecurso(int naoLidas, List<NotificacaoRecurso> recentes) {
	}

	public record NotificacaoRecurso(long id, String produtoSku, String produtoNome, String link, Instant criadaEm,
			SituacaoLeitura leitura, StatusReserva reservaStatus, Instant reservaExpiraEm, boolean convertida) {
		static NotificacaoRecurso de(Notificacao n, Instant agora) {
			return new NotificacaoRecurso(n.getIdentificador().orElseThrow().valor(), n.getProduto().toString(),
					n.getProdutoNome(), n.link(), n.getCriadaEm(), n.getLeitura(), n.getReserva().statusEm(agora),
					n.getReserva().expiraEm(), n.convertida());
		}
	}
}

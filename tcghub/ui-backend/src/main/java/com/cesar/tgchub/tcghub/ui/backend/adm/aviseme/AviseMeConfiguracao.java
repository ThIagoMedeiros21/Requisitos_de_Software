package com.cesar.tgchub.tcghub.ui.backend.adm.aviseme;

import java.time.Clock;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import com.cesar.tgchub.tcghub.dominio.adm.aviseme.AviseMeServico;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.ConversaoAvisoServico;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.EmailCanalNotificacaoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.ICanalNotificacaoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.NotificacaoServico;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.PlataformaCanalNotificacaoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.PushCanalNotificacaoStrategy;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.ReposicaoAvisoServico;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.IAvisoReposicaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.ICaixaSaidaEmail;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.ICaixaSaidaPush;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.IContatoClienteConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.IInteresseReposicaoConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.ILoteDisparoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.INotificacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IVitrineLojaSincronizacao;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Serviços e estratégias do Avise-me (F005). O {@link ReposicaoAvisoServico}
 * também é o gatilho do catálogo: o {@code ProdutoServico} e o
 * {@code MovimentacaoEstoqueServico} o recebem pelo tipo
 * {@code IAvisoReposicaoGatilho}. Uma tarefa agendada expira as reservas
 * vencidas a cada minuto (RN003).
 */
@Configuration
@EnableScheduling
public class AviseMeConfiguracao {
	private static final Logger LOG = LoggerFactory.getLogger(AviseMeConfiguracao.class);

	@Bean
	PlataformaCanalNotificacaoStrategy plataformaCanalNotificacaoStrategy() {
		return new PlataformaCanalNotificacaoStrategy();
	}

	@Bean
	EmailCanalNotificacaoStrategy emailCanalNotificacaoStrategy(ICaixaSaidaEmail caixaSaida) {
		return new EmailCanalNotificacaoStrategy(caixaSaida);
	}

	@Bean
	PushCanalNotificacaoStrategy pushCanalNotificacaoStrategy(ICaixaSaidaPush caixaSaida) {
		return new PushCanalNotificacaoStrategy(caixaSaida);
	}

	@Bean
	ReposicaoAvisoServico reposicaoAvisoServico(ISegurancaServico segurancaServico,
			IAvisoReposicaoRepositorio avisoRepositorio, ILoteDisparoRepositorio loteRepositorio,
			INotificacaoRepositorio notificacaoRepositorio, IContatoClienteConsulta contatoConsulta,
			List<ICanalNotificacaoStrategy> estrategias, IProdutoRepositorio produtoRepositorio,
			IVitrineLojaSincronizacao vitrine, IInteresseReposicaoConsulta interesse, Clock relogio) {
		return new ReposicaoAvisoServico(segurancaServico, avisoRepositorio, loteRepositorio, notificacaoRepositorio,
				contatoConsulta, estrategias, produtoRepositorio, vitrine, interesse, relogio);
	}

	@Bean
	AviseMeServico aviseMeServico(ISegurancaServico segurancaServico, IAvisoReposicaoRepositorio avisoRepositorio,
			INotificacaoRepositorio notificacaoRepositorio, IProdutoRepositorio produtoRepositorio, Clock relogio) {
		return new AviseMeServico(segurancaServico, avisoRepositorio, notificacaoRepositorio, produtoRepositorio,
				relogio);
	}

	@Bean
	NotificacaoServico notificacaoServico(ISegurancaServico segurancaServico,
			INotificacaoRepositorio notificacaoRepositorio, IProdutoRepositorio produtoRepositorio,
			IVitrineLojaSincronizacao vitrine, Clock relogio) {
		return new NotificacaoServico(segurancaServico, notificacaoRepositorio, produtoRepositorio, vitrine, relogio);
	}

	@Bean
	ConversaoAvisoServico conversaoAvisoServico(ISegurancaServico segurancaServico,
			INotificacaoRepositorio notificacaoRepositorio, IAvisoReposicaoRepositorio avisoRepositorio) {
		return new ConversaoAvisoServico(segurancaServico, notificacaoRepositorio, avisoRepositorio);
	}

	@Bean
	ExpiracaoReservasAviseMe expiracaoReservasAviseMe(ReposicaoAvisoServico reposicaoServico) {
		return new ExpiracaoReservasAviseMe(reposicaoServico);
	}

	/** RN003: a cada minuto, as reservas vencidas viram EXPIRADA e a unidade volta à vitrine. */
	public static final class ExpiracaoReservasAviseMe {
		private final ReposicaoAvisoServico reposicaoServico;

		ExpiracaoReservasAviseMe(ReposicaoAvisoServico reposicaoServico) {
			this.reposicaoServico = reposicaoServico;
		}

		@Scheduled(initialDelayString = "${tcghub.aviseme.expiracao.atraso:60000}",
				fixedDelayString = "${tcghub.aviseme.expiracao.intervalo:60000}")
		public void expirar() {
			var expiradas = reposicaoServico.expirarReservasVencidas();
			if (expiradas > 0) {
				LOG.info("Avise-me: {} reserva(s) expirada(s)", expiradas);
			}
		}
	}
}

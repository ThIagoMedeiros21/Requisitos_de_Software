package com.cesar.tgchub.tcghub.infraestrutura.adm.aviseme;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.ICaixaSaidaEmail;

/**
 * Caixa de saída do e-mail (decisão D3): sem servidor SMTP, a mensagem vai para
 * o log da aplicação, e o envio fica registrado em ECN_ENVIO_CANAL pela
 * notificação. Trocar por SMTP real é trocar esta classe.
 */
public class CaixaSaidaEmailInfra implements ICaixaSaidaEmail {
	private static final Logger LOG = LoggerFactory.getLogger(CaixaSaidaEmailInfra.class);

	@Override
	public void enviar(String destinatario, String assunto, String corpo) {
		LOG.info("Avise-me: e-mail para {} | {} | {}", destinatario, assunto, corpo.replace('\n', ' '));
	}
}

package com.cesar.tgchub.tcghub.infraestrutura.adm.aviseme;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.ICaixaSaidaPush;

/**
 * Caixa de saída do push (decisão D3): o navegador do cliente busca as
 * notificações novas e mostra o alerta pela API de notificação; aqui o envio só
 * vai para o log, e fica gravado em ECN_ENVIO_CANAL pela notificação.
 */
public class CaixaSaidaPushInfra implements ICaixaSaidaPush {
	private static final Logger LOG = LoggerFactory.getLogger(CaixaSaidaPushInfra.class);

	@Override
	public void enviar(UsuarioIdentificador destinatario, String titulo, String link) {
		LOG.info("Avise-me: push para {} | {} | {}", destinatario, titulo, link);
	}
}

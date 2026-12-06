package com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi;

/** Entrega do canal de e-mail (decisão D3: caixa de saída, sem servidor SMTP). */
public interface ICaixaSaidaEmail {
	void enviar(String destinatario, String assunto, String corpo);
}

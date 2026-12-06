package com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;

/** Entrega do canal de push (decisão D3: alerta exibido pelo navegador do cliente). */
public interface ICaixaSaidaPush {
	void enviar(UsuarioIdentificador destinatario, String titulo, String link);
}

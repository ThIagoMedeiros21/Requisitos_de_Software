package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.time.Instant;
import java.util.Optional;

/**
 * Padrão Strategy (Thiago Medeiros): cada canal entrega a mesma notificação de
 * reposição com um contrato único. A estratégia decide só a entrega (destino,
 * conteúdo e registro do envio); a fila, a reserva e o lote não dependem do
 * canal. Devolve vazio quando o canal não tem destino para o cliente.
 */
public interface ICanalNotificacaoStrategy {
	CanalNotificacao canal();

	Optional<EnvioCanal> enviar(Notificacao notificacao, ContatoCliente contato, Instant agora);
}

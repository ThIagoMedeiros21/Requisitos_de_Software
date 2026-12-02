package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * RN005: registro auditável do encerramento financeiro (tipo, motivo, quem e
 * quando). O responsável é vazio quando o sistema encerra o pedido (estorno).
 */
public record Encerramento(TipoEncerramentoFinanceiro tipo, Optional<String> motivo,
		Optional<UsuarioIdentificador> responsavel, Instant ocorridoEm) implements IObjetoValor {
	public static final int TAMANHO_MOTIVO = 300;

	public Encerramento {
		Objects.requireNonNull(tipo, "O tipo do encerramento é obrigatório");
		motivo = Objects.requireNonNull(motivo).map(String::trim).filter(m -> !m.isEmpty());
		motivo.ifPresent(m -> Validate.isTrue(m.length() <= TAMANHO_MOTIVO,
				"O motivo não pode ter mais de %d caracteres", TAMANHO_MOTIVO));
		Objects.requireNonNull(responsavel);
		Objects.requireNonNull(ocorridoEm, "A data do encerramento é obrigatória");
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** Contato do cliente no momento do envio, lido da conta (o e-mail não é copiado para o aviso). */
public record ContatoCliente(UsuarioIdentificador usuario, Optional<String> email) implements IObjetoValor {
	public ContatoCliente {
		Objects.requireNonNull(usuario, "O usuário do contato é obrigatório");
		email = Objects.requireNonNull(email).map(String::trim).filter(valor -> !valor.isEmpty());
	}
}

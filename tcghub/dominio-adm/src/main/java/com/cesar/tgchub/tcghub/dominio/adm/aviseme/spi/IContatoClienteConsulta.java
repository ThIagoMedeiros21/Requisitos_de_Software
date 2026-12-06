package com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.ContatoCliente;

/** Lê o contato da conta do cliente; implementada em infraestrutura. */
public interface IContatoClienteConsulta {
	ContatoCliente contatoDe(UsuarioIdentificador cliente);
}

package com.cesar.tgchub.tcghub.infraestrutura.adm.aviseme;

import java.util.Objects;

import com.cesar.tgchub.tcghub.dominio.IUsuarioContaRepositorio;
import com.cesar.tgchub.tcghub.dominio.UsuarioConta;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.ContatoCliente;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.IContatoClienteConsulta;

/** Lê o e-mail da conta do cliente no momento do envio. */
public class ContatoClienteConsultaInfra implements IContatoClienteConsulta {
	private final IUsuarioContaRepositorio contaRepositorio;

	public ContatoClienteConsultaInfra(IUsuarioContaRepositorio contaRepositorio) {
		this.contaRepositorio = Objects.requireNonNull(contaRepositorio);
	}

	@Override
	public ContatoCliente contatoDe(UsuarioIdentificador cliente) {
		var email = contaRepositorio.buscarPorUsuarioOuEmailIgnoreCase(cliente.toString())
				.filter(conta -> conta.getUsuario().toString().equalsIgnoreCase(cliente.toString()))
				.map(UsuarioConta::getEmail);
		return new ContatoCliente(cliente, email);
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.util.Objects;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutenticadoExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/** RN007: papéis do Avise-me, lidos da segurança da aplicação. */
public final class AcessoAviseMe {
	public static final String CLIENTE_NAO_AUTORIZADO = "Somente clientes autenticados podem usar o Avise-me";
	public static final String ADMIN_NAO_AUTORIZADO = "Somente administradores podem consultar o Avise-me";
	public static final String NAO_E_DONO = "A notificação pertence a outro cliente";

	private final ISegurancaServico segurancaServico;

	public AcessoAviseMe(ISegurancaServico segurancaServico) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	public boolean ehCliente() {
		return possui(Autorizacao.USUARIO) || possui(Autorizacao.ADMINISTRADOR);
	}

	public boolean ehAdministrador() {
		return possui(Autorizacao.ADMINISTRADOR);
	}

	/** Cliente autenticado que está agindo; sem papel, a ação é recusada. */
	public UsuarioIdentificador cliente() {
		if (!ehCliente()) {
			throw new NaoAutorizadoExcecao(CLIENTE_NAO_AUTORIZADO);
		}
		return new UsuarioIdentificador(segurancaServico.getUsuario());
	}

	public void validarAdministrador() {
		if (!ehAdministrador()) {
			throw new NaoAutorizadoExcecao(ADMIN_NAO_AUTORIZADO);
		}
	}

	public AviseMeAutorizacoes autorizacoesCliente() {
		return new AviseMeAutorizacoes(ehCliente());
	}

	public AviseMeAdmAutorizacoes autorizacoesAdministrador() {
		return new AviseMeAdmAutorizacoes(ehAdministrador());
	}

	private boolean possui(Autorizacao autorizacao) {
		try {
			return segurancaServico.possuiAutorizacao(autorizacao.name());
		} catch (NaoAutenticadoExcecao excecao) {
			return false;
		}
	}
}

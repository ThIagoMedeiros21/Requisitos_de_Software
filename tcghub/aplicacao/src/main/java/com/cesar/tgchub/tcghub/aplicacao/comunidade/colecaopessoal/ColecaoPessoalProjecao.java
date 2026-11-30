package com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal;

import java.time.Instant;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoalIdentificador;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

public final class ColecaoPessoalProjecao implements IProjecao<ColecaoPessoal> {
	private final ColecaoPessoalIdentificador identificador;
	private final UsuarioIdentificador usuario;
	private final boolean resumoPublico;
	private final int quantidadeItens;
	private final Instant criadoEm;
	private final Instant atualizadoEm;

	public ColecaoPessoalProjecao(ColecaoPessoalIdentificador identificador, UsuarioIdentificador usuario,
			boolean resumoPublico, int quantidadeItens, Instant criadoEm, Instant atualizadoEm) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador da coleção é obrigatório");
		this.usuario = Objects.requireNonNull(usuario, "O usuário proprietário é obrigatório");
		this.resumoPublico = resumoPublico;
		Validate.isTrue(quantidadeItens >= 0, "A quantidade de itens não pode ser negativa");
		this.quantidadeItens = quantidadeItens;
		this.criadoEm = Objects.requireNonNull(criadoEm, "A data de criação é obrigatória");
		this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "A data de atualização é obrigatória");
	}

	public ColecaoPessoalProjecao(Long identificador, String usuario, boolean resumoPublico, int quantidadeItens,
			Instant criadoEm, Instant atualizadoEm) {
		this(new ColecaoPessoalIdentificador(Objects.requireNonNull(identificador).toString()),
				new UsuarioIdentificador(usuario), resumoPublico, quantidadeItens, criadoEm, atualizadoEm);
	}

	public ColecaoPessoalIdentificador getIdentificador() {
		return identificador;
	}

	public UsuarioIdentificador getUsuario() {
		return usuario;
	}

	public boolean isResumoPublico() {
		return resumoPublico;
	}

	public int getQuantidadeItens() {
		return quantidadeItens;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}
}

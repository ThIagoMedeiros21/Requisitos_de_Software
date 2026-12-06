package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;

/** Identificador do aviso de reposição, gerado na inclusão. */
public record AvisoReposicaoId(long valor) implements IIdentificador {
	public AvisoReposicaoId {
		Validate.isTrue(valor > 0, "O identificador deve ser positivo");
	}

	@Override
	public String toString() {
		return Long.toString(valor);
	}
}

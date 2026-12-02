package com.cesar.tgchub.tcghub.dominio.adm.produto;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Código único que identifica um ajuste de estoque no log de auditoria (RN006). */
public final class CodigoAuditoria extends ObjetoValorStringAbstrato {
	public static final int TAMANHO = 40;
	public static final String PREFIXO = "AUD-";

	public CodigoAuditoria(String valor) {
		super(validar(valor));
	}

	public static CodigoAuditoria gerar() {
		var aleatorio = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(Locale.ROOT);
		return new CodigoAuditoria(PREFIXO + aleatorio);
	}

	private static String validar(String valor) {
		var limpo = Objects.requireNonNull(valor, "O código de auditoria é obrigatório").trim();
		Validate.notBlank(limpo, "O código de auditoria é obrigatório");
		Validate.isTrue(limpo.length() <= TAMANHO, "O código de auditoria não pode ter mais de %d caracteres",
				TAMANHO);
		return limpo;
	}
}

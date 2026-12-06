package com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot;

import java.util.Objects;
import java.util.regex.Pattern;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Código do snapshot (exemplo: SNAP-001), gerado em sequência na exportação. */
public final class CodigoSnapshot extends ObjetoValorStringAbstrato implements IIdentificador {
	public static final Pattern FORMATO = Pattern.compile("^SNAP-\\d{3,}$");

	public CodigoSnapshot(String valor) {
		super(validar(valor));
	}

	public static CodigoSnapshot sequencial(long numero) {
		Validate.isTrue(numero > 0, "O número do snapshot deve ser positivo");
		return new CodigoSnapshot("SNAP-%03d".formatted(numero));
	}

	private static String validar(String valor) {
		var limpo = Objects.requireNonNull(valor, "O código do snapshot é obrigatório").trim().toUpperCase();
		Validate.isTrue(FORMATO.matcher(limpo).matches(), "O código do snapshot %s deve seguir o formato SNAP-<número>",
				limpo);
		return limpo;
	}
}

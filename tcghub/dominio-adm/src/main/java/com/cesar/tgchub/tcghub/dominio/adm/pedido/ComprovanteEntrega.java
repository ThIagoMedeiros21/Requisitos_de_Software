package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.time.Instant;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * RN004: comprovante exigido na confirmação de entrega. A assinatura digital é
 * um texto (imagem PNG em data URL desenhada na tela, ou referência a arquivo).
 */
public record ComprovanteEntrega(String recebedor, Instant entregueEm, String assinatura) implements IObjetoValor {
	public static final String COMPROVANTE_INCOMPLETO = "O comprovante exige recebedor, data e hora e assinatura digital";
	public static final int TAMANHO_RECEBEDOR = 120;
	public static final int TAMANHO_ASSINATURA = 500_000;

	public ComprovanteEntrega {
		Validate.isTrue(StringUtils.isNotBlank(recebedor) && entregueEm != null && StringUtils.isNotBlank(assinatura),
				COMPROVANTE_INCOMPLETO);
		recebedor = recebedor.trim();
		Validate.isTrue(recebedor.length() <= TAMANHO_RECEBEDOR, "O recebedor não pode ter mais de %d caracteres",
				TAMANHO_RECEBEDOR);
		Validate.isTrue(assinatura.length() <= TAMANHO_ASSINATURA, "A assinatura digital é grande demais");
	}

	/** Monta o comprovante a partir de dados possivelmente ausentes, rejeitando-os com a mensagem da RN004. */
	public static ComprovanteEntrega informar(@Nullable String recebedor, @Nullable Instant entregueEm,
			@Nullable String assinatura) {
		Validate.isTrue(StringUtils.isNotBlank(recebedor) && entregueEm != null && StringUtils.isNotBlank(assinatura),
				COMPROVANTE_INCOMPLETO);
		return new ComprovanteEntrega(Objects.requireNonNull(recebedor), Objects.requireNonNull(entregueEm),
				Objects.requireNonNull(assinatura));
	}
}

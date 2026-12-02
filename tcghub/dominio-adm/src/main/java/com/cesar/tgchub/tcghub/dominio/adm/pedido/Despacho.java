package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.time.LocalDate;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** RN003: dados de envio exigidos no despacho do pedido. */
public record Despacho(String transportadora, String codigoRastreio, LocalDate dataEnvio, LocalDate previsaoEntrega)
		implements IObjetoValor {
	public static final String DADOS_OBRIGATORIOS = "Transportadora, código de rastreio, data de envio e previsão de entrega são obrigatórios";
	public static final String PREVISAO_ANTERIOR = "A previsão de entrega não pode ser anterior à data de envio";
	public static final int TAMANHO_TRANSPORTADORA = 80;
	public static final int TAMANHO_RASTREIO = 100;

	public Despacho {
		Validate.isTrue(StringUtils.isNotBlank(transportadora) && StringUtils.isNotBlank(codigoRastreio)
				&& dataEnvio != null && previsaoEntrega != null, DADOS_OBRIGATORIOS);
		transportadora = transportadora.trim();
		codigoRastreio = codigoRastreio.trim().toUpperCase();
		Validate.isTrue(transportadora.length() <= TAMANHO_TRANSPORTADORA,
				"A transportadora não pode ter mais de %d caracteres", TAMANHO_TRANSPORTADORA);
		Validate.isTrue(codigoRastreio.length() <= TAMANHO_RASTREIO,
				"O código de rastreio não pode ter mais de %d caracteres", TAMANHO_RASTREIO);
		Validate.isTrue(!previsaoEntrega.isBefore(dataEnvio), PREVISAO_ANTERIOR);
	}

	/** Monta o despacho a partir de dados possivelmente ausentes, rejeitando-os com a mensagem da RN003. */
	public static Despacho informar(@Nullable String transportadora, @Nullable String codigoRastreio,
			@Nullable LocalDate dataEnvio, @Nullable LocalDate previsaoEntrega) {
		Validate.isTrue(StringUtils.isNotBlank(transportadora) && StringUtils.isNotBlank(codigoRastreio)
				&& dataEnvio != null && previsaoEntrega != null, DADOS_OBRIGATORIOS);
		return new Despacho(Objects.requireNonNull(transportadora), Objects.requireNonNull(codigoRastreio),
				Objects.requireNonNull(dataEnvio), Objects.requireNonNull(previsaoEntrega));
	}
}

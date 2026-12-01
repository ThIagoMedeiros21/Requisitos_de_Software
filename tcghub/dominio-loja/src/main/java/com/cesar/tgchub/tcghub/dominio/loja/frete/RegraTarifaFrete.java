package com.cesar.tgchub.tcghub.dominio.loja.frete;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class RegraTarifaFrete implements IAgregado<RegraTarifaFreteIdentificador> {
	private static final Pattern PADRAO_CEP = Pattern.compile("^\\d{5}-?\\d{3}$");

	private final Optional<RegraTarifaFreteIdentificador> identificador;
	private final String cepInicio;
	private final String cepFim;
	private final int pesoMaximoGramas;
	private final ModalidadeFrete modalidade;
	private final BigDecimal valor;
	private final int prazoDias;
	private final boolean ativa;

	public RegraTarifaFrete(Optional<RegraTarifaFreteIdentificador> identificador, String cepInicio, String cepFim,
			int pesoMaximoGramas, ModalidadeFrete modalidade, BigDecimal valor, int prazoDias, boolean ativa) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador não pode ser nulo");
		var cepInicioDigitos = normalizarCepDigitos(cepInicio, "O CEP inicial é obrigatório");
		var cepFimDigitos = normalizarCepDigitos(cepFim, "O CEP final é obrigatório");
		Validate.isTrue(cepInicioDigitos.compareTo(cepFimDigitos) <= 0,
				"O CEP inicial não pode ser maior que o CEP final");
		this.cepInicio = formatarCep(cepInicioDigitos);
		this.cepFim = formatarCep(cepFimDigitos);
		Validate.isTrue(pesoMaximoGramas > 0, "O peso máximo em gramas deve ser positivo");
		this.pesoMaximoGramas = pesoMaximoGramas;
		this.modalidade = Objects.requireNonNull(modalidade, "A modalidade de frete é obrigatória");
		Objects.requireNonNull(valor, "O valor do frete é obrigatório");
		Validate.isTrue(valor.compareTo(BigDecimal.ZERO) >= 0, "O valor do frete não pode ser negativo");
		this.valor = valor.setScale(2, RoundingMode.HALF_UP);
		Validate.isTrue(prazoDias > 0, "O prazo em dias deve ser positivo");
		this.prazoDias = prazoDias;
		this.ativa = ativa;
	}

	public static String normalizarCepDigitos(String cep, String mensagemObrigatorio) {
		Objects.requireNonNull(cep, mensagemObrigatorio);
		var limpo = cep.trim();
		Validate.notBlank(limpo, mensagemObrigatorio);
		Validate.isTrue(PADRAO_CEP.matcher(limpo).matches(), "CEP inválido: %s", cep);
		return limpo.replace("-", "");
	}

	public static String formatarCep(String cepDigitos) {
		return cepDigitos.substring(0, 5) + "-" + cepDigitos.substring(5);
	}

	@Override
	public Optional<RegraTarifaFreteIdentificador> getIdentificador() {
		return identificador;
	}

	public String getCepInicio() {
		return cepInicio;
	}

	public String getCepFim() {
		return cepFim;
	}

	public int getPesoMaximoGramas() {
		return pesoMaximoGramas;
	}

	public ModalidadeFrete getModalidade() {
		return modalidade;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public int getPrazoDias() {
		return prazoDias;
	}

	public boolean isAtiva() {
		return ativa;
	}

	public boolean aplicaPara(String cep, int pesoGramas, ModalidadeFrete modalidadeConsulta) {
		Objects.requireNonNull(cep, "O CEP é obrigatório");
		Objects.requireNonNull(modalidadeConsulta, "A modalidade é obrigatória");
		if (!ativa || this.modalidade != modalidadeConsulta || pesoGramas <= 0 || pesoGramas > pesoMaximoGramas) {
			return false;
		}
		var digitos = normalizarCepDigitos(cep, "O CEP de destino é obrigatório");
		var inicioDigitos = cepInicio.replace("-", "");
		var fimDigitos = cepFim.replace("-", "");
		return digitos.compareTo(inicioDigitos) >= 0 && digitos.compareTo(fimDigitos) <= 0;
	}

	public TarifaFrete paraTarifaFrete() {
		return new TarifaFrete(modalidade, valor, prazoDias);
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (RegraTarifaFrete) objeto;
		return pesoMaximoGramas == outro.pesoMaximoGramas && prazoDias == outro.prazoDias && ativa == outro.ativa
				&& identificador.equals(outro.identificador) && cepInicio.equals(outro.cepInicio)
				&& cepFim.equals(outro.cepFim) && modalidade == outro.modalidade && valor.equals(outro.valor);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, cepInicio, cepFim, pesoMaximoGramas, modalidade, valor, prazoDias, ativa);
	}
}

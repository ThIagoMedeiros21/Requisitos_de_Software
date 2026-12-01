package com.cesar.tgchub.tcghub.infraestrutura.loja.frete;

import java.math.BigDecimal;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.RegraTarifaFrete;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "TRF_TARIFA_FRETE", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "TRF_CEP_INICIO", "TRF_CEP_FIM", "TRF_PESO_MAXIMO_GRAMAS",
				"TRF_MODALIDADE" }) })
public class RegraTarifaFreteJpa implements IAgregadoJpa<RegraTarifaFrete> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "TRF_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "TRF_CEP_INICIO", nullable = false, length = 20)
	@NotNull
	@Size(max = 20)
	private String cepInicio;

	@Column(name = "TRF_CEP_FIM", nullable = false, length = 20)
	@NotNull
	@Size(max = 20)
	private String cepFim;

	@Column(name = "TRF_PESO_MAXIMO_GRAMAS", nullable = false)
	private int pesoMaximoGramas;

	@Enumerated(EnumType.STRING)
	@Column(name = "TRF_MODALIDADE", nullable = false, length = 20)
	@NotNull
	private ModalidadeFrete modalidade;

	@Column(name = "TRF_VALOR", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal valor;

	@Column(name = "TRF_PRAZO_DIAS", nullable = false)
	private int prazoDias;

	@Column(name = "TRF_ATIVA", nullable = false)
	private boolean ativa;

	protected RegraTarifaFreteJpa() {
	}

	public RegraTarifaFreteJpa(@Nullable Long identificador, String cepInicio, String cepFim, int pesoMaximoGramas,
			ModalidadeFrete modalidade, BigDecimal valor, int prazoDias, boolean ativa) {
		this.identificador = identificador;
		this.cepInicio = cepInicio;
		this.cepFim = cepFim;
		this.pesoMaximoGramas = pesoMaximoGramas;
		this.modalidade = modalidade;
		this.valor = valor;
		this.prazoDias = prazoDias;
		this.ativa = ativa;
	}

	public @Nullable Long getIdentificador() {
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

	public void atualizar(String cepInicio, String cepFim, int pesoMaximoGramas, ModalidadeFrete modalidade,
			BigDecimal valor, int prazoDias, boolean ativa) {
		this.cepInicio = cepInicio;
		this.cepFim = cepFim;
		this.pesoMaximoGramas = pesoMaximoGramas;
		this.modalidade = modalidade;
		this.valor = valor;
		this.prazoDias = prazoDias;
		this.ativa = ativa;
	}
}

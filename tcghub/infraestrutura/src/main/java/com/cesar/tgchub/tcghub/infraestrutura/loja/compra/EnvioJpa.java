package com.cesar.tgchub.tcghub.infraestrutura.loja.compra;

import java.time.Instant;

import org.jspecify.annotations.Nullable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "ENV_ENVIO")
public class EnvioJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ENV_ID", updatable = false)
	private @Nullable Long identificador;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "PED_ID", unique = true, nullable = false)
	@NotNull
	private PedidoJpa pedido;

	@Column(name = "ENV_STATUS", nullable = false, length = 30)
	@NotNull
	@Size(max = 30)
	private String status;

	@Column(name = "ENV_CODIGO_RASTREIO", length = 100)
	@Size(max = 100)
	private @Nullable String codigoRastreio;

	@Column(name = "ENV_POSTADO_EM")
	private @Nullable Instant postadoEm;

	@Column(name = "ENV_ENTREGUE_EM")
	private @Nullable Instant entregueEm;

	protected EnvioJpa() {
	}

	public EnvioJpa(PedidoJpa pedido, String status, @Nullable String codigoRastreio, @Nullable Instant postadoEm,
			@Nullable Instant entregueEm) {
		this.pedido = pedido;
		this.status = status;
		this.codigoRastreio = codigoRastreio;
		this.postadoEm = postadoEm;
		this.entregueEm = entregueEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public PedidoJpa getPedido() {
		return pedido;
	}

	public String getStatus() {
		return status;
	}

	public @Nullable String getCodigoRastreio() {
		return codigoRastreio;
	}

	public @Nullable Instant getPostadoEm() {
		return postadoEm;
	}

	public @Nullable Instant getEntregueEm() {
		return entregueEm;
	}

	public void atualizar(String status, @Nullable String codigoRastreio, @Nullable Instant postadoEm,
			@Nullable Instant entregueEm) {
		this.status = status;
		this.codigoRastreio = codigoRastreio;
		this.postadoEm = postadoEm;
		this.entregueEm = entregueEm;
	}
}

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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "EVP_EVENTO_PEDIDO", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "PED_ID", "EVP_INDICE" }) })
public class EventoPedidoJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "EVP_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "PED_ID", nullable = false)
	@NotNull
	private PedidoJpa pedido;

	@Column(name = "EVP_INDICE", nullable = false)
	private int indice;

	@Column(name = "EVP_TIPO_EVENTO", nullable = false, length = 50)
	@NotNull
	@Size(max = 50)
	private String tipoEvento;

	@Column(name = "EVP_DESCRICAO", nullable = false, length = 300)
	@NotNull
	@Size(max = 300)
	private String descricao;

	@Column(name = "EVP_OCORRIDO_EM", nullable = false)
	@NotNull
	private Instant ocorridoEm;

	protected EventoPedidoJpa() {
	}

	public EventoPedidoJpa(PedidoJpa pedido, int indice, String tipoEvento, String descricao, Instant ocorridoEm) {
		this.pedido = pedido;
		this.indice = indice;
		this.tipoEvento = tipoEvento;
		this.descricao = descricao;
		this.ocorridoEm = ocorridoEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public PedidoJpa getPedido() {
		return pedido;
	}

	public int getIndice() {
		return indice;
	}

	public String getTipoEvento() {
		return tipoEvento;
	}

	public String getDescricao() {
		return descricao;
	}

	public Instant getOcorridoEm() {
		return ocorridoEm;
	}
}

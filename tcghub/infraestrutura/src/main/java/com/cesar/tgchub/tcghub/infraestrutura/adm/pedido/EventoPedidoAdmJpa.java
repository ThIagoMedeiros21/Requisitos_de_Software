package com.cesar.tgchub.tcghub.infraestrutura.adm.pedido;

import java.math.BigDecimal;
import java.time.Instant;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.pedido.Encerramento;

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

/** Evento de negócio do pedido, gravado para leitura posterior pelo Dashboard (T3). */
@Entity
@Table(name = "EPA_EVENTO_PEDIDO_ADM", uniqueConstraints = @UniqueConstraint(columnNames = { "PAD_ID",
		"EPA_TIPO" }))
public class EventoPedidoAdmJpa {
	public static final int TAMANHO_TIPO = 30;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "EPA_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "PAD_ID", nullable = false)
	@NotNull
	private PedidoAdmJpa pedido;

	@Column(name = "EPA_TIPO", nullable = false, length = TAMANHO_TIPO)
	@NotNull
	private String tipo;

	@Column(name = "EPA_VALOR", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal valor;

	@Column(name = "EPA_MOTIVO", length = Encerramento.TAMANHO_MOTIVO)
	private @Nullable String motivo;

	@Column(name = "EPA_DATA", nullable = false)
	@NotNull
	private Instant data;

	@Column(name = "EPA_CONSUMIDO", nullable = false)
	private boolean consumido;

	protected EventoPedidoAdmJpa() {
	}

	public EventoPedidoAdmJpa(PedidoAdmJpa pedido, String tipo, BigDecimal valor, @Nullable String motivo,
			Instant data) {
		this.pedido = pedido;
		this.tipo = tipo;
		this.valor = valor;
		this.motivo = motivo;
		this.data = data;
		this.consumido = false;
	}

	public String getTipo() {
		return tipo;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public Instant getData() {
		return data;
	}
}

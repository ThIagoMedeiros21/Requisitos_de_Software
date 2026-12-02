package com.cesar.tgchub.tcghub.infraestrutura.adm.pedido;

import java.time.Instant;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.pedido.EventoRastreio;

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

@Entity
@Table(name = "RAS_EVENTO_RASTREIO", uniqueConstraints = @UniqueConstraint(columnNames = { "PAD_ID", "RAS_INDICE" }))
public class EventoRastreioJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "RAS_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "PAD_ID", nullable = false)
	@NotNull
	private PedidoAdmJpa pedido;

	@Column(name = "RAS_INDICE", nullable = false)
	private int indice;

	@Column(name = "RAS_DESCRICAO", nullable = false, length = EventoRastreio.TAMANHO_DESCRICAO)
	@NotNull
	private String descricao;

	@Column(name = "RAS_LOCAL", nullable = false, length = EventoRastreio.TAMANHO_LOCAL)
	@NotNull
	private String local;

	@Column(name = "RAS_OCORRIDO_EM", nullable = false)
	@NotNull
	private Instant ocorridoEm;

	protected EventoRastreioJpa() {
	}

	public EventoRastreioJpa(PedidoAdmJpa pedido, int indice, EventoRastreio evento) {
		this.pedido = pedido;
		this.indice = indice;
		this.descricao = evento.descricao();
		this.local = evento.local();
		this.ocorridoEm = evento.ocorridoEm();
	}

	public EventoRastreio paraValor() {
		return new EventoRastreio(descricao, local, ocorridoEm);
	}

	public int getIndice() {
		return indice;
	}
}

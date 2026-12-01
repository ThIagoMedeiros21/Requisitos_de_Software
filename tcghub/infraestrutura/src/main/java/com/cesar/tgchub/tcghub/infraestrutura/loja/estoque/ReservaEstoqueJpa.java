package com.cesar.tgchub.tcghub.infraestrutura.loja.estoque;

import java.time.Instant;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.StatusReservaEstoque;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "RES_RESERVA_ESTOQUE", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "EST_ID", "RES_INDICE" }),
		@UniqueConstraint(columnNames = { "EST_ID", "RES_PEDIDO_ID" }) })
public class ReservaEstoqueJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "RES_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "EST_ID", nullable = false)
	@NotNull
	private DisponibilidadeProdutoJpa disponibilidade;

	@Column(name = "RES_INDICE", nullable = false)
	private int indice;

	@Column(name = "RES_PEDIDO_ID", nullable = false, length = PedidoIdentificador.TAMANHO)
	@NotNull
	@Size(max = PedidoIdentificador.TAMANHO)
	private String pedido;

	@Column(name = "RES_QUANTIDADE", nullable = false)
	private int quantidade;

	@Enumerated(EnumType.STRING)
	@Column(name = "RES_STATUS", nullable = false, length = 30)
	@NotNull
	private StatusReservaEstoque status;

	@Column(name = "RES_EXPIRA_EM", nullable = false)
	@NotNull
	private Instant expiraEm;

	protected ReservaEstoqueJpa() {
	}

	public ReservaEstoqueJpa(DisponibilidadeProdutoJpa disponibilidade, int indice, String pedido, int quantidade,
			StatusReservaEstoque status, Instant expiraEm) {
		this.disponibilidade = disponibilidade;
		this.indice = indice;
		this.pedido = pedido;
		this.quantidade = quantidade;
		this.status = status;
		this.expiraEm = expiraEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public DisponibilidadeProdutoJpa getDisponibilidade() {
		return disponibilidade;
	}

	public int getIndice() {
		return indice;
	}

	public String getPedido() {
		return pedido;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public StatusReservaEstoque getStatus() {
		return status;
	}

	public Instant getExpiraEm() {
		return expiraEm;
	}
}

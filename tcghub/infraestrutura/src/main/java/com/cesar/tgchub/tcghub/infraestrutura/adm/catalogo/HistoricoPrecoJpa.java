package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.math.BigDecimal;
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
@Table(name = "HPR_HISTORICO_PRECO", uniqueConstraints = @UniqueConstraint(columnNames = { "PCT_ID", "HPR_INDICE" }))
public class HistoricoPrecoJpa {
	public static final int TAMANHO_ADMIN = 100;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "HPR_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "PCT_ID", nullable = false)
	@NotNull
	private ProdutoCatalogoJpa produto;

	@Column(name = "HPR_INDICE", nullable = false)
	private int indice;

	@Column(name = "HPR_PRECO_ANTERIOR", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal precoAnterior;

	@Column(name = "HPR_PRECO_NOVO", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal precoNovo;

	@Column(name = "HPR_ADMIN_ID", nullable = false, length = TAMANHO_ADMIN)
	@NotNull
	@Size(max = TAMANHO_ADMIN)
	private String administrador;

	@Column(name = "HPR_DATA", nullable = false)
	@NotNull
	private Instant data;

	protected HistoricoPrecoJpa() {
	}

	public HistoricoPrecoJpa(ProdutoCatalogoJpa produto, int indice, BigDecimal precoAnterior, BigDecimal precoNovo,
			String administrador, Instant data) {
		this.produto = produto;
		this.indice = indice;
		this.precoAnterior = precoAnterior;
		this.precoNovo = precoNovo;
		this.administrador = administrador;
		this.data = data;
	}

	public int getIndice() {
		return indice;
	}

	public BigDecimal getPrecoAnterior() {
		return precoAnterior;
	}

	public BigDecimal getPrecoNovo() {
		return precoNovo;
	}

	public String getAdministrador() {
		return administrador;
	}

	public Instant getData() {
		return data;
	}
}

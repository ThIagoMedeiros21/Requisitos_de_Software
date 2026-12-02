package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.carta.CorCarta;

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

@Entity
@Table(name = "CCR_CARTA_COR", uniqueConstraints = @UniqueConstraint(columnNames = { "CRT_ID", "CCR_INDICE" }))
public class CartaCorJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CCR_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "CRT_ID", nullable = false)
	@NotNull
	private CartaJpa carta;

	@Column(name = "CCR_INDICE", nullable = false)
	private int indice;

	@Enumerated(EnumType.STRING)
	@Column(name = "CCR_COR", nullable = false, length = 20)
	@NotNull
	private CorCarta cor;

	protected CartaCorJpa() {
	}

	public CartaCorJpa(CartaJpa carta, int indice, CorCarta cor) {
		this.carta = carta;
		this.indice = indice;
		this.cor = cor;
	}

	public int getIndice() {
		return indice;
	}

	public CorCarta getCor() {
		return cor;
	}
}

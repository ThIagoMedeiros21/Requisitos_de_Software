package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.time.Instant;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Evento do catálogo gravado para leitura posterior por T3 (Dashboard) e T4 (Avise-me). */
@Entity
@Table(name = "EVC_EVENTO_CATALOGO")
public class EventoCatalogoJpa {
	public static final int TAMANHO_TIPO = 30;
	public static final int TAMANHO_DADOS = 1000;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "EVC_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "EVC_TIPO", nullable = false, length = TAMANHO_TIPO)
	@NotNull
	@Size(max = TAMANHO_TIPO)
	private String tipo;

	@Column(name = "EVC_PRODUTO_SKU", nullable = false, length = Sku.TAMANHO)
	@NotNull
	@Size(max = Sku.TAMANHO)
	private String produtoSku;

	@Column(name = "EVC_DADOS", nullable = false, length = TAMANHO_DADOS)
	@NotNull
	@Size(max = TAMANHO_DADOS)
	private String dados;

	@Column(name = "EVC_DATA", nullable = false)
	@NotNull
	private Instant data;

	@Column(name = "EVC_CONSUMIDO", nullable = false)
	private boolean consumido;

	protected EventoCatalogoJpa() {
	}

	public EventoCatalogoJpa(String tipo, String produtoSku, String dados, Instant data) {
		this.tipo = tipo;
		this.produtoSku = produtoSku;
		this.dados = dados;
		this.data = data;
		this.consumido = false;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getTipo() {
		return tipo;
	}

	public String getProdutoSku() {
		return produtoSku;
	}

	public String getDados() {
		return dados;
	}

	public Instant getData() {
		return data;
	}

	public boolean isConsumido() {
		return consumido;
	}
}

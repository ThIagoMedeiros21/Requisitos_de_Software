package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.time.Instant;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.produto.AjusteEstoque;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CodigoAuditoria;
import com.cesar.tgchub.tcghub.dominio.adm.produto.MotivoEsgotamento;
import com.cesar.tgchub.tcghub.dominio.adm.produto.TipoAjusteEstoque;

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
@Table(name = "AJE_AJUSTE_ESTOQUE", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "PCT_ID", "AJE_INDICE" }),
		@UniqueConstraint(columnNames = { "PCT_ID", "AJE_TIPO", "AJE_PEDIDO_REFERENCIA" }) })
public class AjusteEstoqueJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "AJE_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "PCT_ID", nullable = false)
	@NotNull
	private ProdutoCatalogoJpa produto;

	@Column(name = "AJE_INDICE", nullable = false)
	private int indice;

	@Column(name = "AJE_CODIGO_AUDITORIA", nullable = false, unique = true, length = CodigoAuditoria.TAMANHO)
	@NotNull
	@Size(max = CodigoAuditoria.TAMANHO)
	private String codigoAuditoria;

	@Enumerated(EnumType.STRING)
	@Column(name = "AJE_TIPO", nullable = false, length = 20)
	@NotNull
	private TipoAjusteEstoque tipo;

	@Column(name = "AJE_QUANTIDADE_ANTERIOR", nullable = false)
	private int quantidadeAnterior;

	@Column(name = "AJE_QUANTIDADE_NOVA", nullable = false)
	private int quantidadeNova;

	@Enumerated(EnumType.STRING)
	@Column(name = "AJE_MOTIVO", length = 30)
	private @Nullable MotivoEsgotamento motivo;

	@Column(name = "AJE_PEDIDO_REFERENCIA", length = AjusteEstoque.TAMANHO_PEDIDO_REFERENCIA)
	@Size(max = AjusteEstoque.TAMANHO_PEDIDO_REFERENCIA)
	private @Nullable String pedidoReferencia;

	@Column(name = "AJE_ADMIN_ID", length = HistoricoPrecoJpa.TAMANHO_ADMIN)
	@Size(max = HistoricoPrecoJpa.TAMANHO_ADMIN)
	private @Nullable String administrador;

	@Column(name = "AJE_DATA", nullable = false)
	@NotNull
	private Instant data;

	protected AjusteEstoqueJpa() {
	}

	public AjusteEstoqueJpa(ProdutoCatalogoJpa produto, int indice, AjusteEstoque ajuste) {
		this.produto = produto;
		this.indice = indice;
		this.codigoAuditoria = ajuste.codigoAuditoria().toString();
		this.tipo = ajuste.tipo();
		this.quantidadeAnterior = ajuste.quantidadeAnterior();
		this.quantidadeNova = ajuste.quantidadeNova();
		this.motivo = ajuste.motivo().orElse(null);
		this.pedidoReferencia = ajuste.pedidoReferencia().orElse(null);
		this.administrador = ajuste.administrador().map(Object::toString).orElse(null);
		this.data = ajuste.data();
	}

	public int getIndice() {
		return indice;
	}

	public String getCodigoAuditoria() {
		return codigoAuditoria;
	}

	public TipoAjusteEstoque getTipo() {
		return tipo;
	}

	public int getQuantidadeAnterior() {
		return quantidadeAnterior;
	}

	public int getQuantidadeNova() {
		return quantidadeNova;
	}

	public @Nullable MotivoEsgotamento getMotivo() {
		return motivo;
	}

	public @Nullable String getPedidoReferencia() {
		return pedidoReferencia;
	}

	public @Nullable String getAdministrador() {
		return administrador;
	}

	public Instant getData() {
		return data;
	}
}

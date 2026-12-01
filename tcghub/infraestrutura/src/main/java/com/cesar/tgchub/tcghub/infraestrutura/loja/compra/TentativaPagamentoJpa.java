package com.cesar.tgchub.tcghub.infraestrutura.loja.compra;

import java.math.BigDecimal;
import java.time.Instant;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.compra.MetodoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusTentativaPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.TentativaPagamentoIdentificador;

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
@Table(name = "TPA_TENTATIVA_PAGAMENTO", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "PED_ID", "TPA_INDICE" }),
		@UniqueConstraint(columnNames = { "PED_ID", "TPA_CODIGO" }) })
public class TentativaPagamentoJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "TPA_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "PED_ID", nullable = false)
	@NotNull
	private PedidoJpa pedido;

	@Column(name = "TPA_INDICE", nullable = false)
	private int indice;

	@Column(name = "TPA_CODIGO", nullable = false, length = TentativaPagamentoIdentificador.TAMANHO)
	@NotNull
	@Size(max = TentativaPagamentoIdentificador.TAMANHO)
	private String codigo;

	@Enumerated(EnumType.STRING)
	@Column(name = "TPA_METODO", nullable = false, length = 30)
	@NotNull
	private MetodoPagamento metodo;

	@Column(name = "TPA_VALOR", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal valor;

	@Enumerated(EnumType.STRING)
	@Column(name = "TPA_STATUS", nullable = false, length = 30)
	@NotNull
	private StatusTentativaPagamento status;

	@Column(name = "TPA_REFERENCIA_EXTERNA", length = 150)
	@Size(max = 150)
	private @Nullable String referenciaExterna;

	@Column(name = "TPA_CRIADO_EM", nullable = false)
	@NotNull
	private Instant criadoEm;

	@Column(name = "TPA_FINALIZADO_EM")
	private @Nullable Instant finalizadoEm;

	protected TentativaPagamentoJpa() {
	}

	public TentativaPagamentoJpa(PedidoJpa pedido, int indice, String codigo, MetodoPagamento metodo, BigDecimal valor,
			StatusTentativaPagamento status, @Nullable String referenciaExterna, Instant criadoEm,
			@Nullable Instant finalizadoEm) {
		this.pedido = pedido;
		this.indice = indice;
		this.codigo = codigo;
		this.metodo = metodo;
		this.valor = valor;
		this.status = status;
		this.referenciaExterna = referenciaExterna;
		this.criadoEm = criadoEm;
		this.finalizadoEm = finalizadoEm;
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

	public String getCodigo() {
		return codigo;
	}

	public MetodoPagamento getMetodo() {
		return metodo;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public StatusTentativaPagamento getStatus() {
		return status;
	}

	public @Nullable String getReferenciaExterna() {
		return referenciaExterna;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public @Nullable Instant getFinalizadoEm() {
		return finalizadoEm;
	}
}

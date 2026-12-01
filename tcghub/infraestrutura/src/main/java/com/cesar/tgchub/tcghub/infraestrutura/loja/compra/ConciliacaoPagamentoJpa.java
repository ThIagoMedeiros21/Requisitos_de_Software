package com.cesar.tgchub.tcghub.infraestrutura.loja.compra;

import java.math.BigDecimal;
import java.time.Instant;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.compra.ConciliacaoPagamentoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.MetodoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusConciliacao;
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
@Table(name = "CPA_CONCILIACAO_PAGAMENTO", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "PED_ID", "CPA_INDICE" }),
		@UniqueConstraint(columnNames = { "PED_ID", "CPA_CODIGO" }) })
public class ConciliacaoPagamentoJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CPA_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "PED_ID", nullable = false)
	@NotNull
	private PedidoJpa pedido;

	@Column(name = "CPA_INDICE", nullable = false)
	private int indice;

	@Column(name = "CPA_CODIGO", nullable = false, length = ConciliacaoPagamentoIdentificador.TAMANHO)
	@NotNull
	@Size(max = ConciliacaoPagamentoIdentificador.TAMANHO)
	private String codigo;

	@Column(name = "CPA_TENTATIVA_ID", length = TentativaPagamentoIdentificador.TAMANHO)
	@Size(max = TentativaPagamentoIdentificador.TAMANHO)
	private @Nullable String tentativa;

	@Enumerated(EnumType.STRING)
	@Column(name = "CPA_METODO", nullable = false, length = 30)
	@NotNull
	private MetodoPagamento metodo;

	@Column(name = "CPA_VALOR_RECEBIDO", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal valorRecebido;

	@Column(name = "CPA_VALOR_ESPERADO", precision = 12, scale = 2)
	private @Nullable BigDecimal valorEsperado;

	@Column(name = "CPA_MOTIVO", nullable = false, length = 200)
	@NotNull
	@Size(max = 200)
	private String motivo;

	@Enumerated(EnumType.STRING)
	@Column(name = "CPA_STATUS", nullable = false, length = 30)
	@NotNull
	private StatusConciliacao status;

	@Column(name = "CPA_REFERENCIA_EXTERNA", length = 150)
	@Size(max = 150)
	private @Nullable String referenciaExterna;

	@Column(name = "CPA_REGISTRADO_EM", nullable = false)
	@NotNull
	private Instant registradoEm;

	protected ConciliacaoPagamentoJpa() {
	}

	public ConciliacaoPagamentoJpa(PedidoJpa pedido, int indice, String codigo, @Nullable String tentativa,
			MetodoPagamento metodo, BigDecimal valorRecebido, @Nullable BigDecimal valorEsperado, String motivo,
			StatusConciliacao status, @Nullable String referenciaExterna, Instant registradoEm) {
		this.pedido = pedido;
		this.indice = indice;
		this.codigo = codigo;
		this.tentativa = tentativa;
		this.metodo = metodo;
		this.valorRecebido = valorRecebido;
		this.valorEsperado = valorEsperado;
		this.motivo = motivo;
		this.status = status;
		this.referenciaExterna = referenciaExterna;
		this.registradoEm = registradoEm;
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

	public @Nullable String getTentativa() {
		return tentativa;
	}

	public MetodoPagamento getMetodo() {
		return metodo;
	}

	public BigDecimal getValorRecebido() {
		return valorRecebido;
	}

	public @Nullable BigDecimal getValorEsperado() {
		return valorEsperado;
	}

	public String getMotivo() {
		return motivo;
	}

	public StatusConciliacao getStatus() {
		return status;
	}

	public @Nullable String getReferenciaExterna() {
		return referenciaExterna;
	}

	public Instant getRegistradoEm() {
		return registradoEm;
	}
}

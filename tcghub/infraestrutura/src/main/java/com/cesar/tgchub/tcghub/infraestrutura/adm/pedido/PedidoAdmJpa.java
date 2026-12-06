package com.cesar.tgchub.tcghub.infraestrutura.adm.pedido;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.pedido.ComprovanteEntrega;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.Despacho;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.Encerramento;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.NumeroPedido;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.PedidoAdm;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.StatusCustodia;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.StatusPagamentoAdm;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.StatusPedidoAdm;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.TipoEncerramentoFinanceiro;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

/** Visão administrativa do pedido (PAD_PEDIDO_ADM), ligada ao pedido da loja pelo número. */
@Entity
@Table(name = "PAD_PEDIDO_ADM", indexes = @Index(columnList = "PAD_STATUS, PAD_CRIADO_EM"))
public class PedidoAdmJpa implements IAgregadoJpa<PedidoAdm> {
	public static final int TAMANHO_STATUS = 20;
	public static final int TAMANHO_USUARIO = 100;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PAD_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "PAD_NUMERO", nullable = false, unique = true, updatable = false, length = NumeroPedido.TAMANHO)
	@NotNull
	private String numero;

	@Column(name = "PAD_COMPRADOR_ID", nullable = false, updatable = false, length = TAMANHO_USUARIO)
	@NotNull
	private String comprador;

	@Enumerated(EnumType.STRING)
	@Column(name = "PAD_STATUS", nullable = false, length = TAMANHO_STATUS)
	@NotNull
	private StatusPedidoAdm status;

	@Enumerated(EnumType.STRING)
	@Column(name = "PAD_STATUS_PAGAMENTO", nullable = false, length = TAMANHO_STATUS)
	@NotNull
	private StatusPagamentoAdm statusPagamento;

	@Column(name = "PAD_METODO_PAGAMENTO", nullable = false, length = PedidoAdm.TAMANHO_METODO_PAGAMENTO)
	@NotNull
	private String metodoPagamento;

	@Column(name = "PAD_VALOR_TOTAL", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal valorTotal;

	@Column(name = "PAD_CRIADO_EM", nullable = false, updatable = false)
	@NotNull
	private Instant criadoEm;

	@Column(name = "PAD_PAGO_EM")
	private @Nullable Instant pagoEm;

	@Enumerated(EnumType.STRING)
	@Column(name = "PAD_CUSTODIA_STATUS", length = TAMANHO_STATUS)
	private @Nullable StatusCustodia custodiaStatus;

	@Column(name = "PAD_CUSTODIA_VALOR", precision = 12, scale = 2)
	private @Nullable BigDecimal custodiaValor;

	@Column(name = "PAD_CUSTODIA_ATUALIZADA_EM")
	private @Nullable Instant custodiaAtualizadaEm;

	@Column(name = "PAD_TRANSPORTADORA", length = Despacho.TAMANHO_TRANSPORTADORA)
	private @Nullable String transportadora;

	@Column(name = "PAD_CODIGO_RASTREIO", length = Despacho.TAMANHO_RASTREIO)
	private @Nullable String codigoRastreio;

	@Column(name = "PAD_DATA_ENVIO")
	private @Nullable LocalDate dataEnvio;

	@Column(name = "PAD_PREVISAO_ENTREGA")
	private @Nullable LocalDate previsaoEntrega;

	@Column(name = "PAD_RECEBEDOR", length = ComprovanteEntrega.TAMANHO_RECEBEDOR)
	private @Nullable String recebedor;

	@Column(name = "PAD_ENTREGUE_EM")
	private @Nullable Instant entregueEm;

	@Column(name = "PAD_ASSINATURA", length = ComprovanteEntrega.TAMANHO_ASSINATURA)
	private @Nullable String assinatura;

	@Enumerated(EnumType.STRING)
	@Column(name = "PAD_TIPO_ENCERRAMENTO", length = TAMANHO_STATUS)
	private @Nullable TipoEncerramentoFinanceiro tipoEncerramento;

	@Column(name = "PAD_MOTIVO_ENCERRAMENTO", length = Encerramento.TAMANHO_MOTIVO)
	private @Nullable String motivoEncerramento;

	@Column(name = "PAD_ENCERRADO_EM")
	private @Nullable Instant encerradoEm;

	@Column(name = "PAD_ENCERRADO_POR", length = TAMANHO_USUARIO)
	private @Nullable String encerradoPor;

	@OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@OrderBy("indice ASC")
	private List<EventoRastreioJpa> rastreio = new ArrayList<>();

	protected PedidoAdmJpa() {
	}

	public PedidoAdmJpa(PedidoAdm pedido) {
		this.numero = pedido.getNumero().toString();
		this.comprador = pedido.getComprador().toString();
		this.criadoEm = pedido.getCriadoEm();
		this.status = pedido.getStatus();
		this.statusPagamento = pedido.getStatusPagamento();
		this.metodoPagamento = pedido.getMetodoPagamento();
		this.valorTotal = pedido.getValorTotal();
		atualizar(pedido);
	}

	/** Copia o estado do agregado; o rastreio é só de acréscimo. */
	public void atualizar(PedidoAdm pedido) {
		status = pedido.getStatus();
		statusPagamento = pedido.getStatusPagamento();
		metodoPagamento = pedido.getMetodoPagamento();
		valorTotal = pedido.getValorTotal();
		pagoEm = pedido.getPagoEm().orElse(null);
		var custodia = pedido.getCustodia();
		var novoStatusCustodia = custodia.map(c -> c.status()).orElse(null);
		if (novoStatusCustodia != custodiaStatus) {
			custodiaAtualizadaEm = pedido.getEncerramento().map(Encerramento::ocorridoEm)
					.or(() -> pedido.getComprovante().map(ComprovanteEntrega::entregueEm)).or(pedido::getPagoEm)
					.orElse(null);
		}
		custodiaStatus = novoStatusCustodia;
		custodiaValor = custodia.map(c -> c.valor()).orElse(null);
		var despacho = pedido.getDespacho();
		transportadora = despacho.map(Despacho::transportadora).orElse(null);
		codigoRastreio = despacho.map(Despacho::codigoRastreio).orElse(null);
		dataEnvio = despacho.map(Despacho::dataEnvio).orElse(null);
		previsaoEntrega = despacho.map(Despacho::previsaoEntrega).orElse(null);
		var comprovante = pedido.getComprovante();
		recebedor = comprovante.map(ComprovanteEntrega::recebedor).orElse(null);
		entregueEm = comprovante.map(ComprovanteEntrega::entregueEm).orElse(null);
		assinatura = comprovante.map(ComprovanteEntrega::assinatura).orElse(null);
		var encerramento = pedido.getEncerramento();
		tipoEncerramento = encerramento.map(Encerramento::tipo).orElse(null);
		motivoEncerramento = encerramento.flatMap(Encerramento::motivo).orElse(null);
		encerradoEm = encerramento.map(Encerramento::ocorridoEm).orElse(null);
		encerradoPor = encerramento.flatMap(Encerramento::responsavel).map(Object::toString).orElse(null);
		var eventos = pedido.getRastreio();
		for (int i = rastreio.size(); i < eventos.size(); i++) {
			rastreio.add(new EventoRastreioJpa(this, i, eventos.get(i)));
		}
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getNumero() {
		return numero;
	}

	public String getComprador() {
		return comprador;
	}

	public StatusPedidoAdm getStatus() {
		return status;
	}

	public StatusPagamentoAdm getStatusPagamento() {
		return statusPagamento;
	}

	public String getMetodoPagamento() {
		return metodoPagamento;
	}

	public BigDecimal getValorTotal() {
		return valorTotal;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public @Nullable Instant getPagoEm() {
		return pagoEm;
	}

	public @Nullable StatusCustodia getCustodiaStatus() {
		return custodiaStatus;
	}

	public @Nullable BigDecimal getCustodiaValor() {
		return custodiaValor;
	}

	public @Nullable String getTransportadora() {
		return transportadora;
	}

	public @Nullable String getCodigoRastreio() {
		return codigoRastreio;
	}

	public @Nullable LocalDate getDataEnvio() {
		return dataEnvio;
	}

	public @Nullable LocalDate getPrevisaoEntrega() {
		return previsaoEntrega;
	}

	public @Nullable String getRecebedor() {
		return recebedor;
	}

	public @Nullable Instant getEntregueEm() {
		return entregueEm;
	}

	public @Nullable String getAssinatura() {
		return assinatura;
	}

	public @Nullable TipoEncerramentoFinanceiro getTipoEncerramento() {
		return tipoEncerramento;
	}

	public @Nullable String getMotivoEncerramento() {
		return motivoEncerramento;
	}

	public @Nullable Instant getEncerradoEm() {
		return encerradoEm;
	}

	public @Nullable String getEncerradoPor() {
		return encerradoPor;
	}

	public List<EventoRastreioJpa> getRastreio() {
		return rastreio;
	}
}

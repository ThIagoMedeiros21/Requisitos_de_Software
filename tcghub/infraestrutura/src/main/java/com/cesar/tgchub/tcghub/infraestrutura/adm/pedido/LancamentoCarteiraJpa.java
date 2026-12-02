package com.cesar.tgchub.tcghub.infraestrutura.adm.pedido;

import java.math.BigDecimal;
import java.time.Instant;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.carteira.LancamentoCarteira;
import com.cesar.tgchub.tcghub.dominio.adm.carteira.TipoLancamentoCarteira;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.NumeroPedido;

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
@Table(name = "LCV_LANCAMENTO_CARTEIRA", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "CVD_ID", "LCV_INDICE" }),
		@UniqueConstraint(columnNames = { "CVD_ID", "LCV_TIPO", "LCV_PEDIDO_NUMERO" }) })
public class LancamentoCarteiraJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "LCV_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "CVD_ID", nullable = false)
	@NotNull
	private CarteiraVendedorJpa carteira;

	@Column(name = "LCV_INDICE", nullable = false)
	private int indice;

	@Enumerated(EnumType.STRING)
	@Column(name = "LCV_TIPO", nullable = false, length = 30)
	@NotNull
	private TipoLancamentoCarteira tipo;

	@Column(name = "LCV_VALOR", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal valor;

	@Column(name = "LCV_PEDIDO_NUMERO", nullable = false, length = NumeroPedido.TAMANHO)
	@NotNull
	private String pedido;

	@Column(name = "LCV_OCORRIDO_EM", nullable = false)
	@NotNull
	private Instant ocorridoEm;

	protected LancamentoCarteiraJpa() {
	}

	public LancamentoCarteiraJpa(CarteiraVendedorJpa carteira, int indice, LancamentoCarteira lancamento) {
		this.carteira = carteira;
		this.indice = indice;
		this.tipo = lancamento.tipo();
		this.valor = lancamento.valor();
		this.pedido = lancamento.pedido();
		this.ocorridoEm = lancamento.ocorridoEm();
	}

	public LancamentoCarteira paraValor() {
		return new LancamentoCarteira(tipo, valor, pedido, ocorridoEm);
	}
}

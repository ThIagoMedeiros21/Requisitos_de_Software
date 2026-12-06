package com.cesar.tgchub.tcghub.infraestrutura.adm.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.EventoNegocio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.ProdutoAnalitico;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.TipoEventoNegocio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

/** Evento de negócio da projeção analítica (F004). Só é incluído e lido, nunca alterado. */
@Entity
@Table(name = "EVN_EVENTO_NEGOCIO", indexes = { @Index(columnList = "EVN_DATA, EVN_TIPO"),
		@Index(columnList = "EVN_SKU, EVN_DATA"), @Index(columnList = "EVN_COLECAO, EVN_CATEGORIA") })
public class EventoNegocioJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "EVN_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "EVN_ORIGEM", nullable = false, unique = true, updatable = false,
			length = EventoNegocio.TAMANHO_ORIGEM)
	@NotNull
	private String origem;

	@Enumerated(EnumType.STRING)
	@Column(name = "EVN_TIPO", nullable = false, updatable = false, length = 30)
	@NotNull
	private TipoEventoNegocio tipo;

	@Column(name = "EVN_DATA", nullable = false, updatable = false)
	@NotNull
	private LocalDate data;

	@Column(name = "EVN_PEDIDO_NUMERO", updatable = false, length = 100)
	private @Nullable String pedido;

	@Column(name = "EVN_SKU", updatable = false, length = 100)
	private @Nullable String sku;

	@Column(name = "EVN_PRODUTO_NOME", updatable = false, length = 200)
	private @Nullable String produtoNome;

	@Column(name = "EVN_COLECAO", updatable = false, length = 50)
	private @Nullable String colecao;

	@Enumerated(EnumType.STRING)
	@Column(name = "EVN_CATEGORIA", updatable = false, length = 20)
	private @Nullable CategoriaProduto categoria;

	@Column(name = "EVN_QUANTIDADE", nullable = false, updatable = false)
	private int quantidade;

	@Column(name = "EVN_VALOR", nullable = false, updatable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal valor;

	protected EventoNegocioJpa() {
	}

	public EventoNegocioJpa(EventoNegocio evento) {
		this.origem = evento.origem();
		this.tipo = evento.tipo();
		this.data = evento.data();
		this.pedido = evento.pedido().orElse(null);
		this.sku = evento.produto().map(ProdutoAnalitico::sku).orElse(null);
		this.produtoNome = evento.produto().map(ProdutoAnalitico::nome).orElse(null);
		this.colecao = evento.produto().flatMap(ProdutoAnalitico::colecao).orElse(null);
		this.categoria = evento.produto().flatMap(ProdutoAnalitico::categoria).orElse(null);
		this.quantidade = evento.quantidade();
		this.valor = evento.valor();
	}

	public EventoNegocio paraDominio() {
		var produto = sku == null ? Optional.<ProdutoAnalitico>empty()
				: Optional.of(new ProdutoAnalitico(sku, produtoNome == null ? sku : produtoNome,
						Optional.ofNullable(colecao), Optional.ofNullable(categoria)));
		return new EventoNegocio(origem, tipo, data, Optional.ofNullable(pedido), produto, quantidade, valor);
	}

	public String getOrigem() {
		return origem;
	}
}

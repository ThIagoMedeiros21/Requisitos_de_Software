package com.cesar.tgchub.tcghub.infraestrutura.loja.wishlist;

import java.time.Instant;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.StatusReservaPresente;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "RPR_RESERVA_PRESENTE",
		uniqueConstraints = {
				@UniqueConstraint(columnNames = { "IWL_ID", "RPR_INDICE" }),
				@UniqueConstraint(columnNames = { "IWL_ID", "RPR_PEDIDO_ID" }) },
		indexes = {
				@Index(name = "IDX_RPR_PEDIDO_ID", columnList = "RPR_PEDIDO_ID"),
				@Index(name = "IDX_RPR_IWL_STATUS", columnList = "IWL_ID, RPR_STATUS") })
public class ReservaPresenteJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "RPR_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "IWL_ID", nullable = false)
	@NotNull
	private ItemWishlistJpa itemWishlist;

	@Column(name = "RPR_INDICE", nullable = false)
	private int indice;

	@Column(name = "RPR_PEDIDO_ID", nullable = false, length = PedidoIdentificador.TAMANHO)
	@NotNull
	@Size(max = PedidoIdentificador.TAMANHO)
	private String pedido;

	@Column(name = "RPR_PRODUTO_ID", nullable = false, length = ProdutoIdentificador.TAMANHO)
	@NotNull
	@Size(max = ProdutoIdentificador.TAMANHO)
	private String produto;

	@Column(name = "RPR_QUANTIDADE", nullable = false)
	private int quantidade;

	@Enumerated(EnumType.STRING)
	@Column(name = "RPR_STATUS", nullable = false, length = 30)
	@NotNull
	private StatusReservaPresente status;

	@Column(name = "RPR_CRIADO_EM", nullable = false)
	@NotNull
	private Instant criadoEm;

	@Column(name = "RPR_ATUALIZADO_EM", nullable = false)
	@NotNull
	private Instant atualizadoEm;

	protected ReservaPresenteJpa() {
	}

	public ReservaPresenteJpa(ItemWishlistJpa itemWishlist, int indice, String pedido, String produto, int quantidade,
			StatusReservaPresente status, Instant criadoEm, Instant atualizadoEm) {
		this.itemWishlist = itemWishlist;
		this.indice = indice;
		this.pedido = pedido;
		this.produto = produto;
		this.quantidade = quantidade;
		this.status = status;
		this.criadoEm = criadoEm;
		this.atualizadoEm = atualizadoEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public ItemWishlistJpa getItemWishlist() {
		return itemWishlist;
	}

	public int getIndice() {
		return indice;
	}

	public String getPedido() {
		return pedido;
	}

	public String getProduto() {
		return produto;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public StatusReservaPresente getStatus() {
		return status;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}
}

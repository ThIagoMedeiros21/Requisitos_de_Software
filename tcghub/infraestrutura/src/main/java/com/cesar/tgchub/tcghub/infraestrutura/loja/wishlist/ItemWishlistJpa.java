package com.cesar.tgchub.tcghub.infraestrutura.loja.wishlist;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.ItemWishlist;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.ItemWishlistIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.NotificacaoWishlist;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.ReservaPresente;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "IWL_ITEM_WISHLIST", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "WIS_ID", "IWL_INDICE" }),
		@UniqueConstraint(columnNames = { "WIS_ID", "IWL_CARTA_ID", "IWL_CONDICAO_DESEJADA" }) })
public class ItemWishlistJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "IWL_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "WIS_ID", nullable = false)
	@NotNull
	private WishlistJpa wishlist;

	@Column(name = "IWL_INDICE", nullable = false)
	private int indice;

	@Column(name = "IWL_CODIGO", unique = true, nullable = false, length = ItemWishlistIdentificador.TAMANHO)
	@NotNull
	@Size(max = ItemWishlistIdentificador.TAMANHO)
	private String codigo;

	@Column(name = "IWL_CARTA_ID", nullable = false, length = CartaIdentificador.TAMANHO)
	@NotNull
	@Size(max = CartaIdentificador.TAMANHO)
	private String carta;

	@Column(name = "IWL_CONDICAO_DESEJADA", nullable = false, length = ItemWishlist.TAMANHO_CONDICAO)
	@NotNull
	@Size(max = ItemWishlist.TAMANHO_CONDICAO)
	private String condicaoDesejada;

	@Column(name = "IWL_QUANTIDADE_DESEJADA", nullable = false)
	private int quantidadeDesejada;

	@Column(name = "IWL_PRECO_ALVO", precision = 12, scale = 2)
	private @Nullable BigDecimal precoAlvo;

	@Column(name = "IWL_ALERTA_PRECO_ATIVO", nullable = false)
	private boolean alertaPrecoAtivo;

	@Column(name = "IWL_ALERTA_ESTOQUE_ATIVO", nullable = false)
	private boolean alertaEstoqueAtivo;

	@Column(name = "IWL_PRECO_CONDICAO_ATENDIDA", nullable = false)
	private boolean precoCondicaoAtendida;

	@Column(name = "IWL_ESTOQUE_CONDICAO_ATENDIDA", nullable = false)
	private boolean estoqueCondicaoAtendida;

	@Column(name = "IWL_CRIADO_EM", nullable = false)
	@NotNull
	private Instant criadoEm;

	@Column(name = "IWL_ATUALIZADO_EM", nullable = false)
	@NotNull
	private Instant atualizadoEm;

	@OneToMany(mappedBy = "itemWishlist", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	@OrderBy("indice ASC")
	private List<ReservaPresenteJpa> reservas = new ArrayList<>();

	@OneToMany(mappedBy = "itemWishlist", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	@OrderBy("indice ASC")
	private List<NotificacaoWishlistJpa> notificacoes = new ArrayList<>();

	protected ItemWishlistJpa() {
	}

	public ItemWishlistJpa(WishlistJpa wishlist, int indice, String codigo, String carta, String condicaoDesejada,
			int quantidadeDesejada, @Nullable BigDecimal precoAlvo, boolean alertaPrecoAtivo,
			boolean alertaEstoqueAtivo, boolean precoCondicaoAtendida, boolean estoqueCondicaoAtendida,
			Instant criadoEm, Instant atualizadoEm) {
		this.wishlist = wishlist;
		this.indice = indice;
		this.codigo = codigo;
		this.carta = carta;
		this.condicaoDesejada = condicaoDesejada;
		this.quantidadeDesejada = quantidadeDesejada;
		this.precoAlvo = precoAlvo;
		this.alertaPrecoAtivo = alertaPrecoAtivo;
		this.alertaEstoqueAtivo = alertaEstoqueAtivo;
		this.precoCondicaoAtendida = precoCondicaoAtendida;
		this.estoqueCondicaoAtendida = estoqueCondicaoAtendida;
		this.criadoEm = criadoEm;
		this.atualizadoEm = atualizadoEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public WishlistJpa getWishlist() {
		return wishlist;
	}

	public int getIndice() {
		return indice;
	}

	public String getCodigo() {
		return codigo;
	}

	public String getCarta() {
		return carta;
	}

	public String getCondicaoDesejada() {
		return condicaoDesejada;
	}

	public int getQuantidadeDesejada() {
		return quantidadeDesejada;
	}

	public @Nullable BigDecimal getPrecoAlvo() {
		return precoAlvo;
	}

	public boolean isAlertaPrecoAtivo() {
		return alertaPrecoAtivo;
	}

	public boolean isAlertaEstoqueAtivo() {
		return alertaEstoqueAtivo;
	}

	public boolean isPrecoCondicaoAtendida() {
		return precoCondicaoAtendida;
	}

	public boolean isEstoqueCondicaoAtendida() {
		return estoqueCondicaoAtendida;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}

	public List<ReservaPresenteJpa> getReservas() {
		return reservas;
	}

	public List<NotificacaoWishlistJpa> getNotificacoes() {
		return notificacoes;
	}

	public void substituirFilhos(List<ReservaPresente> novasReservas, List<NotificacaoWishlist> novasNotificacoes) {
		this.reservas.clear();
		for (int i = 0; i < novasReservas.size(); i++) {
			var r = novasReservas.get(i);
			this.reservas.add(new ReservaPresenteJpa(this, i, r.getPedido().toString(), r.getProduto().toString(),
					r.getQuantidade(), r.getStatus(), r.getCriadoEm(), r.getAtualizadoEm()));
		}

		this.notificacoes.clear();
		for (int i = 0; i < novasNotificacoes.size(); i++) {
			var n = novasNotificacoes.get(i);
			this.notificacoes.add(new NotificacaoWishlistJpa(this, i, n.getIdentificador().toString(), n.getTipo(),
					n.getMensagem(), n.getCriadoEm(), n.getLidaEm().orElse(null)));
		}
	}
}

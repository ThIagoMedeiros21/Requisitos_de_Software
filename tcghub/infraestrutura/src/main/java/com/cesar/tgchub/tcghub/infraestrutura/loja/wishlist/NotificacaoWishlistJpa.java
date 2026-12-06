package com.cesar.tgchub.tcghub.infraestrutura.loja.wishlist;

import java.time.Instant;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.wishlist.NotificacaoWishlist;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.NotificacaoWishlistIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.TipoNotificacaoWishlist;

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
@Table(name = "NWL_NOTIFICACAO_WISHLIST", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "IWL_ID", "NWL_INDICE" }) })
public class NotificacaoWishlistJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "NWL_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "IWL_ID", nullable = false)
	@NotNull
	private ItemWishlistJpa itemWishlist;

	@Column(name = "NWL_INDICE", nullable = false)
	private int indice;

	@Column(name = "NWL_CODIGO", unique = true, nullable = false, length = NotificacaoWishlistIdentificador.TAMANHO)
	@NotNull
	@Size(max = NotificacaoWishlistIdentificador.TAMANHO)
	private String codigo;

	@Enumerated(EnumType.STRING)
	@Column(name = "NWL_TIPO", nullable = false, length = 30)
	@NotNull
	private TipoNotificacaoWishlist tipo;

	@Column(name = "NWL_MENSAGEM", nullable = false, length = NotificacaoWishlist.TAMANHO_MENSAGEM)
	@NotNull
	@Size(max = NotificacaoWishlist.TAMANHO_MENSAGEM)
	private String mensagem;

	@Column(name = "NWL_CRIADO_EM", nullable = false)
	@NotNull
	private Instant criadoEm;

	@Column(name = "NWL_LIDA_EM")
	private @Nullable Instant lidaEm;

	protected NotificacaoWishlistJpa() {
	}

	public NotificacaoWishlistJpa(ItemWishlistJpa itemWishlist, int indice, String codigo, TipoNotificacaoWishlist tipo,
			String mensagem, Instant criadoEm, @Nullable Instant lidaEm) {
		this.itemWishlist = itemWishlist;
		this.indice = indice;
		this.codigo = codigo;
		this.tipo = tipo;
		this.mensagem = mensagem;
		this.criadoEm = criadoEm;
		this.lidaEm = lidaEm;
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

	public String getCodigo() {
		return codigo;
	}

	public TipoNotificacaoWishlist getTipo() {
		return tipo;
	}

	public String getMensagem() {
		return mensagem;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public @Nullable Instant getLidaEm() {
		return lidaEm;
	}
}

package com.cesar.tgchub.tcghub.infraestrutura.loja.wishlist;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.ItemWishlist;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.Wishlist;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.WishlistIdentificador;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "WIS_WISHLIST")
public class WishlistJpa implements IAgregadoJpa<Wishlist> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "WIS_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "WIS_CODIGO", unique = true, nullable = false, length = WishlistIdentificador.TAMANHO)
	@NotNull
	@Size(max = WishlistIdentificador.TAMANHO)
	private String codigo;

	@Column(name = "WIS_USR_ID", unique = true, nullable = false, length = UsuarioIdentificador.TAMANHO)
	@NotNull
	@Size(max = UsuarioIdentificador.TAMANHO)
	private String usuario;

	@Column(name = "WIS_PUBLICA", nullable = false)
	private boolean publica;

	@Column(name = "WIS_TOKEN_PUBLICO", unique = true, length = Wishlist.TAMANHO_TOKEN_PUBLICO)
	@Size(max = Wishlist.TAMANHO_TOKEN_PUBLICO)
	private @Nullable String tokenPublico;

	@Column(name = "WIS_CRIADO_EM", nullable = false)
	@NotNull
	private Instant criadoEm;

	@Column(name = "WIS_ATUALIZADO_EM", nullable = false)
	@NotNull
	private Instant atualizadoEm;

	@OneToMany(mappedBy = "wishlist", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	@OrderBy("indice ASC")
	private List<ItemWishlistJpa> itens = new ArrayList<>();

	protected WishlistJpa() {
	}

	public WishlistJpa(@Nullable Long identificador, String codigo, String usuario, boolean publica,
			@Nullable String tokenPublico, Instant criadoEm, Instant atualizadoEm) {
		this.identificador = identificador;
		this.codigo = codigo;
		this.usuario = usuario;
		this.publica = publica;
		this.tokenPublico = tokenPublico;
		this.criadoEm = criadoEm;
		this.atualizadoEm = atualizadoEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getCodigo() {
		return codigo;
	}

	public String getUsuario() {
		return usuario;
	}

	public boolean isPublica() {
		return publica;
	}

	public @Nullable String getTokenPublico() {
		return tokenPublico;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}

	public List<ItemWishlistJpa> getItens() {
		return itens;
	}

	public void atualizarCodigo(String codigo) {
		this.codigo = codigo;
	}

	public void atualizarDados(Wishlist wishlist) {
		this.publica = wishlist.isPublica();
		this.tokenPublico = wishlist.getTokenPublico().orElse(null);
		this.atualizadoEm = wishlist.getAtualizadoEm();
		substituirFilhos(wishlist.getItens());
	}

	public void substituirFilhos(List<ItemWishlist> novosItens) {
		this.itens.clear();
		for (int i = 0; i < novosItens.size(); i++) {
			var item = novosItens.get(i);
			var itemJpa = new ItemWishlistJpa(this, i, item.getIdentificador().toString(), item.getCarta().toString(),
					item.getCondicaoDesejada(), item.getQuantidadeDesejada(), item.getPrecoAlvo().orElse(null),
					item.isAlertaPrecoAtivo(), item.isAlertaEstoqueAtivo(), item.isPrecoCondicaoAtendida(),
					item.isEstoqueCondicaoAtendida(), item.getCriadoEm(), item.getAtualizadoEm());
			itemJpa.substituirFilhos(item.getReservas(), item.getNotificacoes());
			this.itens.add(itemJpa);
		}
	}
}

package com.cesar.tgchub.tcghub.infraestrutura.loja.carrinho;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.Carrinho;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.ItemCarrinho;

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
@Table(name = "CAR_CARRINHO")
public class CarrinhoJpa implements IAgregadoJpa<Carrinho> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CAR_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "CAR_USR_ID", unique = true, nullable = false, length = UsuarioIdentificador.TAMANHO)
	@NotNull
	@Size(max = UsuarioIdentificador.TAMANHO)
	private String usuario;

	@Column(name = "CAR_ATUALIZADO_EM", nullable = false)
	@NotNull
	private Instant atualizadoEm;

	@OneToMany(mappedBy = "carrinho", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@OrderBy("indice ASC")
	private List<ItemCarrinhoJpa> itens = new ArrayList<>();

	protected CarrinhoJpa() {
	}

	public CarrinhoJpa(@Nullable Long identificador, String usuario, Instant atualizadoEm) {
		this.identificador = identificador;
		this.usuario = usuario;
		this.atualizadoEm = atualizadoEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getUsuario() {
		return usuario;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}

	public List<ItemCarrinhoJpa> getItens() {
		return itens;
	}

	public void atualizarDados(Instant atualizadoEm, List<ItemCarrinho> novosItens) {
		this.atualizadoEm = atualizadoEm;
		substituirItens(novosItens);
	}

	public void substituirItens(List<ItemCarrinho> novosItens) {
		this.itens.clear();
		for (int i = 0; i < novosItens.size(); i++) {
			var item = novosItens.get(i);
			this.itens.add(new ItemCarrinhoJpa(this, i, item.getProduto().toString(), item.getQuantidade()));
		}
	}
}

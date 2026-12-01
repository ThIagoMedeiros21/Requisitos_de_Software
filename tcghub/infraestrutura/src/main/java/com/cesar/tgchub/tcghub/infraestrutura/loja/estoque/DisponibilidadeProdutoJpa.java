package com.cesar.tgchub.tcghub.infraestrutura.loja.estoque;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProduto;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.ReservaEstoque;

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
@Table(name = "EST_DISPONIBILIDADE_PRODUTO")
public class DisponibilidadeProdutoJpa implements IAgregadoJpa<DisponibilidadeProduto> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "EST_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "EST_PRODUTO_ID", unique = true, nullable = false, length = ProdutoIdentificador.TAMANHO)
	@NotNull
	@Size(max = ProdutoIdentificador.TAMANHO)
	private String produto;

	@Column(name = "EST_QUANTIDADE_TOTAL", nullable = false)
	private int quantidadeTotal;

	@OneToMany(mappedBy = "disponibilidade", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@OrderBy("indice ASC")
	private List<ReservaEstoqueJpa> reservas = new ArrayList<>();

	protected DisponibilidadeProdutoJpa() {
	}

	public DisponibilidadeProdutoJpa(@Nullable Long identificador, String produto, int quantidadeTotal) {
		this.identificador = identificador;
		this.produto = produto;
		this.quantidadeTotal = quantidadeTotal;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getProduto() {
		return produto;
	}

	public int getQuantidadeTotal() {
		return quantidadeTotal;
	}

	public List<ReservaEstoqueJpa> getReservas() {
		return reservas;
	}

	public void atualizarDados(int quantidadeTotal, List<ReservaEstoque> novasReservas) {
		this.quantidadeTotal = quantidadeTotal;
		substituirReservas(novasReservas);
	}

	public void substituirReservas(List<ReservaEstoque> novasReservas) {
		this.reservas.clear();
		for (int i = 0; i < novasReservas.size(); i++) {
			var reserva = novasReservas.get(i);
			this.reservas.add(new ReservaEstoqueJpa(this, i, reserva.getPedido().toString(), reserva.getQuantidade(),
					reserva.getStatus(), reserva.getExpiraEm()));
		}
	}
}

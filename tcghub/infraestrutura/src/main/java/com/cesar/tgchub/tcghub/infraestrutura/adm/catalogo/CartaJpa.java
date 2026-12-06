package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.carta.Carta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CorCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.RaridadeCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.TipoCarta;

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
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "CRT_CARTA")
public class CartaJpa implements IAgregadoJpa<Carta> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CRT_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "CRT_CODIGO", nullable = false, unique = true, length = CodigoCarta.TAMANHO)
	@NotNull
	@Size(max = CodigoCarta.TAMANHO)
	private String codigo;

	@Column(name = "CRT_NOME", nullable = false, length = Carta.TAMANHO_NOME)
	@NotNull
	@Size(max = Carta.TAMANHO_NOME)
	private String nome;

	@Enumerated(EnumType.STRING)
	@Column(name = "CRT_TIPO", nullable = false, length = 20)
	@NotNull
	private TipoCarta tipo;

	@Enumerated(EnumType.STRING)
	@Column(name = "CRT_RARIDADE", nullable = false, length = 20)
	@NotNull
	private RaridadeCarta raridade;

	@Column(name = "CRT_IMAGEM", length = Carta.TAMANHO_IMAGEM)
	@Size(max = Carta.TAMANHO_IMAGEM)
	private @Nullable String imagem;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "CLC_ID", nullable = false)
	@NotNull
	private ColecaoJpa colecao;

	@OneToMany(mappedBy = "carta", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@OrderBy("indice ASC")
	private List<CartaCorJpa> cores = new ArrayList<>();

	protected CartaJpa() {
	}

	public CartaJpa(String codigo, String nome, TipoCarta tipo, RaridadeCarta raridade, @Nullable String imagem,
			ColecaoJpa colecao, List<CorCarta> cores) {
		this.codigo = codigo;
		atualizar(nome, tipo, raridade, imagem, colecao);
		substituirCores(cores);
	}

	public final void atualizar(String nome, TipoCarta tipo, RaridadeCarta raridade, @Nullable String imagem,
			ColecaoJpa colecao) {
		this.nome = nome;
		this.tipo = tipo;
		this.raridade = raridade;
		this.imagem = imagem;
		this.colecao = colecao;
	}

	public final void substituirCores(List<CorCarta> novasCores) {
		cores.clear();
		for (int i = 0; i < novasCores.size(); i++) {
			cores.add(new CartaCorJpa(this, i, novasCores.get(i)));
		}
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getCodigo() {
		return codigo;
	}

	public String getNome() {
		return nome;
	}

	public TipoCarta getTipo() {
		return tipo;
	}

	public RaridadeCarta getRaridade() {
		return raridade;
	}

	public @Nullable String getImagem() {
		return imagem;
	}

	public ColecaoJpa getColecao() {
		return colecao;
	}

	public List<CartaCorJpa> getCores() {
		return cores;
	}
}

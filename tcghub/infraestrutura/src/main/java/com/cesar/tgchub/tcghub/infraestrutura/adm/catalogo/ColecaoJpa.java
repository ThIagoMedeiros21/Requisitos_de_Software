package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.colecao.Colecao;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "CLC_COLECAO")
public class ColecaoJpa implements IAgregadoJpa<Colecao> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CLC_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "CLC_CODIGO", nullable = false, unique = true, length = ColecaoIdentificador.TAMANHO)
	@NotNull
	@Size(max = ColecaoIdentificador.TAMANHO)
	private String codigo;

	@Column(name = "CLC_NOME", nullable = false, length = Colecao.TAMANHO_NOME)
	@NotNull
	@Size(max = Colecao.TAMANHO_NOME)
	private String nome;

	protected ColecaoJpa() {
	}

	public ColecaoJpa(String codigo, String nome) {
		this.codigo = codigo;
		this.nome = nome;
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

	public void renomear(String nome) {
		this.nome = nome;
	}
}

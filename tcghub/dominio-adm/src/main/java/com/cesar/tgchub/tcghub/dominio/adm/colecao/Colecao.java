package com.cesar.tgchub.tcghub.dominio.adm.colecao;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Coleção (expansão) do One Piece TCG, como "OP-01 Romance Dawn". O código da
 * coleção é o próprio identificador (RN008: código único).
 */
public final class Colecao implements IAgregado<ColecaoIdentificador> {
	public static final int TAMANHO_NOME = 150;

	private final ColecaoIdentificador codigo;
	private final String nome;

	public Colecao(ColecaoIdentificador codigo, String nome) {
		this.codigo = Objects.requireNonNull(codigo, "O código da coleção é obrigatório");
		this.nome = validarNome(nome);
	}

	private static String validarNome(String nome) {
		var limpo = Objects.requireNonNull(nome, "O nome da coleção é obrigatório").trim();
		Validate.notBlank(limpo, "O nome da coleção é obrigatório");
		Validate.isTrue(limpo.length() <= TAMANHO_NOME, "O nome da coleção não pode ter mais de %d caracteres",
				TAMANHO_NOME);
		return limpo;
	}

	@Override
	public Optional<ColecaoIdentificador> getIdentificador() {
		return Optional.of(codigo);
	}

	public ColecaoIdentificador getCodigo() {
		return codigo;
	}

	public String getNome() {
		return nome;
	}

	public Colecao renomear(String novoNome) {
		return new Colecao(codigo, novoNome);
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		return objeto instanceof Colecao outra && codigo.equals(outra.codigo);
	}

	@Override
	public int hashCode() {
		return codigo.hashCode();
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.carta;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/** Carta oficial do One Piece TCG cadastrada no catálogo (RN001). */
public final class Carta implements IAgregado<CodigoCarta> {
	public static final int TAMANHO_NOME = 150;
	public static final int TAMANHO_IMAGEM = 255;
	public static final int MAXIMO_CORES = 2;

	private final CodigoCarta codigo;
	private final String nome;
	private final TipoCarta tipo;
	private final RaridadeCarta raridade;
	private final List<CorCarta> cores;
	private final ColecaoIdentificador colecao;
	private final Optional<String> imagem;

	public Carta(CodigoCarta codigo, String nome, TipoCarta tipo, RaridadeCarta raridade, List<CorCarta> cores,
			ColecaoIdentificador colecao, Optional<String> imagem) {
		this.codigo = Objects.requireNonNull(codigo, "O código da carta é obrigatório");
		var nomeLimpo = Objects.requireNonNull(nome, "O nome da carta é obrigatório").trim();
		Validate.notBlank(nomeLimpo, "O nome da carta é obrigatório");
		Validate.isTrue(nomeLimpo.length() <= TAMANHO_NOME, "O nome da carta não pode ter mais de %d caracteres",
				TAMANHO_NOME);
		this.nome = nomeLimpo;
		this.tipo = Objects.requireNonNull(tipo, "O tipo da carta é obrigatório");
		this.raridade = Objects.requireNonNull(raridade, "A raridade da carta é obrigatória");
		Objects.requireNonNull(cores, "As cores da carta são obrigatórias");
		var semRepeticao = List.copyOf(new LinkedHashSet<>(cores));
		Validate.isTrue(!semRepeticao.isEmpty(), "A carta precisa ter ao menos uma cor");
		Validate.isTrue(semRepeticao.size() <= MAXIMO_CORES, "A carta pode ter no máximo %d cores", MAXIMO_CORES);
		this.cores = semRepeticao;
		this.colecao = Objects.requireNonNull(colecao, "A coleção da carta é obrigatória");
		this.imagem = Objects.requireNonNull(imagem).map(String::trim).filter(valor -> !valor.isEmpty());
		this.imagem.ifPresent(valor -> Validate.isTrue(valor.length() <= TAMANHO_IMAGEM,
				"A URL da imagem não pode ter mais de %d caracteres", TAMANHO_IMAGEM));
	}

	@Override
	public Optional<CodigoCarta> getIdentificador() {
		return Optional.of(codigo);
	}

	public CodigoCarta getCodigo() {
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

	public List<CorCarta> getCores() {
		return cores;
	}

	public ColecaoIdentificador getColecao() {
		return colecao;
	}

	public Optional<String> getImagem() {
		return imagem;
	}

	public boolean ehLider() {
		return tipo == TipoCarta.LIDER;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		return objeto instanceof Carta outra && codigo.equals(outra.codigo);
	}

	@Override
	public int hashCode() {
		return codigo.hashCode();
	}
}

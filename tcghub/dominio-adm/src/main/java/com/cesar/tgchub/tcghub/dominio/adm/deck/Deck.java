package com.cesar.tgchub.tcghub.dominio.adm.deck;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Deck pronto vendido no catálogo. A composição é validada na construção
 * (RN002): exatamente 1 líder, 50 cartas no deck principal, no máximo 4 cópias
 * de cada carta e exatamente 10 cartas DON!!.
 */
public final class Deck implements IAgregado<DeckIdentificador> {
	public static final int TAMANHO_NOME = 150;
	public static final int QUANTIDADE_LIDERES = 1;
	public static final int TOTAL_CARTAS_DECK_PRINCIPAL = 50;
	public static final int MAXIMO_COPIAS_POR_CARTA = 4;
	public static final int TOTAL_CARTAS_DON = 10;

	public static final String LIDER_OBRIGATORIO = "O deck precisa de exatamente %d líder"
			.formatted(QUANTIDADE_LIDERES);
	public static final String TOTAL_CARTAS_INVALIDO = "O deck principal deve ter exatamente %d cartas"
			.formatted(TOTAL_CARTAS_DECK_PRINCIPAL);
	public static final String COPIAS_EXCEDIDAS_MODELO = "A carta %s excede o limite de "
			+ MAXIMO_COPIAS_POR_CARTA + " cópias";
	public static final String TOTAL_DON_INVALIDO = "O deck deve ter exatamente %d cartas DON!!"
			.formatted(TOTAL_CARTAS_DON);

	private final Optional<DeckIdentificador> identificador;
	private final String nome;
	private final CodigoCarta lider;
	private final List<ItemComposicaoDeck> composicao;
	private final int quantidadeDon;

	public Deck(Optional<DeckIdentificador> identificador, String nome, Optional<CodigoCarta> lider,
			List<ItemComposicaoDeck> composicao, int quantidadeDon) {
		this.identificador = Objects.requireNonNull(identificador);
		var nomeLimpo = Objects.requireNonNull(nome, "O nome do deck é obrigatório").trim();
		Validate.notBlank(nomeLimpo, "O nome do deck é obrigatório");
		Validate.isTrue(nomeLimpo.length() <= TAMANHO_NOME, "O nome do deck não pode ter mais de %d caracteres",
				TAMANHO_NOME);
		this.nome = nomeLimpo;
		Objects.requireNonNull(lider);
		Validate.isTrue(lider.isPresent(), LIDER_OBRIGATORIO);
		this.lider = lider.get();
		this.composicao = validarComposicao(composicao);
		Validate.isTrue(quantidadeDon == TOTAL_CARTAS_DON, TOTAL_DON_INVALIDO);
		this.quantidadeDon = quantidadeDon;
	}

	private static List<ItemComposicaoDeck> validarComposicao(List<ItemComposicaoDeck> composicao) {
		Objects.requireNonNull(composicao, "A composição do deck é obrigatória");
		var total = composicao.stream().mapToInt(ItemComposicaoDeck::quantidade).sum();
		Validate.isTrue(total == TOTAL_CARTAS_DECK_PRINCIPAL, TOTAL_CARTAS_INVALIDO);
		var vistas = new HashSet<CodigoCarta>();
		for (var item : composicao) {
			Validate.isTrue(vistas.add(item.carta()), "A carta %s aparece repetida na composição do deck",
					item.carta());
			Validate.isTrue(item.quantidade() <= MAXIMO_COPIAS_POR_CARTA, COPIAS_EXCEDIDAS_MODELO.formatted(item.carta()));
		}
		return List.copyOf(composicao);
	}

	@Override
	public Optional<DeckIdentificador> getIdentificador() {
		return identificador;
	}

	public String getNome() {
		return nome;
	}

	public CodigoCarta getLider() {
		return lider;
	}

	public List<ItemComposicaoDeck> getComposicao() {
		return composicao;
	}

	public int getQuantidadeDon() {
		return quantidadeDon;
	}

	public int getTotalCartasDeckPrincipal() {
		return composicao.stream().mapToInt(ItemComposicaoDeck::quantidade).sum();
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		return objeto instanceof Deck outro && identificador.equals(outro.identificador) && nome.equals(outro.nome);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, nome);
	}
}

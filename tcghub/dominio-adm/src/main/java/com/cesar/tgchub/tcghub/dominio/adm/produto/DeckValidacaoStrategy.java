package com.cesar.tgchub.tcghub.dominio.adm.produto;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.adm.carta.CartaServico;
import com.cesar.tgchub.tcghub.dominio.adm.carta.spi.ICartaRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.deck.Deck;
import com.cesar.tgchub.tcghub.dominio.adm.deck.DeckServico;
import com.cesar.tgchub.tcghub.dominio.adm.deck.spi.IDeckRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

/**
 * Deck: exige um deck cadastrado, cuja composição já foi validada pelo
 * agregado {@link Deck} (RN002). A coleção do produto é a coleção do líder.
 */
public final class DeckValidacaoStrategy implements IValidacaoCategoriaProdutoStrategy {
	public static final String DECK_OBRIGATORIO = "Um produto da categoria deck precisa estar vinculado a um deck";
	public static final String CARTA_PROIBIDA = "Um produto da categoria deck não pode estar vinculado a uma carta avulsa";
	private static final int TAMANHO_MAXIMO_SUFIXO = 60;

	private final IDeckRepositorio deckRepositorio;
	private final ICartaRepositorio cartaRepositorio;

	public DeckValidacaoStrategy(IDeckRepositorio deckRepositorio, ICartaRepositorio cartaRepositorio) {
		this.deckRepositorio = Objects.requireNonNull(deckRepositorio);
		this.cartaRepositorio = Objects.requireNonNull(cartaRepositorio);
	}

	@Override
	public CategoriaProduto categoria() {
		return CategoriaProduto.DECK;
	}

	@Override
	public void validar(NovoProduto dados) {
		Validate.isTrue(dados.deck().isPresent(), DECK_OBRIGATORIO);
		Validate.isTrue(dados.carta().isEmpty(), CARTA_PROIBIDA);
		deck(dados);
	}

	@Override
	public ColecaoIdentificador colecaoDoProduto(NovoProduto dados) {
		var lider = deck(dados).getLider();
		if (!cartaRepositorio.existePorIdentificador(lider)) {
			throw new AgregadoInexistenteExcecao(CartaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(lider));
		}
		return cartaRepositorio.buscarPorIdentificador(lider).getColecao();
	}

	@Override
	public Sku sugerirSku(NovoProduto dados) {
		var semAcento = Normalizer.normalize(deck(dados).getNome(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		var sufixo = semAcento.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "-").replaceAll("^-|-$", "");
		if (sufixo.length() > TAMANHO_MAXIMO_SUFIXO) {
			sufixo = sufixo.substring(0, TAMANHO_MAXIMO_SUFIXO).replaceAll("-$", "");
		}
		return new Sku("PRD-DECK-" + sufixo);
	}

	private Deck deck(NovoProduto dados) {
		var identificador = dados.deck().orElseThrow(() -> new IllegalArgumentException(DECK_OBRIGATORIO));
		if (!deckRepositorio.existePorIdentificador(identificador)) {
			throw new AgregadoInexistenteExcecao(DeckServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
		}
		return deckRepositorio.buscarPorIdentificador(identificador);
	}
}

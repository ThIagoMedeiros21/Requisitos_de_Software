package com.cesar.tgchub.tcghub.dominio.adm.produto;

import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.adm.carta.Carta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CartaServico;
import com.cesar.tgchub.tcghub.dominio.adm.carta.spi.ICartaRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

/** Carta avulsa: exige uma carta cadastrada (RN001); a coleção é a da carta. */
public final class CartaAvulsaValidacaoStrategy implements IValidacaoCategoriaProdutoStrategy {
	public static final String CARTA_OBRIGATORIA = "Um produto de carta avulsa precisa estar vinculado a uma carta";
	public static final String DECK_PROIBIDO = "Um produto de carta avulsa não pode estar vinculado a um deck";
	public static final String ACABAMENTO_PADRAO = "Near Mint";

	private final ICartaRepositorio cartaRepositorio;

	public CartaAvulsaValidacaoStrategy(ICartaRepositorio cartaRepositorio) {
		this.cartaRepositorio = Objects.requireNonNull(cartaRepositorio);
	}

	@Override
	public CategoriaProduto categoria() {
		return CategoriaProduto.CARTA_AVULSA;
	}

	@Override
	public void validar(NovoProduto dados) {
		Validate.isTrue(dados.carta().isPresent(), CARTA_OBRIGATORIA);
		Validate.isTrue(dados.deck().isEmpty(), DECK_PROIBIDO);
		carta(dados);
	}

	@Override
	public ColecaoIdentificador colecaoDoProduto(NovoProduto dados) {
		return carta(dados).getColecao();
	}

	@Override
	public Sku sugerirSku(NovoProduto dados) {
		var acabamento = dados.acabamento().orElse(ACABAMENTO_PADRAO);
		return new Sku("PRD-" + carta(dados).getCodigo() + "-" + sigla(acabamento));
	}

	private Carta carta(NovoProduto dados) {
		var codigo = dados.carta().orElseThrow(() -> new IllegalArgumentException(CARTA_OBRIGATORIA));
		if (!cartaRepositorio.existePorIdentificador(codigo)) {
			throw new AgregadoInexistenteExcecao(CartaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(codigo));
		}
		return cartaRepositorio.buscarPorIdentificador(codigo);
	}

	/** "Near Mint" vira "NM"; uma palavra só, como "Played", vira "PL". */
	static String sigla(String acabamento) {
		var palavras = Arrays.stream(acabamento.trim().split("[^\\p{L}\\p{N}]+")).filter(p -> !p.isEmpty())
				.toList();
		if (palavras.size() > 1) {
			return palavras.stream().map(p -> p.substring(0, 1)).collect(Collectors.joining())
					.toUpperCase(Locale.ROOT);
		}
		var unica = palavras.isEmpty() ? "NM" : palavras.getFirst();
		return unica.substring(0, Math.min(2, unica.length())).toUpperCase(Locale.ROOT);
	}
}

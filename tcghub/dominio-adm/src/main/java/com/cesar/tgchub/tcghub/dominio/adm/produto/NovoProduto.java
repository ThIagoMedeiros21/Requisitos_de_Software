package com.cesar.tgchub.tcghub.dominio.adm.produto;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.deck.DeckIdentificador;

/**
 * Dados de entrada do cadastro de produto. Os vínculos (carta, coleção e deck)
 * são opcionais aqui; a estratégia da categoria decide quais são obrigatórios e
 * quais são proibidos. O SKU é opcional: sem ele, a estratégia sugere um.
 */
public record NovoProduto(String nome, Optional<String> descricao, CategoriaProduto categoria,
		Optional<String> acabamento, Optional<CodigoCarta> carta, Optional<ColecaoIdentificador> colecao,
		Optional<DeckIdentificador> deck, BigDecimal preco, BigDecimal precoMinimo, int estoque,
		Visibilidade visibilidadeInicial, Optional<Sku> sku) {
	public NovoProduto {
		Objects.requireNonNull(nome, "O nome do produto é obrigatório");
		Objects.requireNonNull(descricao);
		Objects.requireNonNull(categoria, "A categoria do produto é obrigatória");
		acabamento = Objects.requireNonNull(acabamento).map(String::trim).filter(a -> !a.isEmpty());
		Objects.requireNonNull(carta);
		Objects.requireNonNull(colecao);
		Objects.requireNonNull(deck);
		Objects.requireNonNull(preco, "O preço do produto é obrigatório");
		Objects.requireNonNull(precoMinimo, "O preço mínimo de segurança é obrigatório");
		Objects.requireNonNull(visibilidadeInicial, "A visibilidade inicial é obrigatória");
		Objects.requireNonNull(sku);
	}
}

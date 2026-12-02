package com.cesar.tgchub.tcghub.ui.backend.loja.recomendacao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.RecomendacaoResumoProjecao;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICatalogoCartaConsulta;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

public record RecomendacaoItemRecurso(String produtoId, String cartaId, @Nullable String colecaoId, String nome,
		@Nullable String condicao, @Nullable String cor, @Nullable String raridade, @Nullable String tipoCarta,
		BigDecimal precoAtual, int quantidadeDisponivel, @Nullable BigDecimal pontuacao,
		@Nullable BigDecimal pontuacaoHistorico, @Nullable BigDecimal pontuacaoPreferencias, boolean jaComprada,
		String fonte, String motivo, List<String> criteriosAtendidos, @Nullable Integer posicaoPopular,
		String card_set_id, String card_name, String set_id, String set_name, String rarity, String card_color,
		String card_type, String card_cost, String card_power, String sub_types, int counter_amount, String attribute,
		BigDecimal market_price, BigDecimal inventory_price, String card_image_id, String card_image) {

	private static final String URL_IMAGEM_MODELO = "https://optcgapi.com/media/static/Card_Images/%s.jpg";

	public static RecomendacaoItemRecurso de(RecomendacaoResumoProjecao item,
			ICatalogoCartaConsulta catalogoCartaConsulta) {
		Objects.requireNonNull(item, "O item de recomendação é obrigatório");
		Objects.requireNonNull(catalogoCartaConsulta, "A consulta ao catálogo de cartas é obrigatória");

		var cartaOpt = catalogoCartaConsulta.buscarCartaPorIdentificador(new CartaIdentificador(item.getCartaId()));
		if (cartaOpt.isPresent()) {
			var c = cartaOpt.get();
			var imagem = c.getImagem().filter(img -> !img.isBlank())
					.orElse(URL_IMAGEM_MODELO.formatted(item.getCartaId()));
			return new RecomendacaoItemRecurso(item.getProdutoId(), item.getCartaId(),
					Objects.requireNonNullElse(item.getColecaoId(), c.getColecao()), item.getNome(), item.getCondicao(),
					Objects.requireNonNullElse(item.getCor(), c.getCor()),
					Objects.requireNonNullElse(item.getRaridade(), c.getRaridade()),
					Objects.requireNonNullElse(item.getTipoCarta(), c.getTipoCarta()), item.getPrecoAtual(),
					item.getQuantidadeDisponivel(), item.getPontuacao(), item.getPontuacaoHistorico(),
					item.getPontuacaoPreferencias(), item.isJaComprada(), item.getFonte(), item.getMotivo(),
					item.getCriteriosAtendidos(), item.getPosicaoPopular(), c.getCodigo(), c.getNomeCarta(),
					c.getColecao(), c.getNomeColecao(), c.getRaridade(), c.getCor(), c.getTipoCarta(),
					c.getCustoCarta(), c.getPoderCarta(), c.getSubTipos(), c.getContraAtaque(), c.getAtributo(),
					c.getPrecoMercado(), c.getPrecoInventario(), c.getImagemId(), imagem);
		}

		return new RecomendacaoItemRecurso(item.getProdutoId(), item.getCartaId(), item.getColecaoId(), item.getNome(),
				item.getCondicao(), item.getCor(), item.getRaridade(), item.getTipoCarta(), item.getPrecoAtual(),
				item.getQuantidadeDisponivel(), item.getPontuacao(), item.getPontuacaoHistorico(),
				item.getPontuacaoPreferencias(), item.isJaComprada(), item.getFonte(), item.getMotivo(),
				item.getCriteriosAtendidos(), item.getPosicaoPopular(), item.getCartaId(), item.getNome(),
				Objects.requireNonNullElse(item.getColecaoId(), "OP-01"), "One Piece TCG",
				Objects.requireNonNullElse(item.getRaridade(), "-"), Objects.requireNonNullElse(item.getCor(), "-"),
				Objects.requireNonNullElse(item.getTipoCarta(), "Character"), "-", "-", "-", 0, "-",
				item.getPrecoAtual(), item.getPrecoAtual(), item.getCartaId(),
				URL_IMAGEM_MODELO.formatted(item.getCartaId()));
	}
}

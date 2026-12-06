package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.ToIntFunction;

import com.cesar.tgchub.tcghub.dominio.adm.carta.Carta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.TipoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.spi.ICartaRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.deck.spi.IDeckRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IVitrineLojaSincronizacao;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.TipoProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProduto;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;

/**
 * Integração D1 da T1: o catálogo administrativo é a fonte da verdade de preço,
 * estoque e visibilidade, e esta classe leva esse estado para a vitrine da loja
 * (PRD_PRODUTO e EST_DISPONIBILIDADE_PRODUTO) pelos repositórios da loja. O
 * vínculo entre os dois catálogos é o SKU, que é o código do produto na loja.
 * As unidades presas em reservas do Avise-me (F005 RN003) não vão para a loja.
 */
public class VitrineLojaSincronizacaoInfra implements IVitrineLojaSincronizacao {
	private static final Map<CategoriaProduto, Integer> PESO_PADRAO_GRAMAS = Map.of(CategoriaProduto.CARTA_AVULSA, 10,
			CategoriaProduto.BOOSTER_BOX, 450, CategoriaProduto.DECK, 280);
	private static final Map<TipoCarta, String> TIPO_CARTA_NA_LOJA = Map.of(TipoCarta.LIDER, "Leader",
			TipoCarta.PERSONAGEM, "Character", TipoCarta.EVENTO, "Event", TipoCarta.PALCO, "Stage", TipoCarta.DON,
			"DON!!");

	private final IProdutoLojaRepositorio produtoLojaRepositorio;
	private final IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio;
	private final ICartaRepositorio cartaRepositorio;
	private final IDeckRepositorio deckRepositorio;
	private final ToIntFunction<Sku> reservasAviseMe;

	public VitrineLojaSincronizacaoInfra(IProdutoLojaRepositorio produtoLojaRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio, ICartaRepositorio cartaRepositorio,
			IDeckRepositorio deckRepositorio) {
		this(produtoLojaRepositorio, disponibilidadeRepositorio, cartaRepositorio, deckRepositorio, sku -> 0);
	}

	/** {@code reservasAviseMe}: unidades do SKU reservadas agora para clientes avisados (Avise-me). */
	public VitrineLojaSincronizacaoInfra(IProdutoLojaRepositorio produtoLojaRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio, ICartaRepositorio cartaRepositorio,
			IDeckRepositorio deckRepositorio, ToIntFunction<Sku> reservasAviseMe) {
		this.reservasAviseMe = Objects.requireNonNull(reservasAviseMe);
		this.produtoLojaRepositorio = Objects.requireNonNull(produtoLojaRepositorio);
		this.disponibilidadeRepositorio = Objects.requireNonNull(disponibilidadeRepositorio);
		this.cartaRepositorio = Objects.requireNonNull(cartaRepositorio);
		this.deckRepositorio = Objects.requireNonNull(deckRepositorio);
	}

	@Override
	public void sincronizar(Produto produto) {
		Objects.requireNonNull(produto);
		var identificador = new ProdutoIdentificador(produto.getSku().toString());
		var existente = produtoLojaRepositorio.existePorIdentificador(identificador)
				? Optional.of(produtoLojaRepositorio.buscarPorIdentificador(identificador))
				: Optional.<ProdutoLoja>empty();
		var carta = cartaDeReferencia(produto);
		var vitrine = new ProdutoLoja(Optional.of(identificador),
				produto.getCarta().map(codigo -> new CartaIdentificador(codigo.toString())),
				Optional.of(produto.getColecao()), produto.getNome(),
				TipoProdutoLoja.valueOf(produto.getCategoria().name()),
				produto.getAcabamento().or(() -> existente.flatMap(ProdutoLoja::getCondicao)),
				carta.map(VitrineLojaSincronizacaoInfra::cor).or(() -> existente.flatMap(ProdutoLoja::getCor)),
				carta.filter(c -> produto.getCategoria() == CategoriaProduto.CARTA_AVULSA)
						.map(c -> c.getRaridade().name()).or(() -> existente.flatMap(ProdutoLoja::getRaridade)),
				carta.filter(c -> produto.getCategoria() == CategoriaProduto.CARTA_AVULSA)
						.map(c -> TIPO_CARTA_NA_LOJA.get(c.getTipo()))
						.or(() -> existente.flatMap(ProdutoLoja::getTipoCarta)),
				produto.getPreco(),
				existente.map(ProdutoLoja::getPesoGramas)
						.orElseGet(() -> PESO_PADRAO_GRAMAS.get(produto.getCategoria())),
				produto.getVisibilidade() != Visibilidade.OCULTO);
		if (existente.isPresent()) {
			produtoLojaRepositorio.alterar(vitrine);
		} else {
			produtoLojaRepositorio.incluir(vitrine);
		}
		var livre = Math.max(0, produto.getEstoque() - reservasAviseMe.applyAsInt(produto.getSku()));
		sincronizarEstoque(identificador, livre);
	}

	/**
	 * O total da loja passa a ser o estoque livre do catálogo (sem as reservas do
	 * Avise-me). Reservas ativas de checkout continuam valendo; o total nunca fica
	 * abaixo delas.
	 */
	private void sincronizarEstoque(ProdutoIdentificador identificador, int estoque) {
		if (!disponibilidadeRepositorio.existePorProduto(identificador)) {
			disponibilidadeRepositorio.incluir(new DisponibilidadeProduto(Optional.empty(), identificador, estoque,
					List.of()));
			return;
		}
		var atual = disponibilidadeRepositorio.buscarPorProduto(identificador);
		var total = Math.max(estoque, atual.quantidadeReservada());
		if (total != atual.getQuantidadeTotal()) {
			disponibilidadeRepositorio.alterar(new DisponibilidadeProduto(atual.getIdentificador(),
					atual.getProduto(), total, atual.getReservas()));
		}
	}

	@Override
	public void retirar(Sku sku) {
		Objects.requireNonNull(sku);
		var identificador = new ProdutoIdentificador(sku.toString());
		if (!produtoLojaRepositorio.existePorIdentificador(identificador)) {
			return;
		}
		var atual = produtoLojaRepositorio.buscarPorIdentificador(identificador);
		produtoLojaRepositorio.alterar(new ProdutoLoja(atual.getIdentificador(), atual.getCarta(), atual.getColecao(),
				atual.getNome(), atual.getTipoProduto(), atual.getCondicao(), atual.getCor(), atual.getRaridade(),
				atual.getTipoCarta(), atual.getPrecoAtual(), atual.getPesoGramas(), false));
	}

	/** Carta que descreve o produto: a própria carta avulsa ou o líder do deck. */
	private Optional<Carta> cartaDeReferencia(Produto produto) {
		var codigo = produto.getCarta().or(() -> produto.getDeck().filter(deckRepositorio::existePorIdentificador)
				.map(deck -> deckRepositorio.buscarPorIdentificador(deck).getLider()));
		return codigo.filter(cartaRepositorio::existePorIdentificador).map(this::carta);
	}

	private Carta carta(CodigoCarta codigo) {
		return cartaRepositorio.buscarPorIdentificador(codigo);
	}

	private static String cor(Carta carta) {
		var nome = carta.getCores().getFirst().name().toLowerCase(Locale.ROOT);
		return Character.toUpperCase(nome.charAt(0)) + nome.substring(1);
	}
}

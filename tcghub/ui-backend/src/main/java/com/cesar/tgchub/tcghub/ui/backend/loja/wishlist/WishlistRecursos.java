package com.cesar.tgchub.tcghub.ui.backend.loja.wishlist;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.aplicacao.loja.wishlist.ItemWishlistEnriquecidoProjecao;
import com.cesar.tgchub.tcghub.aplicacao.loja.wishlist.VarianteCompativelProjecao;
import com.cesar.tgchub.tcghub.aplicacao.loja.wishlist.WishlistNotificacaoProjecao;
import com.cesar.tgchub.tcghub.aplicacao.loja.wishlist.WishlistResumoProjecao;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICatalogoCartaConsulta;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.TipoNotificacaoWishlist;

public final class WishlistRecursos {
	private static final String URL_IMAGEM_MODELO = "https://optcgapi.com/media/static/Card_Images/%s.jpg";

	private WishlistRecursos() {
	}

	public static WishlistVisaoRecurso paraVisaoRecurso(WishlistResumoProjecao projecao,
			ICatalogoCartaConsulta catalogoCartaConsulta) {
		Objects.requireNonNull(projecao, "A projeção da wishlist é obrigatória");
		Objects.requireNonNull(catalogoCartaConsulta, "A consulta ao catálogo de cartas é obrigatória");

		var itens = projecao.getItens().stream()
				.map(item -> paraItemProprietario(item, catalogoCartaConsulta))
				.toList();
		return new WishlistVisaoRecurso(projecao.getWishlistId(), projecao.getUsuario(), projecao.isPublica(),
				projecao.getTokenPublico(), projecao.isPossuiEnderecoEntrega(), projecao.getTotalItens(),
				projecao.getTotalAlertasAtivos(), projecao.getTotalNotificacoesNaoLidas(), itens);
	}

	public static WishlistPublicaRecurso paraPublicaRecurso(WishlistResumoProjecao projecao,
			String proprietarioApelido, ICatalogoCartaConsulta catalogoCartaConsulta) {
		Objects.requireNonNull(projecao, "A projeção da wishlist é obrigatória");
		Objects.requireNonNull(proprietarioApelido, "O apelido do proprietário é obrigatório");
		Objects.requireNonNull(catalogoCartaConsulta, "A consulta ao catálogo de cartas é obrigatória");

		var itens = projecao.getItens().stream()
				.map(item -> paraItemPublico(item, catalogoCartaConsulta))
				.toList();
		int prontos = (int) itens.stream().filter(ItemWishlistPublicaRecurso::podePresentear).count();
		int aguardando = (int) itens.stream().filter(i -> !i.disponivel() && i.quantidadeRestante() > 0).count();
		var token = Objects.requireNonNullElse(projecao.getTokenPublico(), "");

		return new WishlistPublicaRecurso(projecao.getUsuario(), proprietarioApelido, token,
				projecao.isPossuiEnderecoEntrega(), itens.size(), prontos, aguardando, itens);
	}

	public static String resolverNomeCarta(String cartaId, ICatalogoCartaConsulta catalogoCartaConsulta) {
		return catalogoCartaConsulta.buscarCartaPorIdentificador(new CartaIdentificador(cartaId))
				.map(c -> c.getNomeCarta())
				.orElse(cartaId);
	}

	private static ItemWishlistRecurso paraItemProprietario(ItemWishlistEnriquecidoProjecao item,
			ICatalogoCartaConsulta catalogoCartaConsulta) {
		var meta = resolverMetadadosCarta(item.getCartaId(), item.getMenorPrecoCompativel(), catalogoCartaConsulta);
		var variantes = item.getVariantesCompativeis().stream()
				.map(WishlistRecursos::paraVariante)
				.toList();
		var notificacoes = item.getNotificacoes().stream()
				.map(WishlistRecursos::paraNotificacao)
				.toList();

		return new ItemWishlistRecurso(item.getItemWishlistId(), item.getCartaId(), item.getCondicaoDesejada(),
				item.getQuantidadeDesejada(), item.getQuantidadeReservada(), item.getQuantidadeAdquirida(),
				item.getQuantidadeRestante(), item.getPrecoAlvo(), item.isAlertaPrecoAtivo(),
				item.isAlertaEstoqueAtivo(), item.isPrecoCondicaoAtendida(), item.isEstoqueCondicaoAtendida(),
				item.isDisponivel(), item.getMenorPrecoCompativel(), item.getQuantidadeLojasDisponiveis(),
				item.getProdutoSugeridoId(), item.getQuantidadePossuidaColecao(), item.getAvisoPosseColecao(),
				item.getCriadoEm(), item.getAtualizadoEm(), variantes, notificacoes, meta.card_set_id(),
				meta.card_name(), meta.set_id(), meta.set_name(), meta.rarity(), meta.card_color(), meta.card_type(),
				meta.card_cost(), meta.card_power(), meta.sub_types(), meta.counter_amount(), meta.attribute(),
				meta.market_price(), meta.inventory_price(), meta.card_image_id(), meta.card_image());
	}

	private static ItemWishlistPublicaRecurso paraItemPublico(ItemWishlistEnriquecidoProjecao item,
			ICatalogoCartaConsulta catalogoCartaConsulta) {
		var meta = resolverMetadadosCarta(item.getCartaId(), item.getMenorPrecoCompativel(), catalogoCartaConsulta);
		var variantes = item.getVariantesCompativeis().stream()
				.map(WishlistRecursos::paraVariante)
				.toList();
		boolean podePresentear = item.isDisponivel() && item.getQuantidadeRestante() > 0;

		return new ItemWishlistPublicaRecurso(item.getItemWishlistId(), item.getCartaId(), item.getCondicaoDesejada(),
				item.getQuantidadeDesejada(), item.getQuantidadeReservada(), item.getQuantidadeAdquirida(),
				item.getQuantidadeRestante(), item.isDisponivel(), podePresentear, item.getMenorPrecoCompativel(),
				variantes, meta.card_set_id(), meta.card_name(), meta.set_id(), meta.set_name(), meta.rarity(),
				meta.card_color(), meta.card_type(), meta.card_cost(), meta.card_power(), meta.sub_types(),
				meta.counter_amount(), meta.attribute(), meta.market_price(), meta.inventory_price(),
				meta.card_image_id(), meta.card_image());
	}

	private static VarianteCompativelRecurso paraVariante(VarianteCompativelProjecao v) {
		return new VarianteCompativelRecurso(v.getProdutoId(), v.getNome(), v.getCondicao(), v.getPrecoAtual(),
				v.getQuantidadeDisponivel());
	}

	private static WishlistNotificacaoRecurso paraNotificacao(WishlistNotificacaoProjecao n) {
		return new WishlistNotificacaoRecurso(n.getNotificacaoId(), n.getTipo(), n.getMensagem(), n.getCriadoEm(),
				n.getLidaEm());
	}

	private static MetadadosCarta resolverMetadadosCarta(String cartaId, @Nullable BigDecimal precoFallback,
			ICatalogoCartaConsulta catalogoCartaConsulta) {
		var cartaOpt = catalogoCartaConsulta.buscarCartaPorIdentificador(new CartaIdentificador(cartaId));
		if (cartaOpt.isPresent()) {
			var c = cartaOpt.get();
			var imagem = c.getImagem().filter(img -> !img.isBlank()).orElse(URL_IMAGEM_MODELO.formatted(cartaId));
			return new MetadadosCarta(c.getCodigo(), c.getNomeCarta(), c.getColecao(), c.getNomeColecao(),
					c.getRaridade(), c.getCor(), c.getTipoCarta(), c.getCustoCarta(), c.getPoderCarta(),
					c.getSubTipos(), c.getContraAtaque(), c.getAtributo(), c.getPrecoMercado(), c.getPrecoInventario(),
					c.getImagemId(), imagem);
		}
		var preco = Objects.requireNonNullElse(precoFallback, BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
		return new MetadadosCarta(cartaId, cartaId, "OP-01", "One Piece TCG", "-", "-", "Character", "-", "-", "-", 0,
				"-", preco, preco, cartaId, URL_IMAGEM_MODELO.formatted(cartaId));
	}

	private record MetadadosCarta(String card_set_id, String card_name, String set_id, String set_name, String rarity,
			String card_color, String card_type, String card_cost, String card_power, String sub_types,
			int counter_amount, String attribute, BigDecimal market_price, BigDecimal inventory_price,
			String card_image_id, String card_image) {
	}

	public record VarianteCompativelRecurso(String produtoId, String nome, String condicao, BigDecimal precoAtual,
			int quantidadeDisponivel) {
	}

	public record WishlistNotificacaoRecurso(String notificacaoId, TipoNotificacaoWishlist tipo, String mensagem,
			Instant criadoEm, @Nullable Instant lidaEm) {
	}

	public record AlertaWishlistRecurso(String notificacaoId, String itemWishlistId, String cartaId, String card_name,
			String condicaoDesejada, TipoNotificacaoWishlist tipo, String mensagem, Instant criadoEm,
			@Nullable Instant lidaEm) {
	}

	public record ItemWishlistRecurso(String itemWishlistId, String cartaId, String condicaoDesejada,
			int quantidadeDesejada, int quantidadeReservada, int quantidadeAdquirida, int quantidadeRestante,
			@Nullable BigDecimal precoAlvo, boolean alertaPrecoAtivo, boolean alertaEstoqueAtivo,
			boolean precoCondicaoAtendida, boolean estoqueCondicaoAtendida, boolean disponivel,
			@Nullable BigDecimal menorPrecoCompativel, int quantidadeLojasDisponiveis,
			@Nullable String produtoSugeridoId, int quantidadePossuidaColecao, @Nullable String avisoPosseColecao,
			Instant criadoEm, Instant atualizadoEm, List<VarianteCompativelRecurso> variantesCompativeis,
			List<WishlistNotificacaoRecurso> notificacoes, String card_set_id, String card_name, String set_id,
			String set_name, String rarity, String card_color, String card_type, String card_cost, String card_power,
			String sub_types, int counter_amount, String attribute, BigDecimal market_price,
			BigDecimal inventory_price, String card_image_id, String card_image) {
	}

	public record WishlistVisaoRecurso(@Nullable String wishlistId, String usuario, boolean publica,
			@Nullable String tokenPublico, boolean possuiEnderecoEntrega, int totalItens, int totalAlertasAtivos,
			int totalNotificacoesNaoLidas, List<ItemWishlistRecurso> itens) {
	}

	public record ItemWishlistPublicaRecurso(String itemWishlistId, String cartaId, String condicaoDesejada,
			int quantidadeDesejada, int quantidadeReservada, int quantidadeAdquirida, int quantidadeRestante,
			boolean disponivel, boolean podePresentear, @Nullable BigDecimal menorPrecoCompativel,
			List<VarianteCompativelRecurso> variantesCompativeis, String card_set_id, String card_name, String set_id,
			String set_name, String rarity, String card_color, String card_type, String card_cost, String card_power,
			String sub_types, int counter_amount, String attribute, BigDecimal market_price,
			BigDecimal inventory_price, String card_image_id, String card_image) {
	}

	public record WishlistPublicaRecurso(String proprietarioUsuario, String proprietarioApelido, String tokenPublico,
			boolean destinatarioPossuiEnderecoValido, int totalDesejos, int prontosParaPresente,
			int aguardandoReposicao, List<ItemWishlistPublicaRecurso> itens) {
	}

	public record IncluirItemWishlistRequisicao(@Nullable String cartaId, @Nullable String condicaoDesejada,
			int quantidadeDesejada, @Nullable BigDecimal precoAlvo, @Nullable Boolean alertaPrecoAtivo,
			@Nullable Boolean alertaEstoqueAtivo) {
		public boolean isAlertaPrecoAtivo() {
			return Boolean.TRUE.equals(alertaPrecoAtivo);
		}

		public boolean isAlertaEstoqueAtivo() {
			return Boolean.TRUE.equals(alertaEstoqueAtivo);
		}
	}

	public record AlterarItemWishlistRequisicao(int quantidadeDesejada, @Nullable BigDecimal precoAlvo,
			@Nullable Boolean alertaPrecoAtivo, @Nullable Boolean alertaEstoqueAtivo) {
		public boolean isAlertaPrecoAtivo() {
			return Boolean.TRUE.equals(alertaPrecoAtivo);
		}

		public boolean isAlertaEstoqueAtivo() {
			return Boolean.TRUE.equals(alertaEstoqueAtivo);
		}
	}

	public record CheckoutPresenteRequisicao(@Nullable String itemWishlistId, @Nullable String produtoId,
			int quantidade, @Nullable String modalidadeFrete, @Nullable String metodoPagamento) {
	}

	public record ResumoCheckoutPresenteRecurso(BigDecimal subtotalProdutos, BigDecimal valorFrete,
			BigDecimal valorDesconto, BigDecimal valorTotal, int prazoEntregaDias, String metodoPagamento,
			String modalidadeFrete, String destinoMascarado) {
	}
}

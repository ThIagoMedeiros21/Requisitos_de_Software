package com.cesar.tgchub.tcghub.ui.backend.loja.compra;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cesar.tgchub.tcghub.dominio.comunidade.avaliacaoproduto.AvaliacaoProdutoServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICatalogoCartaConsulta;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaColecaoResumo;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.CatalogoLojaServico;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.FiltroCatalogoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProduto;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "loja/catalogo/produtos")
public class CatalogoLojaControlador {
	private final IProdutoLojaRepositorio produtoLojaRepositorio;
	private final IDisponibilidadeProdutoRepositorio disponibilidadeProdutoRepositorio;
	private final ICatalogoCartaConsulta catalogoCartaConsulta;
	private final AvaliacaoProdutoServico avaliacaoProdutoServico;

	public CatalogoLojaControlador(IProdutoLojaRepositorio produtoLojaRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeProdutoRepositorio,
			ICatalogoCartaConsulta catalogoCartaConsulta, AvaliacaoProdutoServico avaliacaoProdutoServico) {
		this.produtoLojaRepositorio = Objects.requireNonNull(produtoLojaRepositorio);
		this.disponibilidadeProdutoRepositorio = Objects.requireNonNull(disponibilidadeProdutoRepositorio);
		this.catalogoCartaConsulta = Objects.requireNonNull(catalogoCartaConsulta);
		this.avaliacaoProdutoServico = Objects.requireNonNull(avaliacaoProdutoServico);
	}

	@GetMapping
	public CatalogoProdutosRecurso listarProdutos(@RequestParam(required = false) @Nullable String termo,
			@RequestParam(required = false) @Nullable String colecao,
			@RequestParam(required = false) @Nullable String cor,
			@RequestParam(required = false) @Nullable String raridade,
			@RequestParam(required = false) @Nullable String tipo,
			@RequestParam(required = false) @Nullable BigDecimal precoMin,
			@RequestParam(required = false) @Nullable BigDecimal precoMax,
			@RequestParam(required = false) @Nullable String ordenacao) {
		var filtro = new FiltroCatalogoLoja(Optional.ofNullable(termo), Optional.ofNullable(colecao),
				Optional.ofNullable(cor), Optional.ofNullable(raridade), Optional.ofNullable(tipo),
				Optional.ofNullable(precoMin), Optional.ofNullable(precoMax));

		var encontrados = produtoLojaRepositorio.listarAtivosPorFiltro(filtro);
		var ordenados = ordenarProdutos(encontrados, ordenacao).stream()
				.map(this::paraProdutoRecurso)
				.toList();

		var filtrosDisponiveis = extrairFiltrosDisponiveis();
		return new CatalogoProdutosRecurso(ordenados, filtrosDisponiveis);
	}

	@GetMapping("{produtoId}")
	public ProdutoDetalheRecurso consultarProduto(@PathVariable String produtoId) {
		Objects.requireNonNull(produtoId);
		var produto = resolverProdutoPorIdOuCarta(produtoId.trim());
		var recurso = paraProdutoRecurso(produto);

		var variantes = produto.getCarta().isPresent()
				? produtoLojaRepositorio.listarPorCarta(produto.getCarta().get()).stream()
						.filter(ProdutoLoja::isAtivo)
						.map(this::paraVarianteRecurso)
						.toList()
				: List.of(paraVarianteRecurso(produto));

		return new ProdutoDetalheRecurso(recurso.produtoId(), recurso.cartaId(), recurso.colecaoId(), recurso.nome(),
				recurso.tipoProduto(), recurso.condicao(), recurso.cor(), recurso.raridade(), recurso.tipoCarta(),
				recurso.precoAtual(), recurso.pesoGramas(), recurso.ativo(), recurso.quantidadeTotal(),
				recurso.quantidadeReservada(), recurso.quantidadeDisponivel(), recurso.card_set_id(),
				recurso.card_name(), recurso.set_id(), recurso.set_name(), recurso.rarity(), recurso.card_color(),
				recurso.card_type(), recurso.card_cost(), recurso.card_power(), recurso.sub_types(),
				recurso.counter_amount(), recurso.attribute(), recurso.market_price(), recurso.inventory_price(),
				recurso.card_image_id(), recurso.card_image(), recurso.mediaAvaliacao(),
				recurso.quantidadeAvaliacoes(), variantes);
	}

	private ProdutoLoja resolverProdutoPorIdOuCarta(String codigoBruto) {
		var prodId = new ProdutoIdentificador(codigoBruto);
		if (produtoLojaRepositorio.existePorIdentificador(prodId)) {
			return produtoLojaRepositorio.buscarPorIdentificador(prodId);
		}
		var variantesCarta = produtoLojaRepositorio.listarPorCarta(new CartaIdentificador(codigoBruto)).stream()
				.filter(ProdutoLoja::isAtivo)
				.toList();
		if (!variantesCarta.isEmpty()) {
			return variantesCarta.stream()
					.filter(v -> v.getCondicao().map(c -> c.equalsIgnoreCase("Near Mint")).orElse(false))
					.findFirst()
					.orElse(variantesCarta.getFirst());
		}
		throw new AgregadoInexistenteExcecao(CatalogoLojaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(codigoBruto));
	}

	private List<ProdutoLoja> ordenarProdutos(List<ProdutoLoja> produtos, @Nullable String ordenacao) {
		var criterio = Objects.requireNonNullElse(ordenacao, "RECENTES").trim().toUpperCase(Locale.ROOT);
		Comparator<ProdutoLoja> comparador = switch (criterio) {
		case "MENOR_PRECO" -> Comparator.comparing(ProdutoLoja::getPrecoAtual)
				.thenComparing(p -> p.getIdentificador().map(Object::toString).orElse(""));
		case "MAIOR_PRECO" -> Comparator.comparing(ProdutoLoja::getPrecoAtual).reversed()
				.thenComparing(p -> p.getIdentificador().map(Object::toString).orElse(""));
		case "NOME_AZ" -> Comparator.comparing(ProdutoLoja::getNome, String.CASE_INSENSITIVE_ORDER)
				.thenComparing(p -> p.getIdentificador().map(Object::toString).orElse(""));
		default -> Comparator.comparing(p -> p.getIdentificador().map(Object::toString).orElse(""));
		};
		return produtos.stream().sorted(comparador).toList();
	}

	private FiltrosDisponiveisRecurso extrairFiltrosDisponiveis() {
		Set<String> colecoes = new LinkedHashSet<>();
		Set<String> cores = new LinkedHashSet<>();
		Set<String> raridades = new LinkedHashSet<>();
		Set<String> tipos = new LinkedHashSet<>();

		for (var p : produtoLojaRepositorio.listarTodosAtivos()) {
			p.getColecao().ifPresent(c -> colecoes.add(c.toString()));
			p.getCor().ifPresent(cores::add);
			p.getRaridade().ifPresent(raridades::add);
			if (p.getTipoCarta().isPresent()) {
				tipos.add(p.getTipoCarta().get());
			} else {
				tipos.add(p.getTipoProduto().getRotulo());
			}
		}
		return new FiltrosDisponiveisRecurso(List.copyOf(colecoes), List.copyOf(cores), List.copyOf(raridades),
				List.copyOf(tipos));
	}

	ProdutoLojaRecurso paraProdutoRecurso(ProdutoLoja produto) {
		var produtoId = produto.getIdentificador().orElseThrow();
		DisponibilidadeProduto disp = disponibilidadeProdutoRepositorio.buscarPorProduto(produtoId);
		Optional<CartaColecaoResumo> cartaOpt = produto.getCarta()
				.flatMap(catalogoCartaConsulta::buscarCartaPorIdentificador);

		var mediaAvaliacao = BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP);
		int quantidadeAvaliacoes = 0;
		if (produto.getCarta().isPresent()) {
			var resumo = avaliacaoProdutoServico.consultarResumo(
					new com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.ProdutoIdentificador(
							produto.getCarta().get().toString()));
			mediaAvaliacao = resumo.getMedia();
			quantidadeAvaliacoes = resumo.getQuantidadeValida();
		}

		if (cartaOpt.isPresent()) {
			var c = cartaOpt.get();
			return new ProdutoLojaRecurso(produtoId.toString(), produto.getCarta().map(Object::toString).orElse(null),
					produto.getColecao().map(Object::toString).orElse(c.getColecao()), produto.getNome(),
					produto.getTipoProduto().name(), produto.getCondicao().orElse(null), produto.getCor().orElse(null),
					produto.getRaridade().orElse(c.getRaridade()), produto.getTipoCarta().orElse(c.getTipoCarta()),
					produto.getPrecoAtual(), produto.getPesoGramas(), produto.isAtivo(), disp.getQuantidadeTotal(),
					disp.quantidadeReservada(), disp.quantidadeDisponivel(), c.getCodigo(), c.getNomeCarta(),
					c.getColecao(), c.getNomeColecao(), c.getRaridade(), c.getCor(), c.getTipoCarta(),
					c.getCustoCarta(), c.getPoderCarta(), c.getSubTipos(), c.getContraAtaque(), c.getAtributo(),
					c.getPrecoMercado(), c.getPrecoInventario(), c.getImagemId(), c.getImagem().orElse(null),
					mediaAvaliacao, quantidadeAvaliacoes);
		}

		var codigo = produtoId.toString();
		var setId = produto.getColecao().map(Object::toString).orElse("OP-01");
		var tipoRotulo = produto.getTipoCarta().orElse(produto.getTipoProduto().getRotulo());
		var imagemFallback = resolverImagemProdutoNaoCarta(codigo);
		return new ProdutoLojaRecurso(codigo, produto.getCarta().map(Object::toString).orElse(null), setId,
				produto.getNome(), produto.getTipoProduto().name(), produto.getCondicao().orElse(null),
				produto.getCor().orElse(null), produto.getRaridade().orElse(null), tipoRotulo, produto.getPrecoAtual(),
				produto.getPesoGramas(), produto.isAtivo(), disp.getQuantidadeTotal(), disp.quantidadeReservada(),
				disp.quantidadeDisponivel(), codigo, produto.getNome(), setId, "One Piece TCG",
				produto.getRaridade().orElse("-"), produto.getCor().orElse("-"), tipoRotulo, "-", "-", "-", 0, "-",
				produto.getPrecoAtual(), produto.getPrecoAtual(), codigo, imagemFallback, mediaAvaliacao,
				quantidadeAvaliacoes);
	}

	private static String resolverImagemProdutoNaoCarta(String codigo) {
		if (codigo.contains("ST01")) {
			return "https://optcgapi.com/media/static/Card_Images/ST01-001.jpg";
		}
		return "https://optcgapi.com/media/static/Card_Images/OP01-001.jpg";
	}

	private VarianteProdutoRecurso paraVarianteRecurso(ProdutoLoja variante) {
		var varId = variante.getIdentificador().orElseThrow();
		var disp = disponibilidadeProdutoRepositorio.buscarPorProduto(varId);
		return new VarianteProdutoRecurso(varId.toString(), variante.getCondicao().orElse("Padrão"),
				variante.getPrecoAtual(), disp.quantidadeDisponivel());
	}

	public record FiltrosDisponiveisRecurso(List<String> colecoes, List<String> cores, List<String> raridades,
			List<String> tipos) {
	}

	public record ProdutoLojaRecurso(String produtoId, @Nullable String cartaId, @Nullable String colecaoId,
			String nome, String tipoProduto, @Nullable String condicao, @Nullable String cor,
			@Nullable String raridade, @Nullable String tipoCarta, BigDecimal precoAtual, int pesoGramas, boolean ativo,
			int quantidadeTotal, int quantidadeReservada, int quantidadeDisponivel, String card_set_id,
			String card_name, String set_id, String set_name, String rarity, String card_color, String card_type,
			String card_cost, String card_power, String sub_types, int counter_amount, String attribute,
			BigDecimal market_price, BigDecimal inventory_price, String card_image_id, @Nullable String card_image,
			BigDecimal mediaAvaliacao, int quantidadeAvaliacoes) {
	}

	public record VarianteProdutoRecurso(String produtoId, String condicao, BigDecimal precoAtual,
			int quantidadeDisponivel) {
	}

	public record ProdutoDetalheRecurso(String produtoId, @Nullable String cartaId, @Nullable String colecaoId,
			String nome, String tipoProduto, @Nullable String condicao, @Nullable String cor,
			@Nullable String raridade, @Nullable String tipoCarta, BigDecimal precoAtual, int pesoGramas, boolean ativo,
			int quantidadeTotal, int quantidadeReservada, int quantidadeDisponivel, String card_set_id,
			String card_name, String set_id, String set_name, String rarity, String card_color, String card_type,
			String card_cost, String card_power, String sub_types, int counter_amount, String attribute,
			BigDecimal market_price, BigDecimal inventory_price, String card_image_id, @Nullable String card_image,
			BigDecimal mediaAvaliacao, int quantidadeAvaliacoes, List<VarianteProdutoRecurso> variantes) {
	}

	public record CatalogoProdutosRecurso(List<ProdutoLojaRecurso> produtos,
			FiltrosDisponiveisRecurso filtrosDisponiveis) {
	}
}

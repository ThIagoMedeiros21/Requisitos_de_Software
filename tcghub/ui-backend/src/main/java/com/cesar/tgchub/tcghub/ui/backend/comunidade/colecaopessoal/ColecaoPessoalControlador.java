package com.cesar.tgchub.tcghub.ui.backend.comunidade.colecaopessoal;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoCatalogoResumo;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoalServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CondicaoCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CotacaoReferencia;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CotacaoReferenciaServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.IdiomaCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ItemColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ProgressoColecao;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICatalogoCartaConsulta;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaColecaoResumo;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "comunidade/colecao-pessoal")
public class ColecaoPessoalControlador {
	private final ISegurancaServico segurancaServico;
	private final ColecaoPessoalServico colecaoPessoalServico;
	private final CotacaoReferenciaServico cotacaoReferenciaServico;
	private final ICatalogoCartaConsulta catalogoCartaConsulta;

	public ColecaoPessoalControlador(ISegurancaServico segurancaServico, ColecaoPessoalServico colecaoPessoalServico,
			CotacaoReferenciaServico cotacaoReferenciaServico, ICatalogoCartaConsulta catalogoCartaConsulta) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.colecaoPessoalServico = Objects.requireNonNull(colecaoPessoalServico);
		this.cotacaoReferenciaServico = Objects.requireNonNull(cotacaoReferenciaServico);
		this.catalogoCartaConsulta = Objects.requireNonNull(catalogoCartaConsulta);
	}

	@GetMapping("pesquisa")
	public ColecaoPessoalVisaoRecurso pesquisar(@RequestParam(required = false) @Nullable String colecao,
			@RequestParam(required = false) @Nullable String termo,
			@RequestParam(required = false) @Nullable String idioma,
			@RequestParam(required = false) @Nullable String condicao) {
		var solicitante = usuarioAutenticado();
		var idiomaFiltro = (idioma != null && !idioma.isBlank()) ? IdiomaCarta.deTexto(idioma) : null;
		var condicaoFiltro = (condicao != null && !condicao.isBlank()) ? CondicaoCarta.deTexto(condicao) : null;
		var colecaoFiltro = (colecao != null && !colecao.isBlank()) ? colecao.trim() : null;
		var termoFiltro = (termo != null && !termo.isBlank()) ? termo.trim().toLowerCase(Locale.ROOT) : null;

		var acervo = colecaoPessoalServico.consultarColecao(solicitante);
		return montarVisao(solicitante, acervo, colecaoFiltro, termoFiltro, idiomaFiltro, condicaoFiltro);
	}

	@GetMapping("catalogo")
	public CatalogoColecaoRecurso consultarCatalogo(@RequestParam(required = false) @Nullable String termo,
			@RequestParam(required = false) @Nullable String colecao) {
		usuarioAutenticado();
		var termoFiltro = Objects.requireNonNullElse(termo, "").trim().toLowerCase(Locale.ROOT);
		var colecaoFiltro = Objects.requireNonNullElse(colecao, "").trim();

		var cartas = catalogoCartaConsulta.listarCatalogoCartas().stream()
				.filter(carta -> colecaoFiltro.isEmpty() || carta.getColecao().equalsIgnoreCase(colecaoFiltro))
				.filter(carta -> termoFiltro.isEmpty()
						|| carta.getCodigo().toLowerCase(Locale.ROOT).contains(termoFiltro)
						|| carta.getNomeCarta().toLowerCase(Locale.ROOT).contains(termoFiltro)
						|| carta.getColecao().toLowerCase(Locale.ROOT).contains(termoFiltro)
						|| carta.getNomeColecao().toLowerCase(Locale.ROOT).contains(termoFiltro)
						|| carta.getCor().toLowerCase(Locale.ROOT).contains(termoFiltro)
						|| carta.getRaridade().toLowerCase(Locale.ROOT).contains(termoFiltro)
						|| carta.getTipoCarta().toLowerCase(Locale.ROOT).contains(termoFiltro))
				.map(ColecaoPessoalControlador::paraCartaCatalogoRecurso)
				.toList();

		var colecoes = catalogoCartaConsulta.listarColecoesCatalogadas().stream()
				.map(ColecaoPessoalControlador::paraColecaoCatalogoRecurso)
				.toList();

		var idiomas = Arrays.stream(IdiomaCarta.values())
				.map(i -> new OpcaoEnumRecurso(i.name(), i.getRotulo(), i.getSigla()))
				.toList();

		var condicoes = Arrays.stream(CondicaoCarta.values())
				.map(c -> new OpcaoEnumRecurso(c.name(), c.getRotulo(), c.getSigla()))
				.toList();

		var cotacoes = cotacaoReferenciaServico.listarTodas().stream()
				.map(ColecaoPessoalControlador::paraCotacaoRecurso)
				.toList();

		return new CatalogoColecaoRecurso(cartas, colecoes, idiomas, condicoes, cotacoes);
	}

	@GetMapping("perfil/{usuarioId}/resumo")
	public ResumoPublicoColecaoRecurso consultarResumoPublico(@PathVariable String usuarioId) {
		Objects.requireNonNull(usuarioId);
		var solicitante = usuarioAutenticado();
		var alvo = new UsuarioIdentificador(usuarioId.trim());
		var resumo = colecaoPessoalServico.consultarResumoPublico(solicitante, alvo);

		var progressos = resumo.getProgressos().stream()
				.map(ColecaoPessoalControlador::paraProgressoPublicoRecurso)
				.toList();
		var valuation = new ValuationPublicoRecurso(resumo.getValuation().getValorEstimado(),
				resumo.getValuation().isParcial(), resumo.getValuation().getQuantidadeItensSemCotacao());

		return new ResumoPublicoColecaoRecurso(alvo.toString(), resumo.isVisivel(), resumo.isResumoPublico(),
				progressos, valuation);
	}

	@GetMapping("posse/{cartaId}")
	public AvisoPosseColecaoRecurso consultarPosse(@PathVariable String cartaId) {
		Objects.requireNonNull(cartaId);
		var solicitante = usuarioAutenticado();
		var aviso = colecaoPessoalServico.consultarAvisoPosseWishlist(solicitante,
				new CartaIdentificador(cartaId.trim()));
		return new AvisoPosseColecaoRecurso(aviso.getCarta().toString(), aviso.getQuantidadePossuida(),
				aviso.isPossuiExemplares(), aviso.getMensagem().orElse(null));
	}

	@PostMapping("itens/incluir")
	public ColecaoPessoalVisaoRecurso incluirItem(@RequestBody IncluirItemColecaoRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var solicitante = usuarioAutenticado();
		var carta = new CartaIdentificador(Objects.requireNonNullElse(requisicao.cartaId(), "").trim());
		var idioma = IdiomaCarta.deTexto(Objects.requireNonNullElse(requisicao.idioma(), ""));
		var condicao = CondicaoCarta.deTexto(Objects.requireNonNullElse(requisicao.condicao(), ""));

		var atualizada = colecaoPessoalServico.cadastrarOuConsolidarItem(solicitante, carta, idioma, condicao,
				requisicao.quantidade(), Optional.ofNullable(requisicao.observacoes()));
		return montarVisao(solicitante, atualizada, null, null, null, null);
	}

	@PostMapping("itens/alterar")
	public ColecaoPessoalVisaoRecurso alterarItem(@RequestBody AlterarItemColecaoRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var solicitante = usuarioAutenticado();
		var carta = new CartaIdentificador(Objects.requireNonNullElse(requisicao.cartaId(), "").trim());
		var idioma = IdiomaCarta.deTexto(Objects.requireNonNullElse(requisicao.idioma(), ""));
		var condicao = CondicaoCarta.deTexto(Objects.requireNonNullElse(requisicao.condicao(), ""));

		var atualizada = colecaoPessoalServico.alterarItem(solicitante, carta, idioma, condicao,
				requisicao.quantidade(), Optional.ofNullable(requisicao.observacoes()));
		return montarVisao(solicitante, atualizada, null, null, null, null);
	}

	@PostMapping("itens/excluir")
	public ColecaoPessoalVisaoRecurso excluirItem(@RequestBody ExcluirItemColecaoRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var solicitante = usuarioAutenticado();
		var carta = new CartaIdentificador(Objects.requireNonNullElse(requisicao.cartaId(), "").trim());
		var idioma = IdiomaCarta.deTexto(Objects.requireNonNullElse(requisicao.idioma(), ""));
		var condicao = CondicaoCarta.deTexto(Objects.requireNonNullElse(requisicao.condicao(), ""));

		var atualizada = colecaoPessoalServico.removerItem(solicitante, carta, idioma, condicao);
		return montarVisao(solicitante, atualizada, null, null, null, null);
	}

	@PostMapping("visibilidade")
	public ColecaoPessoalVisaoRecurso alterarVisibilidade(
			@RequestBody AlterarVisibilidadeColecaoRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var solicitante = usuarioAutenticado();
		var atualizada = colecaoPessoalServico.alterarVisibilidadeResumo(solicitante, requisicao.resumoPublico());
		return montarVisao(solicitante, atualizada, null, null, null, null);
	}

	private ColecaoPessoalVisaoRecurso montarVisao(UsuarioIdentificador usuario, ColecaoPessoal acervo,
			@Nullable String colecaoFiltro, @Nullable String termoFiltro, @Nullable IdiomaCarta idiomaFiltro,
			@Nullable CondicaoCarta condicaoFiltro) {
		var progressos = colecaoPessoalServico.listarProgressos(usuario).stream()
				.map(progresso -> paraProgressoProprietarioRecurso(usuario, progresso))
				.toList();

		var valuationDominio = colecaoPessoalServico.calcularValuation(usuario);
		var itensSemCotacao = valuationDominio.getItensSemCotacao().stream()
				.map(this::paraItemSemCotacaoRecurso)
				.toList();
		var valuation = new ValuationRecurso(valuationDominio.getValorEstimado(), valuationDominio.isParcial(),
				valuationDominio.getQuantidadeItensSemCotacao(), itensSemCotacao);

		var itens = acervo.getItens().stream()
				.filter(item -> idiomaFiltro == null || item.getIdioma() == idiomaFiltro)
				.filter(item -> condicaoFiltro == null || item.getCondicao() == condicaoFiltro)
				.map(item -> paraItemRecurso(item, resolverResumoCarta(item.getCarta())))
				.filter(recurso -> colecaoFiltro == null || recurso.set_id().equalsIgnoreCase(colecaoFiltro))
				.filter(recurso -> termoFiltro == null || correspondeTermo(recurso, termoFiltro))
				.toList();

		return new ColecaoPessoalVisaoRecurso(acervo.getUsuario().toString(), acervo.isResumoPublico(),
				acervo.contarCartasDistintasTotal(), acervo.contarTotalExemplares(), progressos, valuation, itens);
	}

	private ProgressoColecaoRecurso paraProgressoProprietarioRecurso(UsuarioIdentificador usuario,
			ProgressoColecao progresso) {
		var valuationColecao = colecaoPessoalServico.calcularValuationPorColecao(usuario, progresso.getColecao());
		return new ProgressoColecaoRecurso(progresso.getColecao().toString(), progresso.getNomeColecao(),
				progresso.getCartasDistintasPossuidas(), progresso.getTotalCatalogado(), progresso.getPercentual(),
				valuationColecao.getValorEstimado(), valuationColecao.isParcial(),
				valuationColecao.getQuantidadeItensSemCotacao());
	}

	private static ProgressoColecaoRecurso paraProgressoPublicoRecurso(ProgressoColecao progresso) {
		return new ProgressoColecaoRecurso(progresso.getColecao().toString(), progresso.getNomeColecao(),
				progresso.getCartasDistintasPossuidas(), progresso.getTotalCatalogado(), progresso.getPercentual(),
				null, false, 0);
	}

	private ItemSemCotacaoRecurso paraItemSemCotacaoRecurso(ItemColecaoPessoal item) {
		var resumo = resolverResumoCarta(item.getCarta());
		return new ItemSemCotacaoRecurso(item.getCarta().toString(), resumo.getNomeCarta(),
				item.getIdioma().getRotulo(), item.getCondicao().getRotulo(), item.getQuantidade());
	}

	private ItemColecaoPessoalRecurso paraItemRecurso(ItemColecaoPessoal item, CartaColecaoResumo resumo) {
		var cotacaoOpt = cotacaoReferenciaServico.consultarCotacaoOpcional(item.getCarta(), item.getIdioma(),
				item.getCondicao());
		BigDecimal valorReferencia = cotacaoOpt.map(CotacaoReferencia::getValorReferencia).orElse(null);
		BigDecimal subtotal = valorReferencia != null
				? valorReferencia.multiply(BigDecimal.valueOf(item.getQuantidade())).setScale(2, RoundingMode.HALF_UP)
				: null;
		boolean possuiCotacao = valorReferencia != null;

		return new ItemColecaoPessoalRecurso(item.getCarta().toString(), item.getIdioma().getRotulo(),
				item.getCondicao().getRotulo(), item.getQuantidade(), item.getObservacoes().orElse(null),
				valorReferencia, subtotal, possuiCotacao, item.getCriadoEm(), item.getAtualizadoEm(),
				resumo.getCodigo(), resumo.getNomeCarta(), resumo.getColecao(), resumo.getNomeColecao(),
				resumo.getRaridade(), resumo.getCor(), resumo.getTipoCarta(), resumo.getCustoCarta(),
				resumo.getPoderCarta(), resumo.getSubTipos(), resumo.getContraAtaque(), resumo.getAtributo(),
				resumo.getPrecoMercado(), resumo.getPrecoInventario(), resumo.getImagemId(),
				resumo.getImagem().orElse(null));
	}

	private CartaColecaoResumo resolverResumoCarta(CartaIdentificador carta) {
		return catalogoCartaConsulta.buscarCartaPorIdentificador(carta)
				.orElseGet(() -> new CartaColecaoResumo(carta, carta.toString(), "OP-01"));
	}

	private static boolean correspondeTermo(ItemColecaoPessoalRecurso item, String termoFiltro) {
		return item.cartaId().toLowerCase(Locale.ROOT).contains(termoFiltro)
				|| item.card_set_id().toLowerCase(Locale.ROOT).contains(termoFiltro)
				|| item.card_name().toLowerCase(Locale.ROOT).contains(termoFiltro)
				|| item.set_id().toLowerCase(Locale.ROOT).contains(termoFiltro)
				|| item.set_name().toLowerCase(Locale.ROOT).contains(termoFiltro)
				|| item.card_color().toLowerCase(Locale.ROOT).contains(termoFiltro)
				|| (item.observacoes() != null && item.observacoes().toLowerCase(Locale.ROOT).contains(termoFiltro));
	}

	private static CartaCatalogoColecaoRecurso paraCartaCatalogoRecurso(CartaColecaoResumo resumo) {
		return new CartaCatalogoColecaoRecurso(resumo.getCarta().toString(), resumo.getCodigo(), resumo.getNomeCarta(),
				resumo.getColecao(), resumo.getNomeColecao(), resumo.getRaridade(), resumo.getCor(),
				resumo.getTipoCarta(), resumo.getCustoCarta(), resumo.getPoderCarta(), resumo.getSubTipos(),
				resumo.getContraAtaque(), resumo.getAtributo(), resumo.getPrecoMercado(), resumo.getPrecoInventario(),
				resumo.getImagemId(), resumo.getImagem().orElse(null));
	}

	private static ColecaoCatalogoRecurso paraColecaoCatalogoRecurso(ColecaoCatalogoResumo resumo) {
		return new ColecaoCatalogoRecurso(resumo.getColecao().toString(), resumo.getNomeColecao(),
				resumo.getTotalCatalogado());
	}

	private static CotacaoReferenciaRecurso paraCotacaoRecurso(CotacaoReferencia cotacao) {
		return new CotacaoReferenciaRecurso(cotacao.getCarta().toString(), cotacao.getIdioma().getRotulo(),
				cotacao.getCondicao().getRotulo(), cotacao.getValorReferencia(), cotacao.getAtualizadoEm());
	}

	private UsuarioIdentificador usuarioAutenticado() {
		return new UsuarioIdentificador(segurancaServico.getUsuario());
	}

	public record IncluirItemColecaoRequisicao(@Nullable String cartaId, @Nullable String idioma,
			@Nullable String condicao, int quantidade, @Nullable String observacoes) {
	}

	public record AlterarItemColecaoRequisicao(@Nullable String cartaId, @Nullable String idioma,
			@Nullable String condicao, int quantidade, @Nullable String observacoes) {
	}

	public record ExcluirItemColecaoRequisicao(@Nullable String cartaId, @Nullable String idioma,
			@Nullable String condicao) {
	}

	public record AlterarVisibilidadeColecaoRequisicao(boolean resumoPublico) {
	}

	public record ProgressoColecaoRecurso(String colecao, String nomeColecao, int cartasDistintasPossuidas,
			int totalCatalogado, BigDecimal percentual, @Nullable BigDecimal valorEstimado, boolean parcial,
			int quantidadeItensSemCotacao) {
	}

	public record ItemSemCotacaoRecurso(String cartaId, String card_name, String idioma, String condicao,
			int quantidade) {
	}

	public record ValuationRecurso(BigDecimal valorEstimado, boolean parcial, int quantidadeItensSemCotacao,
			List<ItemSemCotacaoRecurso> itensSemCotacao) {
	}

	public record ValuationPublicoRecurso(BigDecimal valorEstimado, boolean parcial, int quantidadeItensSemCotacao) {
	}

	public record ItemColecaoPessoalRecurso(String cartaId, String idioma, String condicao, int quantidade,
			@Nullable String observacoes, @Nullable BigDecimal valorReferencia, @Nullable BigDecimal subtotal,
			boolean possuiCotacao, Instant criadoEm, Instant atualizadoEm, String card_set_id, String card_name,
			String set_id, String set_name, String rarity, String card_color, String card_type, String card_cost,
			String card_power, String sub_types, int counter_amount, String attribute, BigDecimal market_price,
			BigDecimal inventory_price, String card_image_id, @Nullable String card_image) {
	}

	public record ColecaoPessoalVisaoRecurso(String usuario, boolean resumoPublico, int totalCartasDistintas,
			int totalExemplares, List<ProgressoColecaoRecurso> progressos, ValuationRecurso valuation,
			List<ItemColecaoPessoalRecurso> itens) {
	}

	public record ResumoPublicoColecaoRecurso(String usuario, boolean visivel, boolean resumoPublico,
			List<ProgressoColecaoRecurso> progressos, ValuationPublicoRecurso valuation) {
	}

	public record AvisoPosseColecaoRecurso(String cartaId, int totalExemplares, boolean possuiExemplares,
			@Nullable String mensagem) {
	}

	public record CartaCatalogoColecaoRecurso(String cartaId, String card_set_id, String card_name, String set_id,
			String set_name, String rarity, String card_color, String card_type, String card_cost, String card_power,
			String sub_types, int counter_amount, String attribute, BigDecimal market_price,
			BigDecimal inventory_price, String card_image_id, @Nullable String card_image) {
	}

	public record ColecaoCatalogoRecurso(String colecao, String nomeColecao, int totalCatalogado) {
	}

	public record OpcaoEnumRecurso(String codigo, String rotulo, String sigla) {
	}

	public record CotacaoReferenciaRecurso(String cartaId, String idioma, String condicao, BigDecimal valorReferencia,
			Instant atualizadoEm) {
	}

	public record CatalogoColecaoRecurso(List<CartaCatalogoColecaoRecurso> cartas,
			List<ColecaoCatalogoRecurso> colecoes, List<OpcaoEnumRecurso> idiomas, List<OpcaoEnumRecurso> condicoes,
			List<CotacaoReferenciaRecurso> cotacoes) {
	}
}

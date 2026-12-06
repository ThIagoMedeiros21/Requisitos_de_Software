package com.cesar.tgchub.tcghub.ui.backend.adm.catalogo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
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

import com.cesar.tgchub.tcghub.aplicacao.adm.catalogo.ProdutoCatalogoAplicacaoServico;
import com.cesar.tgchub.tcghub.aplicacao.adm.catalogo.ProdutoCatalogoConsulta;
import com.cesar.tgchub.tcghub.aplicacao.adm.catalogo.ProdutoCatalogoOrdenacao;
import com.cesar.tgchub.tcghub.aplicacao.adm.catalogo.ProdutoCatalogoProjecao;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.deck.DeckIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.produto.AjusteEstoque;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.HistoricoPreco;
import com.cesar.tgchub.tcghub.dominio.adm.produto.MotivoEsgotamento;
import com.cesar.tgchub.tcghub.dominio.adm.produto.NovoProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.produto.ProdutoServico;
import com.cesar.tgchub.tcghub.dominio.adm.produto.ResultadoExclusaoProduto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.TipoAjusteEstoque;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;

import dev.sauloaraujo.d5.framework.ui.Backend;

/**
 * BFF da Gestão do Catálogo (T1). Toda escrita passa pelo {@link ProdutoServico},
 * que exige ADMINISTRADOR (RN009), escolhe a estratégia da categoria e sincroniza
 * a vitrine da loja. Valores monetários trafegam como string decimal.
 */
@RestController
@RequestMapping(Backend.PREFIXO + "adm/produto")
public class ProdutoCatalogoControlador {
	private static final int TAMANHO_PAGINA_PADRAO = 10;
	private static final int TAMANHO_PAGINA_MAXIMO = 100;

	private final ProdutoServico servico;
	private final ProdutoCatalogoAplicacaoServico aplicacaoServico;

	public ProdutoCatalogoControlador(ProdutoServico servico, ProdutoCatalogoAplicacaoServico aplicacaoServico) {
		this.servico = Objects.requireNonNull(servico);
		this.aplicacaoServico = Objects.requireNonNull(aplicacaoServico);
	}

	@GetMapping("pesquisa")
	public PesquisaProdutoRecurso pesquisar(@RequestParam(required = false) @Nullable String termo,
			@RequestParam(required = false) @Nullable String colecao,
			@RequestParam(required = false) @Nullable CategoriaProduto categoria,
			@RequestParam(required = false) @Nullable Visibilidade visibilidade,
			@RequestParam(required = false) @Nullable ProdutoCatalogoOrdenacao ordenacao,
			@RequestParam(required = false) @Nullable Boolean descendente,
			@RequestParam(required = false) @Nullable Integer pagina,
			@RequestParam(required = false) @Nullable Integer tamanho) {
		var indice = Math.max(0, Objects.requireNonNullElse(pagina, 0));
		var tamanhoPagina = Math.clamp(Objects.requireNonNullElse(tamanho, TAMANHO_PAGINA_PADRAO), 1,
				TAMANHO_PAGINA_MAXIMO);
		var resultado = aplicacaoServico.pesquisar(new ProdutoCatalogoConsulta(
				Optional.of(Objects.requireNonNullElse(ordenacao, ProdutoCatalogoOrdenacao.NOME)),
				Optional.of(Objects.requireNonNullElse(descendente, false)), Optional.of(indice),
				Optional.of(tamanhoPagina), Optional.ofNullable(termo), Optional.ofNullable(colecao),
				Optional.ofNullable(categoria), Optional.ofNullable(visibilidade)));
		var itens = resultado.getProjecoes().stream().map(ProdutoCatalogoControlador::paraItem).toList();
		return new PesquisaProdutoRecurso(resultado.getTotal(), indice, tamanhoPagina, itens);
	}

	@GetMapping("indicadores")
	public IndicadoresRecurso indicadores() {
		var indicadores = aplicacaoServico.indicadores();
		return new IndicadoresRecurso(indicadores.totalCadastrado(), dinheiro(indicadores.valorEmEstoque()),
				indicadores.estoqueBaixo(), indicadores.esgotados(), indicadores.ocultos());
	}

	@GetMapping("{identificador}/visualizacao")
	public ProdutoRecurso visualizar(@PathVariable ProdutoIdentificador identificador) {
		return paraRecurso(servico.buscar(Objects.requireNonNull(identificador)));
	}

	@PostMapping("incluir")
	public ProdutoRecurso incluir(@RequestBody NovoProdutoRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var dados = new NovoProduto(Objects.requireNonNullElse(requisicao.nome(), ""), texto(requisicao.descricao()),
				requisicao.categoria(), texto(requisicao.acabamento()),
				texto(requisicao.carta()).map(CodigoCarta::new), texto(requisicao.colecao()).map(ColecaoIdentificador::new),
				texto(requisicao.deck()).map(DeckIdentificador::new), valor(requisicao.preco()),
				valor(requisicao.precoMinimo()), requisicao.estoque(),
				Objects.requireNonNullElse(requisicao.visibilidade(), Visibilidade.ATIVO),
				texto(requisicao.sku()).map(Sku::new));
		return paraRecurso(servico.cadastrar(dados));
	}

	@PostMapping("{identificador}/alterar")
	public ProdutoRecurso alterar(@PathVariable ProdutoIdentificador identificador,
			@RequestBody EditarProdutoRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		return paraRecurso(servico.editar(identificador, Objects.requireNonNullElse(requisicao.nome(), ""),
				texto(requisicao.descricao())));
	}

	@PostMapping("{identificador}/alterar-preco")
	public ProdutoRecurso alterarPreco(@PathVariable ProdutoIdentificador identificador,
			@RequestBody AlterarPrecoRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		return paraRecurso(servico.alterarPreco(identificador, valor(requisicao.preco())));
	}

	@PostMapping("{identificador}/alterar-estoque")
	public ProdutoRecurso alterarEstoque(@PathVariable ProdutoIdentificador identificador,
			@RequestBody QuantidadeRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		return paraRecurso(servico.editarEstoque(identificador, requisicao.quantidade()));
	}

	@PostMapping("{identificador}/esgotar")
	public ProdutoRecurso esgotar(@PathVariable ProdutoIdentificador identificador,
			@RequestBody EsgotarRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		return paraRecurso(servico.esgotar(identificador, Optional.ofNullable(requisicao.motivo()),
				requisicao.aviseMeHabilitado()));
	}

	@PostMapping("{identificador}/repor")
	public ProdutoRecurso repor(@PathVariable ProdutoIdentificador identificador,
			@RequestBody QuantidadeRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		return paraRecurso(servico.repor(identificador, requisicao.quantidade()));
	}

	@PostMapping("{identificador}/ocultar")
	public ProdutoRecurso ocultar(@PathVariable ProdutoIdentificador identificador) {
		return paraRecurso(servico.ocultar(identificador));
	}

	@PostMapping("{identificador}/reexibir")
	public ProdutoRecurso reexibir(@PathVariable ProdutoIdentificador identificador) {
		return paraRecurso(servico.reexibir(identificador));
	}

	@PostMapping("{identificador}/excluir")
	public ExclusaoRecurso excluir(@PathVariable ProdutoIdentificador identificador) {
		return new ExclusaoRecurso(servico.excluirOuOcultar(identificador));
	}

	@GetMapping("{identificador}/historico-precos")
	public List<HistoricoPrecoRecurso> historicoPrecos(@PathVariable ProdutoIdentificador identificador) {
		return servico.historicoPrecos(identificador).stream().map(ProdutoCatalogoControlador::paraRecurso).toList();
	}

	@GetMapping("{identificador}/ajustes-estoque")
	public List<AjusteEstoqueRecurso> ajustesEstoque(@PathVariable ProdutoIdentificador identificador) {
		return servico.ajustesEstoque(identificador).stream().map(ProdutoCatalogoControlador::paraRecurso).toList();
	}

	private static Optional<String> texto(@Nullable String valor) {
		return Optional.ofNullable(valor).map(String::trim).filter(v -> !v.isEmpty());
	}

	/** Valor monetário obrigatório; texto inválido vira IllegalArgumentException (422). */
	private static BigDecimal valor(@Nullable String valor) {
		var limpo = texto(valor).orElseThrow(() -> new IllegalArgumentException("Informe um valor monetário"));
		try {
			return new BigDecimal(limpo.replace(',', '.'));
		} catch (NumberFormatException excecao) {
			throw new IllegalArgumentException("Valor monetário inválido: " + limpo, excecao);
		}
	}

	private static String dinheiro(BigDecimal valor) {
		return valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
	}

	private static ProdutoItemRecurso paraItem(ProdutoCatalogoProjecao projecao) {
		return new ProdutoItemRecurso(projecao.getIdentificador().toString(), projecao.getSku(), projecao.getNome(),
				projecao.getCategoria(), projecao.getColecao(), projecao.getColecaoNome(),
				projecao.getCarta().orElse(null), projecao.getAcabamento().orElse(null), dinheiro(projecao.getPreco()),
				dinheiro(projecao.getPrecoMinimo()), projecao.getEstoque(), projecao.getVisibilidade(),
				projecao.isAviseMeHabilitado(), projecao.getQuantidadeAjustesPreco(),
				projecao.getQuantidadeAjustesEstoque());
	}

	private static ProdutoRecurso paraRecurso(Produto produto) {
		return new ProdutoRecurso(produto.getIdentificador().orElseThrow().toString(), produto.getSku().toString(),
				produto.getNome(), produto.getDescricao().orElse(null), produto.getCategoria(),
				produto.getColecao().toString(), produto.getCarta().map(Object::toString).orElse(null),
				produto.getDeck().map(Object::toString).orElse(null), produto.getAcabamento().orElse(null),
				dinheiro(produto.getPreco()), dinheiro(produto.getPrecoMinimo()), produto.getEstoque(),
				produto.getVisibilidade(), produto.isAviseMeHabilitado(), produto.getHistoricoPrecos().size(),
				produto.getAjustesEstoque().size(),
				produto.ultimoAjuste().map(ajuste -> ajuste.codigoAuditoria().toString()).orElse(null));
	}

	private static HistoricoPrecoRecurso paraRecurso(HistoricoPreco historico) {
		return new HistoricoPrecoRecurso(dinheiro(historico.precoAnterior()), dinheiro(historico.precoNovo()),
				historico.administrador().toString(), historico.data());
	}

	private static AjusteEstoqueRecurso paraRecurso(AjusteEstoque ajuste) {
		return new AjusteEstoqueRecurso(ajuste.codigoAuditoria().toString(), ajuste.tipo(),
				ajuste.quantidadeAnterior(), ajuste.quantidadeNova(), ajuste.motivo().orElse(null),
				ajuste.pedidoReferencia().orElse(null), ajuste.administrador().map(Object::toString).orElse(null),
				ajuste.data());
	}

	public record NovoProdutoRequisicao(@Nullable String nome, @Nullable String descricao, CategoriaProduto categoria,
			@Nullable String acabamento, @Nullable String carta, @Nullable String colecao, @Nullable String deck,
			@Nullable String preco, @Nullable String precoMinimo, int estoque, @Nullable Visibilidade visibilidade,
			@Nullable String sku) {
	}

	public record EditarProdutoRequisicao(@Nullable String nome, @Nullable String descricao) {
	}

	public record AlterarPrecoRequisicao(@Nullable String preco) {
	}

	public record QuantidadeRequisicao(int quantidade) {
	}

	public record EsgotarRequisicao(@Nullable MotivoEsgotamento motivo, boolean aviseMeHabilitado) {
	}

	public record ExclusaoRecurso(ResultadoExclusaoProduto resultado) {
	}

	public record IndicadoresRecurso(long totalCadastrado, String valorEmEstoque, long estoqueBaixo, long esgotados,
			long ocultos) {
	}

	public record PesquisaProdutoRecurso(long total, int pagina, int tamanho, List<ProdutoItemRecurso> itens) {
	}

	public record ProdutoItemRecurso(String id, String sku, String nome, CategoriaProduto categoria, String colecao,
			String colecaoNome, @Nullable String carta, @Nullable String acabamento, String preco, String precoMinimo,
			int estoque, Visibilidade visibilidade, boolean aviseMeHabilitado, long quantidadeAjustesPreco,
			long quantidadeAjustesEstoque) {
	}

	public record ProdutoRecurso(String id, String sku, String nome, @Nullable String descricao,
			CategoriaProduto categoria, String colecao, @Nullable String carta, @Nullable String deck,
			@Nullable String acabamento, String preco, String precoMinimo, int estoque, Visibilidade visibilidade,
			boolean aviseMeHabilitado, int quantidadeAjustesPreco, int quantidadeAjustesEstoque,
			@Nullable String ultimoCodigoAuditoria) {
	}

	public record HistoricoPrecoRecurso(String precoAnterior, String precoNovo, String administrador, Instant data) {
	}

	public record AjusteEstoqueRecurso(String codigoAuditoria, TipoAjusteEstoque tipo, int quantidadeAnterior,
			int quantidadeNova, @Nullable MotivoEsgotamento motivo, @Nullable String pedidoReferencia,
			@Nullable String administrador, Instant data) {
	}
}

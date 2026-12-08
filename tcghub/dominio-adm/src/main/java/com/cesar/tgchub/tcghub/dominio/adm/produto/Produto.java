package com.cesar.tgchub.tcghub.dominio.adm.produto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.deck.DeckIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Produto do catálogo (carta avulsa, booster box ou deck). Raiz do agregado que
 * guarda preço, estoque, visibilidade, o histórico de preços (RN003) e o log
 * auditável de estoque (RN004, RN006 e RN007). Imutável: cada comportamento
 * devolve um novo estado e os eventos de domínio que gerou.
 */
public final class Produto implements IAgregado<ProdutoIdentificador> {
	public static final int TAMANHO_NOME = 150;
	public static final int TAMANHO_DESCRICAO = 500;
	public static final int TAMANHO_ACABAMENTO = 30;
	public static final int ESCALA_MONETARIA = 2;

	public static final String PRECO_NAO_POSITIVO = "O preço deve ser maior que zero";
	public static final String PRECO_MINIMO_NEGATIVO = "O preço mínimo de segurança não pode ser negativo";
	public static final String PRECO_ABAIXO_MINIMO_MODELO = "O preço não pode ser menor que o preço mínimo de segurança %s";
	public static final String ESTOQUE_NEGATIVO = "O estoque não pode ser negativo";
	public static final String ATIVO_SEM_ESTOQUE = "Um produto ativo precisa ter estoque; sem estoque ele fica esgotado";
	public static final String MOTIVO_OBRIGATORIO = "O motivo do esgotamento é obrigatório";
	public static final String SEM_ESTOQUE_PARA_ESGOTAR = "O produto já está sem estoque";
	public static final String REPOSICAO_NAO_POSITIVA = "A quantidade reposta deve ser maior que zero";
	public static final String VENDA_NAO_POSITIVA = "A quantidade vendida deve ser maior que zero";
	public static final String JA_OCULTO = "O produto já está oculto";
	public static final String SOMENTE_OCULTO_REEXIBE = "Somente produtos ocultos podem ser reexibidos";

	private final Optional<ProdutoIdentificador> identificador;
	private final Sku sku;
	private final String nome;
	private final Optional<String> descricao;
	private final CategoriaProduto categoria;
	private final Optional<String> acabamento;
	private final ColecaoIdentificador colecao;
	private final Optional<CodigoCarta> carta;
	private final Optional<DeckIdentificador> deck;
	private final BigDecimal preco;
	private final BigDecimal precoMinimo;
	private final int estoque;
	private final Visibilidade visibilidade;
	private final boolean aviseMeHabilitado;
	private final List<HistoricoPreco> historicoPrecos;
	private final List<AjusteEstoque> ajustesEstoque;

	public Produto(Optional<ProdutoIdentificador> identificador, Sku sku, String nome, Optional<String> descricao,
			CategoriaProduto categoria, Optional<String> acabamento, ColecaoIdentificador colecao,
			Optional<CodigoCarta> carta, Optional<DeckIdentificador> deck, BigDecimal preco, BigDecimal precoMinimo,
			int estoque, Visibilidade visibilidade, boolean aviseMeHabilitado, List<HistoricoPreco> historicoPrecos,
			List<AjusteEstoque> ajustesEstoque) {
		this.identificador = Objects.requireNonNull(identificador);
		this.sku = Objects.requireNonNull(sku, "O SKU do produto é obrigatório");
		this.nome = validarTexto(nome, TAMANHO_NOME, "O nome do produto");
		this.descricao = opcional(descricao, TAMANHO_DESCRICAO, "A descrição do produto");
		this.categoria = Objects.requireNonNull(categoria, "A categoria do produto é obrigatória");
		this.acabamento = opcional(acabamento, TAMANHO_ACABAMENTO, "O acabamento do produto");
		this.colecao = Objects.requireNonNull(colecao, "A coleção do produto é obrigatória");
		this.carta = Objects.requireNonNull(carta);
		this.deck = Objects.requireNonNull(deck);

		var precoNormalizado = normalizarValor(Objects.requireNonNull(preco, "O preço do produto é obrigatório"));
		var minimoNormalizado = normalizarValor(
				Objects.requireNonNull(precoMinimo, "O preço mínimo de segurança é obrigatório"));
		Validate.isTrue(precoNormalizado.signum() > 0, PRECO_NAO_POSITIVO);
		Validate.isTrue(minimoNormalizado.signum() >= 0, PRECO_MINIMO_NEGATIVO);
		Validate.isTrue(precoNormalizado.compareTo(minimoNormalizado) >= 0,
				PRECO_ABAIXO_MINIMO_MODELO.formatted(minimoNormalizado.toPlainString()));
		this.preco = precoNormalizado;
		this.precoMinimo = minimoNormalizado;

		Validate.isTrue(estoque >= 0, ESTOQUE_NEGATIVO);
		this.estoque = estoque;
		this.visibilidade = Objects.requireNonNull(visibilidade, "A visibilidade do produto é obrigatória");
		Validate.isTrue(!(visibilidade == Visibilidade.ATIVO && estoque == 0), ATIVO_SEM_ESTOQUE);
		this.aviseMeHabilitado = aviseMeHabilitado;
		this.historicoPrecos = List.copyOf(Objects.requireNonNull(historicoPrecos));
		this.ajustesEstoque = List.copyOf(Objects.requireNonNull(ajustesEstoque));
	}

	/**
	 * Cadastra um produto novo. A visibilidade inicial ATIVO com estoque zero vira
	 * ESGOTADO (RN004) e a quantidade inicial gera um ajuste do tipo CADASTRO.
	 */
	/**
	 * Avise-me nasce habilitado: um produto que esgota por venda ou edição de estoque já aceita avisos (RN001 do
	 * Avise-me). O administrador escolhe desligá-lo ao esgotar o produto manualmente (RN006).
	 */
	static final boolean AVISE_ME_PADRAO = true;

	public static Produto cadastrar(Sku sku, String nome, Optional<String> descricao, CategoriaProduto categoria,
			Optional<String> acabamento, ColecaoIdentificador colecao, Optional<CodigoCarta> carta,
			Optional<DeckIdentificador> deck, BigDecimal preco, BigDecimal precoMinimo, int estoque,
			Visibilidade visibilidadeInicial, UsuarioIdentificador administrador, Instant agora) {
		Objects.requireNonNull(visibilidadeInicial, "A visibilidade inicial é obrigatória");
		Validate.isTrue(estoque >= 0, ESTOQUE_NEGATIVO);
		var ajuste = new AjusteEstoque(CodigoAuditoria.gerar(), TipoAjusteEstoque.CADASTRO, 0, estoque,
				Optional.empty(), Optional.empty(), Optional.of(administrador), agora);
		return new Produto(Optional.empty(), sku, nome, descricao, categoria, acabamento, colecao, carta, deck, preco,
				precoMinimo, estoque, visibilidadeInicial.ajustadaAoEstoque(estoque), AVISE_ME_PADRAO, List.of(),
				List.of(ajuste));
	}

	static BigDecimal normalizarValor(BigDecimal valor) {
		return valor.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
	}

	private static String validarTexto(String valor, int maximo, String campo) {
		var limpo = Objects.requireNonNull(valor, campo + " é obrigatório").trim();
		Validate.notBlank(limpo, "%s é obrigatório", campo);
		Validate.isTrue(limpo.length() <= maximo, "%s não pode ter mais de %d caracteres", campo, maximo);
		return limpo;
	}

	private static Optional<String> opcional(Optional<String> valor, int maximo, String campo) {
		var limpo = Objects.requireNonNull(valor).map(String::trim).filter(v -> !v.isEmpty());
		limpo.ifPresent(v -> Validate.isTrue(v.length() <= maximo, "%s não pode ter mais de %d caracteres", campo,
				maximo));
		return limpo;
	}

	private Produto com(String novoNome, Optional<String> novaDescricao, BigDecimal novoPreco, int novoEstoque,
			Visibilidade novaVisibilidade, boolean novoAviseMe, List<HistoricoPreco> novoHistorico,
			List<AjusteEstoque> novosAjustes) {
		return new Produto(identificador, sku, novoNome, novaDescricao, categoria, acabamento, colecao, carta, deck,
				novoPreco, precoMinimo, novoEstoque, novaVisibilidade, novoAviseMe, novoHistorico, novosAjustes);
	}

	private Produto comEstoque(int novoEstoque, Visibilidade novaVisibilidade, boolean novoAviseMe,
			AjusteEstoque ajuste) {
		var ajustes = new ArrayList<>(ajustesEstoque);
		ajustes.add(ajuste);
		return com(nome, descricao, preco, novoEstoque, novaVisibilidade, novoAviseMe, historicoPrecos, ajustes);
	}

	private EventoCatalogo evento(TipoEventoCatalogo tipo, Instant agora, String... chavesEValores) {
		var dados = new LinkedHashMap<String, String>();
		for (int i = 0; i + 1 < chavesEValores.length; i += 2) {
			dados.put(chavesEValores[i], chavesEValores[i + 1]);
		}
		return new EventoCatalogo(tipo, sku, dados, agora);
	}

	public Produto editar(String novoNome, Optional<String> novaDescricao) {
		return com(novoNome, novaDescricao, preco, estoque, visibilidade, aviseMeHabilitado, historicoPrecos,
				ajustesEstoque);
	}

	/** RN003 e RN004: o novo preço respeita o mínimo, gera histórico e o evento PrecoAlterado. */
	public ProdutoAlteracao alterarPreco(BigDecimal novoPreco, UsuarioIdentificador administrador, Instant agora) {
		var normalizado = normalizarValor(Objects.requireNonNull(novoPreco, "O novo preço é obrigatório"));
		if (normalizado.compareTo(preco) == 0) {
			return ProdutoAlteracao.semMudanca(this);
		}
		var historico = new ArrayList<>(historicoPrecos);
		historico.add(new HistoricoPreco(preco, normalizado, administrador, agora));
		var alterado = com(nome, descricao, normalizado, estoque, visibilidade, aviseMeHabilitado, historico,
				ajustesEstoque);
		var evento = evento(TipoEventoCatalogo.PRECO_ALTERADO, agora, "precoAnterior", preco.toPlainString(),
				"precoNovo", normalizado.toPlainString(), "administrador", administrador.toString());
		return ProdutoAlteracao.de(alterado, List.of(evento));
	}

	/** RN004: edição manual da quantidade em estoque, registrada como ajuste EDICAO. */
	public ProdutoAlteracao editarEstoque(int novaQuantidade, UsuarioIdentificador administrador, Instant agora) {
		Validate.isTrue(novaQuantidade >= 0, ESTOQUE_NEGATIVO);
		if (novaQuantidade == estoque) {
			return ProdutoAlteracao.semMudanca(this);
		}
		var ajuste = new AjusteEstoque(CodigoAuditoria.gerar(), TipoAjusteEstoque.EDICAO, estoque, novaQuantidade,
				Optional.empty(), Optional.empty(), Optional.of(administrador), agora);
		var novaVisibilidade = visibilidade.ajustadaAoEstoque(novaQuantidade);
		var alterado = comEstoque(novaQuantidade, novaVisibilidade, aviseMeHabilitado, ajuste);
		return ProdutoAlteracao.de(alterado, eventosDeReposicao(novaVisibilidade, novaQuantidade, agora));
	}

	/** RN006: esgota o produto com motivo obrigatório, ajuste auditado e evento ProdutoEsgotado. */
	public ProdutoAlteracao esgotar(Optional<MotivoEsgotamento> motivo, boolean habilitarAviseMe,
			UsuarioIdentificador administrador, Instant agora) {
		Objects.requireNonNull(motivo);
		Validate.isTrue(motivo.isPresent(), MOTIVO_OBRIGATORIO);
		Validate.validState(estoque > 0, SEM_ESTOQUE_PARA_ESGOTAR);
		var ajuste = new AjusteEstoque(CodigoAuditoria.gerar(), TipoAjusteEstoque.ESGOTAMENTO, estoque, 0, motivo,
				Optional.empty(), Optional.of(administrador), agora);
		var novaVisibilidade = visibilidade == Visibilidade.OCULTO ? Visibilidade.OCULTO : Visibilidade.ESGOTADO;
		var alterado = comEstoque(0, novaVisibilidade, habilitarAviseMe, ajuste);
		var evento = evento(TipoEventoCatalogo.PRODUTO_ESGOTADO, agora, "motivo", motivo.get().name(),
				"quantidadeAnterior", Integer.toString(estoque), "codigoAuditoria",
				ajuste.codigoAuditoria().toString(), "aviseMeHabilitado", Boolean.toString(habilitarAviseMe));
		return ProdutoAlteracao.de(alterado, List.of(evento));
	}

	/** RN007: reposição manual, ajuste REPOSICAO e evento EstoqueReposto; ESGOTADO volta a ATIVO. */
	public ProdutoAlteracao repor(int quantidade, UsuarioIdentificador administrador, Instant agora) {
		Validate.isTrue(quantidade > 0, REPOSICAO_NAO_POSITIVA);
		var novoEstoque = Math.addExact(estoque, quantidade);
		var ajuste = new AjusteEstoque(CodigoAuditoria.gerar(), TipoAjusteEstoque.REPOSICAO, estoque, novoEstoque,
				Optional.empty(), Optional.empty(), Optional.of(administrador), agora);
		var alterado = comEstoque(novoEstoque, visibilidade.ajustadaAoEstoque(novoEstoque), aviseMeHabilitado,
				ajuste);
		var evento = evento(TipoEventoCatalogo.ESTOQUE_REPOSTO, agora, "quantidade", Integer.toString(quantidade),
				"estoqueAtual", Integer.toString(novoEstoque));
		return ProdutoAlteracao.de(alterado, List.of(evento));
	}

	/**
	 * RN007: baixa automática por pedido pago, idempotente por pedido. A loja já
	 * reservou as unidades; se o estoque do catálogo estiver menor, ele para em zero.
	 */
	public ProdutoAlteracao baixarPorVenda(String pedido, int quantidade, Instant agora) {
		Objects.requireNonNull(pedido);
		Validate.isTrue(quantidade > 0, VENDA_NAO_POSITIVA);
		if (possuiAjusteDoPedido(TipoAjusteEstoque.VENDA, pedido)) {
			return ProdutoAlteracao.semMudanca(this);
		}
		var novoEstoque = Math.max(0, estoque - quantidade);
		var ajuste = new AjusteEstoque(CodigoAuditoria.gerar(), TipoAjusteEstoque.VENDA, estoque, novoEstoque,
				Optional.empty(), Optional.of(pedido), Optional.empty(), agora);
		return ProdutoAlteracao.de(
				comEstoque(novoEstoque, visibilidade.ajustadaAoEstoque(novoEstoque), aviseMeHabilitado, ajuste),
				List.of());
	}

	/**
	 * RN007: cancelamento, reembolso ou estorno devolve as unidades da venda do
	 * pedido. Só devolve uma vez e só se houve venda daquele pedido.
	 */
	public ProdutoAlteracao devolverPorPedido(String pedido, Instant agora) {
		Objects.requireNonNull(pedido);
		var venda = ajustesEstoque.stream().filter(a -> a.referenteAoPedido(TipoAjusteEstoque.VENDA, pedido))
				.findFirst();
		if (venda.isEmpty() || possuiAjusteDoPedido(TipoAjusteEstoque.DEVOLUCAO, pedido)
				|| venda.get().quantidadeMovimentada() == 0) {
			return ProdutoAlteracao.semMudanca(this);
		}
		var novoEstoque = Math.addExact(estoque, venda.get().quantidadeMovimentada());
		var ajuste = new AjusteEstoque(CodigoAuditoria.gerar(), TipoAjusteEstoque.DEVOLUCAO, estoque, novoEstoque,
				Optional.empty(), Optional.of(pedido), Optional.empty(), agora);
		var novaVisibilidade = visibilidade.ajustadaAoEstoque(novoEstoque);
		return ProdutoAlteracao.de(comEstoque(novoEstoque, novaVisibilidade, aviseMeHabilitado, ajuste),
				eventosDeReposicao(novaVisibilidade, novoEstoque, agora));
	}

	private List<EventoCatalogo> eventosDeReposicao(Visibilidade novaVisibilidade, int novoEstoque, Instant agora) {
		if (visibilidade == Visibilidade.ESGOTADO && novaVisibilidade == Visibilidade.ATIVO) {
			return List.of(evento(TipoEventoCatalogo.ESTOQUE_REPOSTO, agora, "quantidade",
					Integer.toString(novoEstoque), "estoqueAtual", Integer.toString(novoEstoque)));
		}
		return List.of();
	}

	/** RN005: retira o produto da vitrine sem apagá-lo. */
	public Produto ocultar() {
		Validate.validState(visibilidade != Visibilidade.OCULTO, JA_OCULTO);
		return com(nome, descricao, preco, estoque, Visibilidade.OCULTO, aviseMeHabilitado, historicoPrecos,
				ajustesEstoque);
	}

	/** RN005: volta à vitrine como ATIVO se houver estoque, senão como ESGOTADO. */
	public Produto reexibir() {
		Validate.validState(visibilidade == Visibilidade.OCULTO, SOMENTE_OCULTO_REEXIBE);
		var novaVisibilidade = estoque > 0 ? Visibilidade.ATIVO : Visibilidade.ESGOTADO;
		return com(nome, descricao, preco, estoque, novaVisibilidade, aviseMeHabilitado, historicoPrecos,
				ajustesEstoque);
	}

	public boolean possuiAjusteDoPedido(TipoAjusteEstoque tipo, String pedido) {
		return ajustesEstoque.stream().anyMatch(a -> a.referenteAoPedido(tipo, pedido));
	}

	public boolean disponivelParaCompra() {
		return visibilidade == Visibilidade.ATIVO && estoque > 0;
	}

	public boolean correspondeAoTermo(String termo) {
		var procurado = termo.trim().toLowerCase(Locale.ROOT);
		return nome.toLowerCase(Locale.ROOT).contains(procurado)
				|| sku.toString().toLowerCase(Locale.ROOT).contains(procurado)
				|| carta.map(c -> c.toString().toLowerCase(Locale.ROOT).contains(procurado)).orElse(false);
	}

	public BigDecimal valorEmEstoque() {
		return preco.multiply(BigDecimal.valueOf(estoque));
	}

	/** Histórico de preços da alteração mais recente para a mais antiga. */
	public List<HistoricoPreco> historicoPrecosRecentesPrimeiro() {
		return historicoPrecos.reversed();
	}

	/** Ajustes de estoque do mais recente para o mais antigo. */
	public List<AjusteEstoque> ajustesRecentesPrimeiro() {
		return ajustesEstoque.reversed();
	}

	public Optional<AjusteEstoque> ultimoAjuste() {
		return ajustesEstoque.isEmpty() ? Optional.empty() : Optional.of(ajustesEstoque.getLast());
	}

	@Override
	public Optional<ProdutoIdentificador> getIdentificador() {
		return identificador;
	}

	public Sku getSku() {
		return sku;
	}

	public String getNome() {
		return nome;
	}

	public Optional<String> getDescricao() {
		return descricao;
	}

	public CategoriaProduto getCategoria() {
		return categoria;
	}

	public Optional<String> getAcabamento() {
		return acabamento;
	}

	public ColecaoIdentificador getColecao() {
		return colecao;
	}

	public Optional<CodigoCarta> getCarta() {
		return carta;
	}

	public Optional<DeckIdentificador> getDeck() {
		return deck;
	}

	public BigDecimal getPreco() {
		return preco;
	}

	public BigDecimal getPrecoMinimo() {
		return precoMinimo;
	}

	public int getEstoque() {
		return estoque;
	}

	public Visibilidade getVisibilidade() {
		return visibilidade;
	}

	public boolean isAviseMeHabilitado() {
		return aviseMeHabilitado;
	}

	public List<HistoricoPreco> getHistoricoPrecos() {
		return historicoPrecos;
	}

	public List<AjusteEstoque> getAjustesEstoque() {
		return ajustesEstoque;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		return objeto instanceof Produto outro && identificador.equals(outro.identificador) && sku.equals(outro.sku);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, sku);
	}
}

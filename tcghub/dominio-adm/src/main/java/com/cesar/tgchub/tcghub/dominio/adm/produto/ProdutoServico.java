package com.cesar.tgchub.tcghub.dominio.adm.produto;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IAvisoReposicaoGatilho;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IEventoCatalogoRegistro;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IHistoricoVendaConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IVitrineLojaSincronizacao;

import dev.sauloaraujo.d5.framework.dominio.AgregadoExistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Contexto do padrão Strategy: recebe as estratégias de validação por
 * categoria e escolhe a certa pela categoria do produto, por consulta a um
 * mapa, sem switch nem if por categoria. Também orquestra as operações
 * administrativas do produto (RN003 a RN007 e RN009): persiste o novo estado,
 * entrega os eventos à SPI de registro, chama o gatilho do Avise-me (F005) na
 * reposição e na ocultação e sincroniza a vitrine da loja.
 */
public final class ProdutoServico extends AgregadoServicoAbstrato<ProdutoIdentificador, Produto, ProdutoAutorizacoes> {
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe um produto com o identificador %s";
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe produto com o identificador %s";
	public static final String SKU_EXISTENTE_MODELO = "Já existe um produto com o SKU %s";
	public static final String IDENTIFICADOR_INFORMADO = "O identificador do produto é gerado na inclusão e não deve ser informado";
	public static final String CATEGORIA_SEM_ESTRATEGIA_MODELO = "Não há estratégia de validação para a categoria %s";
	public static final String ESTRATEGIA_DUPLICADA_MODELO = "Há mais de uma estratégia de validação para a categoria %s";
	public static final String PRODUTO_VENDIDO_MODELO = "O produto %s já foi vendido e não pode ser excluído; ele será ocultado";

	private final IProdutoRepositorio repositorio;
	private final Map<CategoriaProduto, IValidacaoCategoriaProdutoStrategy> estrategias;
	private final IEventoCatalogoRegistro eventoRegistro;
	private final IHistoricoVendaConsulta historicoVendaConsulta;
	private final IVitrineLojaSincronizacao vitrine;
	private final IAvisoReposicaoGatilho aviseMe;
	private final Clock relogio;

	public ProdutoServico(ISegurancaServico segurancaServico, IProdutoRepositorio repositorio,
			List<IValidacaoCategoriaProdutoStrategy> estrategias,
			IEventoCatalogoRegistro eventoRegistro, IHistoricoVendaConsulta historicoVendaConsulta,
			IVitrineLojaSincronizacao vitrine, Clock relogio) {
		this(segurancaServico, repositorio, estrategias, eventoRegistro, historicoVendaConsulta, vitrine,
				IAvisoReposicaoGatilho.NENHUM, relogio);
	}

	public ProdutoServico(ISegurancaServico segurancaServico, IProdutoRepositorio repositorio,
			List<IValidacaoCategoriaProdutoStrategy> estrategias,
			IEventoCatalogoRegistro eventoRegistro, IHistoricoVendaConsulta historicoVendaConsulta,
			IVitrineLojaSincronizacao vitrine, IAvisoReposicaoGatilho aviseMe, Clock relogio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.estrategias = indexar(Objects.requireNonNull(estrategias));
		this.eventoRegistro = Objects.requireNonNull(eventoRegistro);
		this.historicoVendaConsulta = Objects.requireNonNull(historicoVendaConsulta);
		this.vitrine = Objects.requireNonNull(vitrine);
		this.aviseMe = Objects.requireNonNull(aviseMe);
		this.relogio = Objects.requireNonNull(relogio);
	}

	private static Map<CategoriaProduto, IValidacaoCategoriaProdutoStrategy> indexar(
			List<IValidacaoCategoriaProdutoStrategy> estrategias) {
		var mapa = new EnumMap<CategoriaProduto, IValidacaoCategoriaProdutoStrategy>(CategoriaProduto.class);
		for (var estrategia : estrategias) {
			var anterior = mapa.putIfAbsent(estrategia.categoria(), estrategia);
			Validate.isTrue(anterior == null, ESTRATEGIA_DUPLICADA_MODELO, estrategia.categoria());
		}
		return Map.copyOf(mapa);
	}

	/** Estratégia da categoria, escolhida em tempo de execução. */
	IValidacaoCategoriaProdutoStrategy estrategiaPara(CategoriaProduto categoria) {
		return Optional.ofNullable(estrategias.get(Objects.requireNonNull(categoria)))
				.orElseThrow(() -> new IllegalArgumentException(CATEGORIA_SEM_ESTRATEGIA_MODELO.formatted(categoria)));
	}

	@Override
	public ProdutoAutorizacoes criarAutorizacoes(Optional<ProdutoIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var ehAdmin = getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		return new ProdutoAutorizacoes(ehAdmin, ehAdmin, ehAdmin, ehAdmin, ehAdmin, ehAdmin);
	}

	@Override
	protected void validarInclusao(Produto produto) {
		Objects.requireNonNull(produto);
		Validate.isTrue(produto.getIdentificador().isEmpty(), IDENTIFICADOR_INFORMADO);
	}

	@Override
	protected void validarInclusaoAlteracao(Produto produto) {
		Objects.requireNonNull(produto);
		if (repositorio.existePorSku(produto.getSku(), produto.getIdentificador())) {
			throw new AgregadoExistenteExcecao(SKU_EXISTENTE_MODELO.formatted(produto.getSku()));
		}
	}

	@Override
	protected void validarExclusao(ProdutoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var produto = repositorio.buscarPorIdentificador(identificador);
		if (historicoVendaConsulta.produtoJaVendido(produto.getSku())) {
			throw new IllegalStateException(PRODUTO_VENDIDO_MODELO.formatted(produto.getNome()));
		}
	}

	private UsuarioIdentificador administrador() {
		return new UsuarioIdentificador(getSegurancaServico().getUsuario());
	}

	/** Cadastro nas 3 categorias: a estratégia valida o vínculo, define a coleção e sugere o SKU. */
	public Produto cadastrar(NovoProduto dados) {
		Objects.requireNonNull(dados);
		validarAutorizacao(Optional.empty(), ProdutoAutorizacoes::getIncluir);
		var estrategia = estrategiaPara(dados.categoria());
		estrategia.validar(dados);
		var colecao = estrategia.colecaoDoProduto(dados);
		var sku = dados.sku().orElseGet(() -> estrategia.sugerirSku(dados));
		var novo = Produto.cadastrar(sku, dados.nome(), dados.descricao(), dados.categoria(), dados.acabamento(),
				colecao, dados.carta(), dados.deck(), dados.preco(), dados.precoMinimo(), dados.estoque(),
				dados.visibilidadeInicial(), administrador(), relogio.instant());
		var salvo = incluir(novo);
		vitrine.sincronizar(salvo);
		aviseMe.aoAtualizarProduto(Optional.empty(), salvo);
		return salvo;
	}

	public Produto editar(ProdutoIdentificador identificador, String nome, Optional<String> descricao) {
		Objects.requireNonNull(identificador);
		var editado = buscar(identificador).editar(nome, descricao);
		alterar(editado);
		vitrine.sincronizar(editado);
		return editado;
	}

	public Produto alterarPreco(ProdutoIdentificador identificador, BigDecimal novoPreco) {
		var administrador = administrador();
		return aplicar(identificador, ProdutoAutorizacoes::getAlterar,
				produto -> produto.alterarPreco(novoPreco, administrador, relogio.instant()), Optional.empty());
	}

	public Produto editarEstoque(ProdutoIdentificador identificador, int novaQuantidade) {
		var administrador = administrador();
		return aplicar(identificador, ProdutoAutorizacoes::getAlterar,
				produto -> produto.editarEstoque(novaQuantidade, administrador, relogio.instant()),
				Optional.of(OrigemReposicao.EDICAO_ESTOQUE));
	}

	public Produto esgotar(ProdutoIdentificador identificador, Optional<MotivoEsgotamento> motivo,
			boolean habilitarAviseMe) {
		var administrador = administrador();
		return aplicar(identificador, ProdutoAutorizacoes::getEsgotar,
				produto -> produto.esgotar(motivo, habilitarAviseMe, administrador, relogio.instant()),
				Optional.empty());
	}

	public Produto repor(ProdutoIdentificador identificador, int quantidade) {
		var administrador = administrador();
		return aplicar(identificador, ProdutoAutorizacoes::getRepor,
				produto -> produto.repor(quantidade, administrador, relogio.instant()),
				Optional.of(OrigemReposicao.REPOSICAO));
	}

	/** RN005 do catálogo e F005 RN005: ocultar apaga os avisos do produto sem enviar nada. */
	public Produto ocultar(ProdutoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), ProdutoAutorizacoes::getAlterar);
		var oculto = repositorio.buscarPorIdentificador(identificador).ocultar();
		repositorio.alterar(oculto);
		aviseMe.aoOcultarProduto(oculto);
		vitrine.sincronizar(oculto);
		return oculto;
	}

	public Produto reexibir(ProdutoIdentificador identificador) {
		return aplicarSemEvento(identificador, ProdutoAutorizacoes::getAlterar, Produto::reexibir);
	}

	/** RN005: exclui o produto nunca vendido; o produto já vendido é ocultado e continua no banco. */
	public ResultadoExclusaoProduto excluirOuOcultar(ProdutoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), ProdutoAutorizacoes::getExcluir);
		var produto = repositorio.buscarPorIdentificador(identificador);
		if (historicoVendaConsulta.produtoJaVendido(produto.getSku())) {
			if (produto.getVisibilidade() != Visibilidade.OCULTO) {
				var oculto = produto.ocultar();
				repositorio.alterar(oculto);
				aviseMe.aoOcultarProduto(oculto);
				vitrine.sincronizar(oculto);
			}
			return ResultadoExclusaoProduto.OCULTADO;
		}
		aviseMe.aoOcultarProduto(produto);
		excluir(identificador);
		vitrine.retirar(produto.getSku());
		return ResultadoExclusaoProduto.EXCLUIDO;
	}

	public List<Produto> listar(FiltroProdutoCatalogo filtro) {
		Objects.requireNonNull(filtro);
		validarAutorizacao(Optional.empty(), ProdutoAutorizacoes::getBuscar);
		return repositorio.listar(filtro);
	}

	public List<HistoricoPreco> historicoPrecos(ProdutoIdentificador identificador) {
		return buscar(identificador).historicoPrecosRecentesPrimeiro();
	}

	public List<AjusteEstoque> ajustesEstoque(ProdutoIdentificador identificador) {
		return buscar(identificador).ajustesRecentesPrimeiro();
	}

	private Produto aplicar(ProdutoIdentificador identificador, Predicate<ProdutoAutorizacoes> autorizacao,
			Function<Produto, ProdutoAlteracao> comportamento, Optional<OrigemReposicao> origem) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), autorizacao);
		var atual = repositorio.buscarPorIdentificador(identificador);
		var alteracao = comportamento.apply(atual);
		if (alteracao.alterado()) {
			repositorio.alterar(alteracao.produto());
			alteracao.eventos().forEach(eventoRegistro::registrar);
			origem.ifPresent(o -> avisarReposicao(aviseMe, alteracao, o));
			vitrine.sincronizar(alteracao.produto());
			aviseMe.aoAtualizarProduto(Optional.of(atual), alteracao.produto());
		}
		return alteracao.produto();
	}

	/**
	 * F005 RN003: cada evento EstoqueReposto vai ao Avise-me com a quantidade que
	 * ele carrega. A vitrine é sincronizada depois, já sem as unidades reservadas.
	 */
	static void avisarReposicao(IAvisoReposicaoGatilho aviseMe, ProdutoAlteracao alteracao, OrigemReposicao origem) {
		alteracao.eventos().stream().filter(e -> e.tipo() == TipoEventoCatalogo.ESTOQUE_REPOSTO)
				.forEach(e -> aviseMe.aoReporEstoque(alteracao.produto(),
						Integer.parseInt(Objects.requireNonNull(e.dados().get("quantidade"))), origem));
	}

	private Produto aplicarSemEvento(ProdutoIdentificador identificador, Predicate<ProdutoAutorizacoes> autorizacao,
			UnaryOperator<Produto> comportamento) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), autorizacao);
		var atual = repositorio.buscarPorIdentificador(identificador);
		var alterado = comportamento.apply(atual);
		repositorio.alterar(alterado);
		vitrine.sincronizar(alterado);
		aviseMe.aoAtualizarProduto(Optional.of(atual), alterado);
		return alterado;
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.IAvisoReposicaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.IContatoClienteConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.IInteresseReposicaoConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.ILoteDisparoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.INotificacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.OrigemReposicao;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IAvisoReposicaoGatilho;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IVitrineLojaSincronizacao;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Contexto do padrão Strategy do Avise-me. Recebe uma estratégia por canal e,
 * para cada cliente atendido na reposição (RN003), entrega a notificação por
 * todas elas, percorrendo o mapa, sem switch nem comparação de canal. Um canal
 * novo é só mais uma estratégia. O cancelamento da RN005 não chama nenhuma
 * estratégia.
 *
 * <p>Também é o gatilho do catálogo (contrato explícito, sem Observer).
 */
public final class ReposicaoAvisoServico implements IAvisoReposicaoGatilho {
	public static final String ESTRATEGIA_DUPLICADA_MODELO = "Há mais de uma estratégia para o canal %s";
	public static final String CANAL_SEM_ESTRATEGIA_MODELO = "Não há estratégia para o canal %s";
	public static final String LOTE_INEXISTENTE_MODELO = "Não existe lote de disparo com o identificador %s";

	private final AcessoAviseMe acesso;
	private final IAvisoReposicaoRepositorio avisoRepositorio;
	private final ILoteDisparoRepositorio loteRepositorio;
	private final INotificacaoRepositorio notificacaoRepositorio;
	private final IContatoClienteConsulta contatoConsulta;
	private final Map<CanalNotificacao, ICanalNotificacaoStrategy> estrategias;
	private final IProdutoRepositorio produtoRepositorio;
	private final IVitrineLojaSincronizacao vitrine;
	private final IInteresseReposicaoConsulta interesse;
	private final Clock relogio;

	public ReposicaoAvisoServico(ISegurancaServico segurancaServico, IAvisoReposicaoRepositorio avisoRepositorio,
			ILoteDisparoRepositorio loteRepositorio, INotificacaoRepositorio notificacaoRepositorio,
			IContatoClienteConsulta contatoConsulta, List<ICanalNotificacaoStrategy> estrategias,
			IProdutoRepositorio produtoRepositorio, IVitrineLojaSincronizacao vitrine, Clock relogio) {
		this(segurancaServico, avisoRepositorio, loteRepositorio, notificacaoRepositorio, contatoConsulta,
				estrategias, produtoRepositorio, vitrine, IInteresseReposicaoConsulta.NENHUM, relogio);
	}

	public ReposicaoAvisoServico(ISegurancaServico segurancaServico, IAvisoReposicaoRepositorio avisoRepositorio,
			ILoteDisparoRepositorio loteRepositorio, INotificacaoRepositorio notificacaoRepositorio,
			IContatoClienteConsulta contatoConsulta, List<ICanalNotificacaoStrategy> estrategias,
			IProdutoRepositorio produtoRepositorio, IVitrineLojaSincronizacao vitrine,
			IInteresseReposicaoConsulta interesse, Clock relogio) {
		this.interesse = Objects.requireNonNull(interesse);
		this.acesso = new AcessoAviseMe(segurancaServico);
		this.avisoRepositorio = Objects.requireNonNull(avisoRepositorio);
		this.loteRepositorio = Objects.requireNonNull(loteRepositorio);
		this.notificacaoRepositorio = Objects.requireNonNull(notificacaoRepositorio);
		this.contatoConsulta = Objects.requireNonNull(contatoConsulta);
		this.estrategias = indexar(Objects.requireNonNull(estrategias));
		this.produtoRepositorio = Objects.requireNonNull(produtoRepositorio);
		this.vitrine = Objects.requireNonNull(vitrine);
		this.relogio = Objects.requireNonNull(relogio);
	}

	/** Uma estratégia por canal: duplicata e canal sem estratégia são recusados. */
	private static Map<CanalNotificacao, ICanalNotificacaoStrategy> indexar(List<ICanalNotificacaoStrategy> lista) {
		var mapa = new EnumMap<CanalNotificacao, ICanalNotificacaoStrategy>(CanalNotificacao.class);
		for (var estrategia : lista) {
			var anterior = mapa.putIfAbsent(estrategia.canal(), estrategia);
			Validate.isTrue(anterior == null, ESTRATEGIA_DUPLICADA_MODELO, estrategia.canal());
		}
		for (var canal : CanalNotificacao.values()) {
			Validate.isTrue(mapa.containsKey(canal), CANAL_SEM_ESTRATEGIA_MODELO, canal);
		}
		return mapa;
	}

	/** Estratégias na ordem dos canais, para inspeção (teste de conformidade). */
	List<ICanalNotificacaoStrategy> estrategias() {
		return List.copyOf(estrategias.values());
	}

	@Override
	public void aoReporEstoque(Produto produto, int quantidade, OrigemReposicao origem) {
		atenderReposicao(ProdutoAvisavel.de(produto), quantidade, origem);
	}

	@Override
	public void aoOcultarProduto(Produto produto) {
		cancelarAvisos(Objects.requireNonNull(produto).getSku());
	}

	@Override
	public void aoAtualizarProduto(Optional<Produto> antes, Produto depois) {
		Objects.requireNonNull(antes);
		var passouAAceitar = !antes.map(ProdutoAvisavel::de).map(ProdutoAvisavel::aceitaAviso).orElse(false);
		if (passouAAceitar) {
			inscreverInteressados(ProdutoAvisavel.de(Objects.requireNonNull(depois)));
		}
	}

	/**
	 * Integração com a Wishlist: quando o produto passa a aceitar aviso (RN001), quem tem a carta na Wishlist com
	 * alerta de reposição entra na fila, na ordem do interesse e sem duplicar quem já está nela (RN002).
	 *
	 * @return os clientes colocados na fila
	 */
	public List<UsuarioIdentificador> inscreverInteressados(ProdutoAvisavel produto) {
		Objects.requireNonNull(produto);
		if (!produto.aceitaAviso()) {
			return List.of();
		}
		var agora = relogio.instant();
		var inscritos = new ArrayList<UsuarioIdentificador>();
		for (var cliente : new LinkedHashSet<>(interesse.interessados(produto.sku()))) {
			if (!avisoRepositorio.existe(cliente, produto.sku())) {
				avisoRepositorio.incluir(AvisoReposicao.inscrever(cliente, produto, agora));
				inscritos.add(cliente);
			}
		}
		return List.copyOf(inscritos);
	}

	/**
	 * RN003: atende a fila por ordem de inscrição até a quantidade reposta, uma
	 * unidade por cliente. Um aviso só é atendido se a exclusão dele funcionou,
	 * o que impede atender o mesmo aviso em duas reposições simultâneas.
	 */
	public Optional<LoteDisparo> atenderReposicao(ProdutoAvisavel produto, int quantidade, OrigemReposicao origem) {
		Objects.requireNonNull(produto);
		Objects.requireNonNull(origem);
		if (quantidade <= 0) {
			return Optional.empty();
		}
		var fila = avisoRepositorio.fila(produto.sku(), quantidade);
		var atendidos = new ArrayList<AvisoReposicao>();
		for (var aviso : fila) {
			if (avisoRepositorio.excluir(aviso.getIdentificador().orElseThrow())) {
				atendidos.add(aviso);
			}
		}
		if (atendidos.isEmpty()) {
			return Optional.empty();
		}
		var agora = relogio.instant();
		var lote = loteRepositorio.incluir(LoteDisparo.registrar(produto, origem, quantidade, atendidos.size(),
				avisoRepositorio.contar(produto.sku()), agora));
		var loteId = lote.getIdentificador().orElseThrow();
		for (var aviso : atendidos) {
			var notificacao = Notificacao.criar(aviso.getCliente(), produto, loteId, agora);
			notificacaoRepositorio.incluir(entregar(notificacao));
		}
		return Optional.of(lote);
	}

	/** RN003: a mesma notificação passa por todas as estratégias, cada uma registra o seu envio. */
	private Notificacao entregar(Notificacao notificacao) {
		var contato = contatoConsulta.contatoDe(notificacao.getCliente());
		var agora = relogio.instant();
		var entregue = notificacao;
		for (var estrategia : estrategias.values()) {
			var envio = estrategia.enviar(entregue, contato, agora);
			if (envio.isPresent()) {
				entregue = entregue.comEnvio(envio.get());
			}
		}
		return entregue;
	}

	/** RN005: apaga a fila sem acionar canal nenhum e encerra as reservas ativas do produto. */
	public int cancelarAvisos(Sku produto) {
		Objects.requireNonNull(produto);
		var apagados = avisoRepositorio.excluirPorProduto(produto);
		notificacaoRepositorio.reservasAtivas(produto)
				.forEach(n -> notificacaoRepositorio.alterar(n.encerrarReserva()));
		return apagados;
	}

	/**
	 * RN003: reservas com 30 minutos vencidos viram EXPIRADA e a unidade volta à
	 * vitrine. Chamado pela tarefa agendada e antes das leituras do Avise-me.
	 */
	public int expirarReservasVencidas() {
		var agora = relogio.instant();
		var vencidas = notificacaoRepositorio.reservasVencidas(agora);
		var produtos = new LinkedHashSet<Sku>();
		for (var notificacao : vencidas) {
			notificacaoRepositorio.alterar(notificacao.expirarReserva(agora));
			produtos.add(notificacao.getProduto());
		}
		produtos.forEach(this::sincronizarVitrine);
		return vencidas.size();
	}

	/** Unidades presas em reservas vigentes: a vitrine não as vende. */
	public int unidadesReservadas(Sku produto) {
		return notificacaoRepositorio.contarReservasVigentes(Objects.requireNonNull(produto), relogio.instant());
	}

	void sincronizarVitrine(Sku sku) {
		produtoRepositorio.buscarPorSku(sku).ifPresent(vitrine::sincronizar);
	}

	// ------------------------------------------------------------ administrador

	/** RN003 antes de repor: quem seria atendido, quantos ficariam e quantas unidades sobrariam. */
	public PreviaReposicao previa(Sku produto, int quantidade) {
		Objects.requireNonNull(produto);
		acesso.validarAdministrador();
		Validate.isTrue(quantidade > 0, LoteDisparo.QUANTIDADE_NAO_POSITIVA);
		var atendidos = avisoRepositorio.fila(produto, quantidade).stream().map(AvisoReposicao::getCliente).toList();
		return new PreviaReposicao(quantidade, atendidos, avisoRepositorio.contar(produto) - atendidos.size());
	}

	/** Produtos com fila, os de mais inscritos primeiro. */
	public List<FilaProduto> filas() {
		acesso.validarAdministrador();
		var filas = new ArrayList<FilaProduto>();
		avisoRepositorio.contarPorProduto().forEach((sku, inscritos) -> produtoRepositorio.buscarPorSku(sku)
				.ifPresent(produto -> filas.add(new FilaProduto(ProdutoAvisavel.de(produto), inscritos))));
		filas.sort(Comparator.comparingInt(FilaProduto::inscritos).reversed()
				.thenComparing(f -> f.produto().nome()));
		return filas;
	}

	public List<AvisoReposicao> fila(Sku produto) {
		Objects.requireNonNull(produto);
		acesso.validarAdministrador();
		return avisoRepositorio.fila(produto, Integer.MAX_VALUE);
	}

	public List<LoteDisparo> lotes(Optional<Sku> produto) {
		Objects.requireNonNull(produto);
		acesso.validarAdministrador();
		return loteRepositorio.listar(produto);
	}

	public DetalheLote lote(LoteDisparoId identificador) {
		Objects.requireNonNull(identificador);
		acesso.validarAdministrador();
		var lote = loteRepositorio.buscar(identificador).orElseThrow(
				() -> new IllegalArgumentException(LOTE_INEXISTENTE_MODELO.formatted(identificador)));
		return new DetalheLote(lote, notificacaoRepositorio.doLote(identificador));
	}

	public AviseMeAdmAutorizacoes criarAutorizacoes() {
		return acesso.autorizacoesAdministrador();
	}
}

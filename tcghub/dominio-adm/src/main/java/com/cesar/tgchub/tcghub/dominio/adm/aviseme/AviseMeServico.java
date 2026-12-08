package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.IAvisoReposicaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.INotificacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Lado do cliente na fila: botão (RN001), inscrição (RN001, RN002) e cancelamento da própria inscrição. */
public final class AviseMeServico {
	public static final String PRODUTO_INEXISTENTE_MODELO = "Não existe produto com o SKU %s";

	private final AcessoAviseMe acesso;
	private final IAvisoReposicaoRepositorio avisoRepositorio;
	private final INotificacaoRepositorio notificacaoRepositorio;
	private final IProdutoRepositorio produtoRepositorio;
	private final Clock relogio;

	public AviseMeServico(ISegurancaServico segurancaServico, IAvisoReposicaoRepositorio avisoRepositorio,
			INotificacaoRepositorio notificacaoRepositorio, IProdutoRepositorio produtoRepositorio, Clock relogio) {
		this.acesso = new AcessoAviseMe(segurancaServico);
		this.avisoRepositorio = Objects.requireNonNull(avisoRepositorio);
		this.notificacaoRepositorio = Objects.requireNonNull(notificacaoRepositorio);
		this.produtoRepositorio = Objects.requireNonNull(produtoRepositorio);
		this.relogio = Objects.requireNonNull(relogio);
	}

	public AviseMeAutorizacoes criarAutorizacoes() {
		return acesso.autorizacoesCliente();
	}

	/** RN001 para quem não entrou: só diz se o botão aparece. */
	public SituacaoAviseMe situacaoPublica(Sku sku) {
		return new SituacaoAviseMe(produto(sku).aceitaAviso(), false, Optional.empty(), Optional.empty());
	}

	/** RN001 a RN003 para o cliente: botão, inscrição com posição e reserva vigente. */
	public SituacaoAviseMe situacao(Sku sku) {
		var cliente = acesso.cliente();
		var produto = produto(sku);
		var agora = relogio.instant();
		var aviso = avisoRepositorio.buscar(cliente, sku);
		var reserva = notificacaoRepositorio.reservasAtivas(sku).stream()
				.filter(n -> n.pertenceA(cliente) && n.getReserva().vigente(agora)).findFirst();
		return new SituacaoAviseMe(produto.aceitaAviso(), aviso.isPresent(), aviso.map(this::posicao), reserva);
	}

	/** RN001 e RN002: produto esgotado com Avise-me habilitado e um único aviso por cliente. */
	public InscricaoAviso inscrever(Sku sku) {
		var cliente = acesso.cliente();
		var aviso = AvisoReposicao.inscrever(cliente, produto(sku), relogio.instant());
		if (avisoRepositorio.existe(cliente, sku)) {
			throw new IllegalStateException(AvisoReposicao.JA_INSCRITO);
		}
		var gravado = avisoRepositorio.incluir(aviso);
		return new InscricaoAviso(gravado, posicao(gravado));
	}

	/** RN002: só o dono cancela o próprio aviso, a qualquer momento. */
	public void cancelar(Sku sku) {
		var cliente = acesso.cliente();
		var aviso = avisoRepositorio.buscar(cliente, sku)
				.orElseThrow(() -> new IllegalStateException(AvisoReposicao.NAO_INSCRITO));
		avisoRepositorio.excluir(aviso.getIdentificador().orElseThrow());
	}

	/**
	 * Integração com o alerta de reposição da Wishlist, por contrato explícito (sem Observer). Ligar o interesse
	 * inscreve o cliente só nos produtos que aceitam aviso (RN001) e em que ele ainda não está na fila (RN002);
	 * desligar cancela as inscrições que existirem. Produtos fora dessas condições são ignorados, sem erro.
	 *
	 * @return os SKUs em que a inscrição foi criada ou cancelada
	 */
	public List<Sku> sincronizarInteresse(Collection<Sku> skus, boolean interessado) {
		Objects.requireNonNull(skus);
		var cliente = acesso.cliente();
		var alterados = new ArrayList<Sku>();
		for (var sku : new LinkedHashSet<>(skus)) {
			if (interessado) {
				var produto = produtoRepositorio.buscarPorSku(sku).map(ProdutoAvisavel::de);
				if (produto.isPresent() && produto.get().aceitaAviso() && !avisoRepositorio.existe(cliente, sku)) {
					avisoRepositorio.incluir(AvisoReposicao.inscrever(cliente, produto.get(), relogio.instant()));
					alterados.add(sku);
				}
			} else {
				var aviso = avisoRepositorio.buscar(cliente, sku);
				if (aviso.isPresent()) {
					avisoRepositorio.excluir(aviso.get().getIdentificador().orElseThrow());
					alterados.add(sku);
				}
			}
		}
		return List.copyOf(alterados);
	}

	public boolean inscrito(UsuarioIdentificador cliente, Sku sku) {
		return avisoRepositorio.existe(cliente, sku);
	}

	private int posicao(AvisoReposicao aviso) {
		var fila = avisoRepositorio.fila(aviso.getProduto(), Integer.MAX_VALUE);
		return fila.stream().map(AvisoReposicao::getIdentificador).toList().indexOf(aviso.getIdentificador()) + 1;
	}

	private ProdutoAvisavel produto(Sku sku) {
		Objects.requireNonNull(sku);
		return produtoRepositorio.buscarPorSku(sku).map(ProdutoAvisavel::de)
				.orElseThrow(() -> new IllegalArgumentException(PRODUTO_INEXISTENTE_MODELO.formatted(sku)));
	}
}

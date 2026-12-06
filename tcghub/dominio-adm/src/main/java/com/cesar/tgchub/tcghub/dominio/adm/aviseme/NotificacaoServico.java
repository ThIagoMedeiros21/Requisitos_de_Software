package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.function.UnaryOperator;

import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.INotificacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IVitrineLojaSincronizacao;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/** Notificações do cliente (RN004) e uso da reserva (RN003). Cada cliente só vê e altera as próprias. */
public final class NotificacaoServico {
	public static final String INEXISTENTE_MODELO = "Não existe notificação com o identificador %s";
	public static final int RECENTES_NO_RESUMO = 5;

	private final AcessoAviseMe acesso;
	private final INotificacaoRepositorio repositorio;
	private final IProdutoRepositorio produtoRepositorio;
	private final IVitrineLojaSincronizacao vitrine;
	private final Clock relogio;

	public NotificacaoServico(ISegurancaServico segurancaServico, INotificacaoRepositorio repositorio,
			IProdutoRepositorio produtoRepositorio, IVitrineLojaSincronizacao vitrine, Clock relogio) {
		this.acesso = new AcessoAviseMe(segurancaServico);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.produtoRepositorio = Objects.requireNonNull(produtoRepositorio);
		this.vitrine = Objects.requireNonNull(vitrine);
		this.relogio = Objects.requireNonNull(relogio);
	}

	/** RN004: contador do menu e as não lidas mais recentes. */
	public ResumoNotificacoes resumo() {
		var cliente = acesso.cliente();
		var recentes = repositorio.listarDoCliente(cliente).stream().filter(Notificacao::naoLida)
				.limit(RECENTES_NO_RESUMO).toList();
		return new ResumoNotificacoes(repositorio.contarNaoLidas(cliente), recentes);
	}

	/** RN004: a lista não mostra as notificações dispensadas. */
	public List<Notificacao> listar() {
		return repositorio.listarDoCliente(acesso.cliente());
	}

	public Notificacao marcarComoLida(NotificacaoId identificador) {
		return aplicar(identificador, Notificacao::marcarComoLida);
	}

	public Notificacao dispensar(NotificacaoId identificador) {
		return aplicar(identificador, Notificacao::dispensar);
	}

	/**
	 * RN003 (decisão D2): o cliente usa a reserva no prazo; a unidade volta à
	 * vitrine para que ele a coloque no carrinho.
	 */
	public Notificacao usarReserva(NotificacaoId identificador) {
		var agora = relogio.instant();
		var usada = aplicar(identificador, n -> n.usarReserva(agora));
		produtoRepositorio.buscarPorSku(usada.getProduto()).ifPresent(vitrine::sincronizar);
		return usada;
	}

	private Notificacao aplicar(NotificacaoId identificador, UnaryOperator<Notificacao> comportamento) {
		Objects.requireNonNull(identificador);
		var cliente = acesso.cliente();
		var notificacao = repositorio.buscar(identificador)
				.orElseThrow(() -> new IllegalArgumentException(INEXISTENTE_MODELO.formatted(identificador)));
		if (!notificacao.pertenceA(cliente)) {
			throw new NaoAutorizadoExcecao(AcessoAviseMe.NAO_E_DONO);
		}
		var alterada = comportamento.apply(notificacao);
		repositorio.alterar(alterada);
		return alterada;
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.time.Instant;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.IAvisoReposicaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.INotificacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * RN006: conversão pós-aviso. O pagamento chega por chamada explícita da ponte
 * de pedidos (T2); a taxa é consultada pelo administrador.
 */
public final class ConversaoAvisoServico {
	private final AcessoAviseMe acesso;
	private final INotificacaoRepositorio notificacaoRepositorio;
	private final IAvisoReposicaoRepositorio avisoRepositorio;

	public ConversaoAvisoServico(ISegurancaServico segurancaServico, INotificacaoRepositorio notificacaoRepositorio,
			IAvisoReposicaoRepositorio avisoRepositorio) {
		this.acesso = new AcessoAviseMe(segurancaServico);
		this.notificacaoRepositorio = Objects.requireNonNull(notificacaoRepositorio);
		this.avisoRepositorio = Objects.requireNonNull(avisoRepositorio);
	}

	/**
	 * Pedido pago: marca as notificações do comprador para esses produtos criadas
	 * nas 24 horas anteriores ao pagamento (inclusive). Idempotente: uma
	 * notificação convertida não muda de novo.
	 */
	public int registrarPagamento(UsuarioIdentificador comprador, Collection<Sku> produtos, Instant pagoEm) {
		Objects.requireNonNull(comprador);
		Objects.requireNonNull(produtos);
		Objects.requireNonNull(pagoEm);
		var desde = pagoEm.minus(Notificacao.JANELA_CONVERSAO);
		var convertidas = 0;
		for (var produto : produtos.stream().distinct().toList()) {
			for (var notificacao : notificacaoRepositorio.conversiveis(comprador, produto, desde, pagoEm)) {
				var convertida = notificacao.registrarConversao(pagoEm);
				if (convertida.convertida() && !notificacao.convertida()) {
					notificacaoRepositorio.alterar(convertida);
					convertidas++;
				}
			}
		}
		return convertidas;
	}

	/** RN006: convertidas ÷ enviadas no período (sem limites, desde o início). */
	public TaxaConversao taxa(Optional<Instant> desde, Optional<Instant> ate) {
		Objects.requireNonNull(desde);
		Objects.requireNonNull(ate);
		acesso.validarAdministrador();
		return new TaxaConversao(notificacaoRepositorio.contarEnviadas(desde, ate),
				notificacaoRepositorio.contarConvertidas(desde, ate));
	}

	public PainelAviseMe painel(Optional<Instant> desde, Optional<Instant> ate) {
		var taxa = taxa(desde, ate);
		var filas = avisoRepositorio.contarPorProduto();
		var aguardando = filas.values().stream().mapToInt(Integer::intValue).sum();
		return new PainelAviseMe(aguardando, filas.size(), taxa);
	}
}

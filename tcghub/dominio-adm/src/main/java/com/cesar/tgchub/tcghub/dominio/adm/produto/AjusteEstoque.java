package com.cesar.tgchub.tcghub.dominio.adm.produto;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Linha do log auditável de estoque (RN004, RN006 e RN007). Movimentações
 * automáticas (venda e devolução) não têm administrador e guardam o pedido de
 * origem, usado para tornar a operação idempotente.
 */
public record AjusteEstoque(CodigoAuditoria codigoAuditoria, TipoAjusteEstoque tipo, int quantidadeAnterior,
		int quantidadeNova, Optional<MotivoEsgotamento> motivo, Optional<String> pedidoReferencia,
		Optional<UsuarioIdentificador> administrador, Instant data) implements IObjetoValor {
	public static final int TAMANHO_PEDIDO_REFERENCIA = 100;

	public AjusteEstoque {
		Objects.requireNonNull(codigoAuditoria, "O código de auditoria é obrigatório");
		Objects.requireNonNull(tipo, "O tipo do ajuste é obrigatório");
		Validate.isTrue(quantidadeAnterior >= 0, Produto.ESTOQUE_NEGATIVO);
		Validate.isTrue(quantidadeNova >= 0, Produto.ESTOQUE_NEGATIVO);
		Objects.requireNonNull(motivo);
		Objects.requireNonNull(administrador);
		Objects.requireNonNull(data, "A data do ajuste é obrigatória");
		pedidoReferencia = Objects.requireNonNull(pedidoReferencia).map(String::trim).filter(p -> !p.isEmpty());
		pedidoReferencia.ifPresent(p -> Validate.isTrue(p.length() <= TAMANHO_PEDIDO_REFERENCIA,
				"A referência do pedido não pode ter mais de %d caracteres", TAMANHO_PEDIDO_REFERENCIA));
		Validate.isTrue(tipo != TipoAjusteEstoque.ESGOTAMENTO || motivo.isPresent(), Produto.MOTIVO_OBRIGATORIO);
	}

	/** Quantidade de unidades movimentadas, sem sinal. */
	public int quantidadeMovimentada() {
		return Math.abs(quantidadeNova - quantidadeAnterior);
	}

	public boolean referenteAoPedido(TipoAjusteEstoque tipoProcurado, String pedido) {
		return tipo == tipoProcurado && pedidoReferencia.filter(pedido::equals).isPresent();
	}
}

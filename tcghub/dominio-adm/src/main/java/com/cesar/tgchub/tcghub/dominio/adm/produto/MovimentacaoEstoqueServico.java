package com.cesar.tgchub.tcghub.dominio.adm.produto;

import java.time.Clock;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IAvisoReposicaoGatilho;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IEventoCatalogoRegistro;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IVitrineLojaSincronizacao;

/**
 * RN007: movimentação automática de estoque disparada por pedidos da loja.
 * É um contrato explícito, chamado diretamente pela ponte de infraestrutura;
 * não exige autorização de administrador (RN009 exclui as movimentações
 * automáticas). Produtos fora do catálogo administrativo são ignorados, e as
 * operações são idempotentes por pedido.
 */
public final class MovimentacaoEstoqueServico {
	private final IProdutoRepositorio repositorio;
	private final IEventoCatalogoRegistro eventoRegistro;
	private final IVitrineLojaSincronizacao vitrine;
	private final IAvisoReposicaoGatilho aviseMe;
	private final Clock relogio;

	public MovimentacaoEstoqueServico(IProdutoRepositorio repositorio, IEventoCatalogoRegistro eventoRegistro,
			IVitrineLojaSincronizacao vitrine, Clock relogio) {
		this(repositorio, eventoRegistro, vitrine, IAvisoReposicaoGatilho.NENHUM, relogio);
	}

	public MovimentacaoEstoqueServico(IProdutoRepositorio repositorio, IEventoCatalogoRegistro eventoRegistro,
			IVitrineLojaSincronizacao vitrine, IAvisoReposicaoGatilho aviseMe, Clock relogio) {
		this.repositorio = Objects.requireNonNull(repositorio);
		this.eventoRegistro = Objects.requireNonNull(eventoRegistro);
		this.vitrine = Objects.requireNonNull(vitrine);
		this.aviseMe = Objects.requireNonNull(aviseMe);
		this.relogio = Objects.requireNonNull(relogio);
	}

	/** Pedido pago: baixa as unidades vendidas de cada SKU e gera ajustes do tipo VENDA. */
	public void baixarPorVenda(String pedido, Map<Sku, Integer> quantidadesPorSku) {
		Validate.notBlank(pedido, "O pedido é obrigatório");
		Objects.requireNonNull(quantidadesPorSku);
		var agora = relogio.instant();
		quantidadesPorSku.forEach((sku, quantidade) -> movimentar(sku,
				produto -> produto.baixarPorVenda(pedido, quantidade, agora)));
	}

	/** Cancelamento, reembolso ou estorno: devolve as unidades da venda do pedido (DEVOLUCAO). */
	public void devolverPorPedido(String pedido, Collection<Sku> skus) {
		Validate.notBlank(pedido, "O pedido é obrigatório");
		Objects.requireNonNull(skus);
		var agora = relogio.instant();
		skus.stream().distinct().forEach(sku -> movimentar(sku, produto -> produto.devolverPorPedido(pedido, agora)));
	}

	private void movimentar(Sku sku, Function<Produto, ProdutoAlteracao> comportamento) {
		repositorio.buscarPorSku(sku).ifPresent(produto -> {
			var alteracao = comportamento.apply(produto);
			if (alteracao.alterado()) {
				repositorio.alterar(alteracao.produto());
				alteracao.eventos().forEach(eventoRegistro::registrar);
				ProdutoServico.avisarReposicao(aviseMe, alteracao, OrigemReposicao.DEVOLUCAO);
				vitrine.sincronizar(alteracao.produto());
				aviseMe.aoAtualizarProduto(Optional.of(produto), alteracao.produto());
			}
		});
	}
}

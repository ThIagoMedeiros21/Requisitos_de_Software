package com.cesar.tgchub.tcghub.infraestrutura.loja.wishlist;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cesar.tgchub.tcghub.aplicacao.loja.wishlist.WishlistConsulta;
import com.cesar.tgchub.tcghub.aplicacao.loja.wishlist.WishlistOrdenacao;
import com.cesar.tgchub.tcghub.aplicacao.loja.wishlist.WishlistResumoProjecao;
import com.cesar.tgchub.tcghub.aplicacao.loja.wishlist.spi.IWishlistAplicacaoRepositorio;

import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class WishlistAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<WishlistResumoProjecao, WishlistOrdenacao, WishlistConsulta>
		implements IWishlistAplicacaoRepositorio {
	private final IWishlistRepositorioJpa repositorioJpa;
	private final @Nullable TransactionTemplate transactionTemplate;

	public WishlistAplicacaoRepositorio(IWishlistRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transactionTemplate = null;
	}

	public WishlistAplicacaoRepositorio(IWishlistRepositorioJpa repositorioJpa,
			PlatformTransactionManager transactionManager) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transactionTemplate = new TransactionTemplate(Objects.requireNonNull(transactionManager));
	}

	@Override
	protected Page<WishlistResumoProjecao> pesquisar(WishlistConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		if (transactionTemplate != null) {
			return Objects
					.requireNonNull(transactionTemplate.execute(status -> pesquisarInterno(consulta, pageable)));
		}
		return pesquisarInterno(consulta, pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(WishlistOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case ADICIONADO_EM -> "criadoEm";
		case MENOR_PRECO -> "precoAlvo";
		case NOME_AZ, DISPONIBILIDADE -> "usuario";
		};
	}

	private Page<WishlistResumoProjecao> pesquisarInterno(WishlistConsulta consulta, Pageable pageable) {
		var termoFiltro = consulta.getTermo().map(t -> t.toLowerCase(Locale.ROOT)).orElse(null);
		var comparador = Comparator.comparing(WishlistResumoProjecao::getUsuario);
		if (consulta.isDescendente()) {
			comparador = comparador.reversed();
		}

		var resumos = repositorioJpa.findAll().stream()
				.filter(w -> termoFiltro == null
						|| w.getUsuario().toLowerCase(Locale.ROOT).contains(termoFiltro)
						|| w.getItens().stream()
								.anyMatch(i -> i.getCarta().toLowerCase(Locale.ROOT).contains(termoFiltro)))
				.map(WishlistAplicacaoRepositorio::paraResumo)
				.sorted(comparador)
				.toList();

		int inicio = (int) Math.min(pageable.getOffset(), resumos.size());
		int fim = Math.min(inicio + pageable.getPageSize(), resumos.size());
		return new PageImpl<>(resumos.subList(inicio, fim), pageable, resumos.size());
	}

	private static WishlistResumoProjecao paraResumo(WishlistJpa jpa) {
		int alertasAtivos = (int) jpa.getItens().stream()
				.filter(i -> i.isAlertaPrecoAtivo() || i.isAlertaEstoqueAtivo())
				.count();
		int notificacoesNaoLidas = (int) jpa.getItens().stream()
				.flatMap(i -> i.getNotificacoes().stream())
				.filter(n -> n.getLidaEm() == null)
				.count();
		return new WishlistResumoProjecao(jpa.getCodigo(), jpa.getUsuario(), jpa.isPublica(), jpa.getTokenPublico(),
				false, jpa.getItens().size(), alertasAtivos, notificacoesNaoLidas, List.of());
	}
}

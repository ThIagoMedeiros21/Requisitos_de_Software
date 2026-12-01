package com.cesar.tgchub.tcghub.infraestrutura.loja.compra;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.cesar.tgchub.tcghub.aplicacao.loja.compra.ItemPedidoProjecao;
import com.cesar.tgchub.tcghub.aplicacao.loja.compra.PedidoConsulta;
import com.cesar.tgchub.tcghub.aplicacao.loja.compra.PedidoOrdenacao;
import com.cesar.tgchub.tcghub.aplicacao.loja.compra.PedidoProjecao;
import com.cesar.tgchub.tcghub.aplicacao.loja.compra.spi.IPedidoAplicacaoRepositorio;

import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class PedidoAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<PedidoProjecao, PedidoOrdenacao, PedidoConsulta>
		implements IPedidoAplicacaoRepositorio {
	private final IPedidoRepositorioJpa repositorioJpa;

	public PedidoAplicacaoRepositorio(IPedidoRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected Page<PedidoProjecao> pesquisar(PedidoConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);

		var compradorVisivel = consulta.getCompradorVisivel().orElse(null);
		var status = consulta.getStatus().map(String::trim).filter(v -> !v.isEmpty())
				.map(s -> s.toUpperCase(Locale.ROOT)).orElse(null);
		var termo = paraLike(consulta.getTermo());
		return repositorioJpa.pesquisar(compradorVisivel, status, termo, pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(PedidoOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case IDENTIFICADOR -> "codigo";
		case CRIADO_EM -> "criadoEm";
		case VALOR_TOTAL -> "valorTotal";
		case STATUS -> "status";
		};
	}

	@Override
	public List<ItemPedidoProjecao> listarItensPorPedido(String pedidoCodigo) {
		Objects.requireNonNull(pedidoCodigo);
		return repositorioJpa.listarItensPorPedidoCodigo(pedidoCodigo).stream()
				.map(i -> new ItemPedidoProjecao(i.getProduto(), i.getCarta(), i.getNomeProduto(), i.getQuantidade(),
						i.getPrecoUnitario(),
						i.getPrecoUnitario().multiply(BigDecimal.valueOf(i.getQuantidade())).setScale(2,
								RoundingMode.HALF_UP)))
				.toList();
	}
}

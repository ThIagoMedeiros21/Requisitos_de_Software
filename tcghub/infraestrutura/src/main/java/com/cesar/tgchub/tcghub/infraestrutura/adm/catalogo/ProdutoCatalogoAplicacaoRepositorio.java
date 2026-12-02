package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.cesar.tgchub.tcghub.aplicacao.adm.catalogo.IndicadoresCatalogoProjecao;
import com.cesar.tgchub.tcghub.aplicacao.adm.catalogo.ProdutoCatalogoConsulta;
import com.cesar.tgchub.tcghub.aplicacao.adm.catalogo.ProdutoCatalogoOrdenacao;
import com.cesar.tgchub.tcghub.aplicacao.adm.catalogo.ProdutoCatalogoProjecao;
import com.cesar.tgchub.tcghub.aplicacao.adm.catalogo.spi.IProdutoCatalogoAplicacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;

import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class ProdutoCatalogoAplicacaoRepositorio extends
		AgregadoAplicacaoRepositorioAbstrato<ProdutoCatalogoProjecao, ProdutoCatalogoOrdenacao, ProdutoCatalogoConsulta>
		implements IProdutoCatalogoAplicacaoRepositorio {
	private final IProdutoCatalogoRepositorioJpa repositorioJpa;

	public ProdutoCatalogoAplicacaoRepositorio(IProdutoCatalogoRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected Page<ProdutoCatalogoProjecao> pesquisar(ProdutoCatalogoConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		return repositorioJpa.pesquisar(paraLike(consulta.getTermo()), consulta.getColecao().orElse(null),
				consulta.getCategoria().orElse(null), consulta.getVisibilidade().orElse(null), pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(ProdutoCatalogoOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case NOME -> "nome";
		case SKU -> "sku";
		case ESTOQUE -> "estoque";
		case PRECO -> "preco";
		};
	}

	@Override
	public IndicadoresCatalogoProjecao indicadores() {
		return new IndicadoresCatalogoProjecao(repositorioJpa.count(), repositorioJpa.somarValorEmEstoque(),
				repositorioJpa.contarComEstoqueEntre(1, IndicadoresCatalogoProjecao.LIMITE_ESTOQUE_BAIXO),
				repositorioJpa.countByVisibilidade(Visibilidade.ESGOTADO),
				repositorioJpa.countByVisibilidade(Visibilidade.OCULTO));
	}
}

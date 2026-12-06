package com.cesar.tgchub.tcghub.aplicacao.adm.catalogo;

import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.aplicacao.adm.catalogo.spi.IProdutoCatalogoAplicacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.ProdutoAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.adm.produto.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.produto.ProdutoServico;

import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/** Consultas (lado de leitura do CQRS) da gestão do catálogo, restritas ao administrador. */
public final class ProdutoCatalogoAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<ProdutoIdentificador, Produto, ProdutoAutorizacoes, ProdutoCatalogoProjecao, ProdutoCatalogoConsulta> {
	private final IProdutoCatalogoAplicacaoRepositorio repositorio;
	private final ProdutoServico servico;

	public ProdutoCatalogoAplicacaoServico(IProdutoCatalogoAplicacaoRepositorio repositorio,
			ProdutoServico servico) {
		super(repositorio, servico);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.servico = Objects.requireNonNull(servico);
	}

	public IndicadoresCatalogoProjecao indicadores() {
		if (!servico.criarAutorizacoes(Optional.empty()).getBuscar()) {
			throw new NaoAutorizadoExcecao("Ação não autorizada");
		}
		return repositorio.indicadores();
	}
}

package com.cesar.tgchub.tcghub.infraestrutura.comunidade.colecaopessoal;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal.ColecaoPessoalConsulta;
import com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal.ColecaoPessoalOrdenacao;
import com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal.ColecaoPessoalProjecao;
import com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal.spi.IColecaoPessoalAplicacaoRepositorio;

import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class ColecaoPessoalAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<ColecaoPessoalProjecao, ColecaoPessoalOrdenacao, ColecaoPessoalConsulta>
		implements IColecaoPessoalAplicacaoRepositorio {
	private final IColecaoPessoalRepositorioJpa repositorioJpa;

	public ColecaoPessoalAplicacaoRepositorio(IColecaoPessoalRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected Page<ColecaoPessoalProjecao> pesquisar(ColecaoPessoalConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);

		var usuario = paraLike(consulta.getUsuario());
		var resumoPublico = consulta.getResumoPublico().orElse(null);
		var proprietarioVisivel = consulta.getProprietarioVisivel().orElse(null);
		return repositorioJpa.pesquisar(usuario, resumoPublico, proprietarioVisivel, pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(ColecaoPessoalOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);

		return switch (ordenacao) {
		case IDENTIFICADOR -> "identificador";
		case USUARIO -> "usuario";
		case CRIADO_EM -> "criadoEm";
		case ATUALIZADO_EM -> "atualizadoEm";
		};
	}
}

package com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal;

import java.util.Objects;

import com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal.spi.IColecaoPessoalAplicacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoalAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoalIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoalServico;

import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public final class ColecaoPessoalAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<ColecaoPessoalIdentificador, ColecaoPessoal, ColecaoPessoalAutorizacoes, ColecaoPessoalProjecao, ColecaoPessoalConsulta> {
	private final ISegurancaServico segurancaServico;

	public ColecaoPessoalAplicacaoServico(IColecaoPessoalAplicacaoRepositorio repositorio,
			ColecaoPessoalServico servico, ISegurancaServico segurancaServico) {
		super(repositorio, servico);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	@Override
	public IConsultaResultado<ColecaoPessoalProjecao> pesquisar(ColecaoPessoalConsulta consulta) {
		Objects.requireNonNull(consulta);

		var usuarioAutenticado = segurancaServico.getUsuario();
		var ehAdmin = segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		var ehUsuario = segurancaServico.possuiAutorizacao(Autorizacao.USUARIO.name());
		if (!ehAdmin && !ehUsuario) {
			throw new NaoAutorizadoExcecao("Ação não autorizada");
		}

		var consultaAutorizada = ehAdmin ? consulta.semRestricaoVisibilidade()
				: consulta.comProprietarioVisivel(usuarioAutenticado);
		return super.pesquisar(consultaAutorizada);
	}
}

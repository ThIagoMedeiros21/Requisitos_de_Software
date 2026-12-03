package com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.spi;

import java.util.List;
import java.util.Optional;

import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.OpcoesFiltroRecomendacao;
import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.PreferenciasUsuarioProjecao;
import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.RecomendacaoConsulta;
import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.RecomendacaoResumoProjecao;

import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IRecomendacaoAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<RecomendacaoResumoProjecao, RecomendacaoConsulta> {
	Optional<PreferenciasUsuarioProjecao> buscarPreferenciasPorUsuario(String usuarioId);

	List<RecomendacaoResumoProjecao> listarCartasPopularesDisponiveis();

	OpcoesFiltroRecomendacao listarOpcoesFiltroDisponiveis();
}

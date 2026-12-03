package com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi;

import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.EventoPerfilRecomendacao;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.EventoPerfilRecomendacaoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IEventoPerfilRecomendacaoRepositorio
		extends IAgregadoRepositorio<EventoPerfilRecomendacaoIdentificador, EventoPerfilRecomendacao> {
	boolean existePorEventoId(String eventoId);
}

package com.cesar.tgchub.tcghub.dominio.adm.carta.spi;

import java.util.List;

import com.cesar.tgchub.tcghub.dominio.adm.carta.Carta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface ICartaRepositorio extends IAgregadoRepositorio<CodigoCarta, Carta> {
	/** Cartas cujo código ou nome contém o termo, sem diferenciar maiúsculas, ordenadas pelo código. */
	List<Carta> pesquisar(String termo);
}

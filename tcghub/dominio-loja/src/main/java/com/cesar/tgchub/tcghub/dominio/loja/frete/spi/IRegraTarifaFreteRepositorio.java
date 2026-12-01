package com.cesar.tgchub.tcghub.dominio.loja.frete.spi;

import java.util.List;

import com.cesar.tgchub.tcghub.dominio.loja.frete.RegraTarifaFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.RegraTarifaFreteIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IRegraTarifaFreteRepositorio
		extends IAgregadoRepositorio<RegraTarifaFreteIdentificador, RegraTarifaFrete> {
	List<RegraTarifaFrete> listarAtivas();
}

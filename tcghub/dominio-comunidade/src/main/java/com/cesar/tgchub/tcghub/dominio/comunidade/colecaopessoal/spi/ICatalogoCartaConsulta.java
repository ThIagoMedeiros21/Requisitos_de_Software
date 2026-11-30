package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi;

import java.util.List;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoCatalogoResumo;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaColecaoResumo;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

public interface ICatalogoCartaConsulta {
	List<CartaColecaoResumo> listarCatalogoCartas();

	Optional<CartaColecaoResumo> buscarCartaPorIdentificador(CartaIdentificador carta);

	int contarCartasCatalogadasPorColecao(ColecaoIdentificador colecao);

	List<ColecaoCatalogoResumo> listarColecoesCatalogadas();
}

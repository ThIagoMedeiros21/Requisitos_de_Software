package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi;

import java.util.List;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CondicaoCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CotacaoReferencia;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CotacaoReferenciaIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.IdiomaCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface ICotacaoReferenciaRepositorio
		extends IAgregadoRepositorio<CotacaoReferenciaIdentificador, CotacaoReferencia> {
	boolean existePorChave(CartaIdentificador carta, IdiomaCarta idioma, CondicaoCarta condicao);

	boolean existePorChave(CartaIdentificador carta, IdiomaCarta idioma, CondicaoCarta condicao,
			Optional<CotacaoReferenciaIdentificador> identificadorIgnorado);

	CotacaoReferencia buscarPorChave(CartaIdentificador carta, IdiomaCarta idioma, CondicaoCarta condicao);

	List<CotacaoReferencia> listarTodas();
}

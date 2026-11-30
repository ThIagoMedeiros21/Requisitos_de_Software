package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CotacaoReferencia;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

public interface IColecaoPessoalObserver {
	void aoAtualizarCotacao(CotacaoReferencia cotacao);

	void aoAlterarAcervo(UsuarioIdentificador usuario, CartaIdentificador carta);
}

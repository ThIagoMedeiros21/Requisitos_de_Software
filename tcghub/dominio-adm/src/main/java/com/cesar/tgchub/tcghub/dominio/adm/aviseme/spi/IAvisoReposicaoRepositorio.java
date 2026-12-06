package com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.AvisoReposicao;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.AvisoReposicaoId;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;

/** Fila de aviso (RN002, RN003, RN005). A ordem é a data da inscrição e, no empate, o identificador. */
public interface IAvisoReposicaoRepositorio {
	/** Grava a inscrição e a devolve com o identificador gerado. */
	AvisoReposicao incluir(AvisoReposicao aviso);

	boolean existe(UsuarioIdentificador cliente, Sku produto);

	Optional<AvisoReposicao> buscar(UsuarioIdentificador cliente, Sku produto);

	/** Fila do produto em ordem de atendimento, com no máximo {@code limite} avisos. */
	List<AvisoReposicao> fila(Sku produto, int limite);

	int contar(Sku produto);

	/** Quantidade de avisos por produto, só dos produtos com fila. */
	Map<Sku, Integer> contarPorProduto();

	/** Exclui o aviso; devolve falso se ele já não existia (atendido por outra reposição). */
	boolean excluir(AvisoReposicaoId identificador);

	/** RN005: apaga a fila inteira do produto; devolve quantos avisos foram apagados. */
	int excluirPorProduto(Sku produto);
}

package com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi;

import java.util.List;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;

/**
 * Clientes que pediram para ser avisados da volta do produto fora da fila do Avise-me: hoje, quem tem a carta e a
 * condição do produto na Wishlist com o alerta de reposição ligado. A ordem é a do interesse, do mais antigo ao mais
 * recente. Implementada na infraestrutura, porque o {@code adm} não depende da {@code loja} (AGENTS.md §3).
 */
public interface IInteresseReposicaoConsulta {
	/** Consulta sem interessados, para quem usa o Avise-me sem a Wishlist. */
	IInteresseReposicaoConsulta NENHUM = sku -> List.of();

	List<UsuarioIdentificador> interessados(Sku sku);
}

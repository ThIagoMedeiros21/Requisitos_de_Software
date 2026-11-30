package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal;

import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class ColecaoCatalogoResumo implements IObjetoValor {
	private final ColecaoIdentificador colecao;
	private final String nomeColecao;
	private final int totalCatalogado;

	public ColecaoCatalogoResumo(ColecaoIdentificador colecao, String nomeColecao, int totalCatalogado) {
		this.colecao = Objects.requireNonNull(colecao, "O identificador da coleção é obrigatório");
		this.nomeColecao = Validate.notBlank(nomeColecao, "O nome da coleção é obrigatório").trim();
		Validate.isTrue(totalCatalogado >= 0, "O total catalogado da coleção não pode ser negativo");
		this.totalCatalogado = totalCatalogado;
	}

	public ColecaoIdentificador getColecao() {
		return colecao;
	}

	public String getNomeColecao() {
		return nomeColecao;
	}

	public int getTotalCatalogado() {
		return totalCatalogado;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (ColecaoCatalogoResumo) objeto;
		return totalCatalogado == outro.totalCatalogado && colecao.equals(outro.colecao)
				&& nomeColecao.equals(outro.nomeColecao);
	}

	@Override
	public int hashCode() {
		return Objects.hash(colecao, nomeColecao, totalCatalogado);
	}
}

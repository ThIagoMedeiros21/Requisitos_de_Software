package com.cesar.tgchub.tcghub.dominio.adm.produto;

import java.util.Objects;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoServico;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.spi.IColecaoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

/** Booster box: exige uma coleção cadastrada e não aceita carta nem deck. */
public final class BoosterBoxValidacaoStrategy implements IValidacaoCategoriaProdutoStrategy {
	public static final String COLECAO_OBRIGATORIA = "Uma booster box precisa estar vinculada a uma coleção";
	public static final String VINCULO_PROIBIDO = "Uma booster box não pode estar vinculada a uma carta nem a um deck";

	private final IColecaoRepositorio colecaoRepositorio;

	public BoosterBoxValidacaoStrategy(IColecaoRepositorio colecaoRepositorio) {
		this.colecaoRepositorio = Objects.requireNonNull(colecaoRepositorio);
	}

	@Override
	public CategoriaProduto categoria() {
		return CategoriaProduto.BOOSTER_BOX;
	}

	@Override
	public void validar(NovoProduto dados) {
		Validate.isTrue(dados.colecao().isPresent(), COLECAO_OBRIGATORIA);
		Validate.isTrue(dados.carta().isEmpty() && dados.deck().isEmpty(), VINCULO_PROIBIDO);
		colecaoDoProduto(dados);
	}

	@Override
	public ColecaoIdentificador colecaoDoProduto(NovoProduto dados) {
		var colecao = dados.colecao().orElseThrow(() -> new IllegalArgumentException(COLECAO_OBRIGATORIA));
		if (!colecaoRepositorio.existePorIdentificador(colecao)) {
			throw new AgregadoInexistenteExcecao(ColecaoServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(colecao));
		}
		return colecao;
	}

	@Override
	public Sku sugerirSku(NovoProduto dados) {
		return new Sku("PRD-BOX-" + colecaoDoProduto(dados).toString().replace("-", ""));
	}
}

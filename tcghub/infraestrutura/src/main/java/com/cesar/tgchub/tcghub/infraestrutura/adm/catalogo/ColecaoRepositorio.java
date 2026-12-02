package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.util.List;
import java.util.Objects;

import com.cesar.tgchub.tcghub.dominio.adm.colecao.Colecao;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoServico;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.spi.IColecaoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class ColecaoRepositorio extends AgregadoRepositorioAbstrato<ColecaoIdentificador, Colecao, Long, ColecaoJpa>
		implements IColecaoRepositorio {
	private final IColecaoRepositorioJpa repositorioJpa;
	private final ICartaRepositorioJpa cartaRepositorioJpa;
	private final IProdutoCatalogoRepositorioJpa produtoRepositorioJpa;

	public ColecaoRepositorio(IColecaoRepositorioJpa repositorioJpa, ICartaRepositorioJpa cartaRepositorioJpa,
			IProdutoCatalogoRepositorioJpa produtoRepositorioJpa) {
		super(repositorioJpa, ColecaoServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.cartaRepositorioJpa = Objects.requireNonNull(cartaRepositorioJpa);
		this.produtoRepositorioJpa = Objects.requireNonNull(produtoRepositorioJpa);
	}

	@Override
	protected ColecaoJpa paraJpa(Colecao colecao) {
		Objects.requireNonNull(colecao);
		var codigo = colecao.getCodigo().toString();
		var entidade = repositorioJpa.findByCodigo(codigo).orElseGet(() -> new ColecaoJpa(codigo, colecao.getNome()));
		entidade.renomear(colecao.getNome());
		return entidade;
	}

	@Override
	protected Colecao paraAgregado(ColecaoJpa entidade) {
		Objects.requireNonNull(entidade);
		return new Colecao(new ColecaoIdentificador(entidade.getCodigo()), entidade.getNome());
	}

	@Override
	protected Long paraIdentificadorJpa(ColecaoIdentificador codigo) {
		Objects.requireNonNull(codigo);
		return repositorioJpa.findByCodigo(codigo.toString()).map(ColecaoJpa::getIdentificador)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						ColecaoServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(codigo)));
	}

	@Override
	public boolean existePorIdentificador(ColecaoIdentificador codigo) {
		Objects.requireNonNull(codigo);
		return repositorioJpa.existsByCodigo(codigo.toString());
	}

	@Override
	public boolean possuiVinculos(ColecaoIdentificador codigo) {
		Objects.requireNonNull(codigo);
		return cartaRepositorioJpa.existsByColecaoCodigo(codigo.toString())
				|| produtoRepositorioJpa.existsByColecaoCodigo(codigo.toString());
	}

	@Override
	public List<Colecao> listarTodas() {
		return repositorioJpa.findAllByOrderByCodigoAsc().stream().map(this::paraAgregado).toList();
	}
}

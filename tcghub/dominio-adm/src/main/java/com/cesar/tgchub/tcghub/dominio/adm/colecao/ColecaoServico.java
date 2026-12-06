package com.cesar.tgchub.tcghub.dominio.adm.colecao;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.spi.IColecaoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Manutenção das coleções do catálogo (RN008 e RN009). */
public final class ColecaoServico extends AgregadoServicoAbstrato<ColecaoIdentificador, Colecao, ColecaoAutorizacoes> {
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma coleção com o código %s";
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe coleção com o código %s";
	public static final String COLECAO_COM_VINCULOS_MODELO = "A coleção %s possui cartas ou produtos vinculados e não pode ser excluída";

	private final IColecaoRepositorio repositorio;

	public ColecaoServico(ISegurancaServico segurancaServico, IColecaoRepositorio repositorio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
	}

	@Override
	public ColecaoAutorizacoes criarAutorizacoes(Optional<ColecaoIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var ehAdmin = getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		return new ColecaoAutorizacoes(ehAdmin, ehAdmin, ehAdmin, ehAdmin);
	}

	@Override
	protected void validarExclusao(ColecaoIdentificador codigo) {
		Objects.requireNonNull(codigo);
		if (repositorio.possuiVinculos(codigo)) {
			throw new IllegalStateException(COLECAO_COM_VINCULOS_MODELO.formatted(codigo));
		}
	}

	public Colecao renomear(ColecaoIdentificador codigo, String novoNome) {
		Objects.requireNonNull(codigo);
		var renomeada = buscar(codigo).renomear(novoNome);
		alterar(renomeada);
		return renomeada;
	}

	public List<Colecao> listar() {
		validarAutorizacao(Optional.empty(), ColecaoAutorizacoes::getBuscar);
		return repositorio.listarTodas();
	}
}

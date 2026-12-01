package com.cesar.tgchub.tcghub.dominio.loja.catalogo;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

public final class CatalogoLojaServico
		extends AgregadoServicoAbstrato<ProdutoIdentificador, ProdutoLoja, ProdutoLojaAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe produto da loja com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe um produto da loja com o identificador %s";

	private final IProdutoLojaRepositorio repositorio;

	public CatalogoLojaServico(ISegurancaServico segurancaServico, IProdutoLojaRepositorio repositorio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
	}

	@Override
	public ProdutoLojaAutorizacoes criarAutorizacoes(Optional<ProdutoIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var ehAdmin = getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		return new ProdutoLojaAutorizacoes(ehAdmin, true, ehAdmin, ehAdmin);
	}

	public List<ProdutoLoja> listarCatalogo(FiltroCatalogoLoja filtro) {
		Objects.requireNonNull(filtro, "O filtro do catálogo não pode ser nulo");
		validarAutorizacao(Optional.empty(), ProdutoLojaAutorizacoes::getBuscar);
		return repositorio.listarAtivosPorFiltro(filtro);
	}

	public ProdutoLoja buscarProduto(ProdutoIdentificador produto) {
		Objects.requireNonNull(produto, "O identificador do produto é obrigatório");
		return buscar(produto);
	}

	public List<ProdutoLoja> listarVariantesCarta(CartaIdentificador carta) {
		Objects.requireNonNull(carta, "O identificador da carta é obrigatório");
		validarAutorizacao(Optional.empty(), ProdutoLojaAutorizacoes::getBuscar);
		return repositorio.listarPorCarta(carta);
	}
}

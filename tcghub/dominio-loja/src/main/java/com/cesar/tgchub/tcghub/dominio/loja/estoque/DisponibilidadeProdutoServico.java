package com.cesar.tgchub.tcghub.dominio.loja.estoque;

import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

public final class DisponibilidadeProdutoServico extends
		AgregadoServicoAbstrato<DisponibilidadeProdutoIdentificador, DisponibilidadeProduto, DisponibilidadeProdutoAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe disponibilidade cadastrada com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe disponibilidade cadastrada com o identificador %s";
	public static final String PRODUTO_INEXISTENTE_MODELO = "Não existe disponibilidade cadastrada para o produto %s";

	private final IDisponibilidadeProdutoRepositorio repositorio;

	public DisponibilidadeProdutoServico(ISegurancaServico segurancaServico,
			IDisponibilidadeProdutoRepositorio repositorio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
	}

	@Override
	public DisponibilidadeProdutoAutorizacoes criarAutorizacoes(
			Optional<DisponibilidadeProdutoIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var ehAdmin = getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		return new DisponibilidadeProdutoAutorizacoes(ehAdmin, true, ehAdmin, ehAdmin);
	}

	public DisponibilidadeProduto buscarPorProduto(ProdutoIdentificador produto) {
		Objects.requireNonNull(produto, "O identificador do produto é obrigatório");
		validarAutorizacao(Optional.empty(), DisponibilidadeProdutoAutorizacoes::getBuscar);
		return repositorio.buscarPorProduto(produto);
	}
}

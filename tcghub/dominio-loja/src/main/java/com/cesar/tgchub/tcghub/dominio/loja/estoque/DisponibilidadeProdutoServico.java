package com.cesar.tgchub.tcghub.dominio.loja.estoque;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.spi.IWishlistAlertaObserver;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

public final class DisponibilidadeProdutoServico extends
		AgregadoServicoAbstrato<DisponibilidadeProdutoIdentificador, DisponibilidadeProduto, DisponibilidadeProdutoAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe disponibilidade cadastrada com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe disponibilidade cadastrada com o identificador %s";
	public static final String PRODUTO_INEXISTENTE_MODELO = "Não existe disponibilidade cadastrada para o produto %s";

	private final IDisponibilidadeProdutoRepositorio repositorio;
	private final List<IWishlistAlertaObserver> observadoresAlerta;

	public DisponibilidadeProdutoServico(ISegurancaServico segurancaServico,
			IDisponibilidadeProdutoRepositorio repositorio) {
		this(segurancaServico, repositorio, List.of());
	}

	public DisponibilidadeProdutoServico(ISegurancaServico segurancaServico,
			IDisponibilidadeProdutoRepositorio repositorio, List<IWishlistAlertaObserver> observadoresAlerta) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.observadoresAlerta = List.copyOf(Objects.requireNonNull(observadoresAlerta,
				"A lista de observadores de alerta não pode ser nula"));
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

	public DisponibilidadeProduto atualizarQuantidadeTotal(ProdutoIdentificador produto, int novaQuantidadeTotal) {
		Objects.requireNonNull(produto, "O identificador do produto é obrigatório");
		validarAutorizacao(Optional.empty(), DisponibilidadeProdutoAutorizacoes::getAlterar);
		if (!repositorio.existePorProduto(produto)) {
			throw new AgregadoInexistenteExcecao(PRODUTO_INEXISTENTE_MODELO.formatted(produto));
		}
		var atual = repositorio.buscarPorProduto(produto);
		var atualizada = atual.atualizarQuantidadeTotal(novaQuantidadeTotal);
		repositorio.alterar(atualizada);
		int disponivel = atualizada.quantidadeDisponivel();
		for (var observador : observadoresAlerta) {
			observador.aoAlterarDisponibilidadeProduto(produto, disponivel);
		}
		return atualizada;
	}
}

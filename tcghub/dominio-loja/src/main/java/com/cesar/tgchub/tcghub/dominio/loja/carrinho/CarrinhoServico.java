package com.cesar.tgchub.tcghub.dominio.loja.carrinho;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.spi.ICarrinhoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProduto;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public final class CarrinhoServico
		extends AgregadoServicoAbstrato<CarrinhoIdentificador, Carrinho, CarrinhoAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe carrinho com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe um carrinho com o identificador %s";
	public static final String CARRINHO_INEXISTENTE_MODELO = "Não existe carrinho para o usuário %s";
	public static final String USUARIO_PROPRIO_OBRIGATORIO = "Apenas o proprietário pode acessar ou alterar seu carrinho";

	private final ICarrinhoRepositorio repositorio;
	private final IProdutoLojaRepositorio produtoRepositorio;
	private final IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio;

	public CarrinhoServico(ISegurancaServico segurancaServico, ICarrinhoRepositorio repositorio,
			IProdutoLojaRepositorio produtoRepositorio, IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.produtoRepositorio = Objects.requireNonNull(produtoRepositorio);
		this.disponibilidadeRepositorio = Objects.requireNonNull(disponibilidadeRepositorio);
	}

	@Override
	public CarrinhoAutorizacoes criarAutorizacoes(Optional<CarrinhoIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var possuiPapel = getSegurancaServico().possuiAutorizacao(Autorizacao.USUARIO.name())
				|| getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		if (identificador.isEmpty() || !repositorio.existePorIdentificador(identificador.get())) {
			return new CarrinhoAutorizacoes(possuiPapel, possuiPapel, possuiPapel, possuiPapel);
		}
		var carrinho = repositorio.buscarPorIdentificador(identificador.get());
		var ehProprietario = possuiPapel
				&& (getSegurancaServico().getUsuario().equals(carrinho.getUsuario().toString())
						|| getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name()));
		return new CarrinhoAutorizacoes(possuiPapel, ehProprietario, ehProprietario, ehProprietario);
	}

	public Carrinho consultarOuCriar(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), CarrinhoAutorizacoes::getBuscar);
		return consultarOuInstanciar(usuario);
	}

	public Carrinho adicionarProduto(UsuarioIdentificador usuario, ProdutoIdentificador produtoId, int quantidade) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(produtoId, "O identificador do produto é obrigatório");
		Validate.isTrue(quantidade >= 1, ItemCarrinho.QUANTIDADE_POSITIVA_MENSAGEM);
		exigirProprietario(usuario);

		var produto = produtoRepositorio.buscarPorIdentificador(produtoId);
		Validate.isTrue(produto.isAtivo(), "O produto %s não está ativo para venda", produtoId);
		var disponibilidade = disponibilidadeRepositorio.buscarPorProduto(produtoId);

		var agora = Instant.now();
		if (repositorio.existePorUsuario(usuario)) {
			var existente = repositorio.buscarPorUsuario(usuario);
			validarAutorizacao(existente.getIdentificador(), CarrinhoAutorizacoes::getAlterar);
			long quantidadeResultante = (long) existente.quantidadeDoProduto(produtoId) + quantidade;
			Validate.isTrue(quantidadeResultante <= disponibilidade.quantidadeDisponivel(),
					DisponibilidadeProduto.ESTOQUE_INSUFICIENTE_MENSAGEM);
			var atualizado = existente.adicionarProduto(produtoId, quantidade, agora);
			repositorio.alterar(atualizado);
			return atualizado;
		}

		validarAutorizacao(Optional.empty(), CarrinhoAutorizacoes::getIncluir);
		Validate.isTrue(quantidade <= disponibilidade.quantidadeDisponivel(),
				DisponibilidadeProduto.ESTOQUE_INSUFICIENTE_MENSAGEM);
		var novo = Carrinho.novo(usuario, agora).adicionarProduto(produtoId, quantidade, agora);
		return repositorio.incluir(novo);
	}

	public Carrinho alterarQuantidade(UsuarioIdentificador usuario, ProdutoIdentificador produtoId,
			int novaQuantidade) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(produtoId, "O identificador do produto é obrigatório");
		Validate.isTrue(novaQuantidade >= 1, ItemCarrinho.QUANTIDADE_POSITIVA_MENSAGEM);
		exigirProprietario(usuario);

		var existente = repositorio.buscarPorUsuario(usuario);
		validarAutorizacao(existente.getIdentificador(), CarrinhoAutorizacoes::getAlterar);
		var disponibilidade = disponibilidadeRepositorio.buscarPorProduto(produtoId);
		Validate.isTrue(novaQuantidade <= disponibilidade.quantidadeDisponivel(),
				DisponibilidadeProduto.ESTOQUE_INSUFICIENTE_MENSAGEM);

		var atualizado = existente.alterarQuantidade(produtoId, novaQuantidade, Instant.now());
		repositorio.alterar(atualizado);
		return atualizado;
	}

	public Carrinho removerProduto(UsuarioIdentificador usuario, ProdutoIdentificador produtoId) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(produtoId, "O identificador do produto é obrigatório");
		exigirProprietario(usuario);

		var existente = repositorio.buscarPorUsuario(usuario);
		validarAutorizacao(existente.getIdentificador(), CarrinhoAutorizacoes::getExcluir);
		var atualizado = existente.removerProduto(produtoId, Instant.now());
		repositorio.alterar(atualizado);
		return atualizado;
	}

	public void limpar(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		exigirProprietario(usuario);
		if (!repositorio.existePorUsuario(usuario)) {
			return;
		}
		var existente = repositorio.buscarPorUsuario(usuario);
		validarAutorizacao(existente.getIdentificador(), CarrinhoAutorizacoes::getExcluir);
		repositorio.alterar(existente.limpar(Instant.now()));
	}

	private Carrinho consultarOuInstanciar(UsuarioIdentificador usuario) {
		if (repositorio.existePorUsuario(usuario)) {
			return repositorio.buscarPorUsuario(usuario);
		}
		return Carrinho.novo(usuario, Instant.now());
	}

	private void exigirProprietario(UsuarioIdentificador usuario) {
		if (!getSegurancaServico().getUsuario().equals(usuario.toString())
				&& !getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())) {
			throw new NaoAutorizadoExcecao(USUARIO_PROPRIO_OBRIGATORIO);
		}
	}
}

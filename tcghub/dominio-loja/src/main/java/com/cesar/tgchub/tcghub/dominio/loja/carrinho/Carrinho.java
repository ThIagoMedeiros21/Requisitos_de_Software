package com.cesar.tgchub.tcghub.dominio.loja.carrinho;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class Carrinho implements IAgregado<CarrinhoIdentificador> {
	public static final String ITEM_INEXISTENTE_MODELO = "O produto %s não está no carrinho";
	public static final String ITEM_DUPLICADO_MODELO = "O produto %s está duplicado no carrinho";

	private final Optional<CarrinhoIdentificador> identificador;
	private final UsuarioIdentificador usuario;
	private final List<ItemCarrinho> itens;
	private final Instant atualizadoEm;

	public Carrinho(Optional<CarrinhoIdentificador> identificador, UsuarioIdentificador usuario,
			List<ItemCarrinho> itens, Instant atualizadoEm) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador não pode ser nulo");
		this.usuario = Objects.requireNonNull(usuario, "O usuário proprietário do carrinho é obrigatório");
		Objects.requireNonNull(itens, "A lista de itens do carrinho não pode ser nula");
		validarUnicidade(itens);
		this.itens = List.copyOf(itens);
		this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "A data de atualização é obrigatória");
	}

	public static Carrinho novo(UsuarioIdentificador usuario, Instant momento) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(momento, "O momento da criação é obrigatório");
		return new Carrinho(Optional.empty(), usuario, List.of(), momento);
	}

	private static void validarUnicidade(List<ItemCarrinho> itens) {
		Set<ProdutoIdentificador> produtos = new HashSet<>();
		for (var item : itens) {
			Objects.requireNonNull(item, "Os itens do carrinho não podem conter elementos nulos");
			Validate.isTrue(produtos.add(item.getProduto()), ITEM_DUPLICADO_MODELO, item.getProduto());
		}
	}

	public Carrinho adicionarProduto(ProdutoIdentificador produto, int quantidade, Instant momento) {
		Objects.requireNonNull(produto, "O produto é obrigatório");
		Validate.isTrue(quantidade >= 1, ItemCarrinho.QUANTIDADE_POSITIVA_MENSAGEM);
		Objects.requireNonNull(momento, "O momento da atualização é obrigatório");

		var atualizados = new ArrayList<>(itens);
		int indice = indiceProduto(produto);
		if (indice >= 0) {
			atualizados.set(indice, atualizados.get(indice).consolidar(quantidade));
		} else {
			atualizados.add(new ItemCarrinho(produto, quantidade));
		}
		return new Carrinho(identificador, usuario, atualizados, momento);
	}

	public Carrinho alterarQuantidade(ProdutoIdentificador produto, int novaQuantidade, Instant momento) {
		Objects.requireNonNull(produto, "O produto é obrigatório");
		Validate.isTrue(novaQuantidade >= 1, ItemCarrinho.QUANTIDADE_POSITIVA_MENSAGEM);
		Objects.requireNonNull(momento, "O momento da atualização é obrigatório");

		int indice = indiceProduto(produto);
		if (indice < 0) {
			throw new AgregadoInexistenteExcecao(ITEM_INEXISTENTE_MODELO.formatted(produto));
		}
		var atualizados = new ArrayList<>(itens);
		atualizados.set(indice, atualizados.get(indice).alterarQuantidade(novaQuantidade));
		return new Carrinho(identificador, usuario, atualizados, momento);
	}

	public Carrinho removerProduto(ProdutoIdentificador produto, Instant momento) {
		Objects.requireNonNull(produto, "O produto é obrigatório");
		Objects.requireNonNull(momento, "O momento da atualização é obrigatório");

		int indice = indiceProduto(produto);
		if (indice < 0) {
			throw new AgregadoInexistenteExcecao(ITEM_INEXISTENTE_MODELO.formatted(produto));
		}
		var atualizados = new ArrayList<>(itens);
		atualizados.remove(indice);
		return new Carrinho(identificador, usuario, atualizados, momento);
	}

	public Carrinho limpar(Instant momento) {
		Objects.requireNonNull(momento, "O momento da limpeza é obrigatório");
		return new Carrinho(identificador, usuario, List.of(), momento);
	}

	public Optional<ItemCarrinho> buscarItem(ProdutoIdentificador produto) {
		Objects.requireNonNull(produto, "O produto é obrigatório");
		return itens.stream().filter(i -> i.getProduto().equals(produto)).findFirst();
	}

	public int quantidadeDoProduto(ProdutoIdentificador produto) {
		return buscarItem(produto).map(ItemCarrinho::getQuantidade).orElse(0);
	}

	private int indiceProduto(ProdutoIdentificador produto) {
		for (int i = 0; i < itens.size(); i++) {
			if (itens.get(i).getProduto().equals(produto)) {
				return i;
			}
		}
		return -1;
	}

	@Override
	public Optional<CarrinhoIdentificador> getIdentificador() {
		return identificador;
	}

	public UsuarioIdentificador getUsuario() {
		return usuario;
	}

	public List<ItemCarrinho> getItens() {
		return itens;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (Carrinho) objeto;
		return identificador.equals(outro.identificador) && usuario.equals(outro.usuario) && itens.equals(outro.itens)
				&& atualizadoEm.equals(outro.atualizadoEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, usuario, itens, atualizadoEm);
	}
}

package com.cesar.tgchub.tcghub.infraestrutura.adm.aviseme;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.IInteresseReposicaoConsulta;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.spi.IWishlistRepositorio;

/**
 * Interessados na volta de um produto segundo a Wishlist (Ricardo Freitas): donos de itens com o alerta de reposição
 * ligado para a carta e a condição do produto na loja, cujo identificador é o SKU do catálogo.
 */
public class InteresseReposicaoWishlistInfra implements IInteresseReposicaoConsulta {
	private final IWishlistRepositorio wishlistRepositorio;
	private final IProdutoLojaRepositorio produtoLojaRepositorio;

	public InteresseReposicaoWishlistInfra(IWishlistRepositorio wishlistRepositorio,
			IProdutoLojaRepositorio produtoLojaRepositorio) {
		this.wishlistRepositorio = Objects.requireNonNull(wishlistRepositorio);
		this.produtoLojaRepositorio = Objects.requireNonNull(produtoLojaRepositorio);
	}

	@Override
	public List<UsuarioIdentificador> interessados(Sku sku) {
		var identificador = new ProdutoIdentificador(Objects.requireNonNull(sku).toString());
		if (!produtoLojaRepositorio.existePorIdentificador(identificador)) {
			return List.of();
		}
		var produto = produtoLojaRepositorio.buscarPorIdentificador(identificador);
		if (produto.getCarta().isEmpty() || produto.getCondicao().isEmpty()) {
			return List.of();
		}
		var carta = produto.getCarta().get();
		var condicao = produto.getCondicao().get();
		return wishlistRepositorio.listarTodas().stream()
				.flatMap(wishlist -> wishlist.getItens().stream()
						.filter(item -> item.isAlertaEstoqueAtivo() && item.mesmaChave(carta, condicao))
						.map(item -> new Interesse(wishlist.getUsuario(), item.getCriadoEm())))
				.sorted(Comparator.comparing(Interesse::desde))
				.map(Interesse::cliente)
				.distinct()
				.toList();
	}

	private record Interesse(UsuarioIdentificador cliente, Instant desde) {
	}

}

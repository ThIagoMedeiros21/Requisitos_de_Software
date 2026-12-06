package com.cesar.tgchub.tcghub.ui.backend.seguranca;

import java.util.Objects;

import com.cesar.tgchub.tcghub.dominio.adm.abertura.AberturaAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.AviseMeAdmAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.AviseMeAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.DashboardAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.PedidoAdmAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.adm.produto.ProdutoAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.comunidade.aberturapreferida.AberturaPreferidaAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.comunidade.amizade.AmizadeAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.comunidade.avaliacaoproduto.AvaliacaoProdutoAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoalAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.comunidade.deckfavorito.DeckFavoritoAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.PerfilComunitarioAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.CarrinhoAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLojaAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoClienteAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProdutoAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PreferenciasUsuarioAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.RecomendacaoAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.WishlistAutorizacoes;

import dev.sauloaraujo.d5.framework.ui.seguranca.AutenticacaoRecursoAbstrato;

public class AutenticacaoRecurso extends AutenticacaoRecursoAbstrato {
	private final PerfilComunitarioAutorizacoes perfilComunitario;
	private final AmizadeAutorizacoes amizade;
	private final DeckFavoritoAutorizacoes deckFavorito;
	private final AberturaAutorizacoes abertura;
	private final AberturaPreferidaAutorizacoes aberturaPreferida;
	private final AvaliacaoProdutoAutorizacoes avaliacaoProduto;
	private final ColecaoPessoalAutorizacoes colecaoPessoal;
	private final ProdutoLojaAutorizacoes produtoLoja;
	private final DisponibilidadeProdutoAutorizacoes disponibilidadeProduto;
	private final CarrinhoAutorizacoes carrinho;
	private final EnderecoClienteAutorizacoes enderecoCliente;
	private final PedidoAutorizacoes pedido;
	private final PreferenciasUsuarioAutorizacoes preferenciasUsuario;
	private final RecomendacaoAutorizacoes recomendacao;
	private final WishlistAutorizacoes wishlist;
	private final ProdutoAutorizacoes catalogoAdm;
	private final PedidoAdmAutorizacoes pedidoAdm;
	private final DashboardAutorizacoes dashboardAdm;
	private final AviseMeAutorizacoes aviseMe;
	private final AviseMeAdmAutorizacoes aviseMeAdm;

	public AutenticacaoRecurso(String usuario, PerfilComunitarioAutorizacoes perfilComunitario,
			AmizadeAutorizacoes amizade, DeckFavoritoAutorizacoes deckFavorito, AberturaAutorizacoes abertura,
			AberturaPreferidaAutorizacoes aberturaPreferida, AvaliacaoProdutoAutorizacoes avaliacaoProduto,
			ColecaoPessoalAutorizacoes colecaoPessoal, ProdutoLojaAutorizacoes produtoLoja,
			DisponibilidadeProdutoAutorizacoes disponibilidadeProduto, CarrinhoAutorizacoes carrinho,
			EnderecoClienteAutorizacoes enderecoCliente, PedidoAutorizacoes pedido,
			PreferenciasUsuarioAutorizacoes preferenciasUsuario, RecomendacaoAutorizacoes recomendacao,
			WishlistAutorizacoes wishlist, ProdutoAutorizacoes catalogoAdm, PedidoAdmAutorizacoes pedidoAdm,
			DashboardAutorizacoes dashboardAdm, AviseMeAutorizacoes aviseMe, AviseMeAdmAutorizacoes aviseMeAdm) {
		super(usuario);
		this.perfilComunitario = Objects.requireNonNull(perfilComunitario);
		this.amizade = Objects.requireNonNull(amizade);
		this.deckFavorito = Objects.requireNonNull(deckFavorito);
		this.abertura = Objects.requireNonNull(abertura);
		this.aberturaPreferida = Objects.requireNonNull(aberturaPreferida);
		this.avaliacaoProduto = Objects.requireNonNull(avaliacaoProduto);
		this.colecaoPessoal = Objects.requireNonNull(colecaoPessoal);
		this.produtoLoja = Objects.requireNonNull(produtoLoja);
		this.disponibilidadeProduto = Objects.requireNonNull(disponibilidadeProduto);
		this.carrinho = Objects.requireNonNull(carrinho);
		this.enderecoCliente = Objects.requireNonNull(enderecoCliente);
		this.pedido = Objects.requireNonNull(pedido);
		this.preferenciasUsuario = Objects.requireNonNull(preferenciasUsuario);
		this.recomendacao = Objects.requireNonNull(recomendacao);
		this.wishlist = Objects.requireNonNull(wishlist);
		this.catalogoAdm = Objects.requireNonNull(catalogoAdm);
		this.pedidoAdm = Objects.requireNonNull(pedidoAdm);
		this.dashboardAdm = Objects.requireNonNull(dashboardAdm);
		this.aviseMe = Objects.requireNonNull(aviseMe);
		this.aviseMeAdm = Objects.requireNonNull(aviseMeAdm);
	}

	public PerfilComunitarioAutorizacoes getPerfilComunitario() {
		return perfilComunitario;
	}

	public AmizadeAutorizacoes getAmizade() {
		return amizade;
	}

	public DeckFavoritoAutorizacoes getDeckFavorito() {
		return deckFavorito;
	}

	public AberturaAutorizacoes getAbertura() {
		return abertura;
	}

	public AberturaPreferidaAutorizacoes getAberturaPreferida() {
		return aberturaPreferida;
	}

	public AvaliacaoProdutoAutorizacoes getAvaliacaoProduto() {
		return avaliacaoProduto;
	}

	public ColecaoPessoalAutorizacoes getColecaoPessoal() {
		return colecaoPessoal;
	}

	public ProdutoLojaAutorizacoes getProdutoLoja() {
		return produtoLoja;
	}

	public DisponibilidadeProdutoAutorizacoes getDisponibilidadeProduto() {
		return disponibilidadeProduto;
	}

	public CarrinhoAutorizacoes getCarrinho() {
		return carrinho;
	}

	public EnderecoClienteAutorizacoes getEnderecoCliente() {
		return enderecoCliente;
	}

	public PedidoAutorizacoes getPedido() {
		return pedido;
	}

	public PreferenciasUsuarioAutorizacoes getPreferenciasUsuario() {
		return preferenciasUsuario;
	}

	public RecomendacaoAutorizacoes getRecomendacao() {
		return recomendacao;
	}

	public WishlistAutorizacoes getWishlist() {
		return wishlist;
	}

	/** Gestão do Catálogo (T1): flags incluir, buscar, alterar, excluir, esgotar e repor. */
	public ProdutoAutorizacoes getCatalogoAdm() {
		return catalogoAdm;
	}

	/** Gestão de pedidos (T2): flags buscar, alterar, despachar, entregar e encerrar. */
	public PedidoAdmAutorizacoes getPedidoAdm() {
		return pedidoAdm;
	}

	public DashboardAutorizacoes getDashboardAdm() {
		return dashboardAdm;
	}

	/** Avise-me (T4), cliente: flag inscrever. */
	public AviseMeAutorizacoes getAviseMe() {
		return aviseMe;
	}

	/** Avise-me (T4), administrador: flag buscar. */
	public AviseMeAdmAutorizacoes getAviseMeAdm() {
		return aviseMeAdm;
	}
}

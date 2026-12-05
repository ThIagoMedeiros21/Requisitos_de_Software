package com.cesar.tgchub.tcghub.ui.backend.loja.wishlist;

import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cesar.tgchub.tcghub.aplicacao.loja.wishlist.WishlistAplicacaoServico;
import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICatalogoCartaConsulta;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.spi.IPerfilComunitarioRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.MetodoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.ItemWishlistIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.PresenteServico;
import com.cesar.tgchub.tcghub.ui.backend.loja.compra.PedidoCompraControlador;
import com.cesar.tgchub.tcghub.ui.backend.loja.compra.PedidoCompraControlador.PedidoDetalheRecurso;
import com.cesar.tgchub.tcghub.ui.backend.loja.wishlist.WishlistRecursos.CheckoutPresenteRequisicao;
import com.cesar.tgchub.tcghub.ui.backend.loja.wishlist.WishlistRecursos.ResumoCheckoutPresenteRecurso;
import com.cesar.tgchub.tcghub.ui.backend.loja.wishlist.WishlistRecursos.WishlistPublicaRecurso;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "loja/wishlist/publica")
public class WishlistPublicaControlador {
	private static final String DESTINO_MASCARADO = "Endereço protegido do destinatário";

	private final ISegurancaServico segurancaServico;
	private final WishlistAplicacaoServico wishlistAplicacaoServico;
	private final PresenteServico presenteServico;
	private final IPerfilComunitarioRepositorio perfilRepositorio;
	private final ICatalogoCartaConsulta catalogoCartaConsulta;
	private final PedidoCompraControlador pedidoCompraControlador;

	public WishlistPublicaControlador(ISegurancaServico segurancaServico,
			WishlistAplicacaoServico wishlistAplicacaoServico, PresenteServico presenteServico,
			IPerfilComunitarioRepositorio perfilRepositorio, ICatalogoCartaConsulta catalogoCartaConsulta,
			PedidoCompraControlador pedidoCompraControlador) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.wishlistAplicacaoServico = Objects.requireNonNull(wishlistAplicacaoServico);
		this.presenteServico = Objects.requireNonNull(presenteServico);
		this.perfilRepositorio = Objects.requireNonNull(perfilRepositorio);
		this.catalogoCartaConsulta = Objects.requireNonNull(catalogoCartaConsulta);
		this.pedidoCompraControlador = Objects.requireNonNull(pedidoCompraControlador);
	}

	@GetMapping("{token}")
	public WishlistPublicaRecurso consultarPublica(@PathVariable String token) {
		Objects.requireNonNull(token);
		var visao = wishlistAplicacaoServico.consultarVisaoPublica(token.trim());
		var ownerId = new UsuarioIdentificador(visao.getUsuario());
		var apelido = perfilRepositorio.existePorUsuario(ownerId)
				? perfilRepositorio.buscarPorUsuario(ownerId).getApelido().toString()
				: ownerId.toString();
		return WishlistRecursos.paraPublicaRecurso(visao, apelido, catalogoCartaConsulta);
	}

	@PostMapping("{token}/presentes/resumo")
	public ResumoCheckoutPresenteRecurso calcularResumo(@PathVariable String token,
			@RequestBody CheckoutPresenteRequisicao requisicao) {
		Objects.requireNonNull(token);
		Objects.requireNonNull(requisicao);
		var comprador = usuarioAutenticado();
		var itemId = new ItemWishlistIdentificador(exigirTexto(requisicao.itemWishlistId(), "O itemWishlistId é obrigatório"));
		var produtoId = new ProdutoIdentificador(exigirTexto(requisicao.produtoId(), "O produtoId é obrigatório"));
		var modalidade = ModalidadeFrete.deTexto(Objects.requireNonNullElse(requisicao.modalidadeFrete(), ""));
		var metodo = MetodoPagamento.deTexto(Objects.requireNonNullElse(requisicao.metodoPagamento(), ""));

		var resumo = presenteServico.calcularResumoPresente(token.trim(), itemId, comprador, produtoId,
				requisicao.quantidade(), modalidade, metodo);
		return new ResumoCheckoutPresenteRecurso(resumo.getSubtotalProdutos(), resumo.getValorFrete(),
				resumo.getValorDesconto(), resumo.getValorTotal(), resumo.getPrazoEntregaDias(),
				resumo.getMetodoPagamento().name(), resumo.getModalidadeFrete().name(), DESTINO_MASCARADO);
	}

	@PostMapping("{token}/presentes")
	public PedidoDetalheRecurso comprarPresente(@PathVariable String token,
			@RequestBody CheckoutPresenteRequisicao requisicao) {
		Objects.requireNonNull(token);
		Objects.requireNonNull(requisicao);
		var comprador = usuarioAutenticado();
		var ehAdmin = segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		var itemId = new ItemWishlistIdentificador(exigirTexto(requisicao.itemWishlistId(), "O itemWishlistId é obrigatório"));
		var produtoId = new ProdutoIdentificador(exigirTexto(requisicao.produtoId(), "O produtoId é obrigatório"));
		var modalidade = ModalidadeFrete.deTexto(Objects.requireNonNullElse(requisicao.modalidadeFrete(), ""));
		var metodo = MetodoPagamento.deTexto(Objects.requireNonNullElse(requisicao.metodoPagamento(), ""));

		var pedido = presenteServico.comprarPresente(token.trim(), itemId, comprador, produtoId,
				requisicao.quantidade(), modalidade, metodo);
		return pedidoCompraControlador.paraDetalheRecurso(pedido, comprador, ehAdmin);
	}

	private static String exigirTexto(@org.jspecify.annotations.Nullable String valor, String mensagem) {
		var limpo = Objects.requireNonNullElse(valor, "").trim();
		Validate.notBlank(limpo, mensagem);
		return limpo;
	}

	private UsuarioIdentificador usuarioAutenticado() {
		return new UsuarioIdentificador(segurancaServico.getUsuario());
	}
}

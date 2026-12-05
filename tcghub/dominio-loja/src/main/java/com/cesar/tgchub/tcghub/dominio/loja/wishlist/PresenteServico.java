package com.cesar.tgchub.tcghub.dominio.loja.wishlist;

import java.time.Clock;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.CompraServico;
import com.cesar.tgchub.tcghub.dominio.loja.compra.MetodoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ResumoCheckout;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoCliente;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.spi.IEnderecoClienteRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.frete.FreteServico;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.spi.IWishlistRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public class PresenteServico {
	private final ISegurancaServico segurancaServico;
	private final IWishlistRepositorio wishlistRepositorio;
	private final IProdutoLojaRepositorio produtoRepositorio;
	private final IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio;
	private final IEnderecoClienteRepositorio enderecoRepositorio;
	private final FreteServico freteServico;
	private final CompraServico compraServico;
	private final Clock relogio;

	public PresenteServico(ISegurancaServico segurancaServico, IWishlistRepositorio wishlistRepositorio,
			IProdutoLojaRepositorio produtoRepositorio, IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio,
			IEnderecoClienteRepositorio enderecoRepositorio, FreteServico freteServico, CompraServico compraServico,
			Clock relogio) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico, "O serviço de segurança é obrigatório");
		this.wishlistRepositorio = Objects.requireNonNull(wishlistRepositorio,
				"O repositório de wishlist é obrigatório");
		this.produtoRepositorio = Objects.requireNonNull(produtoRepositorio, "O repositório de produtos é obrigatório");
		this.disponibilidadeRepositorio = Objects.requireNonNull(disponibilidadeRepositorio,
				"O repositório de disponibilidade é obrigatório");
		this.enderecoRepositorio = Objects.requireNonNull(enderecoRepositorio,
				"O repositório de endereços é obrigatório");
		this.freteServico = Objects.requireNonNull(freteServico, "O serviço de frete é obrigatório");
		this.compraServico = Objects.requireNonNull(compraServico, "O serviço de compra é obrigatório");
		this.relogio = Objects.requireNonNull(relogio, "O relógio é obrigatório");
	}

	public ResumoCheckout calcularResumoPresente(String tokenPublico, ItemWishlistIdentificador itemId,
			UsuarioIdentificador comprador, ProdutoIdentificador produtoId, int quantidade,
			ModalidadeFrete modalidadeFrete, MetodoPagamento metodoPagamento) {
		var contexto = validarContextoPresente(tokenPublico, itemId, comprador, produtoId, quantidade, modalidadeFrete,
				metodoPagamento);
		var produto = contexto.produto();
		long pesoTotal = (long) produto.getPesoGramas() * quantidade;
		Validate.isTrue(pesoTotal <= Integer.MAX_VALUE, FreteServico.SEM_TARIFA_DISPONIVEL_MENSAGEM);
		var tarifa = freteServico.calcular(contexto.endereco().getCep(), (int) pesoTotal, modalidadeFrete);
		var subtotal = produto.getPrecoAtual().multiply(java.math.BigDecimal.valueOf(quantidade))
				.setScale(2, java.math.RoundingMode.HALF_UP);
		var desconto = Pedido.calcularDesconto(metodoPagamento, subtotal);
		var total = Pedido.calcularTotal(subtotal, tarifa.getValor(), desconto);
		return new ResumoCheckout(subtotal, tarifa.getValor(), desconto, total, tarifa.getPrazoDias(), metodoPagamento,
				modalidadeFrete);
	}

	public Pedido comprarPresente(String tokenPublico, ItemWishlistIdentificador itemId, UsuarioIdentificador comprador,
			ProdutoIdentificador produtoId, int quantidade, ModalidadeFrete modalidadeFrete,
			MetodoPagamento metodoPagamento) {
		var contexto = validarContextoPresente(tokenPublico, itemId, comprador, produtoId, quantidade, modalidadeFrete,
				metodoPagamento);
		var wishlist = contexto.wishlist();
		var pedido = compraServico.criarPedidoPresente(comprador, wishlist.getUsuario(), produtoId, quantidade,
				contexto.endereco().paraSnapshotEntrega(), modalidadeFrete, metodoPagamento);
		var pedidoId = pedido.getIdentificador().orElseThrow();
		var agora = relogio.instant();
		var reserva = new ReservaPresente(pedidoId, produtoId, quantidade, StatusReservaPresente.RESERVADA, agora,
				agora);
		var tokenLimpo = tokenPublico.trim();
		var wishlistAtual = wishlist.getIdentificador()
				.map(wishlistRepositorio::buscarPorIdentificador)
				.orElseGet(() -> wishlistRepositorio.buscarPorToken(tokenLimpo));
		var wishlistAtualizada = wishlistAtual.registrarReservaPresente(itemId, reserva, agora);
		wishlistRepositorio.alterar(wishlistAtualizada);
		return pedido;
	}

	private ContextoPresente validarContextoPresente(String tokenPublico, ItemWishlistIdentificador itemId,
			UsuarioIdentificador comprador, ProdutoIdentificador produtoId, int quantidade,
			ModalidadeFrete modalidadeFrete, MetodoPagamento metodoPagamento) {
		Objects.requireNonNull(tokenPublico, "O token público é obrigatório");
		Objects.requireNonNull(itemId, "O identificador do item é obrigatório");
		Objects.requireNonNull(comprador, "O identificador do comprador é obrigatório");
		Objects.requireNonNull(produtoId, "O identificador do produto é obrigatório");
		Objects.requireNonNull(modalidadeFrete, "A modalidade de frete é obrigatória");
		Objects.requireNonNull(metodoPagamento, "O método de pagamento é obrigatório");
		exigirCompradorAutenticado(comprador);

		var tokenLimpo = tokenPublico.trim();
		Validate.notBlank(tokenLimpo, "O token público é obrigatório");
		if (!wishlistRepositorio.existePorToken(tokenLimpo)) {
			throw new AgregadoInexistenteExcecao("Wishlist pública não encontrada ou compartilhamento revogado");
		}
		var wishlist = wishlistRepositorio.buscarPorToken(tokenLimpo);
		if (!wishlist.isPublica()) {
			throw new AgregadoInexistenteExcecao("Wishlist pública não encontrada ou compartilhamento revogado");
		}
		Validate.isTrue(!comprador.equals(wishlist.getUsuario()),
				"Não é permitido comprar presente para a própria wishlist");

		var item = wishlist.obterItem(itemId);
		Validate.isTrue(quantidade >= 1, "A quantidade do presente deve ser um inteiro positivo");
		Validate.isTrue(quantidade <= item.quantidadeRestante(),
				"Não há quantidade restante suficiente para presentear: resta(m) %d unidade(s)",
				item.quantidadeRestante());

		var enderecos = enderecoRepositorio.listarPorUsuario(wishlist.getUsuario());
		Validate.isTrue(!enderecos.isEmpty(), "O destinatário não possui endereço de entrega válido cadastrado");
		var enderecoSelecionado = enderecos.stream().filter(EnderecoCliente::isPrincipal).findFirst()
				.orElse(enderecos.get(0));

		var produto = produtoRepositorio.buscarPorIdentificador(produtoId);
		Validate.isTrue(produto.isAtivo(), "O produto selecionado não está ativo");
		Validate.isTrue(produto.pertenceCarta() && produto.getCarta().orElseThrow().equals(item.getCarta()),
				"O produto selecionado não corresponde à carta desejada na wishlist");
		Validate.isTrue(item.correspondeCondicao(produto.getCondicao()),
				"O produto selecionado não corresponde à condição desejada na wishlist");

		var disponibilidade = disponibilidadeRepositorio.buscarPorProduto(produtoId);
		Validate.isTrue(disponibilidade.quantidadeDisponivel() >= quantidade,
				"Não há variante ativa compatível com estoque disponível suficiente");

		return new ContextoPresente(wishlist, enderecoSelecionado, produto);
	}

	private void exigirCompradorAutenticado(UsuarioIdentificador comprador) {
		var usuarioAtual = segurancaServico.getUsuario();
		boolean ehAdmin = segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		boolean ehUsuario = segurancaServico.possuiAutorizacao(Autorizacao.USUARIO.name());
		if (!ehAdmin && !ehUsuario) {
			throw new NaoAutorizadoExcecao("Usuário não autorizado a comprar presentes");
		}
		if (!ehAdmin && !usuarioAtual.equals(comprador.toString())) {
			throw new NaoAutorizadoExcecao("Apenas o próprio comprador autenticado pode finalizar o presente");
		}
	}

	private record ContextoPresente(Wishlist wishlist, EnderecoCliente endereco,
			com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja produto) {
	}
}

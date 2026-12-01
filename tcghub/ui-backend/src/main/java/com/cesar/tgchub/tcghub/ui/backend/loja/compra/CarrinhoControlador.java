package com.cesar.tgchub.tcghub.ui.backend.loja.compra;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICatalogoCartaConsulta;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.Carrinho;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.CarrinhoServico;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.CatalogoLojaServico;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProdutoServico;
import com.cesar.tgchub.tcghub.dominio.loja.frete.FreteServico;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "loja/carrinho")
public class CarrinhoControlador {
	private final ISegurancaServico segurancaServico;
	private final CarrinhoServico carrinhoServico;
	private final CatalogoLojaServico catalogoLojaServico;
	private final DisponibilidadeProdutoServico disponibilidadeProdutoServico;
	private final ICatalogoCartaConsulta catalogoCartaConsulta;

	public CarrinhoControlador(ISegurancaServico segurancaServico, CarrinhoServico carrinhoServico,
			CatalogoLojaServico catalogoLojaServico, DisponibilidadeProdutoServico disponibilidadeProdutoServico,
			ICatalogoCartaConsulta catalogoCartaConsulta) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.carrinhoServico = Objects.requireNonNull(carrinhoServico);
		this.catalogoLojaServico = Objects.requireNonNull(catalogoLojaServico);
		this.disponibilidadeProdutoServico = Objects.requireNonNull(disponibilidadeProdutoServico);
		this.catalogoCartaConsulta = Objects.requireNonNull(catalogoCartaConsulta);
	}

	@GetMapping
	public CarrinhoRecurso consultar() {
		var carrinho = carrinhoServico.consultarOuCriar(usuarioAutenticado());
		return paraRecurso(carrinho);
	}

	@PostMapping("itens/incluir")
	public CarrinhoRecurso incluirItem(@RequestBody ItemCarrinhoRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var produtoId = new ProdutoIdentificador(Objects.requireNonNullElse(requisicao.produtoId(), "").trim());
		var atualizado = carrinhoServico.adicionarProduto(usuarioAutenticado(), produtoId, requisicao.quantidade());
		return paraRecurso(atualizado);
	}

	@PostMapping("itens/alterar")
	public CarrinhoRecurso alterarItem(@RequestBody ItemCarrinhoRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var produtoId = new ProdutoIdentificador(Objects.requireNonNullElse(requisicao.produtoId(), "").trim());
		var atualizado = carrinhoServico.alterarQuantidade(usuarioAutenticado(), produtoId, requisicao.quantidade());
		return paraRecurso(atualizado);
	}

	@PostMapping("itens/excluir")
	public CarrinhoRecurso excluirItem(@RequestBody ExcluirItemCarrinhoRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var produtoId = new ProdutoIdentificador(Objects.requireNonNullElse(requisicao.produtoId(), "").trim());
		var atualizado = carrinhoServico.removerProduto(usuarioAutenticado(), produtoId);
		return paraRecurso(atualizado);
	}

	private CarrinhoRecurso paraRecurso(Carrinho carrinho) {
		var itensRecurso = new ArrayList<ItemCarrinhoRecurso>(carrinho.getItens().size());
		long quantidadeTotalItens = 0L;
		long pesoTotalGramas = 0L;
		BigDecimal subtotalProdutos = BigDecimal.ZERO;

		for (var item : carrinho.getItens()) {
			var produto = catalogoLojaServico.buscarProduto(item.getProduto());
			var disp = disponibilidadeProdutoServico.buscarPorProduto(item.getProduto());
			var subtotalItem = produto.getPrecoAtual().multiply(BigDecimal.valueOf(item.getQuantidade()))
					.setScale(2, RoundingMode.HALF_UP);

			long novaQuantidadeTotal = quantidadeTotalItens + item.getQuantidade();
			Validate.isTrue(novaQuantidadeTotal <= Integer.MAX_VALUE,
					"A quantidade total de itens no carrinho excede o limite suportado");
			quantidadeTotalItens = novaQuantidadeTotal;

			long pesoItem = (long) produto.getPesoGramas() * item.getQuantidade();
			Validate.isTrue(pesoItem <= Integer.MAX_VALUE - pesoTotalGramas,
					FreteServico.SEM_TARIFA_DISPONIVEL_MENSAGEM);
			pesoTotalGramas += pesoItem;
			subtotalProdutos = subtotalProdutos.add(subtotalItem);

			var imagem = produto.getCarta()
					.flatMap(catalogoCartaConsulta::buscarCartaPorIdentificador)
					.flatMap(c -> c.getImagem())
					.orElseGet(() -> resolverImagemFallback(item.getProduto().toString()));

			itensRecurso.add(new ItemCarrinhoRecurso(item.getProduto().toString(),
					produto.getCarta().map(Object::toString).orElse(null), produto.getNome(),
					produto.getTipoProduto().name(), produto.getCondicao().orElse(null), produto.getPrecoAtual(),
					item.getQuantidade(), subtotalItem, produto.getPesoGramas(), disp.quantidadeDisponivel(), imagem));
		}

		var carrinhoId = carrinho.getIdentificador().map(Object::toString).orElse("novo");
		return new CarrinhoRecurso(carrinhoId, carrinho.getUsuario().toString(), (int) quantidadeTotalItens,
				(int) pesoTotalGramas, subtotalProdutos.setScale(2, RoundingMode.HALF_UP), itensRecurso);
	}

	private static String resolverImagemFallback(String codigo) {
		if (codigo.contains("ST01")) {
			return "https://optcgapi.com/media/static/Card_Images/ST01-001.jpg";
		}
		return "https://optcgapi.com/media/static/Card_Images/OP01-001.jpg";
	}

	private UsuarioIdentificador usuarioAutenticado() {
		return new UsuarioIdentificador(segurancaServico.getUsuario());
	}

	public record ItemCarrinhoRequisicao(@Nullable String produtoId, int quantidade) {
	}

	public record ExcluirItemCarrinhoRequisicao(@Nullable String produtoId) {
	}

	public record ItemCarrinhoRecurso(String produtoId, @Nullable String cartaId, String nome, String tipoProduto,
			@Nullable String condicao, BigDecimal precoUnitario, int quantidade, BigDecimal subtotalItem,
			int pesoGramas, int quantidadeDisponivel, @Nullable String card_image) {
	}

	public record CarrinhoRecurso(String carrinhoId, String usuario, int quantidadeTotalItens, int pesoTotalGramas,
			BigDecimal subtotalProdutos, List<ItemCarrinhoRecurso> itens) {
	}
}

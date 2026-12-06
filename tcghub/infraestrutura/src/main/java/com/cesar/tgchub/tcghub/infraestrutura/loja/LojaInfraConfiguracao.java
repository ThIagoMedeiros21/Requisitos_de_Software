package com.cesar.tgchub.tcghub.infraestrutura.loja;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cesar.tgchub.tcghub.dominio.adm.aviseme.ConversaoAvisoServico;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.EncerramentoFinanceiroPedidoServico;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.PedidoAdmServico;
import com.cesar.tgchub.tcghub.dominio.adm.produto.MovimentacaoEstoqueServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.avaliacaoproduto.AvaliacaoProdutoServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.CompraVerificadaServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.spi.ICompraVerificadaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.CompraServico;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoEventoObserver;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.spi.IEnderecoClienteRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeEstoqueObserver;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.frete.FreteServico;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.RecomendacaoPerfilObserver;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.RecomendacaoServico;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.ICartaPopularRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IEventoPerfilRecomendacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IPerfilConsumoCartaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IPreferenciasUsuarioRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.PresenteServico;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.WishlistAlertaObserver;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.spi.IWishlistRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.loja.compra.CompraVerificadaPedidoObserver;
import com.cesar.tgchub.tcghub.infraestrutura.loja.compra.EstoqueCatalogoPedidoObserver;
import com.cesar.tgchub.tcghub.infraestrutura.loja.compra.PedidoAdmPedidoObserver;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

@Configuration
public class LojaInfraConfiguracao {
	@Bean
	WishlistAlertaObserver wishlistAlertaObserver(IWishlistRepositorio wishlistRepositorio,
			IProdutoLojaRepositorio produtoLojaRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeProdutoRepositorio, Clock relogioLoja) {
		return new WishlistAlertaObserver(wishlistRepositorio, produtoLojaRepositorio,
				disponibilidadeProdutoRepositorio, relogioLoja);
	}

	@Bean
	DisponibilidadeEstoqueObserver disponibilidadeEstoqueObserver(IPedidoRepositorio pedidoRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio,
			WishlistAlertaObserver wishlistAlertaObserver) {
		return new DisponibilidadeEstoqueObserver(pedidoRepositorio, disponibilidadeRepositorio,
				List.of(wishlistAlertaObserver));
	}

	@Bean
	CompraVerificadaPedidoObserver compraVerificadaPedidoObserver(IPedidoRepositorio pedidoRepositorio,
			IProdutoLojaRepositorio produtoLojaRepositorio, CompraVerificadaServico compraVerificadaServico,
			AvaliacaoProdutoServico avaliacaoProdutoServico,
			ICompraVerificadaRepositorio compraVerificadaRepositorio) {
		return new CompraVerificadaPedidoObserver(pedidoRepositorio, produtoLojaRepositorio, compraVerificadaServico,
				avaliacaoProdutoServico, compraVerificadaRepositorio);
	}

	@Bean
	RecomendacaoPerfilObserver recomendacaoPerfilObserver(IPedidoRepositorio pedidoRepositorio,
			IProdutoLojaRepositorio produtoLojaRepositorio,
			IPerfilConsumoCartaRepositorio perfilConsumoCartaRepositorio,
			IEventoPerfilRecomendacaoRepositorio eventoPerfilRecomendacaoRepositorio) {
		return new RecomendacaoPerfilObserver(pedidoRepositorio, produtoLojaRepositorio,
				perfilConsumoCartaRepositorio, eventoPerfilRecomendacaoRepositorio);
	}

	@Bean
	RecomendacaoServico recomendacaoServico(ISegurancaServico segurancaServico,
			IProdutoLojaRepositorio produtoLojaRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeProdutoRepositorio,
			IPreferenciasUsuarioRepositorio preferenciasUsuarioRepositorio,
			IPerfilConsumoCartaRepositorio perfilConsumoCartaRepositorio,
			ICartaPopularRepositorio cartaPopularRepositorio) {
		return new RecomendacaoServico(segurancaServico, produtoLojaRepositorio, disponibilidadeProdutoRepositorio,
				preferenciasUsuarioRepositorio, perfilConsumoCartaRepositorio, cartaPopularRepositorio);
	}

	@Bean
	PresenteServico presenteServico(ISegurancaServico segurancaServico, IWishlistRepositorio wishlistRepositorio,
			IProdutoLojaRepositorio produtoLojaRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeProdutoRepositorio,
			IEnderecoClienteRepositorio enderecoClienteRepositorio, FreteServico freteServico,
			CompraServico compraServico, Clock relogioLoja) {
		return new PresenteServico(segurancaServico, wishlistRepositorio, produtoLojaRepositorio,
				disponibilidadeProdutoRepositorio, enderecoClienteRepositorio, freteServico, compraServico,
				relogioLoja);
	}

	@Bean
	EstoqueCatalogoPedidoObserver estoqueCatalogoPedidoObserver(IPedidoRepositorio pedidoRepositorio,
			MovimentacaoEstoqueServico movimentacaoEstoqueServico) {
		return new EstoqueCatalogoPedidoObserver(pedidoRepositorio, movimentacaoEstoqueServico);
	}

	/** Ponte da Gestão de pedidos (T2, Thiago): espelha o pedido da loja no ambiente administrativo e avisa a conversão do Avise-me (T4). */
	@Bean
	PedidoAdmPedidoObserver pedidoAdmPedidoObserver(IPedidoRepositorio pedidoRepositorio,
			PedidoAdmServico pedidoAdmServico, EncerramentoFinanceiroPedidoServico encerramentoServico,
			ConversaoAvisoServico conversaoAvisoServico) {
		return new PedidoAdmPedidoObserver(pedidoRepositorio, pedidoAdmServico, encerramentoServico,
				Optional.of(conversaoAvisoServico));
	}

	/**
	 * As pontes do adm (T1 e T2) ficam por último: dependem da reserva já
	 * efetivada. A do catálogo vem antes da de pedidos para que a venda já tenha
	 * baixado o estoque quando o pedido administrativo for atualizado.
	 */
	@Bean
	PedidoEventoObserver pedidoEventoObserver(DisponibilidadeEstoqueObserver disponibilidadeEstoqueObserver,
			CompraVerificadaPedidoObserver compraVerificadaPedidoObserver,
			RecomendacaoPerfilObserver recomendacaoPerfilObserver, WishlistAlertaObserver wishlistAlertaObserver,
			EstoqueCatalogoPedidoObserver estoqueCatalogoPedidoObserver,
			PedidoAdmPedidoObserver pedidoAdmPedidoObserver) {
		return new PedidoEventoObserver(List.of(disponibilidadeEstoqueObserver, compraVerificadaPedidoObserver,
				recomendacaoPerfilObserver, wishlistAlertaObserver, estoqueCatalogoPedidoObserver,
				pedidoAdmPedidoObserver));
	}
}

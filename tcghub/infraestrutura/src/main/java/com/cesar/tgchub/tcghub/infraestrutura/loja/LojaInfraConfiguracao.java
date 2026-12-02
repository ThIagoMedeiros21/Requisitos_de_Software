package com.cesar.tgchub.tcghub.infraestrutura.loja;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cesar.tgchub.tcghub.dominio.adm.produto.MovimentacaoEstoqueServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.avaliacaoproduto.AvaliacaoProdutoServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.CompraVerificadaServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.spi.ICompraVerificadaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoEventoObserver;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeEstoqueObserver;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.RecomendacaoPerfilObserver;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.RecomendacaoServico;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.ICartaPopularRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IEventoPerfilRecomendacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IPerfilConsumoCartaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IPreferenciasUsuarioRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.loja.compra.CompraVerificadaPedidoObserver;
import com.cesar.tgchub.tcghub.infraestrutura.loja.compra.EstoqueCatalogoPedidoObserver;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

@Configuration
public class LojaInfraConfiguracao {
	@Bean
	DisponibilidadeEstoqueObserver disponibilidadeEstoqueObserver(IPedidoRepositorio pedidoRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio) {
		return new DisponibilidadeEstoqueObserver(pedidoRepositorio, disponibilidadeRepositorio);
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
	EstoqueCatalogoPedidoObserver estoqueCatalogoPedidoObserver(IPedidoRepositorio pedidoRepositorio,
			MovimentacaoEstoqueServico movimentacaoEstoqueServico) {
		return new EstoqueCatalogoPedidoObserver(pedidoRepositorio, movimentacaoEstoqueServico);
	}

	/** A ponte do catálogo administrativo (T1) fica por último: depende da reserva já efetivada. */
	@Bean
	PedidoEventoObserver pedidoEventoObserver(DisponibilidadeEstoqueObserver disponibilidadeEstoqueObserver,
			CompraVerificadaPedidoObserver compraVerificadaPedidoObserver,
			RecomendacaoPerfilObserver recomendacaoPerfilObserver,
			EstoqueCatalogoPedidoObserver estoqueCatalogoPedidoObserver) {
		return new PedidoEventoObserver(List.of(disponibilidadeEstoqueObserver, compraVerificadaPedidoObserver,
				recomendacaoPerfilObserver, estoqueCatalogoPedidoObserver));
	}
}

package com.cesar.tgchub.tcghub.infraestrutura.loja;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cesar.tgchub.tcghub.dominio.comunidade.avaliacaoproduto.AvaliacaoProdutoServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.CompraVerificadaServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.spi.ICompraVerificadaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoEventoObserver;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeEstoqueObserver;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.infraestrutura.loja.compra.CompraVerificadaPedidoObserver;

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
	PedidoEventoObserver pedidoEventoObserver(DisponibilidadeEstoqueObserver disponibilidadeEstoqueObserver,
			CompraVerificadaPedidoObserver compraVerificadaPedidoObserver) {
		return new PedidoEventoObserver(List.of(disponibilidadeEstoqueObserver, compraVerificadaPedidoObserver));
	}
}

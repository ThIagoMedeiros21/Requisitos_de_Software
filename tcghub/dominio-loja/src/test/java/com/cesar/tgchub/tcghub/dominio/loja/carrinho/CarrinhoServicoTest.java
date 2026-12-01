package com.cesar.tgchub.tcghub.dominio.loja.carrinho;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.spi.ICarrinhoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.TipoProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProduto;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

class CarrinhoServicoTest {

	@Test
	void adicionarProdutoComOverflowDeInteiroLancaIllegalArgumentException() {
		var seguranca = mock(ISegurancaServico.class);
		var carrinhoRepo = mock(ICarrinhoRepositorio.class);
		var produtoRepo = mock(IProdutoLojaRepositorio.class);
		var disponibilidadeRepo = mock(IDisponibilidadeProdutoRepositorio.class);

		var usuario = new UsuarioIdentificador("ricardo");
		var produtoId = new ProdutoIdentificador("PRD-OP01-003-NM");
		var carrinhoId = new CarrinhoIdentificador("CAR-1");
		var existente = new Carrinho(Optional.of(carrinhoId), usuario, List.of(new ItemCarrinho(produtoId, 2)),
				Instant.parse("2026-11-30T10:00:00Z"));
		var produto = new ProdutoLoja(Optional.of(produtoId), Optional.of(new CartaIdentificador("OP01-003")),
				Optional.of(new ColecaoIdentificador("OP-01")), "Monkey.D.Luffy (Near Mint)",
				TipoProdutoLoja.CARTA_AVULSA, Optional.of("Near Mint"), Optional.of("Vermelho"), Optional.of("L"),
				Optional.of("Leader"), new BigDecimal("45.00"), 10, true);
		var disponibilidade = new DisponibilidadeProduto(Optional.of(new DisponibilidadeProdutoIdentificador("EST-1")),
				produtoId, 5, List.of());

		when(seguranca.getUsuario()).thenReturn("ricardo");
		when(seguranca.possuiAutorizacao(Autorizacao.USUARIO.name())).thenReturn(true);
		when(produtoRepo.buscarPorIdentificador(produtoId)).thenReturn(produto);
		when(disponibilidadeRepo.buscarPorProduto(produtoId)).thenReturn(disponibilidade);
		when(carrinhoRepo.existePorUsuario(usuario)).thenReturn(true);
		when(carrinhoRepo.buscarPorUsuario(usuario)).thenReturn(existente);
		when(carrinhoRepo.existePorIdentificador(carrinhoId)).thenReturn(true);
		when(carrinhoRepo.buscarPorIdentificador(carrinhoId)).thenReturn(existente);

		var servico = new CarrinhoServico(seguranca, carrinhoRepo, produtoRepo, disponibilidadeRepo);

		var excecao = assertThrows(IllegalArgumentException.class,
				() -> servico.adicionarProduto(usuario, produtoId, Integer.MAX_VALUE));
		assertEquals(DisponibilidadeProduto.ESTOQUE_INSUFICIENTE_MENSAGEM, excecao.getMessage());
		verify(carrinhoRepo, never()).alterar(org.mockito.ArgumentMatchers.any());
	}
}

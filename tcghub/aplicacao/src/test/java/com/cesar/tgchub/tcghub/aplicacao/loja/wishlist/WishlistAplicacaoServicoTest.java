package com.cesar.tgchub.tcghub.aplicacao.loja.wishlist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.cesar.tgchub.tcghub.aplicacao.loja.wishlist.spi.IWishlistAplicacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CondicaoCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.IdiomaCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ItemColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.IColecaoPessoalRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.TipoProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoCliente;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoClienteIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.spi.IEnderecoClienteRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProduto;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.ItemWishlist;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.ItemWishlistIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.NotificacaoWishlist;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.NotificacaoWishlistIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.TipoNotificacaoWishlist;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.Wishlist;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.WishlistIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.WishlistServico;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.spi.IWishlistRepositorio;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

class WishlistAplicacaoServicoTest {
	private static final Instant AGORA = Instant.parse("2026-12-02T14:00:00Z");

	private IWishlistRepositorio wishlistRepositorio;
	private IProdutoLojaRepositorio produtoRepositorio;
	private IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio;
	private IEnderecoClienteRepositorio enderecoRepositorio;
	private IColecaoPessoalRepositorio colecaoRepositorio;
	private ISegurancaServico segurancaServico;
	private WishlistAplicacaoServico aplicacaoServico;

	@BeforeEach
	void configurar() {
		wishlistRepositorio = mock(IWishlistRepositorio.class);
		produtoRepositorio = mock(IProdutoLojaRepositorio.class);
		disponibilidadeRepositorio = mock(IDisponibilidadeProdutoRepositorio.class);
		enderecoRepositorio = mock(IEnderecoClienteRepositorio.class);
		colecaoRepositorio = mock(IColecaoPessoalRepositorio.class);
		segurancaServico = mock(ISegurancaServico.class);
		when(segurancaServico.getUsuario()).thenReturn("ricardo");
		when(segurancaServico.possuiAutorizacao(Autorizacao.USUARIO.name())).thenReturn(true);

		var wishlistServico = new WishlistServico(segurancaServico, wishlistRepositorio, produtoRepositorio,
				disponibilidadeRepositorio, colecaoRepositorio, Clock.fixed(AGORA, ZoneOffset.UTC));
		aplicacaoServico = new WishlistAplicacaoServico(mock(IWishlistAplicacaoRepositorio.class), wishlistServico,
				produtoRepositorio, disponibilidadeRepositorio, enderecoRepositorio, colecaoRepositorio,
				segurancaServico);
	}

	@Test
	void consultarVisaoProprietarioEPublicaEnriquecemSemVazarDadosPrivados() {
		var ricardo = new UsuarioIdentificador("ricardo");
		var nami = new CartaIdentificador("OP01-016");
		var prodId = new ProdutoIdentificador("PRD-OP01-016-NM");
		var item = new ItemWishlist(new ItemWishlistIdentificador("IWL-1"), nami, "Near Mint", 2,
				Optional.of(new BigDecimal("25.00")), true, true, true, true, List.of(),
				List.of(new NotificacaoWishlist(new NotificacaoWishlistIdentificador("NWL-1"),
						TipoNotificacaoWishlist.PRECO, "Caiu para 18.50", AGORA, Optional.empty())),
				AGORA, AGORA);
		var wishlist = new Wishlist(Optional.of(new WishlistIdentificador("WIS-1")), ricardo, true,
				Optional.of("tok-ricardo"), List.of(item), AGORA, AGORA);

		when(wishlistRepositorio.existePorUsuario(ricardo)).thenReturn(true);
		when(wishlistRepositorio.buscarPorUsuario(ricardo)).thenReturn(wishlist);
		when(wishlistRepositorio.existePorToken("tok-ricardo")).thenReturn(true);
		when(wishlistRepositorio.buscarPorToken("tok-ricardo")).thenReturn(wishlist);

		when(produtoRepositorio.listarPorCarta(nami)).thenReturn(List.of(new ProdutoLoja(Optional.of(prodId),
				Optional.of(nami), Optional.of(new ColecaoIdentificador("OP-01")), "Nami (Near Mint)",
				TipoProdutoLoja.CARTA_AVULSA, Optional.of("Near Mint"), Optional.of("Red"), Optional.of("R"),
				Optional.of("Character"), new BigDecimal("18.50"), 50, true)));
		when(disponibilidadeRepositorio.existePorProduto(prodId)).thenReturn(true);
		when(disponibilidadeRepositorio.buscarPorProduto(prodId))
				.thenReturn(new DisponibilidadeProduto(Optional.of(new DisponibilidadeProdutoIdentificador("EST-1")),
						prodId, 8, List.of()));
		when(enderecoRepositorio.listarPorUsuario(ricardo))
				.thenReturn(List.of(new EnderecoCliente(Optional.of(new EnderecoClienteIdentificador("END-1")), ricardo,
						"Ricardo", "01310-100", "Av. Paulista", "1000", Optional.empty(), "Bela Vista", "São Paulo",
						"SP", true, AGORA, AGORA)));
		when(colecaoRepositorio.existePorUsuario(ricardo)).thenReturn(true);
		when(colecaoRepositorio.buscarPorUsuario(ricardo)).thenReturn(ColecaoPessoal.nova(ricardo, AGORA)
				.adicionarCarta(new ItemColecaoPessoal(nami, IdiomaCarta.PORTUGUES, CondicaoCarta.NEAR_MINT, 2,
						Optional.empty(), AGORA, AGORA)));

		var visaoDono = aplicacaoServico.consultarVisaoProprietario();
		assertTrue(visaoDono.isPossuiEnderecoEntrega());
		assertEquals(1, visaoDono.getTotalAlertasAtivos());
		assertEquals(1, visaoDono.getTotalNotificacoesNaoLidas());
		var itemDono = visaoDono.getItens().get(0);
		assertTrue(itemDono.isDisponivel());
		assertEquals(new BigDecimal("18.50"), itemDono.getMenorPrecoCompativel());
		assertEquals(2, itemDono.getQuantidadePossuidaColecao());
		assertEquals(1, itemDono.getNotificacoes().size());

		var visaoPublica = aplicacaoServico.consultarVisaoPublica("tok-ricardo");
		assertTrue(visaoPublica.isPossuiEnderecoEntrega());
		assertEquals(0, visaoPublica.getTotalAlertasAtivos());
		assertEquals(0, visaoPublica.getTotalNotificacoesNaoLidas());
		var itemPublico = visaoPublica.getItens().get(0);
		assertNull(itemPublico.getPrecoAlvo());
		assertFalse(itemPublico.isAlertaPrecoAtivo());
		assertEquals(0, itemPublico.getQuantidadePossuidaColecao());
		assertNull(itemPublico.getAvisoPosseColecao());
		assertTrue(itemPublico.getNotificacoes().isEmpty());
		assertEquals(1, itemPublico.getVariantesCompativeis().size());
	}
}

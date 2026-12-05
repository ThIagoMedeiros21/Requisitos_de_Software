package com.cesar.tgchub.tcghub.ui.backend.loja;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.CompraVerificada;
import com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.spi.ICompraVerificadaRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.TipoProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.EnderecoEntrega;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ItemPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.MetodoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.TentativaPagamentoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoCliente;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.spi.IEnderecoClienteRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProduto;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.frete.FreteServico;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.RegraTarifaFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.TarifaFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.spi.IRegraTarifaFreteRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.CartaPopular;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.RecomendacaoPerfilObserver;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.ICartaPopularRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.Wishlist;
import com.cesar.tgchub.tcghub.dominio.loja.wishlist.spi.IWishlistRepositorio;

@Configuration
public class LojaConfiguracao {
	@Bean
	Clock relogioLoja() {
		return Clock.systemUTC();
	}

	@Bean
	FreteServico freteServico(IRegraTarifaFreteRepositorio repositorio) {
		return new FreteServico(repositorio);
	}

	@Bean
	ApplicationRunner inicializadorLoja(IProdutoLojaRepositorio produtoRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio,
			IRegraTarifaFreteRepositorio freteRepositorio, IEnderecoClienteRepositorio enderecoRepositorio,
			IPedidoRepositorio pedidoRepositorio, ICompraVerificadaRepositorio compraVerificadaRepositorio,
			ICartaPopularRepositorio cartaPopularRepositorio, RecomendacaoPerfilObserver recomendacaoPerfilObserver,
			IWishlistRepositorio wishlistRepositorio, Clock relogioLoja) {
		return args -> {
			seedingProdutosEEstoque(produtoRepositorio, disponibilidadeRepositorio);
			seedingTarifasFrete(freteRepositorio);
			seedingEnderecos(enderecoRepositorio);
			seedingPedidoExemplo(pedidoRepositorio, compraVerificadaRepositorio, recomendacaoPerfilObserver);
			seedingCartasPopulares(cartaPopularRepositorio);
			seedingWishlistExemplo(wishlistRepositorio, relogioLoja);
		};
	}

	private static void seedingProdutosEEstoque(IProdutoLojaRepositorio produtoRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio) {
		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-OP01-003-NM", "OP01-003", "OP-01",
				"Monkey.D.Luffy (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, "Near Mint", "Vermelho", "L", "Leader",
				"45.00", 10, 5);
		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-OP01-003-PL", "OP01-003", "OP-01",
				"Monkey.D.Luffy (Played)", TipoProdutoLoja.CARTA_AVULSA, "Played", "Vermelho", "L", "Leader", "30.00",
				10, 2);

		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-OP05-119-NM", "OP05-119", "OP-05",
				"Monkey.D.Luffy Manga (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, "Near Mint", "Roxo", "SEC",
				"Character", "490.00", 10, 3);
		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-OP05-119-PL", "OP05-119", "OP-05",
				"Monkey.D.Luffy Manga (Played)", TipoProdutoLoja.CARTA_AVULSA, "Played", "Roxo", "SEC", "Character",
				"390.00", 10, 2);

		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-OP01-001-NM", "OP01-001", "OP-01",
				"Roronoa Zoro (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, "Near Mint", "Vermelho", "L", "Leader",
				"68.90", 10, 4);
		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-OP01-001-PL", "OP01-001", "OP-01",
				"Roronoa Zoro (Played)", TipoProdutoLoja.CARTA_AVULSA, "Played", "Vermelho", "L", "Leader", "49.00",
				10, 2);

		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-OP01-016-NM", "OP01-016", "OP-01",
				"Nami (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, "Near Mint", "Vermelho", "R", "Character", "18.50",
				10, 8);
		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-OP01-025-NM", "OP01-025", "OP-01",
				"Roronoa Zoro (Rush) (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, "Near Mint", "Vermelho", "SR",
				"Character", "54.00", 10, 6);
		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-OP01-047-NM", "OP01-047", "OP-01",
				"Trafalgar Law (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, "Near Mint", "Verde", "SR", "Character",
				"42.00", 10, 5);
		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-OP01-120-NM", "OP01-120", "OP-01",
				"Shanks (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, "Near Mint", "Vermelho", "SEC", "Character",
				"320.00", 10, 2);
		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-OP02-013-NM", "OP02-013", "OP-02",
				"Portgas.D.Ace (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, "Near Mint", "Vermelho", "SR", "Character",
				"75.00", 10, 4);
		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-OP03-123-NM", "OP03-123", "OP-03",
				"Charlotte Katakuri (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, "Near Mint", "Amarelo", "SEC",
				"Character", "110.00", 10, 3);
		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-OP07-038-NM", "OP07-038", "OP-07",
				"Boa Hancock (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, "Near Mint", "Azul", "L", "Leader", "95.00",
				10, 4);
		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-OP01-013-NM", "OP01-013", "OP-01",
				"Sanji (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, "Near Mint", "Vermelho", "R", "Character", "12.00",
				10, 7);
		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-OP01-015-NM", "OP01-015", "OP-01",
				"Tony Tony.Chopper (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, "Near Mint", "Vermelho", "UC",
				"Character", "4.20", 10, 10);
		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-OP01-121-NM", "OP01-121", "OP-01",
				"Yamato (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, "Near Mint", "Verde", "SEC", "Character", "165.00",
				10, 4);
		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-OP01-017-NM", "OP01-017", "OP-01",
				"Nico Robin (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, "Near Mint", "Vermelho", "R", "Character",
				"24.90", 10, 7);
		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-OP02-120-NM", "OP02-120", "OP-02",
				"Uta (Near Mint)", TipoProdutoLoja.CARTA_AVULSA, "Near Mint", "Roxo", "SEC", "Character", "135.00", 10,
				5);

		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-BOX-OP01", null, "OP-01",
				"Booster Box Romance Dawn (OP-01)", TipoProdutoLoja.BOOSTER_BOX, null, null, null, null, "480.00", 450,
				5);
		registrarProduto(produtoRepositorio, disponibilidadeRepositorio, "PRD-DECK-ST01", null, "ST-01",
				"Starter Deck Straw Hat Crew (ST-01)", TipoProdutoLoja.DECK, null, "Vermelho", null, null, "120.00",
				280, 6);
	}

	private static void registrarProduto(IProdutoLojaRepositorio produtoRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio, String codigo, @Nullable String cartaId,
			@Nullable String colecaoId, String nome, TipoProdutoLoja tipo, @Nullable String condicao,
			@Nullable String cor, @Nullable String raridade, @Nullable String tipoCarta, String preco, int pesoGramas,
			int estoqueTotal) {
		var prodId = new ProdutoIdentificador(codigo);
		if (!produtoRepositorio.existePorIdentificador(prodId)) {
			produtoRepositorio.incluir(new ProdutoLoja(Optional.of(prodId),
					Optional.ofNullable(cartaId).map(CartaIdentificador::new),
					Optional.ofNullable(colecaoId).map(ColecaoIdentificador::new), nome, tipo,
					Optional.ofNullable(condicao), Optional.ofNullable(cor), Optional.ofNullable(raridade),
					Optional.ofNullable(tipoCarta), new BigDecimal(preco), pesoGramas, true));
		}
		if (!disponibilidadeRepositorio.existePorProduto(prodId)) {
			disponibilidadeRepositorio
					.incluir(new DisponibilidadeProduto(Optional.empty(), prodId, estoqueTotal, List.of()));
		}
	}

	private static void seedingTarifasFrete(IRegraTarifaFreteRepositorio freteRepositorio) {
		if (!freteRepositorio.listarAtivas().isEmpty()) {
			return;
		}
		// Faixa 00000-000 a 49999-999 (Sudeste / Sul / Centro-Oeste) — deixa 99000-000..99999-999 e >10000g descobertos
		registrarTarifa(freteRepositorio, "00000-000", "49999-999", 500, ModalidadeFrete.PAC, "18.00", 5);
		registrarTarifa(freteRepositorio, "00000-000", "49999-999", 500, ModalidadeFrete.SEDEX, "32.00", 2);
		registrarTarifa(freteRepositorio, "00000-000", "49999-999", 2000, ModalidadeFrete.PAC, "24.00", 6);
		registrarTarifa(freteRepositorio, "00000-000", "49999-999", 2000, ModalidadeFrete.SEDEX, "42.00", 3);
		registrarTarifa(freteRepositorio, "00000-000", "49999-999", 5000, ModalidadeFrete.PAC, "34.00", 7);
		registrarTarifa(freteRepositorio, "00000-000", "49999-999", 5000, ModalidadeFrete.SEDEX, "58.00", 3);
		registrarTarifa(freteRepositorio, "00000-000", "49999-999", 10000, ModalidadeFrete.PAC, "49.00", 8);
		registrarTarifa(freteRepositorio, "00000-000", "49999-999", 10000, ModalidadeFrete.SEDEX, "79.00", 4);

		// Faixa 50000-000 a 98999-999 (Nordeste / Norte / Sul extremo até 98999)
		registrarTarifa(freteRepositorio, "50000-000", "98999-999", 500, ModalidadeFrete.PAC, "26.00", 8);
		registrarTarifa(freteRepositorio, "50000-000", "98999-999", 500, ModalidadeFrete.SEDEX, "48.00", 3);
		registrarTarifa(freteRepositorio, "50000-000", "98999-999", 2000, ModalidadeFrete.PAC, "34.00", 9);
		registrarTarifa(freteRepositorio, "50000-000", "98999-999", 2000, ModalidadeFrete.SEDEX, "62.00", 4);
		registrarTarifa(freteRepositorio, "50000-000", "98999-999", 5000, ModalidadeFrete.PAC, "46.00", 10);
		registrarTarifa(freteRepositorio, "50000-000", "98999-999", 5000, ModalidadeFrete.SEDEX, "84.00", 4);
		registrarTarifa(freteRepositorio, "50000-000", "98999-999", 10000, ModalidadeFrete.PAC, "65.00", 12);
		registrarTarifa(freteRepositorio, "50000-000", "98999-999", 10000, ModalidadeFrete.SEDEX, "112.00", 5);
	}

	private static void registrarTarifa(IRegraTarifaFreteRepositorio freteRepositorio, String cepInicio, String cepFim,
			int pesoMaximoGramas, ModalidadeFrete modalidade, String valor, int prazoDias) {
		freteRepositorio.incluir(new RegraTarifaFrete(Optional.empty(), cepInicio, cepFim, pesoMaximoGramas, modalidade,
				new BigDecimal(valor), prazoDias, true));
	}

	private static void seedingEnderecos(IEnderecoClienteRepositorio enderecoRepositorio) {
		registrarEnderecoSeAusente(enderecoRepositorio, "ricardo", "Ricardo Freitas", "01310-100", "Av. Paulista",
				"1000", "Apto 42", "Bela Vista", "São Paulo", "SP");
		registrarEnderecoSeAusente(enderecoRepositorio, "lucas", "Lucas Menezes", "50030-230", "Rua do Bom Jesus",
				"150", null, "Recife Antigo", "Recife", "PE");
		registrarEnderecoSeAusente(enderecoRepositorio, "u", "Colecionador U", "01310-100", "Av. Paulista", "500",
				null, "Bela Vista", "São Paulo", "SP");
	}

	private static void registrarEnderecoSeAusente(IEnderecoClienteRepositorio enderecoRepositorio, String usuario,
			String destinatario, String cep, String logradouro, String numero, @Nullable String complemento,
			String bairro, String cidade, String uf) {
		var usuarioId = new UsuarioIdentificador(usuario);
		if (enderecoRepositorio.listarPorUsuario(usuarioId).isEmpty()) {
			var agora = Instant.now();
			enderecoRepositorio.incluir(new EnderecoCliente(Optional.empty(), usuarioId, destinatario, cep, logradouro,
					numero, Optional.ofNullable(complemento), bairro, cidade, uf, true, agora, agora));
		}
	}

	private static void seedingPedidoExemplo(IPedidoRepositorio pedidoRepositorio,
			ICompraVerificadaRepositorio compraVerificadaRepositorio,
			RecomendacaoPerfilObserver recomendacaoPerfilObserver) {
		var pedidoId = new PedidoIdentificador("PED-1001");
		if (!pedidoRepositorio.existePorIdentificador(pedidoId)) {
			var criado = Instant.now().minus(2, ChronoUnit.DAYS);
			var pago = criado.plus(5, ChronoUnit.MINUTES);
			var postado = criado.plus(1, ChronoUnit.DAYS);
			var ricardo = new UsuarioIdentificador("ricardo");
			var endereco = new EnderecoEntrega("01310-100", "Av. Paulista", "1000", Optional.of("Apto 42"),
					"Bela Vista", "São Paulo", "SP");
			var frete = new TarifaFrete(ModalidadeFrete.PAC, new BigDecimal("18.00"), 5);
			var item = new ItemPedido(new ProdutoIdentificador("PRD-OP01-003-NM"),
					Optional.of(new CartaIdentificador("OP01-003")), "Monkey.D.Luffy (Near Mint)", 1,
					new BigDecimal("45.00"));

			var pedido = Pedido.criar(ricardo, Optional.empty(), List.of(item), endereco, frete, MetodoPagamento.PIX,
					criado)
					.confirmarPagamento(Optional.of(new TentativaPagamentoIdentificador("TENT-1")),
							MetodoPagamento.PIX, new BigDecimal("60.75"), Optional.of("PIX-SEED-1001"), pago)
					.getPedido()
					.postarEnvio("BR123456789", postado);

			var comCodigo = new Pedido(Optional.of(pedidoId), pedido.getComprador(), pedido.getDestinatario(),
					pedido.getItens(), pedido.getEnderecoEntrega(), pedido.getFrete(), pedido.getEnvio(),
					pedido.getTentativas(), pedido.getTentativaVigente(), pedido.getEventos(),
					pedido.getConciliacoes(), pedido.getTipo(), pedido.getStatus(), pedido.getMetodoPagamentoAtual(),
					pedido.getSubtotalProdutos(), pedido.getValorFrete(), pedido.getValorDesconto(),
					pedido.getValorTotal(), pedido.getCriadoEm(), pedido.getExpiraEm(), pedido.getPagoEm());
			pedidoRepositorio.incluir(comCodigo);
		}

		var ricardo = new UsuarioIdentificador("ricardo");
		var pedF003 = new com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.PedidoIdentificador("PED-1001");
		var prodF003 = new com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.ProdutoIdentificador("OP01-003");
		if (!compraVerificadaRepositorio.existePorUsuarioEPedidoEProduto(ricardo, pedF003, prodF003)) {
			compraVerificadaRepositorio.incluir(
					new CompraVerificada(Optional.empty(), ricardo, prodF003, pedF003, true, false, Instant.now()));
		}

		recomendacaoPerfilObserver.aoAprovarPagamento(pedidoId);
	}

	private static void seedingCartasPopulares(ICartaPopularRepositorio cartaPopularRepositorio) {
		var cartasPopulares = List.of("OP01-003", "OP01-025", "OP05-119", "OP01-047", "OP02-013", "OP01-001", "OP03-123",
				"OP07-038");
		var agora = Instant.now();
		for (int i = 0; i < cartasPopulares.size(); i++) {
			var cartaId = new CartaIdentificador(cartasPopulares.get(i));
			if (!cartaPopularRepositorio.existePorCarta(cartaId)) {
				cartaPopularRepositorio.incluir(new CartaPopular(Optional.empty(), cartaId, i + 1, true, agora));
			}
		}
	}

	private static void seedingWishlistExemplo(IWishlistRepositorio wishlistRepositorio, Clock relogioLoja) {
		var ricardo = new UsuarioIdentificador("ricardo");
		if (wishlistRepositorio.existePorUsuario(ricardo)) {
			return;
		}
		var agora = relogioLoja.instant();
		var wishlist = Wishlist.nova(ricardo, agora)
				.habilitarCompartilhamento("tok-ricardo-wishlist", agora)
				.adicionarItem(new CartaIdentificador("OP01-016"), "Near Mint", 2,
						Optional.of(new BigDecimal("20.00")), true, true, agora)
				.adicionarItem(new CartaIdentificador("OP01-001"), "Near Mint", 1,
						Optional.of(new BigDecimal("60.00")), true, true, agora)
				.adicionarItem(new CartaIdentificador("OP01-047"), "Played", 1, Optional.empty(), false, true, agora);
		wishlistRepositorio.incluir(wishlist);
	}
}

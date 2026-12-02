package com.cesar.tgchub.tcghub.dominio.loja.recomendacao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.TipoProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoEventoObserver;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IEventoPerfilRecomendacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IPerfilConsumoCartaRepositorio;

public final class RecomendacaoPerfilObserver implements IPedidoEventoObserver {
	private final IPedidoRepositorio pedidoRepositorio;
	private final IProdutoLojaRepositorio produtoRepositorio;
	private final IPerfilConsumoCartaRepositorio perfilConsumoRepositorio;
	private final IEventoPerfilRecomendacaoRepositorio eventoRepositorio;
	private final Clock relogio;

	public RecomendacaoPerfilObserver(IPedidoRepositorio pedidoRepositorio, IProdutoLojaRepositorio produtoRepositorio,
			IPerfilConsumoCartaRepositorio perfilConsumoRepositorio,
			IEventoPerfilRecomendacaoRepositorio eventoRepositorio) {
		this(pedidoRepositorio, produtoRepositorio, perfilConsumoRepositorio, eventoRepositorio, Clock.systemUTC());
	}

	public RecomendacaoPerfilObserver(IPedidoRepositorio pedidoRepositorio, IProdutoLojaRepositorio produtoRepositorio,
			IPerfilConsumoCartaRepositorio perfilConsumoRepositorio,
			IEventoPerfilRecomendacaoRepositorio eventoRepositorio, Clock relogio) {
		this.pedidoRepositorio = Objects.requireNonNull(pedidoRepositorio, "O repositório de pedidos é obrigatório");
		this.produtoRepositorio = Objects.requireNonNull(produtoRepositorio, "O repositório de produtos é obrigatório");
		this.perfilConsumoRepositorio = Objects.requireNonNull(perfilConsumoRepositorio,
				"O repositório de perfil de consumo é obrigatório");
		this.eventoRepositorio = Objects.requireNonNull(eventoRepositorio, "O repositório de eventos é obrigatório");
		this.relogio = Objects.requireNonNull(relogio, "O relógio é obrigatório");
	}

	@Override
	public void aoCriarPedido(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
	}

	@Override
	public void aoAprovarPagamento(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
		aoConfirmarPagamentoEvento("evt-pag-" + pedido, pedido);
	}

	@Override
	public void aoCancelarOuExpirarPedido(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
	}

	@Override
	public void aoReembolsarPedido(PedidoIdentificador pedidoId) {
		Objects.requireNonNull(pedidoId, "O identificador do pedido é obrigatório");
		var eventoId = "evt-reemb-" + pedidoId;
		if (eventoRepositorio.existePorEventoId(eventoId)) {
			return;
		}
		var pedido = pedidoRepositorio.buscarPorIdentificador(pedidoId);
		var consolidados = consolidarItensPorCarta(pedido);
		var agora = relogio.instant();
		int totalQuantidade = 0;
		@Nullable CartaIdentificador cartaUnica = null;
		for (var entry : consolidados.entrySet()) {
			var cartaId = entry.getKey();
			var qtd = entry.getValue().quantidadeTotal();
			totalQuantidade = Math.addExact(totalQuantidade, qtd);
			cartaUnica = consolidados.size() == 1 ? cartaId : null;
			if (perfilConsumoRepositorio.existePorChave(pedido.getComprador(), pedidoId, cartaId)) {
				var existente = perfilConsumoRepositorio.buscarPorChave(pedido.getComprador(), pedidoId, cartaId);
				perfilConsumoRepositorio.alterar(existente.reverterQuantidade(qtd, agora));
			}
		}
		eventoRepositorio.incluir(new EventoPerfilRecomendacao(Optional.empty(), eventoId,
				TipoEventoPerfilRecomendacao.REEMBOLSO_CONFIRMADO, pedido.getComprador(), pedidoId,
				Optional.ofNullable(cartaUnica), totalQuantidade, agora));
	}

	public void aoConfirmarPagamentoEvento(String eventoId, PedidoIdentificador pedidoId) {
		Objects.requireNonNull(eventoId, "O identificador do evento é obrigatório");
		var eventoLimpo = eventoId.trim();
		Validate.notBlank(eventoLimpo, "O identificador do evento é obrigatório");
		Objects.requireNonNull(pedidoId, "O identificador do pedido é obrigatório");

		if (eventoRepositorio.existePorEventoId(eventoLimpo)) {
			return;
		}

		var pedido = pedidoRepositorio.buscarPorIdentificador(pedidoId);
		if (pedido.getStatus() != StatusPedido.PAGO) {
			return;
		}

		var consolidados = consolidarItensPorCarta(pedido);
		var agora = relogio.instant();
		int totalQuantidade = 0;
		@Nullable CartaIdentificador cartaUnica = null;

		for (var entry : consolidados.entrySet()) {
			var cartaId = entry.getKey();
			var consolidado = entry.getValue();
			totalQuantidade = Math.addExact(totalQuantidade, consolidado.quantidadeTotal());
			cartaUnica = consolidados.size() == 1 ? cartaId : null;

			if (perfilConsumoRepositorio.existePorChave(pedido.getComprador(), pedidoId, cartaId)) {
				var existente = perfilConsumoRepositorio.buscarPorChave(pedido.getComprador(), pedidoId, cartaId);
				perfilConsumoRepositorio.alterar(existente.adicionarQuantidade(consolidado.quantidadeTotal(), agora));
			} else {
				var novo = new PerfilConsumoCarta(Optional.empty(), pedido.getComprador(), pedidoId, cartaId,
						consolidado.colecao(), consolidado.cor(), consolidado.tipoCarta(), consolidado.raridade(),
						consolidado.precoMedioUnitario(), consolidado.quantidadeTotal(), agora);
				perfilConsumoRepositorio.incluir(novo);
			}
		}

		eventoRepositorio.incluir(new EventoPerfilRecomendacao(Optional.empty(), eventoLimpo,
				TipoEventoPerfilRecomendacao.PAGAMENTO_APROVADO, pedido.getComprador(), pedidoId,
				Optional.ofNullable(cartaUnica), totalQuantidade, agora));
	}

	public void aoConfirmarReembolsoEvento(String eventoId, UsuarioIdentificador usuario,
			PedidoIdentificador pedidoId, CartaIdentificador carta, int quantidade) {
		Objects.requireNonNull(eventoId, "O identificador do evento é obrigatório");
		var eventoLimpo = eventoId.trim();
		Validate.notBlank(eventoLimpo, "O identificador do evento é obrigatório");
		Objects.requireNonNull(usuario, "O identificador do usuário é obrigatório");
		Objects.requireNonNull(pedidoId, "O identificador do pedido é obrigatório");
		Objects.requireNonNull(carta, "O identificador da carta é obrigatório");
		Validate.isTrue(quantidade >= 1, "A quantidade do reembolso deve ser positiva");

		if (eventoRepositorio.existePorEventoId(eventoLimpo)) {
			return;
		}

		var agora = relogio.instant();
		if (perfilConsumoRepositorio.existePorChave(usuario, pedidoId, carta)) {
			var existente = perfilConsumoRepositorio.buscarPorChave(usuario, pedidoId, carta);
			perfilConsumoRepositorio.alterar(existente.reverterQuantidade(quantidade, agora));
		}

		eventoRepositorio.incluir(new EventoPerfilRecomendacao(Optional.empty(), eventoLimpo,
				TipoEventoPerfilRecomendacao.REEMBOLSO_CONFIRMADO, usuario, pedidoId, Optional.of(carta), quantidade,
				agora));
	}

	public int consultarQuantidadeCartaNoPerfil(UsuarioIdentificador usuario, CartaIdentificador carta) {
		Objects.requireNonNull(usuario, "O identificador do usuário é obrigatório");
		Objects.requireNonNull(carta, "O identificador da carta é obrigatório");
		return perfilConsumoRepositorio.listarPorUsuario(usuario).stream()
				.filter(p -> p.getCarta().equals(carta))
				.mapToInt(PerfilConsumoCarta::getQuantidadeLiquida)
				.sum();
	}

	private LinkedHashMap<CartaIdentificador, ConsolidadoCarta> consolidarItensPorCarta(
			com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido pedido) {
		var consolidados = new LinkedHashMap<CartaIdentificador, ConsolidadoCarta>();
		for (var item : pedido.getItens()) {
			Optional<ProdutoLoja> produtoOpt = produtoRepositorio.existePorIdentificador(item.getProduto())
					? Optional.of(produtoRepositorio.buscarPorIdentificador(item.getProduto()))
					: Optional.empty();
			if (produtoOpt.isPresent() && produtoOpt.get().getTipoProduto() != TipoProdutoLoja.CARTA_AVULSA) {
				continue;
			}
			var cartaOpt = item.getCarta().or(() -> produtoOpt.flatMap(ProdutoLoja::getCarta));
			if (cartaOpt.isEmpty()) {
				continue;
			}
			var cartaId = cartaOpt.get();
			var valorItem = item.getPrecoUnitario().multiply(BigDecimal.valueOf(item.getQuantidade()));
			var colecao = produtoOpt.flatMap(ProdutoLoja::getColecao);
			var cor = produtoOpt.flatMap(ProdutoLoja::getCor);
			var tipoCarta = produtoOpt.flatMap(ProdutoLoja::getTipoCarta);
			var raridade = produtoOpt.flatMap(ProdutoLoja::getRaridade);

			consolidados.merge(cartaId,
					new ConsolidadoCarta(item.getQuantidade(), valorItem, colecao, cor, tipoCarta, raridade),
					ConsolidadoCarta::acumular);
		}
		return consolidados;
	}

	private record ConsolidadoCarta(int quantidadeTotal, BigDecimal valorTotal,
			Optional<ColecaoIdentificador> colecao, Optional<String> cor, Optional<String> tipoCarta,
			Optional<String> raridade) {

		private ConsolidadoCarta acumular(ConsolidadoCarta outro) {
			return new ConsolidadoCarta(Math.addExact(quantidadeTotal, outro.quantidadeTotal),
					valorTotal.add(outro.valorTotal), colecao.or(() -> outro.colecao), cor.or(() -> outro.cor),
					tipoCarta.or(() -> outro.tipoCarta), raridade.or(() -> outro.raridade));
		}

		private BigDecimal precoMedioUnitario() {
			return valorTotal.divide(BigDecimal.valueOf(quantidadeTotal), 2, RoundingMode.HALF_UP);
		}
	}
}

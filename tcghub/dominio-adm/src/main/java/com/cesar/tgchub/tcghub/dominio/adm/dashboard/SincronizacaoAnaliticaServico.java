package com.cesar.tgchub.tcghub.dominio.adm.dashboard;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi.IEventoNegocioRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi.IFonteEventoNegocio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi.IMarcaSincronizacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;

/**
 * Alimenta a projeção analítica por contrato explícito (decisão D1): lê cada
 * fonte a partir da sua marca d'água e converte os registros em eventos de
 * negócio. A origem única de cada evento impede duplicatas, mesmo com duas
 * sincronizações ao mesmo tempo. Nenhuma fonte conhece o dashboard: não há
 * lista de assinantes (o padrão Observer é exclusivo de outro integrante).
 */
public final class SincronizacaoAnaliticaServico {
	public static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");
	public static final int LOTE = 500;

	private final IFonteEventoNegocio fonte;
	private final IMarcaSincronizacaoRepositorio marcas;
	private final IEventoNegocioRepositorio eventos;
	private final IProdutoRepositorio produtos;
	private final Clock relogio;

	public SincronizacaoAnaliticaServico(IFonteEventoNegocio fonte, IMarcaSincronizacaoRepositorio marcas,
			IEventoNegocioRepositorio eventos, IProdutoRepositorio produtos, Clock relogio) {
		this.fonte = Objects.requireNonNull(fonte);
		this.marcas = Objects.requireNonNull(marcas);
		this.eventos = Objects.requireNonNull(eventos);
		this.produtos = Objects.requireNonNull(produtos);
		this.relogio = Objects.requireNonNull(relogio);
	}

	/** Converte tudo o que as fontes têm depois da marca d'água; devolve quantos eventos foram gravados. */
	public int sincronizar() {
		var gravados = 0;
		var catalogo = new HashMap<String, Optional<Produto>>();
		for (var origem : FonteSincronizacao.values()) {
			var ultimo = marcas.ultimoId(origem);
			while (true) {
				var registros = fonte.ler(origem, ultimo, LOTE);
				if (registros.isEmpty()) {
					break;
				}
				var convertidos = new ArrayList<EventoNegocio>();
				for (var registro : registros) {
					convertidos.addAll(converter(registro, catalogo));
					ultimo = Math.max(ultimo, registro.id());
				}
				gravados += eventos.incluirNovos(convertidos);
				marcas.registrar(origem, ultimo, relogio.instant());
				if (registros.size() < LOTE) {
					break;
				}
			}
		}
		return gravados;
	}

	List<EventoNegocio> converter(RegistroFonte registro, Map<String, Optional<Produto>> catalogo) {
		return switch (registro) {
			case RegistroFonte.PedidoCriado pedido -> List.of(new EventoNegocio("PAD:" + pedido.id(),
					TipoEventoNegocio.PEDIDO_CRIADO, data(pedido.criadoEm()), Optional.of(pedido.pedido()),
					Optional.empty(), 0, BigDecimal.ZERO));
			case RegistroFonte.FalhaPagamento falha -> List.of(new EventoNegocio("TPA:" + falha.id(),
					TipoEventoNegocio.FALHA_PAGAMENTO, data(falha.data()), falha.pedido(), Optional.empty(), 0,
					falha.valor().abs()));
			case RegistroFonte.AlteracaoPreco preco -> List.of(new EventoNegocio("HPR:" + preco.id(),
					TipoEventoNegocio.PRECO_ALTERADO, data(preco.data()), Optional.empty(),
					Optional.of(produto(preco.sku(), preco.nome(), catalogo)), 0, preco.precoNovo()));
			case RegistroFonte.EventoPedido evento -> converterEventoPedido(evento, catalogo);
		};
	}

	/**
	 * Mapeamento dos eventos da T2: PedidoPago vira VENDA; PedidoReembolsado e o
	 * cancelamento de pedido pago (valor devolvido maior que zero) viram
	 * REEMBOLSO; TransacaoRevogada continua TRANSACAO_REVOGADA. PedidoEntregue e
	 * o cancelamento de pedido não pago não mexem na receita.
	 */
	private List<EventoNegocio> converterEventoPedido(RegistroFonte.EventoPedido evento,
			Map<String, Optional<Produto>> catalogo) {
		var tipo = switch (evento.tipo()) {
			case PEDIDO_PAGO -> Optional.of(TipoEventoNegocio.VENDA);
			case PEDIDO_REEMBOLSADO -> Optional.of(TipoEventoNegocio.REEMBOLSO);
			case TRANSACAO_REVOGADA -> Optional.of(TipoEventoNegocio.TRANSACAO_REVOGADA);
			case PEDIDO_CANCELADO -> evento.valor().signum() > 0 ? Optional.of(TipoEventoNegocio.REEMBOLSO)
					: Optional.<TipoEventoNegocio>empty();
			case PEDIDO_ENTREGUE -> Optional.<TipoEventoNegocio>empty();
		};
		if (tipo.isEmpty()) {
			return List.of();
		}
		var data = data(evento.data());
		var pedido = Optional.of(evento.pedido());
		var itens = evento.itens().stream().filter(i -> i.quantidade() > 0).toList();
		if (itens.isEmpty()) {
			return List.of(new EventoNegocio("EPA:" + evento.id(), tipo.get(), data, pedido, Optional.empty(), 0,
					evento.valor().abs()));
		}
		var valores = ratearDesconto(itens, evento.desconto());
		var resultado = new ArrayList<EventoNegocio>();
		for (var indice = 0; indice < itens.size(); indice++) {
			var item = itens.get(indice);
			resultado.add(new EventoNegocio("EPA:" + evento.id() + ":" + indice + ":" + item.sku(), tipo.get(), data,
					pedido, Optional.of(produto(item.sku(), item.nome(), catalogo)), item.quantidade(),
					valores.get(indice)));
		}
		return resultado;
	}

	/**
	 * D2: valor do item = subtotal menos a parte proporcional do desconto do
	 * pedido; o último item recebe a sobra do arredondamento. O frete fica fora.
	 */
	static List<BigDecimal> ratearDesconto(List<RegistroFonte.ItemVendido> itens, BigDecimal desconto) {
		var total = itens.stream().map(RegistroFonte.ItemVendido::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
		var descontoValido = desconto.signum() > 0 && total.signum() > 0 ? desconto.min(total) : BigDecimal.ZERO;
		var valores = new ArrayList<BigDecimal>();
		var rateado = BigDecimal.ZERO;
		for (var indice = 0; indice < itens.size(); indice++) {
			var subtotal = itens.get(indice).subtotal();
			BigDecimal parte;
			if (indice == itens.size() - 1) {
				parte = descontoValido.subtract(rateado);
			} else {
				parte = descontoValido.multiply(subtotal).divide(total, 2, RoundingMode.HALF_UP);
				rateado = rateado.add(parte);
			}
			valores.add(subtotal.subtract(parte).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP));
		}
		return valores;
	}

	/** Coleção e categoria vêm do catálogo (T1) no momento da sincronização e ficam congeladas. */
	private ProdutoAnalitico produto(String sku, String nome, Map<String, Optional<Produto>> catalogo) {
		var produto = catalogo.computeIfAbsent(sku, codigo -> skuValido(codigo).flatMap(produtos::buscarPorSku));
		return new ProdutoAnalitico(sku, produto.map(Produto::getNome).orElse(nome.isBlank() ? sku : nome),
				produto.map(p -> p.getColecao().toString()), produto.map(Produto::getCategoria));
	}

	private static Optional<Sku> skuValido(String codigo) {
		try {
			return Optional.of(new Sku(codigo));
		} catch (IllegalArgumentException excecao) {
			return Optional.empty();
		}
	}

	private static LocalDate data(Instant instante) {
		return LocalDate.ofInstant(instante, ZONA);
	}

}

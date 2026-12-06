package com.cesar.tgchub.tcghub.dominio.adm.dashboard;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.pedido.TipoEventoPedidoAdm;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Registros lidos das fontes pela SPI {@code IFonteEventoNegocio}, ainda sem
 * as regras do dashboard. O {@link SincronizacaoAnaliticaServico} os converte
 * em {@link EventoNegocio}.
 */
public sealed interface RegistroFonte extends IObjetoValor {
	/** Identificador crescente na fonte, usado como marca d'água. */
	long id();

	/** Pedido criado (tabela PAD_). */
	record PedidoCriado(long id, String pedido, Instant criadoEm) implements RegistroFonte {
		public PedidoCriado {
			Objects.requireNonNull(pedido);
			Objects.requireNonNull(criadoEm);
		}
	}

	/**
	 * Evento do pedido administrativo (tabela EPA_) com os itens do pedido da
	 * loja e o desconto do pedido, que é rateado entre os itens (D2).
	 */
	record EventoPedido(long id, TipoEventoPedidoAdm tipo, String pedido, BigDecimal valor, Instant data,
			List<ItemVendido> itens, BigDecimal desconto) implements RegistroFonte {
		public EventoPedido {
			Objects.requireNonNull(tipo);
			Objects.requireNonNull(pedido);
			Objects.requireNonNull(valor);
			Objects.requireNonNull(data);
			itens = List.copyOf(itens);
			Objects.requireNonNull(desconto);
		}
	}

	/** Item do pedido da loja: subtotal = quantidade × preço unitário, sem desconto nem frete. */
	record ItemVendido(String sku, String nome, int quantidade, BigDecimal subtotal) implements IObjetoValor {
		public ItemVendido {
			Objects.requireNonNull(sku);
			Objects.requireNonNull(nome);
			Objects.requireNonNull(subtotal);
		}
	}

	/** Tentativa de pagamento recusada (tabela TPA_). */
	record FalhaPagamento(long id, Optional<String> pedido, BigDecimal valor, Instant data) implements RegistroFonte {
		public FalhaPagamento {
			Objects.requireNonNull(pedido);
			Objects.requireNonNull(valor);
			Objects.requireNonNull(data);
		}
	}

	/** Alteração de preço do catálogo (tabela HPR_). */
	record AlteracaoPreco(long id, String sku, String nome, BigDecimal precoNovo, Instant data)
			implements RegistroFonte {
		public AlteracaoPreco {
			Objects.requireNonNull(sku);
			Objects.requireNonNull(nome);
			Objects.requireNonNull(precoNovo);
			Objects.requireNonNull(data);
		}
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Dados do pedido que pertencem à loja (cliente, itens, valores e endereço),
 * lidos pela SPI {@code IPedidoLojaConsulta} para os detalhes da RN001, sem
 * cópia no subdomínio adm (decisão D2).
 */
public record ResumoPedidoLoja(NumeroPedido numero, ClientePedido cliente, List<Item> itens, BigDecimal subtotal,
		BigDecimal frete, BigDecimal desconto, BigDecimal total, Endereco endereco) implements IObjetoValor {
	public ResumoPedidoLoja {
		Objects.requireNonNull(numero);
		Objects.requireNonNull(cliente);
		itens = List.copyOf(Objects.requireNonNull(itens));
		Objects.requireNonNull(subtotal);
		Objects.requireNonNull(frete);
		Objects.requireNonNull(desconto);
		Objects.requireNonNull(total);
		Objects.requireNonNull(endereco);
	}

	/** Item do pedido: código do produto na loja (igual ao SKU do catálogo), nome, quantidade e preço. */
	public record Item(String produto, String nome, int quantidade, BigDecimal precoUnitario) implements IObjetoValor {
		public Item {
			Objects.requireNonNull(produto);
			Objects.requireNonNull(nome);
			Objects.requireNonNull(precoUnitario);
		}

		public BigDecimal subtotal() {
			return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
		}
	}

	/** Endereço de entrega gravado no pedido da loja. */
	public record Endereco(String logradouro, String numero, Optional<String> complemento, String bairro,
			String cidade, String uf, String cep) implements IObjetoValor {
		public Endereco {
			Objects.requireNonNull(logradouro);
			Objects.requireNonNull(numero);
			Objects.requireNonNull(complemento);
			Objects.requireNonNull(bairro);
			Objects.requireNonNull(cidade);
			Objects.requireNonNull(uf);
			Objects.requireNonNull(cep);
		}
	}
}

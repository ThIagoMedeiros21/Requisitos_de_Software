package com.cesar.tgchub.tcghub.dominio.adm.pedido;

import java.util.Objects;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** Cliente do pedido, como exibido ao administrador (RN001, RN002). */
public record ClientePedido(String nome, String email) implements IObjetoValor {
	public ClientePedido {
		Objects.requireNonNull(nome, "O nome do cliente é obrigatório");
		Objects.requireNonNull(email, "O e-mail do cliente é obrigatório");
	}
}

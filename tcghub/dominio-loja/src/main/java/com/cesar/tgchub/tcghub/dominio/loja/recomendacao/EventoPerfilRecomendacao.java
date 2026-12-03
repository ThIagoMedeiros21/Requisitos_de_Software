package com.cesar.tgchub.tcghub.dominio.loja.recomendacao;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class EventoPerfilRecomendacao implements IAgregado<EventoPerfilRecomendacaoIdentificador> {
	public static final int TAMANHO_EVENTO_ID = 120;

	private final Optional<EventoPerfilRecomendacaoIdentificador> identificador;
	private final String eventoId;
	private final TipoEventoPerfilRecomendacao tipoEvento;
	private final UsuarioIdentificador usuario;
	private final PedidoIdentificador pedido;
	private final Optional<CartaIdentificador> carta;
	private final int quantidade;
	private final Instant processadoEm;

	public EventoPerfilRecomendacao(Optional<EventoPerfilRecomendacaoIdentificador> identificador, String eventoId,
			TipoEventoPerfilRecomendacao tipoEvento, UsuarioIdentificador usuario, PedidoIdentificador pedido,
			Optional<CartaIdentificador> carta, int quantidade, Instant processadoEm) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador não pode ser nulo");
		Objects.requireNonNull(eventoId, "O identificador do evento é obrigatório");
		var eventoLimpo = eventoId.trim();
		Validate.notBlank(eventoLimpo, "O identificador do evento é obrigatório");
		Validate.isTrue(eventoLimpo.length() <= TAMANHO_EVENTO_ID,
				"O identificador do evento deve ter no máximo %d caracteres", TAMANHO_EVENTO_ID);
		this.eventoId = eventoLimpo;
		this.tipoEvento = Objects.requireNonNull(tipoEvento, "O tipo do evento é obrigatório");
		this.usuario = Objects.requireNonNull(usuario, "O usuário é obrigatório");
		this.pedido = Objects.requireNonNull(pedido, "O pedido é obrigatório");
		this.carta = Objects.requireNonNull(carta, "A carta opcional não pode ser nula");
		Validate.isTrue(quantidade >= 0, "A quantidade do evento não pode ser negativa");
		this.quantidade = quantidade;
		this.processadoEm = Objects.requireNonNull(processadoEm, "O instante de processamento é obrigatório");
	}

	@Override
	public Optional<EventoPerfilRecomendacaoIdentificador> getIdentificador() {
		return identificador;
	}

	public String getEventoId() {
		return eventoId;
	}

	public TipoEventoPerfilRecomendacao getTipoEvento() {
		return tipoEvento;
	}

	public UsuarioIdentificador getUsuario() {
		return usuario;
	}

	public PedidoIdentificador getPedido() {
		return pedido;
	}

	public Optional<CartaIdentificador> getCarta() {
		return carta;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public Instant getProcessadoEm() {
		return processadoEm;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (EventoPerfilRecomendacao) objeto;
		return quantidade == outro.quantidade && identificador.equals(outro.identificador)
				&& eventoId.equals(outro.eventoId) && tipoEvento == outro.tipoEvento && usuario.equals(outro.usuario)
				&& pedido.equals(outro.pedido) && carta.equals(outro.carta)
				&& processadoEm.equals(outro.processadoEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, eventoId, tipoEvento, usuario, pedido, carta, quantidade, processadoEm);
	}
}

package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import java.time.Instant;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.EventoPerfilRecomendacao;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.TipoEventoPerfilRecomendacao;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "EPR_EVENTO_PERFIL_RECOMENDACAO", indexes = {
		@Index(columnList = "EPR_USR_ID, EPR_PEDIDO_ID") })
public class EventoPerfilRecomendacaoJpa implements IAgregadoJpa<EventoPerfilRecomendacao> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "EPR_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "EPR_EVENTO_ID", unique = true, nullable = false, length = EventoPerfilRecomendacao.TAMANHO_EVENTO_ID)
	@NotNull
	@Size(max = EventoPerfilRecomendacao.TAMANHO_EVENTO_ID)
	private String eventoId;

	@Enumerated(EnumType.STRING)
	@Column(name = "EPR_TIPO_EVENTO", nullable = false, length = 30)
	@NotNull
	private TipoEventoPerfilRecomendacao tipoEvento;

	@Column(name = "EPR_USR_ID", nullable = false, length = UsuarioIdentificador.TAMANHO)
	@NotNull
	@Size(max = UsuarioIdentificador.TAMANHO)
	private String usuario;

	@Column(name = "EPR_PEDIDO_ID", nullable = false, length = PedidoIdentificador.TAMANHO)
	@NotNull
	@Size(max = PedidoIdentificador.TAMANHO)
	private String pedido;

	@Column(name = "EPR_CARTA_ID", length = CartaIdentificador.TAMANHO)
	@Size(max = CartaIdentificador.TAMANHO)
	private @Nullable String carta;

	@Column(name = "EPR_QUANTIDADE", nullable = false)
	private int quantidade;

	@Column(name = "EPR_PROCESSADO_EM", nullable = false)
	@NotNull
	private Instant processadoEm;

	protected EventoPerfilRecomendacaoJpa() {
	}

	public EventoPerfilRecomendacaoJpa(@Nullable Long identificador, String eventoId,
			TipoEventoPerfilRecomendacao tipoEvento, String usuario, String pedido, @Nullable String carta,
			int quantidade, Instant processadoEm) {
		this.identificador = identificador;
		this.eventoId = eventoId;
		this.tipoEvento = tipoEvento;
		this.usuario = usuario;
		this.pedido = pedido;
		this.carta = carta;
		this.quantidade = quantidade;
		this.processadoEm = processadoEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getEventoId() {
		return eventoId;
	}

	public TipoEventoPerfilRecomendacao getTipoEvento() {
		return tipoEvento;
	}

	public String getUsuario() {
		return usuario;
	}

	public String getPedido() {
		return pedido;
	}

	public @Nullable String getCarta() {
		return carta;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public Instant getProcessadoEm() {
		return processadoEm;
	}
}

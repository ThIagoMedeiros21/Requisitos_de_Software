package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import java.math.BigDecimal;
import java.time.Instant;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PerfilConsumoCarta;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "PCC_PERFIL_CONSUMO_CARTA", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "PCC_USR_ID", "PCC_PEDIDO_ID", "PCC_CARTA_ID" }) }, indexes = {
				@Index(columnList = "PCC_USR_ID") })
public class PerfilConsumoCartaJpa implements IAgregadoJpa<PerfilConsumoCarta> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PCC_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "PCC_USR_ID", nullable = false, length = UsuarioIdentificador.TAMANHO)
	@NotNull
	@Size(max = UsuarioIdentificador.TAMANHO)
	private String usuario;

	@Column(name = "PCC_PEDIDO_ID", nullable = false, length = PedidoIdentificador.TAMANHO)
	@NotNull
	@Size(max = PedidoIdentificador.TAMANHO)
	private String pedido;

	@Column(name = "PCC_CARTA_ID", nullable = false, length = CartaIdentificador.TAMANHO)
	@NotNull
	@Size(max = CartaIdentificador.TAMANHO)
	private String carta;

	@Column(name = "PCC_COLECAO_ID", length = ColecaoIdentificador.TAMANHO)
	@Size(max = ColecaoIdentificador.TAMANHO)
	private @Nullable String colecao;

	@Column(name = "PCC_COR", length = PerfilConsumoCarta.TAMANHO_COR)
	@Size(max = PerfilConsumoCarta.TAMANHO_COR)
	private @Nullable String cor;

	@Column(name = "PCC_TIPO_CARTA", length = PerfilConsumoCarta.TAMANHO_TIPO_CARTA)
	@Size(max = PerfilConsumoCarta.TAMANHO_TIPO_CARTA)
	private @Nullable String tipoCarta;

	@Column(name = "PCC_RARIDADE", length = PerfilConsumoCarta.TAMANHO_RARIDADE)
	@Size(max = PerfilConsumoCarta.TAMANHO_RARIDADE)
	private @Nullable String raridade;

	@Column(name = "PCC_PRECO_UNITARIO", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal precoUnitario;

	@Column(name = "PCC_QUANTIDADE_LIQUIDA", nullable = false)
	private int quantidadeLiquida;

	@Column(name = "PCC_ATUALIZADO_EM", nullable = false)
	@NotNull
	private Instant atualizadoEm;

	protected PerfilConsumoCartaJpa() {
	}

	public PerfilConsumoCartaJpa(@Nullable Long identificador, String usuario, String pedido, String carta,
			@Nullable String colecao, @Nullable String cor, @Nullable String tipoCarta, @Nullable String raridade,
			BigDecimal precoUnitario, int quantidadeLiquida, Instant atualizadoEm) {
		this.identificador = identificador;
		this.usuario = usuario;
		this.pedido = pedido;
		this.carta = carta;
		this.colecao = colecao;
		this.cor = cor;
		this.tipoCarta = tipoCarta;
		this.raridade = raridade;
		this.precoUnitario = precoUnitario;
		this.quantidadeLiquida = quantidadeLiquida;
		this.atualizadoEm = atualizadoEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getUsuario() {
		return usuario;
	}

	public String getPedido() {
		return pedido;
	}

	public String getCarta() {
		return carta;
	}

	public @Nullable String getColecao() {
		return colecao;
	}

	public @Nullable String getCor() {
		return cor;
	}

	public @Nullable String getTipoCarta() {
		return tipoCarta;
	}

	public @Nullable String getRaridade() {
		return raridade;
	}

	public BigDecimal getPrecoUnitario() {
		return precoUnitario;
	}

	public int getQuantidadeLiquida() {
		return quantidadeLiquida;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}

	public void atualizar(@Nullable String colecao, @Nullable String cor, @Nullable String tipoCarta,
			@Nullable String raridade, BigDecimal precoUnitario, int quantidadeLiquida, Instant atualizadoEm) {
		this.colecao = colecao;
		this.cor = cor;
		this.tipoCarta = tipoCarta;
		this.raridade = raridade;
		this.precoUnitario = precoUnitario;
		this.quantidadeLiquida = quantidadeLiquida;
		this.atualizadoEm = atualizadoEm;
	}
}

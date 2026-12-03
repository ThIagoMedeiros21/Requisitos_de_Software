package com.cesar.tgchub.tcghub.dominio.loja.recomendacao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class PerfilConsumoCarta implements IAgregado<PerfilConsumoCartaIdentificador> {
	public static final int TAMANHO_COR = 50;
	public static final int TAMANHO_TIPO_CARTA = 50;
	public static final int TAMANHO_RARIDADE = 30;

	private final Optional<PerfilConsumoCartaIdentificador> identificador;
	private final UsuarioIdentificador usuario;
	private final PedidoIdentificador pedido;
	private final CartaIdentificador carta;
	private final Optional<ColecaoIdentificador> colecao;
	private final Optional<String> cor;
	private final Optional<String> tipoCarta;
	private final Optional<String> raridade;
	private final BigDecimal precoUnitario;
	private final int quantidadeLiquida;
	private final Instant atualizadoEm;

	public PerfilConsumoCarta(Optional<PerfilConsumoCartaIdentificador> identificador, UsuarioIdentificador usuario,
			PedidoIdentificador pedido, CartaIdentificador carta, Optional<ColecaoIdentificador> colecao,
			Optional<String> cor, Optional<String> tipoCarta, Optional<String> raridade, BigDecimal precoUnitario,
			int quantidadeLiquida, Instant atualizadoEm) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador não pode ser nulo");
		this.usuario = Objects.requireNonNull(usuario, "O usuário é obrigatório");
		this.pedido = Objects.requireNonNull(pedido, "O pedido é obrigatório");
		this.carta = Objects.requireNonNull(carta, "A carta é obrigatória");
		this.colecao = Objects.requireNonNull(colecao, "A coleção opcional não pode ser nula");
		this.cor = normalizarOpcional(cor, TAMANHO_COR, "A cor");
		this.tipoCarta = normalizarOpcional(tipoCarta, TAMANHO_TIPO_CARTA, "O tipo de carta");
		this.raridade = normalizarOpcional(raridade, TAMANHO_RARIDADE, "A raridade");
		Objects.requireNonNull(precoUnitario, "O preço unitário é obrigatório");
		Validate.isTrue(precoUnitario.compareTo(BigDecimal.ZERO) >= 0, "O preço unitário não pode ser negativo");
		this.precoUnitario = precoUnitario.setScale(2, RoundingMode.HALF_UP);
		Validate.isTrue(quantidadeLiquida >= 0, "A quantidade líquida não pode ser negativa");
		this.quantidadeLiquida = quantidadeLiquida;
		this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "A data de atualização é obrigatória");
	}

	private static Optional<String> normalizarOpcional(Optional<String> valor, int tamanhoMaximo, String campo) {
		Objects.requireNonNull(valor, campo + " não pode ser nulo");
		return valor.map(String::trim).filter(v -> !v.isEmpty()).map(v -> {
			Validate.isTrue(v.length() <= tamanhoMaximo, "%s deve ter no máximo %d caracteres", campo,
					tamanhoMaximo);
			return v;
		});
	}

	public PerfilConsumoCarta adicionarQuantidade(int quantidade, Instant momento) {
		Validate.isTrue(quantidade >= 1, "A quantidade adicionada deve ser positiva");
		Objects.requireNonNull(momento, "O instante da atualização é obrigatório");
		return new PerfilConsumoCarta(identificador, usuario, pedido, carta, colecao, cor, tipoCarta, raridade,
				precoUnitario, Math.addExact(quantidadeLiquida, quantidade), momento);
	}

	public PerfilConsumoCarta reverterQuantidade(int quantidade, Instant momento) {
		Validate.isTrue(quantidade >= 1, "A quantidade revertida deve ser positiva");
		Objects.requireNonNull(momento, "O instante da atualização é obrigatório");
		int novaQuantidade = Math.max(0, quantidadeLiquida - quantidade);
		return new PerfilConsumoCarta(identificador, usuario, pedido, carta, colecao, cor, tipoCarta, raridade,
				precoUnitario, novaQuantidade, momento);
	}

	@Override
	public Optional<PerfilConsumoCartaIdentificador> getIdentificador() {
		return identificador;
	}

	public UsuarioIdentificador getUsuario() {
		return usuario;
	}

	public PedidoIdentificador getPedido() {
		return pedido;
	}

	public CartaIdentificador getCarta() {
		return carta;
	}

	public Optional<ColecaoIdentificador> getColecao() {
		return colecao;
	}

	public Optional<String> getCor() {
		return cor;
	}

	public Optional<String> getTipoCarta() {
		return tipoCarta;
	}

	public Optional<String> getRaridade() {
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

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (PerfilConsumoCarta) objeto;
		return quantidadeLiquida == outro.quantidadeLiquida && identificador.equals(outro.identificador)
				&& usuario.equals(outro.usuario) && pedido.equals(outro.pedido) && carta.equals(outro.carta)
				&& colecao.equals(outro.colecao) && cor.equals(outro.cor) && tipoCarta.equals(outro.tipoCarta)
				&& raridade.equals(outro.raridade) && precoUnitario.equals(outro.precoUnitario)
				&& atualizadoEm.equals(outro.atualizadoEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, usuario, pedido, carta, colecao, cor, tipoCarta, raridade, precoUnitario,
				quantidadeLiquida, atualizadoEm);
	}
}

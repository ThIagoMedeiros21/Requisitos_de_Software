package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Inscrição de um cliente na fila de aviso de um produto esgotado. A data e
 * hora da inscrição definem a ordem de atendimento (RN003); o empate é desfeito
 * pela ordem de gravação (identificador).
 */
public final class AvisoReposicao implements IAgregado<AvisoReposicaoId> {
	public static final String PRODUTO_NAO_ESGOTADO = "o produto não está esgotado";
	public static final String JA_INSCRITO = "o cliente já possui aviso para este produto";
	public static final String NAO_INSCRITO = "o cliente não possui aviso para este produto";

	private final Optional<AvisoReposicaoId> identificador;
	private final UsuarioIdentificador cliente;
	private final Sku produto;
	private final Instant inscritoEm;

	public AvisoReposicao(Optional<AvisoReposicaoId> identificador, UsuarioIdentificador cliente, Sku produto,
			Instant inscritoEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.cliente = Objects.requireNonNull(cliente, "O cliente do aviso é obrigatório");
		this.produto = Objects.requireNonNull(produto, "O produto do aviso é obrigatório");
		this.inscritoEm = Objects.requireNonNull(inscritoEm, "A data da inscrição é obrigatória");
	}

	/** RN001: só entra na fila quem pede aviso de produto esgotado com o Avise-me habilitado. */
	public static AvisoReposicao inscrever(UsuarioIdentificador cliente, ProdutoAvisavel produto, Instant agora) {
		Objects.requireNonNull(produto);
		Validate.isTrue(produto.aceitaAviso(), PRODUTO_NAO_ESGOTADO);
		return new AvisoReposicao(Optional.empty(), cliente, produto.sku(), agora);
	}

	public AvisoReposicao comIdentificador(AvisoReposicaoId novo) {
		Validate.validState(identificador.isEmpty(), "O aviso já tem identificador");
		return new AvisoReposicao(Optional.of(novo), cliente, produto, inscritoEm);
	}

	public boolean pertenceA(UsuarioIdentificador outro) {
		return cliente.equals(outro);
	}

	@Override
	public Optional<AvisoReposicaoId> getIdentificador() {
		return identificador;
	}

	public UsuarioIdentificador getCliente() {
		return cliente;
	}

	public Sku getProduto() {
		return produto;
	}

	public Instant getInscritoEm() {
		return inscritoEm;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		return objeto instanceof AvisoReposicao outro && identificador.isPresent()
				&& identificador.equals(outro.identificador);
	}

	@Override
	public int hashCode() {
		return identificador.map(AvisoReposicaoId::hashCode).orElseGet(() -> System.identityHashCode(this));
	}
}

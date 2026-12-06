package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.produto.OrigemReposicao;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * RN003: registro imutável de uma reposição que encontrou fila. Guarda a
 * quantidade reposta, quantos clientes foram atendidos e quantos continuaram na
 * fila. Não há operação de alteração, e o repositório não oferece uma.
 */
public final class LoteDisparo implements IAgregado<LoteDisparoId> {
	public static final String QUANTIDADE_NAO_POSITIVA = "A quantidade reposta deve ser maior que zero";
	public static final String ATENDIDOS_ACIMA_DA_REPOSICAO = "O lote não pode atender mais clientes do que as unidades repostas";

	private final Optional<LoteDisparoId> identificador;
	private final Sku produto;
	private final String produtoNome;
	private final OrigemReposicao origem;
	private final int quantidadeReposta;
	private final int atendidos;
	private final int restantesNaFila;
	private final Instant disparadoEm;

	public LoteDisparo(Optional<LoteDisparoId> identificador, Sku produto, String produtoNome, OrigemReposicao origem,
			int quantidadeReposta, int atendidos, int restantesNaFila, Instant disparadoEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.produto = Objects.requireNonNull(produto, "O produto do lote é obrigatório");
		this.produtoNome = Validate.notBlank(produtoNome, "O nome do produto do lote é obrigatório");
		this.origem = Objects.requireNonNull(origem, "A origem da reposição é obrigatória");
		Validate.isTrue(quantidadeReposta > 0, QUANTIDADE_NAO_POSITIVA);
		Validate.isTrue(atendidos >= 0 && restantesNaFila >= 0, "As contagens do lote não podem ser negativas");
		Validate.isTrue(atendidos <= quantidadeReposta, ATENDIDOS_ACIMA_DA_REPOSICAO);
		this.quantidadeReposta = quantidadeReposta;
		this.atendidos = atendidos;
		this.restantesNaFila = restantesNaFila;
		this.disparadoEm = Objects.requireNonNull(disparadoEm, "A data do disparo é obrigatória");
	}

	public static LoteDisparo registrar(ProdutoAvisavel produto, OrigemReposicao origem, int quantidadeReposta,
			int atendidos, int restantesNaFila, Instant agora) {
		Objects.requireNonNull(produto);
		return new LoteDisparo(Optional.empty(), produto.sku(), produto.nome(), origem, quantidadeReposta, atendidos,
				restantesNaFila, agora);
	}

	public LoteDisparo comIdentificador(LoteDisparoId novo) {
		Validate.validState(identificador.isEmpty(), "O lote já tem identificador");
		return new LoteDisparo(Optional.of(novo), produto, produtoNome, origem, quantidadeReposta, atendidos,
				restantesNaFila, disparadoEm);
	}

	/** Unidades da reposição que sobraram depois de atender a fila e ficaram livres para compra. */
	public int unidadesLivres() {
		return quantidadeReposta - atendidos;
	}

	@Override
	public Optional<LoteDisparoId> getIdentificador() {
		return identificador;
	}

	public Sku getProduto() {
		return produto;
	}

	public String getProdutoNome() {
		return produtoNome;
	}

	public OrigemReposicao getOrigem() {
		return origem;
	}

	public int getQuantidadeReposta() {
		return quantidadeReposta;
	}

	public int getAtendidos() {
		return atendidos;
	}

	public int getRestantesNaFila() {
		return restantesNaFila;
	}

	public Instant getDisparadoEm() {
		return disparadoEm;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		return objeto instanceof LoteDisparo outro && identificador.isPresent()
				&& identificador.equals(outro.identificador);
	}

	@Override
	public int hashCode() {
		return identificador.map(LoteDisparoId::hashCode).orElseGet(() -> System.identityHashCode(this));
	}
}

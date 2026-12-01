package com.cesar.tgchub.tcghub.dominio.loja.compra;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class TentativaPagamento implements IObjetoValor {
	private final TentativaPagamentoIdentificador identificador;
	private final MetodoPagamento metodo;
	private final BigDecimal valor;
	private final StatusTentativaPagamento status;
	private final Optional<String> referenciaExterna;
	private final Instant criadoEm;
	private final Optional<Instant> finalizadoEm;

	public TentativaPagamento(TentativaPagamentoIdentificador identificador, MetodoPagamento metodo, BigDecimal valor,
			StatusTentativaPagamento status, Optional<String> referenciaExterna, Instant criadoEm,
			Optional<Instant> finalizadoEm) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador da tentativa é obrigatório");
		this.metodo = Objects.requireNonNull(metodo, "O método de pagamento é obrigatório");
		Objects.requireNonNull(valor, "O valor da tentativa é obrigatório");
		Validate.isTrue(valor.compareTo(BigDecimal.ZERO) >= 0, "O valor da tentativa não pode ser negativo");
		this.valor = valor.setScale(2, RoundingMode.HALF_UP);
		this.status = Objects.requireNonNull(status, "O status da tentativa é obrigatório");
		Objects.requireNonNull(referenciaExterna, "A referência externa não pode ser nula");
		this.referenciaExterna = referenciaExterna.map(String::trim).filter(v -> !v.isEmpty());
		this.criadoEm = Objects.requireNonNull(criadoEm, "A data de criação da tentativa é obrigatória");
		this.finalizadoEm = Objects.requireNonNull(finalizadoEm, "A data de finalização não pode ser nula");
	}

	public TentativaPagamento aprovar(Optional<String> novaReferencia, Instant agora) {
		Objects.requireNonNull(novaReferencia, "A referência externa não pode ser nula");
		Objects.requireNonNull(agora, "O momento de aprovação é obrigatório");
		Validate.validState(status == StatusTentativaPagamento.PENDENTE,
				"Somente uma tentativa pendente pode ser aprovada");
		var ref = novaReferencia.map(String::trim).filter(v -> !v.isEmpty()).or(() -> referenciaExterna);
		return new TentativaPagamento(identificador, metodo, valor, StatusTentativaPagamento.APROVADA, ref, criadoEm,
				Optional.of(agora));
	}

	public TentativaPagamento recusar(Instant agora) {
		Objects.requireNonNull(agora, "O momento da recusa é obrigatório");
		Validate.validState(status == StatusTentativaPagamento.PENDENTE,
				"Somente uma tentativa pendente pode ser recusada");
		return new TentativaPagamento(identificador, metodo, valor, StatusTentativaPagamento.RECUSADA,
				referenciaExterna, criadoEm, Optional.of(agora));
	}

	public TentativaPagamento invalidar(Instant agora) {
		Objects.requireNonNull(agora, "O momento da invalidação é obrigatório");
		if (status == StatusTentativaPagamento.INVALIDADA) {
			return this;
		}
		Validate.validState(status == StatusTentativaPagamento.PENDENTE,
				"Somente uma tentativa pendente pode ser invalidada");
		return new TentativaPagamento(identificador, metodo, valor, StatusTentativaPagamento.INVALIDADA,
				referenciaExterna, criadoEm, Optional.of(agora));
	}

	public TentativaPagamentoIdentificador getIdentificador() {
		return identificador;
	}

	public MetodoPagamento getMetodo() {
		return metodo;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public StatusTentativaPagamento getStatus() {
		return status;
	}

	public Optional<String> getReferenciaExterna() {
		return referenciaExterna;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Optional<Instant> getFinalizadoEm() {
		return finalizadoEm;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (TentativaPagamento) objeto;
		return identificador.equals(outro.identificador) && metodo == outro.metodo && valor.equals(outro.valor)
				&& status == outro.status && referenciaExterna.equals(outro.referenciaExterna)
				&& criadoEm.equals(outro.criadoEm) && finalizadoEm.equals(outro.finalizadoEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, metodo, valor, status, referenciaExterna, criadoEm, finalizadoEm);
	}
}

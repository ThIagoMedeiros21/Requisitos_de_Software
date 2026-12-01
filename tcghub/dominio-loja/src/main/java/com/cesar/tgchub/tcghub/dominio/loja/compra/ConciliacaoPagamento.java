package com.cesar.tgchub.tcghub.dominio.loja.compra;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class ConciliacaoPagamento implements IObjetoValor {
	private final ConciliacaoPagamentoIdentificador identificador;
	private final Optional<TentativaPagamentoIdentificador> tentativa;
	private final MetodoPagamento metodo;
	private final BigDecimal valorRecebido;
	private final Optional<BigDecimal> valorEsperado;
	private final String motivo;
	private final StatusConciliacao status;
	private final Optional<String> referenciaExterna;
	private final Instant registradoEm;

	public ConciliacaoPagamento(ConciliacaoPagamentoIdentificador identificador,
			Optional<TentativaPagamentoIdentificador> tentativa, MetodoPagamento metodo, BigDecimal valorRecebido,
			Optional<BigDecimal> valorEsperado, String motivo, StatusConciliacao status,
			Optional<String> referenciaExterna, Instant registradoEm) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador da conciliação é obrigatório");
		this.tentativa = Objects.requireNonNull(tentativa, "A tentativa opcional não pode ser nula");
		this.metodo = Objects.requireNonNull(metodo, "O método de pagamento é obrigatório");
		Objects.requireNonNull(valorRecebido, "O valor recebido é obrigatório");
		Validate.isTrue(valorRecebido.compareTo(BigDecimal.ZERO) >= 0, "O valor recebido não pode ser negativo");
		this.valorRecebido = valorRecebido.setScale(2, RoundingMode.HALF_UP);
		Objects.requireNonNull(valorEsperado, "O valor esperado opcional não pode ser nulo");
		this.valorEsperado = valorEsperado.map(v -> {
			Validate.isTrue(v.compareTo(BigDecimal.ZERO) >= 0, "O valor esperado não pode ser negativo");
			return v.setScale(2, RoundingMode.HALF_UP);
		});
		Objects.requireNonNull(motivo, "O motivo da conciliação é obrigatório");
		var motivoLimpo = motivo.trim();
		Validate.notBlank(motivoLimpo, "O motivo da conciliação é obrigatório");
		this.motivo = motivoLimpo;
		this.status = Objects.requireNonNull(status, "O status da conciliação é obrigatório");
		Objects.requireNonNull(referenciaExterna, "A referência externa não pode ser nula");
		this.referenciaExterna = referenciaExterna.map(String::trim).filter(v -> !v.isEmpty());
		this.registradoEm = Objects.requireNonNull(registradoEm, "A data de registro é obrigatória");
	}

	public ConciliacaoPagamentoIdentificador getIdentificador() {
		return identificador;
	}

	public Optional<TentativaPagamentoIdentificador> getTentativa() {
		return tentativa;
	}

	public MetodoPagamento getMetodo() {
		return metodo;
	}

	public BigDecimal getValorRecebido() {
		return valorRecebido;
	}

	public Optional<BigDecimal> getValorEsperado() {
		return valorEsperado;
	}

	public String getMotivo() {
		return motivo;
	}

	public StatusConciliacao getStatus() {
		return status;
	}

	public Optional<String> getReferenciaExterna() {
		return referenciaExterna;
	}

	public Instant getRegistradoEm() {
		return registradoEm;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (ConciliacaoPagamento) objeto;
		return identificador.equals(outro.identificador) && tentativa.equals(outro.tentativa)
				&& metodo == outro.metodo && valorRecebido.equals(outro.valorRecebido)
				&& valorEsperado.equals(outro.valorEsperado) && motivo.equals(outro.motivo)
				&& status == outro.status && referenciaExterna.equals(outro.referenciaExterna)
				&& registradoEm.equals(outro.registradoEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, tentativa, metodo, valorRecebido, valorEsperado, motivo, status,
				referenciaExterna, registradoEm);
	}
}

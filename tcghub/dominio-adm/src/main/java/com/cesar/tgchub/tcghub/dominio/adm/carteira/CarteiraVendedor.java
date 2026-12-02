package com.cesar.tgchub.tcghub.dominio.adm.carteira;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Carteira do vendedor (RN006, RN007): recebe a custódia liberada na entrega e
 * devolve o valor no reembolso de pedido já entregue. Cada pedido gera no
 * máximo um lançamento de cada tipo, o que torna as operações idempotentes.
 * Imutável.
 */
public final class CarteiraVendedor implements IAgregado<CodigoCarteira> {
	private final CodigoCarteira codigo;
	private final BigDecimal saldo;
	private final List<LancamentoCarteira> lancamentos;

	public CarteiraVendedor(CodigoCarteira codigo, BigDecimal saldo, List<LancamentoCarteira> lancamentos) {
		this.codigo = Objects.requireNonNull(codigo, "O código da carteira é obrigatório");
		this.saldo = Objects.requireNonNull(saldo, "O saldo da carteira é obrigatório").setScale(2,
				RoundingMode.HALF_UP);
		this.lancamentos = List.copyOf(Objects.requireNonNull(lancamentos));
	}

	/** Carteira nova, sem saldo. */
	public static CarteiraVendedor abrir(CodigoCarteira codigo) {
		return new CarteiraVendedor(codigo, BigDecimal.ZERO, List.of());
	}

	/** RN007: a entrega libera a custódia do pedido para a carteira. */
	public CarteiraVendedor creditarEntrega(String pedido, BigDecimal valor, Instant agora) {
		return lancar(new LancamentoCarteira(TipoLancamentoCarteira.CREDITO_ENTREGA, valor, pedido, agora));
	}

	/** RN006: o reembolso de pedido entregue devolve ao comprador o valor que estava com o vendedor. */
	public CarteiraVendedor debitarReembolso(String pedido, BigDecimal valor, Instant agora) {
		return lancar(new LancamentoCarteira(TipoLancamentoCarteira.DEBITO_REEMBOLSO, valor, pedido, agora));
	}

	private CarteiraVendedor lancar(LancamentoCarteira lancamento) {
		if (possuiLancamento(lancamento.tipo(), lancamento.pedido())) {
			return this;
		}
		var novos = new ArrayList<>(lancamentos);
		novos.add(lancamento);
		return new CarteiraVendedor(codigo, saldo.add(lancamento.efeito()), novos);
	}

	public boolean possuiLancamento(TipoLancamentoCarteira tipo, String pedido) {
		return lancamentos.stream().anyMatch(l -> l.tipo() == tipo && l.pedido().equals(pedido));
	}

	@Override
	public Optional<CodigoCarteira> getIdentificador() {
		return Optional.of(codigo);
	}

	public CodigoCarteira getCodigo() {
		return codigo;
	}

	public BigDecimal getSaldo() {
		return saldo;
	}

	public List<LancamentoCarteira> getLancamentos() {
		return lancamentos;
	}
}

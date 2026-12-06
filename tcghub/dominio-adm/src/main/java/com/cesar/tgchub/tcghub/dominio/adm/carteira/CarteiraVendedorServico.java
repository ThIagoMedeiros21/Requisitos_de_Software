package com.cesar.tgchub.tcghub.dominio.adm.carteira;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.function.UnaryOperator;

import com.cesar.tgchub.tcghub.dominio.adm.carteira.spi.ICarteiraVendedorRepositorio;

/**
 * Movimenta a carteira única do vendedor (decisão D5), abrindo-a na primeira
 * movimentação. É chamado pelos serviços de pedido dentro da mesma transação
 * da alteração do pedido (RN007).
 */
public final class CarteiraVendedorServico {
	private final ICarteiraVendedorRepositorio repositorio;

	public CarteiraVendedorServico(ICarteiraVendedorRepositorio repositorio) {
		this.repositorio = Objects.requireNonNull(repositorio);
	}

	public CarteiraVendedor consultar() {
		return repositorio.existePorIdentificador(CodigoCarteira.PRINCIPAL)
				? repositorio.buscarPorIdentificador(CodigoCarteira.PRINCIPAL)
				: CarteiraVendedor.abrir(CodigoCarteira.PRINCIPAL);
	}

	public CarteiraVendedor creditarEntrega(String pedido, BigDecimal valor, Instant agora) {
		return movimentar(carteira -> carteira.creditarEntrega(pedido, valor, agora));
	}

	public CarteiraVendedor debitarReembolso(String pedido, BigDecimal valor, Instant agora) {
		return movimentar(carteira -> carteira.debitarReembolso(pedido, valor, agora));
	}

	private CarteiraVendedor movimentar(UnaryOperator<CarteiraVendedor> movimento) {
		var existe = repositorio.existePorIdentificador(CodigoCarteira.PRINCIPAL);
		var atual = existe ? repositorio.buscarPorIdentificador(CodigoCarteira.PRINCIPAL)
				: CarteiraVendedor.abrir(CodigoCarteira.PRINCIPAL);
		var nova = movimento.apply(atual);
		if (nova == atual) {
			return atual;
		}
		if (existe) {
			repositorio.alterar(nova);
			return nova;
		}
		return repositorio.incluir(nova);
	}
}

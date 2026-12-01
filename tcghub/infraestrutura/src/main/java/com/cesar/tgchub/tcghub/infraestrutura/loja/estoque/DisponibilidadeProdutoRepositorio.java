package com.cesar.tgchub.tcghub.infraestrutura.loja.estoque;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProduto;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProdutoServico;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.ReservaEstoque;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class DisponibilidadeProdutoRepositorio extends
		AgregadoRepositorioAbstrato<DisponibilidadeProdutoIdentificador, DisponibilidadeProduto, Long, DisponibilidadeProdutoJpa>
		implements IDisponibilidadeProdutoRepositorio {
	private final IDisponibilidadeProdutoRepositorioJpa repositorioJpa;
	private final @Nullable TransactionTemplate transactionTemplate;

	public DisponibilidadeProdutoRepositorio(IDisponibilidadeProdutoRepositorioJpa repositorioJpa) {
		super(repositorioJpa, DisponibilidadeProdutoServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transactionTemplate = null;
	}

	public DisponibilidadeProdutoRepositorio(IDisponibilidadeProdutoRepositorioJpa repositorioJpa,
			PlatformTransactionManager transactionManager) {
		super(repositorioJpa, DisponibilidadeProdutoServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transactionTemplate = new TransactionTemplate(Objects.requireNonNull(transactionManager));
	}

	@Override
	public void alterar(DisponibilidadeProduto agregado) {
		Objects.requireNonNull(agregado);
		if (transactionTemplate != null) {
			transactionTemplate.executeWithoutResult(status -> super.alterar(agregado));
			return;
		}
		super.alterar(agregado);
	}

	@Override
	protected DisponibilidadeProdutoJpa paraJpa(DisponibilidadeProduto agregado) {
		Objects.requireNonNull(agregado);

		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		if (identificador != null) {
			var existente = repositorioJpa.findById(identificador).orElseThrow(
					() -> new AgregadoInexistenteExcecao(
							DisponibilidadeProdutoServico.IDENTIFICADOR_INEXISTENTE_MODELO
									.formatted(agregado.getIdentificador().orElseThrow())));
			existente.getReservas().clear();
			repositorioJpa.flush();
			existente.atualizarDados(agregado.getQuantidadeTotal(), agregado.getReservas());
			return existente;
		}

		var entidade = new DisponibilidadeProdutoJpa(null, agregado.getProduto().toString(),
				agregado.getQuantidadeTotal());
		entidade.substituirReservas(agregado.getReservas());
		return entidade;
	}

	@Override
	protected DisponibilidadeProduto paraAgregado(DisponibilidadeProdutoJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var identificador = new DisponibilidadeProdutoIdentificador(
				Objects.requireNonNull(agregadoJpa.getIdentificador()).toString());
		var reservas = agregadoJpa.getReservas().stream()
				.map(r -> new ReservaEstoque(new PedidoIdentificador(r.getPedido()), r.getQuantidade(), r.getStatus(),
						r.getExpiraEm()))
				.toList();
		return new DisponibilidadeProduto(Optional.of(identificador),
				new ProdutoIdentificador(agregadoJpa.getProduto()), agregadoJpa.getQuantidadeTotal(), reservas);
	}

	@Override
	protected Long paraIdentificadorJpa(DisponibilidadeProdutoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).orElseThrow(() -> new AgregadoInexistenteExcecao(
				DisponibilidadeProdutoServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	private static Optional<Long> converter(DisponibilidadeProdutoIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(DisponibilidadeProdutoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public boolean existePorProduto(ProdutoIdentificador produto) {
		Objects.requireNonNull(produto);
		return repositorioJpa.existsByProduto(produto.toString());
	}

	@Override
	public DisponibilidadeProduto buscarPorProduto(ProdutoIdentificador produto) {
		Objects.requireNonNull(produto);
		return repositorioJpa.findByProduto(produto.toString()).map(this::paraAgregado)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						DisponibilidadeProdutoServico.PRODUTO_INEXISTENTE_MODELO.formatted(produto)));
	}
}

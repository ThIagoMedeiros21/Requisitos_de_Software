package com.cesar.tgchub.tcghub.infraestrutura.loja.carrinho;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.Carrinho;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.CarrinhoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.CarrinhoServico;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.ItemCarrinho;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.spi.ICarrinhoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class CarrinhoRepositorio extends AgregadoRepositorioAbstrato<CarrinhoIdentificador, Carrinho, Long, CarrinhoJpa>
		implements ICarrinhoRepositorio {
	private final ICarrinhoRepositorioJpa repositorioJpa;
	private final @Nullable TransactionTemplate transactionTemplate;

	public CarrinhoRepositorio(ICarrinhoRepositorioJpa repositorioJpa) {
		super(repositorioJpa, CarrinhoServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transactionTemplate = null;
	}

	public CarrinhoRepositorio(ICarrinhoRepositorioJpa repositorioJpa, PlatformTransactionManager transactionManager) {
		super(repositorioJpa, CarrinhoServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transactionTemplate = new TransactionTemplate(Objects.requireNonNull(transactionManager));
	}

	@Override
	public void alterar(Carrinho agregado) {
		Objects.requireNonNull(agregado);
		if (transactionTemplate != null) {
			transactionTemplate.executeWithoutResult(status -> super.alterar(agregado));
			return;
		}
		super.alterar(agregado);
	}

	@Override
	protected CarrinhoJpa paraJpa(Carrinho agregado) {
		Objects.requireNonNull(agregado);

		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		if (identificador != null) {
			var existente = repositorioJpa.findById(identificador).orElseThrow(
					() -> new AgregadoInexistenteExcecao(
							CarrinhoServico.IDENTIFICADOR_INEXISTENTE_MODELO
									.formatted(agregado.getIdentificador().orElseThrow())));
			existente.getItens().clear();
			repositorioJpa.flush();
			existente.atualizarDados(agregado.getAtualizadoEm(), agregado.getItens());
			return existente;
		}

		var entidade = new CarrinhoJpa(null, agregado.getUsuario().toString(), agregado.getAtualizadoEm());
		entidade.substituirItens(agregado.getItens());
		return entidade;
	}

	@Override
	protected Carrinho paraAgregado(CarrinhoJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var identificador = new CarrinhoIdentificador(
				Objects.requireNonNull(agregadoJpa.getIdentificador()).toString());
		var itens = agregadoJpa.getItens().stream()
				.map(item -> new ItemCarrinho(new ProdutoIdentificador(item.getProduto()), item.getQuantidade()))
				.toList();
		return new Carrinho(Optional.of(identificador), new UsuarioIdentificador(agregadoJpa.getUsuario()), itens,
				agregadoJpa.getAtualizadoEm());
	}

	@Override
	protected Long paraIdentificadorJpa(CarrinhoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).orElseThrow(() -> new AgregadoInexistenteExcecao(
				CarrinhoServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	private static Optional<Long> converter(CarrinhoIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(CarrinhoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public boolean existePorUsuario(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario);
		return repositorioJpa.existsByUsuario(usuario.toString());
	}

	@Override
	public Carrinho buscarPorUsuario(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario);
		return repositorioJpa.findByUsuario(usuario.toString()).map(this::paraAgregado)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						CarrinhoServico.CARRINHO_INEXISTENTE_MODELO.formatted(usuario)));
	}
}

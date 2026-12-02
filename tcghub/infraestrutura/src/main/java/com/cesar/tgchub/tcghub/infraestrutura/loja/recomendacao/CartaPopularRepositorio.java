package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.CartaPopular;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.CartaPopularIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.ICartaPopularRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class CartaPopularRepositorio
		extends AgregadoRepositorioAbstrato<CartaPopularIdentificador, CartaPopular, Long, CartaPopularJpa>
		implements ICartaPopularRepositorio {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe carta popular com o identificador %s";

	private final ICartaPopularRepositorioJpa repositorioJpa;

	public CartaPopularRepositorio(ICartaPopularRepositorioJpa repositorioJpa) {
		super(repositorioJpa, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected CartaPopularJpa paraJpa(CartaPopular agregado) {
		Objects.requireNonNull(agregado);

		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		if (identificador != null) {
			var existente = repositorioJpa.findById(identificador).orElseThrow(
					() -> new AgregadoInexistenteExcecao(
							IDENTIFICADOR_INEXISTENTE_MODELO.formatted(agregado.getIdentificador().orElseThrow())));
			existente.atualizar(agregado.getCarta().toString(), agregado.getPosicao(), agregado.isAtivo(),
					agregado.getAtualizadoEm());
			return existente;
		}

		return new CartaPopularJpa(null, agregado.getCarta().toString(), agregado.getPosicao(), agregado.isAtivo(),
				agregado.getAtualizadoEm());
	}

	@Override
	protected CartaPopular paraAgregado(CartaPopularJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var id = new CartaPopularIdentificador(Objects.requireNonNull(agregadoJpa.getIdentificador()).toString());
		return new CartaPopular(Optional.of(id), new CartaIdentificador(agregadoJpa.getCarta()),
				agregadoJpa.getPosicao(), agregadoJpa.isAtivo(), agregadoJpa.getAtualizadoEm());
	}

	@Override
	protected Long paraIdentificadorJpa(CartaPopularIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).orElseThrow(
				() -> new AgregadoInexistenteExcecao(IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	private static Optional<Long> converter(CartaPopularIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(CartaPopularIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public List<CartaPopular> listarAtivasOrdenadas() {
		return repositorioJpa.findByAtivoTrueOrderByPosicaoAsc().stream().map(this::paraAgregado).toList();
	}

	@Override
	public boolean existePorCarta(CartaIdentificador carta) {
		Objects.requireNonNull(carta);
		return repositorioJpa.existsByCarta(carta.toString());
	}
}

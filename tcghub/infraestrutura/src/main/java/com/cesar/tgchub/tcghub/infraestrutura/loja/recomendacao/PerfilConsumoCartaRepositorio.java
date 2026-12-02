package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PerfilConsumoCarta;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PerfilConsumoCartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IPerfilConsumoCartaRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class PerfilConsumoCartaRepositorio
		extends AgregadoRepositorioAbstrato<PerfilConsumoCartaIdentificador, PerfilConsumoCarta, Long, PerfilConsumoCartaJpa>
		implements IPerfilConsumoCartaRepositorio {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe perfil de consumo com o identificador %s";
	public static final String CHAVE_INEXISTENTE_MODELO = "Não existe perfil de consumo para usuário %s, pedido %s e carta %s";

	private final IPerfilConsumoCartaRepositorioJpa repositorioJpa;

	public PerfilConsumoCartaRepositorio(IPerfilConsumoCartaRepositorioJpa repositorioJpa) {
		super(repositorioJpa, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected PerfilConsumoCartaJpa paraJpa(PerfilConsumoCarta agregado) {
		Objects.requireNonNull(agregado);

		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		if (identificador != null) {
			var existente = repositorioJpa.findById(identificador).orElseThrow(
					() -> new AgregadoInexistenteExcecao(
							IDENTIFICADOR_INEXISTENTE_MODELO.formatted(agregado.getIdentificador().orElseThrow())));
			existente.atualizar(agregado.getColecao().map(Object::toString).orElse(null),
					agregado.getCor().orElse(null), agregado.getTipoCarta().orElse(null),
					agregado.getRaridade().orElse(null), agregado.getPrecoUnitario(),
					agregado.getQuantidadeLiquida(), agregado.getAtualizadoEm());
			return existente;
		}

		return new PerfilConsumoCartaJpa(null, agregado.getUsuario().toString(), agregado.getPedido().toString(),
				agregado.getCarta().toString(), agregado.getColecao().map(Object::toString).orElse(null),
				agregado.getCor().orElse(null), agregado.getTipoCarta().orElse(null),
				agregado.getRaridade().orElse(null), agregado.getPrecoUnitario(), agregado.getQuantidadeLiquida(),
				agregado.getAtualizadoEm());
	}

	@Override
	protected PerfilConsumoCarta paraAgregado(PerfilConsumoCartaJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var id = new PerfilConsumoCartaIdentificador(
				Objects.requireNonNull(agregadoJpa.getIdentificador()).toString());
		return new PerfilConsumoCarta(Optional.of(id), new UsuarioIdentificador(agregadoJpa.getUsuario()),
				new PedidoIdentificador(agregadoJpa.getPedido()), new CartaIdentificador(agregadoJpa.getCarta()),
				Optional.ofNullable(agregadoJpa.getColecao()).map(ColecaoIdentificador::new),
				Optional.ofNullable(agregadoJpa.getCor()), Optional.ofNullable(agregadoJpa.getTipoCarta()),
				Optional.ofNullable(agregadoJpa.getRaridade()), agregadoJpa.getPrecoUnitario(),
				agregadoJpa.getQuantidadeLiquida(), agregadoJpa.getAtualizadoEm());
	}

	@Override
	protected Long paraIdentificadorJpa(PerfilConsumoCartaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).orElseThrow(
				() -> new AgregadoInexistenteExcecao(IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	private static Optional<Long> converter(PerfilConsumoCartaIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(PerfilConsumoCartaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public List<PerfilConsumoCarta> listarPorUsuario(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario);
		return repositorioJpa.findByUsuarioOrderByAtualizadoEmDesc(usuario.toString()).stream()
				.map(this::paraAgregado)
				.toList();
	}

	@Override
	public boolean existePorChave(UsuarioIdentificador usuario, PedidoIdentificador pedido, CartaIdentificador carta) {
		Objects.requireNonNull(usuario);
		Objects.requireNonNull(pedido);
		Objects.requireNonNull(carta);
		return repositorioJpa.existsByUsuarioAndPedidoAndCarta(usuario.toString(), pedido.toString(),
				carta.toString());
	}

	@Override
	public PerfilConsumoCarta buscarPorChave(UsuarioIdentificador usuario, PedidoIdentificador pedido,
			CartaIdentificador carta) {
		Objects.requireNonNull(usuario);
		Objects.requireNonNull(pedido);
		Objects.requireNonNull(carta);
		return repositorioJpa
				.findByUsuarioAndPedidoAndCarta(usuario.toString(), pedido.toString(), carta.toString())
				.map(this::paraAgregado)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						CHAVE_INEXISTENTE_MODELO.formatted(usuario, pedido, carta)));
	}
}

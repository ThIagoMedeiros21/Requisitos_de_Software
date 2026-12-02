package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.EventoPerfilRecomendacao;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.EventoPerfilRecomendacaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IEventoPerfilRecomendacaoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class EventoPerfilRecomendacaoRepositorio extends
		AgregadoRepositorioAbstrato<EventoPerfilRecomendacaoIdentificador, EventoPerfilRecomendacao, Long, EventoPerfilRecomendacaoJpa>
		implements IEventoPerfilRecomendacaoRepositorio {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe evento de perfil de recomendação com o identificador %s";

	private final IEventoPerfilRecomendacaoRepositorioJpa repositorioJpa;

	public EventoPerfilRecomendacaoRepositorio(IEventoPerfilRecomendacaoRepositorioJpa repositorioJpa) {
		super(repositorioJpa, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected EventoPerfilRecomendacaoJpa paraJpa(EventoPerfilRecomendacao agregado) {
		Objects.requireNonNull(agregado);
		return new EventoPerfilRecomendacaoJpa(
				agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null), agregado.getEventoId(),
				agregado.getTipoEvento(), agregado.getUsuario().toString(), agregado.getPedido().toString(),
				agregado.getCarta().map(Object::toString).orElse(null), agregado.getQuantidade(),
				agregado.getProcessadoEm());
	}

	@Override
	protected EventoPerfilRecomendacao paraAgregado(EventoPerfilRecomendacaoJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var id = new EventoPerfilRecomendacaoIdentificador(
				Objects.requireNonNull(agregadoJpa.getIdentificador()).toString());
		return new EventoPerfilRecomendacao(Optional.of(id), agregadoJpa.getEventoId(), agregadoJpa.getTipoEvento(),
				new UsuarioIdentificador(agregadoJpa.getUsuario()), new PedidoIdentificador(agregadoJpa.getPedido()),
				Optional.ofNullable(agregadoJpa.getCarta()).map(CartaIdentificador::new), agregadoJpa.getQuantidade(),
				agregadoJpa.getProcessadoEm());
	}

	@Override
	protected Long paraIdentificadorJpa(EventoPerfilRecomendacaoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).orElseThrow(
				() -> new AgregadoInexistenteExcecao(IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	private static Optional<Long> converter(EventoPerfilRecomendacaoIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(EventoPerfilRecomendacaoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public boolean existePorEventoId(String eventoId) {
		Objects.requireNonNull(eventoId);
		return repositorioJpa.existsByEventoId(eventoId);
	}
}

package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.CorId;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.FaixaPreco;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PreferenciasUsuario;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PreferenciasUsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PreferenciasUsuarioServico;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.RaridadeId;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.TipoCartaId;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IPreferenciasUsuarioRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class PreferenciasUsuarioRepositorio extends
		AgregadoRepositorioAbstrato<PreferenciasUsuarioIdentificador, PreferenciasUsuario, Long, PreferenciasUsuarioJpa>
		implements IPreferenciasUsuarioRepositorio {
	private final IPreferenciasUsuarioRepositorioJpa repositorioJpa;
	private final @Nullable TransactionTemplate transactionTemplate;

	public PreferenciasUsuarioRepositorio(IPreferenciasUsuarioRepositorioJpa repositorioJpa) {
		super(repositorioJpa, PreferenciasUsuarioServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transactionTemplate = null;
	}

	public PreferenciasUsuarioRepositorio(IPreferenciasUsuarioRepositorioJpa repositorioJpa,
			PlatformTransactionManager transactionManager) {
		super(repositorioJpa, PreferenciasUsuarioServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transactionTemplate = new TransactionTemplate(Objects.requireNonNull(transactionManager));
	}

	@Override
	public PreferenciasUsuario incluir(PreferenciasUsuario agregado) {
		Objects.requireNonNull(agregado);
		if (transactionTemplate != null) {
			return Objects.requireNonNull(transactionTemplate.execute(status -> super.incluir(agregado)));
		}
		return super.incluir(agregado);
	}

	@Override
	public void alterar(PreferenciasUsuario agregado) {
		Objects.requireNonNull(agregado);
		if (transactionTemplate != null) {
			transactionTemplate.executeWithoutResult(status -> super.alterar(agregado));
			return;
		}
		super.alterar(agregado);
	}

	@Override
	public void excluir(PreferenciasUsuarioIdentificador identificador) {
		Objects.requireNonNull(identificador);
		if (transactionTemplate != null) {
			transactionTemplate.executeWithoutResult(status -> super.excluir(identificador));
			return;
		}
		super.excluir(identificador);
	}

	@Override
	public PreferenciasUsuario buscarPorIdentificador(PreferenciasUsuarioIdentificador identificador) {
		Objects.requireNonNull(identificador);
		if (transactionTemplate != null) {
			return Objects
					.requireNonNull(transactionTemplate.execute(status -> super.buscarPorIdentificador(identificador)));
		}
		return super.buscarPorIdentificador(identificador);
	}

	@Override
	public boolean existePorIdentificador(PreferenciasUsuarioIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public boolean existePorUsuario(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario);
		return repositorioJpa.existsByUsuario(usuario.toString());
	}

	@Override
	public PreferenciasUsuario buscarPorUsuario(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario);
		if (transactionTemplate != null) {
			return Objects.requireNonNull(transactionTemplate.execute(status -> buscarPorUsuarioInterno(usuario)));
		}
		return buscarPorUsuarioInterno(usuario);
	}

	private PreferenciasUsuario buscarPorUsuarioInterno(UsuarioIdentificador usuario) {
		return repositorioJpa.findByUsuario(usuario.toString()).map(this::paraAgregado)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						PreferenciasUsuarioServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(usuario)));
	}

	@Override
	protected PreferenciasUsuarioJpa paraJpa(PreferenciasUsuario agregado) {
		Objects.requireNonNull(agregado);

		var precoMinimo = agregado.getFaixaPreco().map(FaixaPreco::getMinimo).orElse(null);
		var precoMaximo = agregado.getFaixaPreco().map(FaixaPreco::getMaximo).orElse(null);
		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);

		if (identificador != null) {
			var existente = repositorioJpa.findById(identificador).orElseThrow(
					() -> new AgregadoInexistenteExcecao(
							PreferenciasUsuarioServico.IDENTIFICADOR_INEXISTENTE_MODELO
									.formatted(agregado.getIdentificador().orElseThrow())));
			existente.getColecoes().clear();
			existente.getCores().clear();
			existente.getTipos().clear();
			existente.getRaridades().clear();
			repositorioJpa.flush();
			existente.atualizarDados(precoMinimo, precoMaximo, agregado.getAtualizadoEm(), agregado.getColecoes(),
					agregado.getCores(), agregado.getTipos(), agregado.getRaridades());
			return existente;
		}

		var entidade = new PreferenciasUsuarioJpa(null, agregado.getUsuario().toString(), precoMinimo, precoMaximo,
				agregado.getCriadoEm(), agregado.getAtualizadoEm());
		entidade.substituirFilhos(agregado.getColecoes(), agregado.getCores(), agregado.getTipos(),
				agregado.getRaridades());
		return entidade;
	}

	@Override
	protected PreferenciasUsuario paraAgregado(PreferenciasUsuarioJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var identificador = new PreferenciasUsuarioIdentificador(
				Objects.requireNonNull(agregadoJpa.getIdentificador()).toString());
		var usuario = new UsuarioIdentificador(agregadoJpa.getUsuario());
		var colecoes = agregadoJpa.getColecoes().stream()
				.map(c -> new ColecaoIdentificador(c.getColecao()))
				.toList();
		var cores = agregadoJpa.getCores().stream()
				.map(c -> new CorId(c.getCor()))
				.toList();
		var tipos = agregadoJpa.getTipos().stream()
				.map(t -> new TipoCartaId(t.getTipoCarta()))
				.toList();
		var raridades = agregadoJpa.getRaridades().stream()
				.map(r -> new RaridadeId(r.getRaridade()))
				.toList();
		var faixa = FaixaPreco.deOpcionais(agregadoJpa.getPrecoMinimo(), agregadoJpa.getPrecoMaximo());

		return new PreferenciasUsuario(Optional.of(identificador), usuario, colecoes, cores, tipos, raridades, faixa,
				agregadoJpa.getCriadoEm(), agregadoJpa.getAtualizadoEm());
	}

	@Override
	protected Long paraIdentificadorJpa(PreferenciasUsuarioIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).orElseThrow(() -> new AgregadoInexistenteExcecao(
				PreferenciasUsuarioServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	private static Optional<Long> converter(PreferenciasUsuarioIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}
}

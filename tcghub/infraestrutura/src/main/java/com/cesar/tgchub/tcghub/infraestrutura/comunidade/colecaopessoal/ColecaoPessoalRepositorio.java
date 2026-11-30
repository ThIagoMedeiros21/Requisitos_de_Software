package com.cesar.tgchub.tcghub.infraestrutura.comunidade.colecaopessoal;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoalIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoalServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ItemColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.IColecaoPessoalRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class ColecaoPessoalRepositorio
		extends AgregadoRepositorioAbstrato<ColecaoPessoalIdentificador, ColecaoPessoal, Long, ColecaoPessoalJpa>
		implements IColecaoPessoalRepositorio {
	private final IColecaoPessoalRepositorioJpa repositorioJpa;
	private final @Nullable TransactionTemplate transactionTemplate;

	public ColecaoPessoalRepositorio(IColecaoPessoalRepositorioJpa repositorioJpa) {
		super(repositorioJpa, ColecaoPessoalServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transactionTemplate = null;
	}

	public ColecaoPessoalRepositorio(IColecaoPessoalRepositorioJpa repositorioJpa,
			PlatformTransactionManager transactionManager) {
		super(repositorioJpa, ColecaoPessoalServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transactionTemplate = new TransactionTemplate(Objects.requireNonNull(transactionManager));
	}

	@Override
	public void alterar(ColecaoPessoal agregado) {
		Objects.requireNonNull(agregado);
		if (transactionTemplate != null) {
			transactionTemplate.executeWithoutResult(status -> super.alterar(agregado));
			return;
		}
		super.alterar(agregado);
	}

	@Override
	protected ColecaoPessoalJpa paraJpa(ColecaoPessoal agregado) {
		Objects.requireNonNull(agregado);

		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		if (identificador != null) {
			var existente = repositorioJpa.findById(identificador).orElseThrow(
					() -> new AgregadoInexistenteExcecao(ColecaoPessoalServico.IDENTIFICADOR_INEXISTENTE_MODELO
							.formatted(agregado.getIdentificador().orElseThrow())));
			existente.getItens().clear();
			repositorioJpa.flush();
			existente.atualizarDados(agregado.isResumoPublico(), agregado.getAtualizadoEm(), agregado.getItens());
			return existente;
		}

		var entidade = new ColecaoPessoalJpa(null, agregado.getUsuario().toString(), agregado.isResumoPublico(),
				agregado.getCriadoEm(), agregado.getAtualizadoEm());
		entidade.substituirItens(agregado.getItens());
		return entidade;
	}

	@Override
	protected ColecaoPessoal paraAgregado(ColecaoPessoalJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var identificador = new ColecaoPessoalIdentificador(
				Objects.requireNonNull(agregadoJpa.getIdentificador()).toString());
		var itens = agregadoJpa.getItens().stream()
				.map(item -> new ItemColecaoPessoal(new CartaIdentificador(item.getCarta()), item.getIdioma(),
						item.getCondicao(), item.getQuantidade(), Optional.ofNullable(item.getObservacoes()),
						item.getCriadoEm(), item.getAtualizadoEm()))
				.toList();
		return new ColecaoPessoal(Optional.of(identificador), new UsuarioIdentificador(agregadoJpa.getUsuario()),
				agregadoJpa.isResumoPublico(), itens, agregadoJpa.getCriadoEm(), agregadoJpa.getAtualizadoEm());
	}

	@Override
	protected Long paraIdentificadorJpa(ColecaoPessoalIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador).orElseThrow(() -> {
			var mensagem = ColecaoPessoalServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador);
			return new AgregadoInexistenteExcecao(mensagem);
		});
	}

	private static Optional<Long> converter(ColecaoPessoalIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(ColecaoPessoalIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public boolean existePorUsuario(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario);
		return repositorioJpa.existsByUsuario(usuario.toString());
	}

	@Override
	public ColecaoPessoal buscarPorUsuario(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario);
		return repositorioJpa.findByUsuario(usuario.toString()).map(this::paraAgregado).orElseThrow(
				() -> new AgregadoInexistenteExcecao(ColecaoPessoalServico.COLECAO_INEXISTENTE_MODELO.formatted(usuario)));
	}
}

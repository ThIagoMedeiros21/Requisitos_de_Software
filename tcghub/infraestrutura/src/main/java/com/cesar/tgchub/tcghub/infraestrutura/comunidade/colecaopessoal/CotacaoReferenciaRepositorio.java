package com.cesar.tgchub.tcghub.infraestrutura.comunidade.colecaopessoal;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CondicaoCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CotacaoReferencia;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CotacaoReferenciaIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CotacaoReferenciaServico;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.IdiomaCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICotacaoReferenciaRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class CotacaoReferenciaRepositorio
		extends AgregadoRepositorioAbstrato<CotacaoReferenciaIdentificador, CotacaoReferencia, Long, CotacaoReferenciaJpa>
		implements ICotacaoReferenciaRepositorio {
	private final ICotacaoReferenciaRepositorioJpa repositorioJpa;

	public CotacaoReferenciaRepositorio(ICotacaoReferenciaRepositorioJpa repositorioJpa) {
		super(repositorioJpa, CotacaoReferenciaServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected CotacaoReferenciaJpa paraJpa(CotacaoReferencia agregado) {
		Objects.requireNonNull(agregado);

		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		if (identificador != null) {
			var existente = repositorioJpa.findById(identificador).orElseThrow(
					() -> new AgregadoInexistenteExcecao(CotacaoReferenciaServico.IDENTIFICADOR_INEXISTENTE_MODELO
							.formatted(agregado.getIdentificador().orElseThrow())));
			existente.atualizarDados(agregado.getValorReferencia(), agregado.getAtualizadoEm());
			return existente;
		}

		return new CotacaoReferenciaJpa(null, agregado.getCarta().toString(), agregado.getIdioma(),
				agregado.getCondicao(), agregado.getValorReferencia(), agregado.getAtualizadoEm());
	}

	@Override
	protected CotacaoReferencia paraAgregado(CotacaoReferenciaJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var identificador = new CotacaoReferenciaIdentificador(
				Objects.requireNonNull(agregadoJpa.getIdentificador()).toString());
		return new CotacaoReferencia(Optional.of(identificador), new CartaIdentificador(agregadoJpa.getCarta()),
				agregadoJpa.getIdioma(), agregadoJpa.getCondicao(), agregadoJpa.getValorReferencia(),
				agregadoJpa.getAtualizadoEm());
	}

	@Override
	protected Long paraIdentificadorJpa(CotacaoReferenciaIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador).orElseThrow(() -> {
			var mensagem = CotacaoReferenciaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador);
			return new AgregadoInexistenteExcecao(mensagem);
		});
	}

	private static Optional<Long> converter(CotacaoReferenciaIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(CotacaoReferenciaIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public boolean existePorChave(CartaIdentificador carta, IdiomaCarta idioma, CondicaoCarta condicao) {
		Objects.requireNonNull(carta);
		Objects.requireNonNull(idioma);
		Objects.requireNonNull(condicao);

		return repositorioJpa.existsByCartaAndIdiomaAndCondicao(carta.toString(), idioma, condicao);
	}

	@Override
	public boolean existePorChave(CartaIdentificador carta, IdiomaCarta idioma, CondicaoCarta condicao,
			Optional<CotacaoReferenciaIdentificador> identificadorIgnorado) {
		Objects.requireNonNull(carta);
		Objects.requireNonNull(idioma);
		Objects.requireNonNull(condicao);
		Objects.requireNonNull(identificadorIgnorado);

		var ignoradoJpa = identificadorIgnorado.map(this::paraIdentificadorJpa).orElse(null);
		return repositorioJpa.existePorChaveIgnorandoIdentificador(carta.toString(), idioma, condicao, ignoradoJpa);
	}

	@Override
	public CotacaoReferencia buscarPorChave(CartaIdentificador carta, IdiomaCarta idioma, CondicaoCarta condicao) {
		Objects.requireNonNull(carta);
		Objects.requireNonNull(idioma);
		Objects.requireNonNull(condicao);

		return repositorioJpa.findByCartaAndIdiomaAndCondicao(carta.toString(), idioma, condicao)
				.map(this::paraAgregado)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(CotacaoReferenciaServico.CHAVE_INEXISTENTE_MODELO
						.formatted(carta, idioma.getRotulo(), condicao.getRotulo())));
	}

	@Override
	public List<CotacaoReferencia> listarTodas() {
		return repositorioJpa.findAllByOrderByCartaAscIdiomaAscCondicaoAsc().stream().map(this::paraAgregado).toList();
	}
}

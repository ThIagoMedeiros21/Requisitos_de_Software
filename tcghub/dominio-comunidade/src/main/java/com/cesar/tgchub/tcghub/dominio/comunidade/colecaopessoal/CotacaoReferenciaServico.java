package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.IColecaoPessoalObserver;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICotacaoReferenciaRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

public final class CotacaoReferenciaServico extends
		AgregadoServicoAbstrato<CotacaoReferenciaIdentificador, CotacaoReferencia, CotacaoReferenciaAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe cotação de referência com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma cotação de referência com o identificador %s";
	public static final String IDENTIFICADOR_INFORMADO = "O identificador da cotação de referência é gerado na inclusão e não deve ser informado";
	public static final String CHAVE_EXISTENTE_MODELO = "Já existe uma cotação de referência para a carta %s";
	public static final String CHAVE_INEXISTENTE_MODELO = "Não existe cotação de referência para a carta %s (%s, %s)";

	private final ICotacaoReferenciaRepositorio repositorio;
	private final IColecaoPessoalObserver observer;

	public CotacaoReferenciaServico(ISegurancaServico segurancaServico, ICotacaoReferenciaRepositorio repositorio,
			IColecaoPessoalObserver observer) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.observer = Objects.requireNonNull(observer);
	}

	@Override
	public CotacaoReferenciaAutorizacoes criarAutorizacoes(Optional<CotacaoReferenciaIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var ehAdmin = getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		return new CotacaoReferenciaAutorizacoes(ehAdmin, true, ehAdmin, ehAdmin);
	}

	@Override
	protected void validarInclusao(CotacaoReferencia agregado) {
		Objects.requireNonNull(agregado);
		Validate.isTrue(agregado.getIdentificador().isEmpty(), IDENTIFICADOR_INFORMADO);
	}

	@Override
	protected void validarInclusaoAlteracao(CotacaoReferencia agregado) {
		Objects.requireNonNull(agregado);
		validarInexistencia(
				carta -> repositorio.existePorChave(carta, agregado.getIdioma(), agregado.getCondicao(),
						agregado.getIdentificador()),
				agregado.getCarta(), CHAVE_EXISTENTE_MODELO);
	}

	public CotacaoReferencia registrarOuAtualizarCotacao(CartaIdentificador carta, IdiomaCarta idioma,
			CondicaoCarta condicao, BigDecimal valorReferencia) {
		Objects.requireNonNull(carta, "A carta da cotação é obrigatória");
		Objects.requireNonNull(idioma, "O idioma da cotação é obrigatório");
		Objects.requireNonNull(condicao, "A condição de conservação da cotação é obrigatória");
		Objects.requireNonNull(valorReferencia, "O valor de referência é obrigatório");

		var agora = Instant.now();
		if (repositorio.existePorChave(carta, idioma, condicao)) {
			var existente = repositorio.buscarPorChave(carta, idioma, condicao);
			validarAutorizacao(existente.getIdentificador(), CotacaoReferenciaAutorizacoes::getAlterar);
			var atualizada = existente.atualizarValor(valorReferencia, agora);
			repositorio.alterar(atualizada);
			observer.aoAtualizarCotacao(atualizada);
			return atualizada;
		}

		validarAutorizacao(Optional.empty(), CotacaoReferenciaAutorizacoes::getIncluir);
		var nova = new CotacaoReferencia(Optional.empty(), carta, idioma, condicao, valorReferencia, agora);
		var salva = repositorio.incluir(nova);
		observer.aoAtualizarCotacao(salva);
		return salva;
	}

	public CotacaoReferencia buscarCotacao(CartaIdentificador carta, IdiomaCarta idioma, CondicaoCarta condicao) {
		Objects.requireNonNull(carta);
		Objects.requireNonNull(idioma);
		Objects.requireNonNull(condicao);
		validarAutorizacao(Optional.empty(), CotacaoReferenciaAutorizacoes::getBuscar);
		return repositorio.buscarPorChave(carta, idioma, condicao);
	}

	public Optional<CotacaoReferencia> consultarCotacaoOpcional(CartaIdentificador carta, IdiomaCarta idioma,
			CondicaoCarta condicao) {
		Objects.requireNonNull(carta);
		Objects.requireNonNull(idioma);
		Objects.requireNonNull(condicao);
		validarAutorizacao(Optional.empty(), CotacaoReferenciaAutorizacoes::getBuscar);
		if (!repositorio.existePorChave(carta, idioma, condicao)) {
			return Optional.empty();
		}
		return Optional.of(repositorio.buscarPorChave(carta, idioma, condicao));
	}

	public List<CotacaoReferencia> listarTodas() {
		validarAutorizacao(Optional.empty(), CotacaoReferenciaAutorizacoes::getBuscar);
		return repositorio.listarTodas();
	}
}

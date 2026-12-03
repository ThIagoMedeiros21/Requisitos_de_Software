package com.cesar.tgchub.tcghub.dominio.loja.recomendacao;

import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IPreferenciasUsuarioRepositorio;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public final class PreferenciasUsuarioServico extends
		AgregadoServicoAbstrato<PreferenciasUsuarioIdentificador, PreferenciasUsuario, PreferenciasUsuarioAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existem preferências de recomendação com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existem preferências de recomendação com o identificador %s";
	public static final String USUARIO_PROPRIO_OBRIGATORIO = "Apenas o proprietário pode acessar ou alterar suas preferências";

	private final IPreferenciasUsuarioRepositorio repositorio;
	private final Clock relogio;

	public PreferenciasUsuarioServico(ISegurancaServico segurancaServico,
			IPreferenciasUsuarioRepositorio repositorio) {
		this(segurancaServico, repositorio, Clock.systemUTC());
	}

	public PreferenciasUsuarioServico(ISegurancaServico segurancaServico,
			IPreferenciasUsuarioRepositorio repositorio, Clock relogio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio, "O repositório de preferências é obrigatório");
		this.relogio = Objects.requireNonNull(relogio, "O relógio é obrigatório");
	}

	@Override
	public PreferenciasUsuarioAutorizacoes criarAutorizacoes(Optional<PreferenciasUsuarioIdentificador> identificador) {
		Objects.requireNonNull(identificador, "O identificador opcional não pode ser nulo");
		var possuiPapel = getSegurancaServico().possuiAutorizacao(Autorizacao.USUARIO.name())
				|| getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		if (identificador.isEmpty() || !repositorio.existePorIdentificador(identificador.get())) {
			return new PreferenciasUsuarioAutorizacoes(possuiPapel, possuiPapel, possuiPapel, possuiPapel);
		}
		var preferencias = repositorio.buscarPorIdentificador(identificador.get());
		var ehProprietario = possuiPapel
				&& (getSegurancaServico().getUsuario().equals(preferencias.getUsuario().toString())
						|| getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name()));
		return new PreferenciasUsuarioAutorizacoes(possuiPapel, ehProprietario, ehProprietario, ehProprietario);
	}

	public PreferenciasUsuario consultarOuInstanciar(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), PreferenciasUsuarioAutorizacoes::getBuscar);
		if (repositorio.existePorUsuario(usuario)) {
			var existente = repositorio.buscarPorUsuario(usuario);
			validarAutorizacao(existente.getIdentificador(), PreferenciasUsuarioAutorizacoes::getBuscar);
			return existente;
		}
		return PreferenciasUsuario.vazia(usuario, relogio.instant());
	}

	public PreferenciasUsuario salvar(UsuarioIdentificador usuario, List<ColecaoIdentificador> colecoes,
			List<CorId> cores, List<TipoCartaId> tipos, List<RaridadeId> raridades, Optional<FaixaPreco> faixaPreco) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(colecoes, "As coleções não podem ser nulas");
		Objects.requireNonNull(cores, "As cores não podem ser nulas");
		Objects.requireNonNull(tipos, "Os tipos de carta não podem ser nulos");
		Objects.requireNonNull(raridades, "As raridades não podem ser nulas");
		Objects.requireNonNull(faixaPreco, "A faixa de preço opcional não pode ser nula");
		exigirProprietario(usuario);

		var agora = relogio.instant();
		if (repositorio.existePorUsuario(usuario)) {
			var existente = repositorio.buscarPorUsuario(usuario);
			validarAutorizacao(existente.getIdentificador(), PreferenciasUsuarioAutorizacoes::getAlterar);
			var atualizado = existente.atualizar(colecoes, cores, tipos, raridades, faixaPreco, agora);
			repositorio.alterar(atualizado);
			return atualizado;
		}

		validarAutorizacao(Optional.empty(), PreferenciasUsuarioAutorizacoes::getIncluir);
		var novo = new PreferenciasUsuario(Optional.empty(), usuario, colecoes, cores, tipos, raridades, faixaPreco,
				agora, agora);
		return repositorio.incluir(novo);
	}

	public void remover(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		exigirProprietario(usuario);
		if (!repositorio.existePorUsuario(usuario)) {
			return;
		}
		var existente = repositorio.buscarPorUsuario(usuario);
		validarAutorizacao(existente.getIdentificador(), PreferenciasUsuarioAutorizacoes::getExcluir);
		repositorio.excluir(existente.getIdentificador().orElseThrow());
	}

	private void exigirProprietario(UsuarioIdentificador usuario) {
		if (!getSegurancaServico().getUsuario().equals(usuario.toString())
				&& !getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())) {
			throw new NaoAutorizadoExcecao(USUARIO_PROPRIO_OBRIGATORIO);
		}
	}
}

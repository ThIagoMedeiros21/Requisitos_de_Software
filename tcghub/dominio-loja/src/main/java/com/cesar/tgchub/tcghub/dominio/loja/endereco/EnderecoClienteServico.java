package com.cesar.tgchub.tcghub.dominio.loja.endereco;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.spi.IEnderecoClienteRepositorio;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public final class EnderecoClienteServico
		extends AgregadoServicoAbstrato<EnderecoClienteIdentificador, EnderecoCliente, EnderecoClienteAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe endereço com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe um endereço com o identificador %s";
	public static final String USUARIO_PROPRIO_OBRIGATORIO = "Apenas o proprietário pode acessar ou gerenciar seus endereços";

	private final IEnderecoClienteRepositorio repositorio;

	public EnderecoClienteServico(ISegurancaServico segurancaServico, IEnderecoClienteRepositorio repositorio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
	}

	@Override
	public EnderecoClienteAutorizacoes criarAutorizacoes(Optional<EnderecoClienteIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var possuiPapel = getSegurancaServico().possuiAutorizacao(Autorizacao.USUARIO.name())
				|| getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		if (identificador.isEmpty() || !repositorio.existePorIdentificador(identificador.get())) {
			return new EnderecoClienteAutorizacoes(possuiPapel, possuiPapel, possuiPapel, possuiPapel);
		}
		var endereco = repositorio.buscarPorIdentificador(identificador.get());
		var ehProprietario = possuiPapel
				&& (getSegurancaServico().getUsuario().equals(endereco.getUsuario().toString())
						|| getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name()));
		return new EnderecoClienteAutorizacoes(possuiPapel, ehProprietario, ehProprietario, ehProprietario);
	}

	public EnderecoCliente cadastrar(UsuarioIdentificador usuario, String destinatario, String cep, String logradouro,
			String numero, Optional<String> complemento, String bairro, String cidade, String uf, boolean principal) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), EnderecoClienteAutorizacoes::getIncluir);

		var agora = Instant.now();
		if (principal) {
			desmarcarPrincipais(usuario, Optional.empty(), agora);
		}
		var novo = new EnderecoCliente(Optional.empty(), usuario, destinatario, cep, logradouro, numero, complemento,
				bairro, cidade, uf, principal, agora, agora);
		return repositorio.incluir(novo);
	}

	public EnderecoCliente alterar(UsuarioIdentificador usuario, EnderecoClienteIdentificador enderecoId,
			String destinatario, String cep, String logradouro, String numero, Optional<String> complemento,
			String bairro, String cidade, String uf, boolean principal) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(enderecoId, "O identificador do endereço é obrigatório");
		exigirProprietario(usuario);

		var existente = buscarDoUsuario(usuario, enderecoId);
		validarAutorizacao(existente.getIdentificador(), EnderecoClienteAutorizacoes::getAlterar);
		var agora = Instant.now();
		if (principal) {
			desmarcarPrincipais(usuario, Optional.of(enderecoId), agora);
		}
		var atualizado = existente.atualizar(destinatario, cep, logradouro, numero, complemento, bairro, cidade, uf,
				principal, agora);
		repositorio.alterar(atualizado);
		return atualizado;
	}

	public EnderecoCliente definirPrincipal(UsuarioIdentificador usuario, EnderecoClienteIdentificador enderecoId) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(enderecoId, "O identificador do endereço é obrigatório");
		exigirProprietario(usuario);

		var existente = buscarDoUsuario(usuario, enderecoId);
		validarAutorizacao(existente.getIdentificador(), EnderecoClienteAutorizacoes::getAlterar);
		var agora = Instant.now();
		desmarcarPrincipais(usuario, Optional.of(enderecoId), agora);
		var atualizado = existente.definirPrincipal(true, agora);
		repositorio.alterar(atualizado);
		return atualizado;
	}

	public void excluir(UsuarioIdentificador usuario, EnderecoClienteIdentificador enderecoId) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(enderecoId, "O identificador do endereço é obrigatório");
		exigirProprietario(usuario);

		var existente = buscarDoUsuario(usuario, enderecoId);
		validarAutorizacao(existente.getIdentificador(), EnderecoClienteAutorizacoes::getExcluir);
		repositorio.excluir(enderecoId);
	}

	public List<EnderecoCliente> listarPorUsuario(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), EnderecoClienteAutorizacoes::getBuscar);
		return repositorio.listarPorUsuario(usuario);
	}

	public EnderecoCliente buscarDoUsuario(UsuarioIdentificador usuario, EnderecoClienteIdentificador enderecoId) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(enderecoId, "O identificador do endereço é obrigatório");
		exigirProprietario(usuario);
		var endereco = repositorio.buscarPorIdentificador(enderecoId);
		if (!endereco.getUsuario().equals(usuario)) {
			throw new NaoAutorizadoExcecao(USUARIO_PROPRIO_OBRIGATORIO);
		}
		return endereco;
	}

	private void desmarcarPrincipais(UsuarioIdentificador usuario, Optional<EnderecoClienteIdentificador> ignorado,
			Instant agora) {
		for (var endereco : repositorio.listarPorUsuario(usuario)) {
			boolean mesmoId = ignorado.isPresent() && endereco.getIdentificador().equals(ignorado);
			if (!mesmoId && endereco.isPrincipal()) {
				repositorio.alterar(endereco.definirPrincipal(false, agora));
			}
		}
	}

	private void exigirProprietario(UsuarioIdentificador usuario) {
		if (!getSegurancaServico().getUsuario().equals(usuario.toString())
				&& !getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())) {
			throw new NaoAutorizadoExcecao(USUARIO_PROPRIO_OBRIGATORIO);
		}
	}
}

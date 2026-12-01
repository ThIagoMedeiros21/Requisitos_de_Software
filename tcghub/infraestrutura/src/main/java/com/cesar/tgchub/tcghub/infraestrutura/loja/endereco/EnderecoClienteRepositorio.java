package com.cesar.tgchub.tcghub.infraestrutura.loja.endereco;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoCliente;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoClienteIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoClienteServico;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.spi.IEnderecoClienteRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class EnderecoClienteRepositorio
		extends AgregadoRepositorioAbstrato<EnderecoClienteIdentificador, EnderecoCliente, Long, EnderecoClienteJpa>
		implements IEnderecoClienteRepositorio {
	private final IEnderecoClienteRepositorioJpa repositorioJpa;

	public EnderecoClienteRepositorio(IEnderecoClienteRepositorioJpa repositorioJpa) {
		super(repositorioJpa, EnderecoClienteServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected EnderecoClienteJpa paraJpa(EnderecoCliente agregado) {
		Objects.requireNonNull(agregado);

		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		if (identificador != null) {
			var existente = repositorioJpa.findById(identificador).orElseThrow(
					() -> new AgregadoInexistenteExcecao(
							EnderecoClienteServico.IDENTIFICADOR_INEXISTENTE_MODELO
									.formatted(agregado.getIdentificador().orElseThrow())));
			existente.atualizar(agregado.getDestinatario(), agregado.getCep(), agregado.getLogradouro(),
					agregado.getNumero(), agregado.getComplemento().orElse(null), agregado.getBairro(),
					agregado.getCidade(), agregado.getUf(), agregado.isPrincipal(), agregado.getAtualizadoEm());
			return existente;
		}
		return new EnderecoClienteJpa(null, agregado.getUsuario().toString(), agregado.getDestinatario(),
				agregado.getCep(), agregado.getLogradouro(), agregado.getNumero(),
				agregado.getComplemento().orElse(null), agregado.getBairro(), agregado.getCidade(), agregado.getUf(),
				agregado.isPrincipal(), agregado.getCriadoEm(), agregado.getAtualizadoEm());
	}

	@Override
	protected EnderecoCliente paraAgregado(EnderecoClienteJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var identificador = new EnderecoClienteIdentificador(
				Objects.requireNonNull(agregadoJpa.getIdentificador()).toString());
		return new EnderecoCliente(Optional.of(identificador), new UsuarioIdentificador(agregadoJpa.getUsuario()),
				agregadoJpa.getDestinatario(), agregadoJpa.getCep(), agregadoJpa.getLogradouro(),
				agregadoJpa.getNumero(), Optional.ofNullable(agregadoJpa.getComplemento()), agregadoJpa.getBairro(),
				agregadoJpa.getCidade(), agregadoJpa.getUf(), agregadoJpa.isPrincipal(), agregadoJpa.getCriadoEm(),
				agregadoJpa.getAtualizadoEm());
	}

	@Override
	protected Long paraIdentificadorJpa(EnderecoClienteIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).orElseThrow(() -> new AgregadoInexistenteExcecao(
				EnderecoClienteServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	private static Optional<Long> converter(EnderecoClienteIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(EnderecoClienteIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public List<EnderecoCliente> listarPorUsuario(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario);
		return repositorioJpa.findByUsuarioOrderByPrincipalDescAtualizadoEmDesc(usuario.toString()).stream()
				.map(this::paraAgregado)
				.toList();
	}
}

package com.cesar.tgchub.tcghub.ui.backend.loja.compra;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoCliente;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoClienteIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoClienteServico;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "loja/enderecos")
public class EnderecoClienteControlador {
	private final ISegurancaServico segurancaServico;
	private final EnderecoClienteServico enderecoClienteServico;

	public EnderecoClienteControlador(ISegurancaServico segurancaServico,
			EnderecoClienteServico enderecoClienteServico) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.enderecoClienteServico = Objects.requireNonNull(enderecoClienteServico);
	}

	@GetMapping
	public List<EnderecoClienteRecurso> listar() {
		return enderecoClienteServico.listarPorUsuario(usuarioAutenticado()).stream()
				.map(EnderecoClienteControlador::paraRecurso)
				.toList();
	}

	@PostMapping("incluir")
	public EnderecoClienteRecurso incluir(@RequestBody SalvarEnderecoRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var salvo = enderecoClienteServico.cadastrar(usuarioAutenticado(),
				Objects.requireNonNullElse(requisicao.destinatario(), ""),
				Objects.requireNonNullElse(requisicao.cep(), ""),
				Objects.requireNonNullElse(requisicao.logradouro(), ""),
				Objects.requireNonNullElse(requisicao.numero(), ""), Optional.ofNullable(requisicao.complemento()),
				Objects.requireNonNullElse(requisicao.bairro(), ""),
				Objects.requireNonNullElse(requisicao.cidade(), ""), Objects.requireNonNullElse(requisicao.uf(), ""),
				requisicao.principal());
		return paraRecurso(salvo);
	}

	@PostMapping("{enderecoId}/alterar")
	public EnderecoClienteRecurso alterar(@PathVariable String enderecoId,
			@RequestBody SalvarEnderecoRequisicao requisicao) {
		Objects.requireNonNull(enderecoId);
		Objects.requireNonNull(requisicao);
		var atualizado = enderecoClienteServico.alterar(usuarioAutenticado(),
				new EnderecoClienteIdentificador(enderecoId.trim()),
				Objects.requireNonNullElse(requisicao.destinatario(), ""),
				Objects.requireNonNullElse(requisicao.cep(), ""),
				Objects.requireNonNullElse(requisicao.logradouro(), ""),
				Objects.requireNonNullElse(requisicao.numero(), ""), Optional.ofNullable(requisicao.complemento()),
				Objects.requireNonNullElse(requisicao.bairro(), ""),
				Objects.requireNonNullElse(requisicao.cidade(), ""), Objects.requireNonNullElse(requisicao.uf(), ""),
				requisicao.principal());
		return paraRecurso(atualizado);
	}

	@PostMapping("{enderecoId}/excluir")
	public List<EnderecoClienteRecurso> excluir(@PathVariable String enderecoId) {
		Objects.requireNonNull(enderecoId);
		var solicitante = usuarioAutenticado();
		enderecoClienteServico.excluir(solicitante, new EnderecoClienteIdentificador(enderecoId.trim()));
		return enderecoClienteServico.listarPorUsuario(solicitante).stream()
				.map(EnderecoClienteControlador::paraRecurso)
				.toList();
	}

	@PostMapping("{enderecoId}/principal")
	public EnderecoClienteRecurso definirPrincipal(@PathVariable String enderecoId) {
		Objects.requireNonNull(enderecoId);
		var atualizado = enderecoClienteServico.definirPrincipal(usuarioAutenticado(),
				new EnderecoClienteIdentificador(enderecoId.trim()));
		return paraRecurso(atualizado);
	}

	private static EnderecoClienteRecurso paraRecurso(EnderecoCliente e) {
		return new EnderecoClienteRecurso(e.getIdentificador().orElseThrow().toString(), e.getDestinatario(),
				e.getCep(), e.getLogradouro(), e.getNumero(), e.getComplemento().orElse(null), e.getBairro(),
				e.getCidade(), e.getUf(), e.isPrincipal());
	}

	private UsuarioIdentificador usuarioAutenticado() {
		return new UsuarioIdentificador(segurancaServico.getUsuario());
	}

	public record SalvarEnderecoRequisicao(@Nullable String destinatario, @Nullable String cep,
			@Nullable String logradouro, @Nullable String numero, @Nullable String complemento,
			@Nullable String bairro, @Nullable String cidade, @Nullable String uf, boolean principal) {
	}

	public record EnderecoClienteRecurso(String enderecoId, String destinatario, String cep, String logradouro,
			String numero, @Nullable String complemento, String bairro, String cidade, String uf, boolean principal) {
	}
}

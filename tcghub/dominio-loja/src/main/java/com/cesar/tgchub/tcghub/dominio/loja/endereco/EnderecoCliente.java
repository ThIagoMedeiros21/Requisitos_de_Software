package com.cesar.tgchub.tcghub.dominio.loja.endereco;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.EnderecoEntrega;
import com.cesar.tgchub.tcghub.dominio.loja.frete.RegraTarifaFrete;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class EnderecoCliente implements IAgregado<EnderecoClienteIdentificador> {
	private static final Pattern PADRAO_UF = Pattern.compile("^[A-Z]{2}$");

	private final Optional<EnderecoClienteIdentificador> identificador;
	private final UsuarioIdentificador usuario;
	private final String destinatario;
	private final String cep;
	private final String logradouro;
	private final String numero;
	private final Optional<String> complemento;
	private final String bairro;
	private final String cidade;
	private final String uf;
	private final boolean principal;
	private final Instant criadoEm;
	private final Instant atualizadoEm;

	public EnderecoCliente(Optional<EnderecoClienteIdentificador> identificador, UsuarioIdentificador usuario,
			String destinatario, String cep, String logradouro, String numero, Optional<String> complemento,
			String bairro, String cidade, String uf, boolean principal, Instant criadoEm, Instant atualizadoEm) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador não pode ser nulo");
		this.usuario = Objects.requireNonNull(usuario, "O usuário proprietário do endereço é obrigatório");
		this.destinatario = validarObrigatorio(destinatario, "O destinatário é obrigatório");
		var cepDigitos = RegraTarifaFrete.normalizarCepDigitos(cep, "O CEP é obrigatório");
		this.cep = RegraTarifaFrete.formatarCep(cepDigitos);
		this.logradouro = validarObrigatorio(logradouro, "O logradouro é obrigatório");
		this.numero = validarObrigatorio(numero, "O número é obrigatório");
		Objects.requireNonNull(complemento, "O complemento não pode ser nulo");
		this.complemento = complemento.map(String::trim).filter(v -> !v.isEmpty());
		this.bairro = validarObrigatorio(bairro, "O bairro é obrigatório");
		this.cidade = validarObrigatorio(cidade, "A cidade é obrigatória");
		Objects.requireNonNull(uf, "A UF é obrigatória");
		var ufNormalizada = uf.trim().toUpperCase(Locale.ROOT);
		Validate.notBlank(ufNormalizada, "A UF é obrigatória");
		Validate.isTrue(PADRAO_UF.matcher(ufNormalizada).matches(), "UF inválida: %s", uf);
		this.uf = ufNormalizada;
		this.principal = principal;
		this.criadoEm = Objects.requireNonNull(criadoEm, "A data de criação é obrigatória");
		this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "A data de atualização é obrigatória");
	}

	private static String validarObrigatorio(String valor, String mensagem) {
		Objects.requireNonNull(valor, mensagem);
		var limpo = valor.trim();
		Validate.notBlank(limpo, mensagem);
		return limpo;
	}

	public EnderecoCliente atualizar(String destinatario, String cep, String logradouro, String numero,
			Optional<String> complemento, String bairro, String cidade, String uf, boolean principal,
			Instant atualizadoEm) {
		return new EnderecoCliente(identificador, usuario, destinatario, cep, logradouro, numero, complemento, bairro,
				cidade, uf, principal, criadoEm, atualizadoEm);
	}

	public EnderecoCliente definirPrincipal(boolean novoPrincipal, Instant atualizadoEm) {
		Objects.requireNonNull(atualizadoEm, "A data de atualização é obrigatória");
		return new EnderecoCliente(identificador, usuario, destinatario, cep, logradouro, numero, complemento, bairro,
				cidade, uf, novoPrincipal, criadoEm, atualizadoEm);
	}

	public EnderecoEntrega paraSnapshotEntrega() {
		return new EnderecoEntrega(cep, logradouro, numero, complemento, bairro, cidade, uf);
	}

	@Override
	public Optional<EnderecoClienteIdentificador> getIdentificador() {
		return identificador;
	}

	public UsuarioIdentificador getUsuario() {
		return usuario;
	}

	public String getDestinatario() {
		return destinatario;
	}

	public String getCep() {
		return cep;
	}

	public String getLogradouro() {
		return logradouro;
	}

	public String getNumero() {
		return numero;
	}

	public Optional<String> getComplemento() {
		return complemento;
	}

	public String getBairro() {
		return bairro;
	}

	public String getCidade() {
		return cidade;
	}

	public String getUf() {
		return uf;
	}

	public boolean isPrincipal() {
		return principal;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (EnderecoCliente) objeto;
		return principal == outro.principal && identificador.equals(outro.identificador)
				&& usuario.equals(outro.usuario) && destinatario.equals(outro.destinatario) && cep.equals(outro.cep)
				&& logradouro.equals(outro.logradouro) && numero.equals(outro.numero)
				&& complemento.equals(outro.complemento) && bairro.equals(outro.bairro)
				&& cidade.equals(outro.cidade) && uf.equals(outro.uf) && criadoEm.equals(outro.criadoEm)
				&& atualizadoEm.equals(outro.atualizadoEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, usuario, destinatario, cep, logradouro, numero, complemento, bairro, cidade,
				uf, principal, criadoEm, atualizadoEm);
	}
}

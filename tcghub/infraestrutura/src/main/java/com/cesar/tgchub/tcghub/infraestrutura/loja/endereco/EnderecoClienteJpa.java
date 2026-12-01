package com.cesar.tgchub.tcghub.infraestrutura.loja.endereco;

import java.time.Instant;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoCliente;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "END_ENDERECO_ENTREGA")
public class EnderecoClienteJpa implements IAgregadoJpa<EnderecoCliente> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "END_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "END_USR_ID", nullable = false, length = UsuarioIdentificador.TAMANHO)
	@NotNull
	@Size(max = UsuarioIdentificador.TAMANHO)
	private String usuario;

	@Column(name = "END_DESTINATARIO", nullable = false, length = 120)
	@NotNull
	@Size(max = 120)
	private String destinatario;

	@Column(name = "END_CEP", nullable = false, length = 20)
	@NotNull
	@Size(max = 20)
	private String cep;

	@Column(name = "END_LOGRADOURO", nullable = false, length = 200)
	@NotNull
	@Size(max = 200)
	private String logradouro;

	@Column(name = "END_NUMERO", nullable = false, length = 30)
	@NotNull
	@Size(max = 30)
	private String numero;

	@Column(name = "END_COMPLEMENTO", length = 120)
	@Size(max = 120)
	private @Nullable String complemento;

	@Column(name = "END_BAIRRO", nullable = false, length = 100)
	@NotNull
	@Size(max = 100)
	private String bairro;

	@Column(name = "END_CIDADE", nullable = false, length = 100)
	@NotNull
	@Size(max = 100)
	private String cidade;

	@Column(name = "END_UF", nullable = false, length = 2)
	@NotNull
	@Size(max = 2)
	private String uf;

	@Column(name = "END_PRINCIPAL", nullable = false)
	private boolean principal;

	@Column(name = "END_CRIADO_EM", nullable = false)
	@NotNull
	private Instant criadoEm;

	@Column(name = "END_ATUALIZADO_EM", nullable = false)
	@NotNull
	private Instant atualizadoEm;

	protected EnderecoClienteJpa() {
	}

	public EnderecoClienteJpa(@Nullable Long identificador, String usuario, String destinatario, String cep,
			String logradouro, String numero, @Nullable String complemento, String bairro, String cidade, String uf,
			boolean principal, Instant criadoEm, Instant atualizadoEm) {
		this.identificador = identificador;
		this.usuario = usuario;
		this.destinatario = destinatario;
		this.cep = cep;
		this.logradouro = logradouro;
		this.numero = numero;
		this.complemento = complemento;
		this.bairro = bairro;
		this.cidade = cidade;
		this.uf = uf;
		this.principal = principal;
		this.criadoEm = criadoEm;
		this.atualizadoEm = atualizadoEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getUsuario() {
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

	public @Nullable String getComplemento() {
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

	public void atualizar(String destinatario, String cep, String logradouro, String numero,
			@Nullable String complemento, String bairro, String cidade, String uf, boolean principal,
			Instant atualizadoEm) {
		this.destinatario = destinatario;
		this.cep = cep;
		this.logradouro = logradouro;
		this.numero = numero;
		this.complemento = complemento;
		this.bairro = bairro;
		this.cidade = cidade;
		this.uf = uf;
		this.principal = principal;
		this.atualizadoEm = atualizadoEm;
	}
}

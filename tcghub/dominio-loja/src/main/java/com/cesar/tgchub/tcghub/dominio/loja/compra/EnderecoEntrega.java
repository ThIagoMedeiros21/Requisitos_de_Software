package com.cesar.tgchub.tcghub.dominio.loja.compra;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.loja.frete.RegraTarifaFrete;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class EnderecoEntrega implements IObjetoValor {
	private static final Pattern PADRAO_UF = Pattern.compile("^[A-Z]{2}$");

	private final String cep;
	private final String logradouro;
	private final String numero;
	private final Optional<String> complemento;
	private final String bairro;
	private final String cidade;
	private final String uf;

	public EnderecoEntrega(String cep, String logradouro, String numero, Optional<String> complemento, String bairro,
			String cidade, String uf) {
		var cepDigitos = RegraTarifaFrete.normalizarCepDigitos(cep, "O CEP de entrega é obrigatório");
		this.cep = RegraTarifaFrete.formatarCep(cepDigitos);
		this.logradouro = validarObrigatorio(logradouro, "O logradouro de entrega é obrigatório");
		this.numero = validarObrigatorio(numero, "O número de entrega é obrigatório");
		Objects.requireNonNull(complemento, "O complemento não pode ser nulo");
		this.complemento = complemento.map(String::trim).filter(v -> !v.isEmpty());
		this.bairro = validarObrigatorio(bairro, "O bairro de entrega é obrigatório");
		this.cidade = validarObrigatorio(cidade, "A cidade de entrega é obrigatória");
		Objects.requireNonNull(uf, "A UF de entrega é obrigatória");
		var ufNormalizada = uf.trim().toUpperCase(Locale.ROOT);
		Validate.notBlank(ufNormalizada, "A UF de entrega é obrigatória");
		Validate.isTrue(PADRAO_UF.matcher(ufNormalizada).matches(), "UF de entrega inválida: %s", uf);
		this.uf = ufNormalizada;
	}

	private static String validarObrigatorio(String valor, String mensagem) {
		Objects.requireNonNull(valor, mensagem);
		var limpo = valor.trim();
		Validate.notBlank(limpo, mensagem);
		return limpo;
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

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (EnderecoEntrega) objeto;
		return cep.equals(outro.cep) && logradouro.equals(outro.logradouro) && numero.equals(outro.numero)
				&& complemento.equals(outro.complemento) && bairro.equals(outro.bairro)
				&& cidade.equals(outro.cidade) && uf.equals(outro.uf);
	}

	@Override
	public int hashCode() {
		return Objects.hash(cep, logradouro, numero, complemento, bairro, cidade, uf);
	}
}

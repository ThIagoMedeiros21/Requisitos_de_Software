package com.cesar.tgchub.tcghub.dominio.adm.carta;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.adm.carta.spi.ICartaRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoServico;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.spi.IColecaoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Cadastro e busca de cartas (RN001 e RN009). A unicidade do código vem do
 * esqueleto do D5: o código é o identificador e a inclusão valida a inexistência.
 */
public final class CartaServico extends AgregadoServicoAbstrato<CodigoCarta, Carta, CartaAutorizacoes> {
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma carta com o código %s";
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe carta com o código %s";

	private final ICartaRepositorio repositorio;
	private final IColecaoRepositorio colecaoRepositorio;

	public CartaServico(ISegurancaServico segurancaServico, ICartaRepositorio repositorio,
			IColecaoRepositorio colecaoRepositorio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.colecaoRepositorio = Objects.requireNonNull(colecaoRepositorio);
	}

	@Override
	public CartaAutorizacoes criarAutorizacoes(Optional<CodigoCarta> identificador) {
		Objects.requireNonNull(identificador);
		var ehAdmin = getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		return new CartaAutorizacoes(ehAdmin, ehAdmin, ehAdmin, ehAdmin);
	}

	@Override
	protected void validarInclusaoAlteracao(Carta carta) {
		Objects.requireNonNull(carta);
		if (!colecaoRepositorio.existePorIdentificador(carta.getColecao())) {
			throw new AgregadoInexistenteExcecao(
					ColecaoServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(carta.getColecao()));
		}
	}

	public List<Carta> pesquisar(String termo) {
		Objects.requireNonNull(termo);
		validarAutorizacao(Optional.empty(), CartaAutorizacoes::getBuscar);
		var limpo = termo.trim();
		Validate.notBlank(limpo, "Informe o código ou o nome da carta para a busca");
		return repositorio.pesquisar(limpo);
	}
}

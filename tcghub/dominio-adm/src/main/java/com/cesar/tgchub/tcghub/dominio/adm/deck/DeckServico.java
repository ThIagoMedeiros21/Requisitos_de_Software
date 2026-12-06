package com.cesar.tgchub.tcghub.dominio.adm.deck;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CartaServico;
import com.cesar.tgchub.tcghub.dominio.adm.carta.spi.ICartaRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.deck.spi.IDeckRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoExistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Cadastro de decks com composição válida (RN002 e RN009). */
public final class DeckServico extends AgregadoServicoAbstrato<DeckIdentificador, Deck, DeckAutorizacoes> {
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe um deck com o identificador %s";
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe deck com o identificador %s";
	public static final String NOME_EXISTENTE_MODELO = "Já existe um deck com o nome %s";
	public static final String LIDER_INVALIDO_MODELO = "A carta %s não é do tipo LIDER e não pode liderar o deck";
	public static final String IDENTIFICADOR_INFORMADO = "O identificador do deck é gerado na inclusão e não deve ser informado";

	private final IDeckRepositorio repositorio;
	private final ICartaRepositorio cartaRepositorio;

	public DeckServico(ISegurancaServico segurancaServico, IDeckRepositorio repositorio,
			ICartaRepositorio cartaRepositorio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.cartaRepositorio = Objects.requireNonNull(cartaRepositorio);
	}

	@Override
	public DeckAutorizacoes criarAutorizacoes(Optional<DeckIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var ehAdmin = getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		return new DeckAutorizacoes(ehAdmin, ehAdmin, ehAdmin, ehAdmin);
	}

	@Override
	protected void validarInclusao(Deck deck) {
		Objects.requireNonNull(deck);
		Validate.isTrue(deck.getIdentificador().isEmpty(), IDENTIFICADOR_INFORMADO);
	}

	@Override
	protected void validarInclusaoAlteracao(Deck deck) {
		Objects.requireNonNull(deck);
		if (repositorio.existePorNome(deck.getNome(), deck.getIdentificador())) {
			throw new AgregadoExistenteExcecao(NOME_EXISTENTE_MODELO.formatted(deck.getNome()));
		}
		if (!cartaRepositorio.existePorIdentificador(deck.getLider())) {
			throw new AgregadoInexistenteExcecao(
					CartaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(deck.getLider()));
		}
		var lider = cartaRepositorio.buscarPorIdentificador(deck.getLider());
		Validate.isTrue(lider.ehLider(), LIDER_INVALIDO_MODELO.formatted(deck.getLider()));
	}

	public List<Deck> listar() {
		validarAutorizacao(Optional.empty(), DeckAutorizacoes::getBuscar);
		return repositorio.listarTodos();
	}
}

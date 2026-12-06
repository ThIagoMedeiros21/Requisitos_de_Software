package com.cesar.tgchub.tcghub.dominio.adm.deck.spi;

import java.util.List;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.deck.Deck;
import com.cesar.tgchub.tcghub.dominio.adm.deck.DeckIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IDeckRepositorio extends IAgregadoRepositorio<DeckIdentificador, Deck> {
	boolean existePorNome(String nome, Optional<DeckIdentificador> identificadorIgnorado);

	Optional<Deck> buscarPorNome(String nome);

	List<Deck> listarTodos();
}

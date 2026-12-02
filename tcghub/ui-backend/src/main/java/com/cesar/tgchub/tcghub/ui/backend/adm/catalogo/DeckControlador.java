package com.cesar.tgchub.tcghub.ui.backend.adm.catalogo;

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

import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.deck.Deck;
import com.cesar.tgchub.tcghub.dominio.adm.deck.DeckIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.deck.DeckServico;
import com.cesar.tgchub.tcghub.dominio.adm.deck.ItemComposicaoDeck;

import dev.sauloaraujo.d5.framework.ui.Backend;

/** Decks (RN002: 1 líder, 50 cartas, no máximo 4 cópias e 10 DON!!). */
@RestController
@RequestMapping(Backend.PREFIXO + "adm/deck")
public class DeckControlador {
	private final DeckServico servico;

	public DeckControlador(DeckServico servico) {
		this.servico = Objects.requireNonNull(servico);
	}

	@GetMapping("pesquisa")
	public List<DeckRecurso> pesquisar() {
		return servico.listar().stream().map(DeckControlador::paraRecurso).toList();
	}

	@GetMapping("{identificador}/visualizacao")
	public DeckRecurso visualizar(@PathVariable DeckIdentificador identificador) {
		return paraRecurso(servico.buscar(Objects.requireNonNull(identificador)));
	}

	@PostMapping("incluir")
	public DeckRecurso incluir(@RequestBody SalvarDeckRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var composicao = requisicao.composicao().stream()
				.map(item -> new ItemComposicaoDeck(new CodigoCarta(item.carta()), item.quantidade())).toList();
		var deck = new Deck(Optional.empty(), Objects.requireNonNullElse(requisicao.nome(), ""),
				Optional.ofNullable(requisicao.lider()).filter(lider -> !lider.isBlank()).map(CodigoCarta::new),
				composicao, requisicao.quantidadeDon());
		return paraRecurso(servico.incluir(deck));
	}

	private static DeckRecurso paraRecurso(Deck deck) {
		var composicao = deck.getComposicao().stream()
				.map(item -> new ItemDeckRecurso(item.carta().toString(), item.quantidade())).toList();
		return new DeckRecurso(deck.getIdentificador().orElseThrow().toString(), deck.getNome(),
				deck.getLider().toString(), deck.getTotalCartasDeckPrincipal(), deck.getQuantidadeDon(), composicao);
	}

	public record ItemDeckRecurso(String carta, int quantidade) {
	}

	public record SalvarDeckRequisicao(@Nullable String nome, @Nullable String lider, List<ItemDeckRecurso> composicao,
			int quantidadeDon) {
	}

	public record DeckRecurso(String id, String nome, String lider, int totalCartas, int quantidadeDon,
			List<ItemDeckRecurso> composicao) {
	}
}

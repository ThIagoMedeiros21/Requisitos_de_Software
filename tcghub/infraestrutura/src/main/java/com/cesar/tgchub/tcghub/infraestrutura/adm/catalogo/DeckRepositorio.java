package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.deck.Deck;
import com.cesar.tgchub.tcghub.dominio.adm.deck.DeckIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.deck.DeckServico;
import com.cesar.tgchub.tcghub.dominio.adm.deck.ItemComposicaoDeck;
import com.cesar.tgchub.tcghub.dominio.adm.deck.spi.IDeckRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class DeckRepositorio extends AgregadoRepositorioAbstrato<DeckIdentificador, Deck, Long, DeckJpa>
		implements IDeckRepositorio {
	private final IDeckRepositorioJpa repositorioJpa;
	private final TransactionTemplate transacao;

	public DeckRepositorio(IDeckRepositorioJpa repositorioJpa, PlatformTransactionManager transactionManager) {
		super(repositorioJpa, DeckServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transacao = new TransactionTemplate(Objects.requireNonNull(transactionManager));
	}

	@Override
	public void alterar(Deck deck) {
		Objects.requireNonNull(deck);
		var identificador = paraIdentificadorJpa(deck.getIdentificador().orElseThrow());
		transacao.executeWithoutResult(status -> {
			var entidade = repositorioJpa.findById(identificador).orElseThrow(
					() -> inexistente(deck.getIdentificador().orElseThrow()));
			entidade.atualizar(deck.getNome(), deck.getLider().toString(), deck.getQuantidadeDon());
			entidade.getComposicao().clear();
			repositorioJpa.flush();
			entidade.substituirComposicao(deck.getComposicao());
			repositorioJpa.save(entidade);
		});
	}

	@Override
	protected DeckJpa paraJpa(Deck deck) {
		Objects.requireNonNull(deck);
		return new DeckJpa(deck.getNome(), deck.getLider().toString(), deck.getQuantidadeDon(), deck.getComposicao());
	}

	@Override
	protected Deck paraAgregado(DeckJpa entidade) {
		Objects.requireNonNull(entidade);
		var composicao = entidade.getComposicao().stream()
				.map(item -> new ItemComposicaoDeck(new CodigoCarta(item.getCartaCodigo()), item.getQuantidade()))
				.toList();
		return new Deck(Optional.of(new DeckIdentificador(Objects.requireNonNull(entidade.getIdentificador()).toString())),
				entidade.getNome(), Optional.of(new CodigoCarta(entidade.getLiderCodigo())), composicao,
				entidade.getQuantidadeDon());
	}

	@Override
	protected Long paraIdentificadorJpa(DeckIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).orElseThrow(() -> inexistente(identificador));
	}

	private static Optional<Long> converter(DeckIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	private static AgregadoInexistenteExcecao inexistente(DeckIdentificador identificador) {
		return new AgregadoInexistenteExcecao(DeckServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
	}

	@Override
	public boolean existePorIdentificador(DeckIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).map(repositorioJpa::existsById).orElse(false);
	}

	@Override
	public boolean existePorNome(String nome, Optional<DeckIdentificador> identificadorIgnorado) {
		Objects.requireNonNull(nome);
		Objects.requireNonNull(identificadorIgnorado);
		return repositorioJpa.existePorNome(nome.trim(),
				identificadorIgnorado.flatMap(DeckRepositorio::converter).orElse(null));
	}

	@Override
	public Optional<Deck> buscarPorNome(String nome) {
		Objects.requireNonNull(nome);
		return repositorioJpa.findByNomeIgnoreCase(nome.trim()).map(this::paraAgregado);
	}

	@Override
	public List<Deck> listarTodos() {
		return repositorioJpa.findAllByOrderByNomeAsc().stream().map(this::paraAgregado).toList();
	}
}

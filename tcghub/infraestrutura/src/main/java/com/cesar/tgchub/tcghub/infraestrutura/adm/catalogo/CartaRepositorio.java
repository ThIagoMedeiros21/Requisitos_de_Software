package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.data.jpa.repository.query.EscapeCharacter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cesar.tgchub.tcghub.dominio.adm.carta.Carta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CartaServico;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.spi.ICartaRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoServico;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class CartaRepositorio extends AgregadoRepositorioAbstrato<CodigoCarta, Carta, Long, CartaJpa>
		implements ICartaRepositorio {
	private final ICartaRepositorioJpa repositorioJpa;
	private final IColecaoRepositorioJpa colecaoRepositorioJpa;
	private final TransactionTemplate transacao;

	public CartaRepositorio(ICartaRepositorioJpa repositorioJpa, IColecaoRepositorioJpa colecaoRepositorioJpa,
			PlatformTransactionManager transactionManager) {
		super(repositorioJpa, CartaServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.colecaoRepositorioJpa = Objects.requireNonNull(colecaoRepositorioJpa);
		this.transacao = new TransactionTemplate(Objects.requireNonNull(transactionManager));
	}

	@Override
	public void alterar(Carta carta) {
		Objects.requireNonNull(carta);
		transacao.executeWithoutResult(status -> {
			var entidade = repositorioJpa.findByCodigo(carta.getCodigo().toString())
					.orElseThrow(() -> inexistente(carta.getCodigo()));
			entidade.atualizar(carta.getNome(), carta.getTipo(), carta.getRaridade(), carta.getImagem().orElse(null),
					colecao(carta.getColecao()));
			entidade.getCores().clear();
			repositorioJpa.flush();
			entidade.substituirCores(carta.getCores());
			repositorioJpa.save(entidade);
		});
	}

	@Override
	protected CartaJpa paraJpa(Carta carta) {
		Objects.requireNonNull(carta);
		return new CartaJpa(carta.getCodigo().toString(), carta.getNome(), carta.getTipo(), carta.getRaridade(),
				carta.getImagem().orElse(null), colecao(carta.getColecao()), carta.getCores());
	}

	private ColecaoJpa colecao(ColecaoIdentificador codigo) {
		return colecaoRepositorioJpa.findByCodigo(codigo.toString()).orElseThrow(
				() -> new AgregadoInexistenteExcecao(ColecaoServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(codigo)));
	}

	@Override
	protected Carta paraAgregado(CartaJpa entidade) {
		Objects.requireNonNull(entidade);
		return new Carta(new CodigoCarta(entidade.getCodigo()), entidade.getNome(), entidade.getTipo(),
				entidade.getRaridade(), entidade.getCores().stream().map(CartaCorJpa::getCor).toList(),
				new ColecaoIdentificador(entidade.getColecao().getCodigo()), Optional.ofNullable(entidade.getImagem()));
	}

	@Override
	protected Long paraIdentificadorJpa(CodigoCarta codigo) {
		Objects.requireNonNull(codigo);
		return repositorioJpa.findByCodigo(codigo.toString()).map(CartaJpa::getIdentificador)
				.orElseThrow(() -> inexistente(codigo));
	}

	private static AgregadoInexistenteExcecao inexistente(CodigoCarta codigo) {
		return new AgregadoInexistenteExcecao(CartaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(codigo));
	}

	@Override
	public boolean existePorIdentificador(CodigoCarta codigo) {
		Objects.requireNonNull(codigo);
		return repositorioJpa.existsByCodigo(codigo.toString());
	}

	@Override
	public List<Carta> pesquisar(String termo) {
		Objects.requireNonNull(termo);
		var like = "%" + EscapeCharacter.DEFAULT.escape(termo.trim().toLowerCase()) + "%";
		return repositorioJpa.pesquisar(like).stream().map(this::paraAgregado).toList();
	}
}

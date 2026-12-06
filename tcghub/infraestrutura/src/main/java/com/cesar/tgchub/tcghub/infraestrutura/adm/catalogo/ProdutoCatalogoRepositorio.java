package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CartaServico;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoServico;
import com.cesar.tgchub.tcghub.dominio.adm.deck.DeckIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.deck.DeckServico;
import com.cesar.tgchub.tcghub.dominio.adm.produto.AjusteEstoque;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CodigoAuditoria;
import com.cesar.tgchub.tcghub.dominio.adm.produto.FiltroProdutoCatalogo;
import com.cesar.tgchub.tcghub.dominio.adm.produto.HistoricoPreco;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.produto.ProdutoServico;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

/**
 * Persistência do agregado {@link Produto}. O histórico de preços e os ajustes
 * de estoque são listas só de acréscimo: a alteração grava apenas os itens novos,
 * sem apagar nem reescrever o que já foi auditado.
 */
public class ProdutoCatalogoRepositorio
		extends AgregadoRepositorioAbstrato<ProdutoIdentificador, Produto, Long, ProdutoCatalogoJpa>
		implements IProdutoRepositorio {
	private final IProdutoCatalogoRepositorioJpa repositorioJpa;
	private final IColecaoRepositorioJpa colecaoRepositorioJpa;
	private final ICartaRepositorioJpa cartaRepositorioJpa;
	private final IDeckRepositorioJpa deckRepositorioJpa;
	private final TransactionTemplate transacao;

	public ProdutoCatalogoRepositorio(IProdutoCatalogoRepositorioJpa repositorioJpa,
			IColecaoRepositorioJpa colecaoRepositorioJpa, ICartaRepositorioJpa cartaRepositorioJpa,
			IDeckRepositorioJpa deckRepositorioJpa, PlatformTransactionManager transactionManager) {
		super(repositorioJpa, ProdutoServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.colecaoRepositorioJpa = Objects.requireNonNull(colecaoRepositorioJpa);
		this.cartaRepositorioJpa = Objects.requireNonNull(cartaRepositorioJpa);
		this.deckRepositorioJpa = Objects.requireNonNull(deckRepositorioJpa);
		this.transacao = new TransactionTemplate(Objects.requireNonNull(transactionManager));
	}

	@Override
	public Produto incluir(Produto produto) {
		Objects.requireNonNull(produto);
		return Objects.requireNonNull(transacao.execute(status -> super.incluir(produto)));
	}

	@Override
	public void alterar(Produto produto) {
		Objects.requireNonNull(produto);
		var identificador = paraIdentificadorJpa(produto.getIdentificador().orElseThrow());
		transacao.executeWithoutResult(status -> {
			var entidade = repositorioJpa.findById(identificador)
					.orElseThrow(() -> inexistente(produto.getIdentificador().orElseThrow()));
			preencher(entidade, produto);
			repositorioJpa.save(entidade);
		});
	}

	@Override
	protected ProdutoCatalogoJpa paraJpa(Produto produto) {
		Objects.requireNonNull(produto);
		return new ProdutoCatalogoJpa(produto, colecao(produto), cartaDe(produto), deckDe(produto));
	}

	private void preencher(ProdutoCatalogoJpa entidade, Produto produto) {
		entidade.atualizar(produto, colecao(produto), cartaDe(produto), deckDe(produto));
	}

	private ColecaoJpa colecao(Produto produto) {
		return colecaoRepositorioJpa.findByCodigo(produto.getColecao().toString())
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						ColecaoServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(produto.getColecao())));
	}

	private @Nullable CartaJpa cartaDe(Produto produto) {
		return produto.getCarta().map(this::carta).orElse(null);
	}

	private @Nullable DeckJpa deckDe(Produto produto) {
		return produto.getDeck().map(this::deck).orElse(null);
	}

	private CartaJpa carta(CodigoCarta codigo) {
		return cartaRepositorioJpa.findByCodigo(codigo.toString()).orElseThrow(
				() -> new AgregadoInexistenteExcecao(CartaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(codigo)));
	}

	private DeckJpa deck(DeckIdentificador identificador) {
		return converter(identificador.toString()).flatMap(deckRepositorioJpa::findById)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						DeckServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	@Override
	protected Produto paraAgregado(ProdutoCatalogoJpa entidade) {
		Objects.requireNonNull(entidade);
		var historico = entidade.getHistoricoPrecos().stream()
				.map(h -> new HistoricoPreco(h.getPrecoAnterior(), h.getPrecoNovo(),
						new UsuarioIdentificador(h.getAdministrador()), h.getData()))
				.toList();
		var ajustes = entidade.getAjustesEstoque().stream()
				.map(a -> new AjusteEstoque(new CodigoAuditoria(a.getCodigoAuditoria()), a.getTipo(),
						a.getQuantidadeAnterior(), a.getQuantidadeNova(), Optional.ofNullable(a.getMotivo()),
						Optional.ofNullable(a.getPedidoReferencia()),
						Optional.ofNullable(a.getAdministrador()).map(UsuarioIdentificador::new), a.getData()))
				.toList();
		var identificador = new ProdutoIdentificador(Objects.requireNonNull(entidade.getIdentificador()).toString());
		return new Produto(Optional.of(identificador), new Sku(entidade.getSku()), entidade.getNome(),
				Optional.ofNullable(entidade.getDescricao()), entidade.getCategoria(),
				Optional.ofNullable(entidade.getAcabamento()), new ColecaoIdentificador(entidade.getColecao().getCodigo()),
				Optional.ofNullable(entidade.getCarta()).map(c -> new CodigoCarta(c.getCodigo())),
				Optional.ofNullable(entidade.getDeck())
						.map(d -> new DeckIdentificador(Objects.requireNonNull(d.getIdentificador()).toString())),
				entidade.getPreco(), entidade.getPrecoMinimo(), entidade.getEstoque(), entidade.getVisibilidade(),
				entidade.isAviseMeHabilitado(), historico, ajustes);
	}

	@Override
	protected Long paraIdentificadorJpa(ProdutoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> inexistente(identificador));
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	private static AgregadoInexistenteExcecao inexistente(ProdutoIdentificador identificador) {
		return new AgregadoInexistenteExcecao(ProdutoServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
	}

	@Override
	public boolean existePorIdentificador(ProdutoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).map(repositorioJpa::existsById).orElse(false);
	}

	@Override
	public boolean existePorSku(Sku sku, Optional<ProdutoIdentificador> identificadorIgnorado) {
		Objects.requireNonNull(sku);
		Objects.requireNonNull(identificadorIgnorado);
		var ignorado = identificadorIgnorado.flatMap(id -> converter(id.toString())).orElse(null);
		return repositorioJpa.existePorSku(sku.toString(), ignorado);
	}

	@Override
	public Optional<Produto> buscarPorSku(Sku sku) {
		Objects.requireNonNull(sku);
		return repositorioJpa.findBySku(sku.toString()).map(this::paraAgregado);
	}

	@Override
	public List<Produto> listar(FiltroProdutoCatalogo filtro) {
		Objects.requireNonNull(filtro);
		return repositorioJpa.findAll().stream().map(this::paraAgregado).filter(filtro::aceita).toList();
	}
}

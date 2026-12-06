package com.cesar.tgchub.tcghub.infraestrutura.adm.aviseme;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.springframework.data.domain.Limit;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.AvisoReposicao;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.AvisoReposicaoId;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.IAvisoReposicaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo.IProdutoCatalogoRepositorioJpa;

/** Fila de aviso em AVR_AVISO_REPOSICAO, ligada ao produto do catálogo por PCT_ID. */
public class AvisoReposicaoRepositorio implements IAvisoReposicaoRepositorio {
	public static final String PRODUTO_INEXISTENTE_MODELO = "Não existe produto com o SKU %s";

	private final IAvisoReposicaoRepositorioJpa repositorioJpa;
	private final IProdutoCatalogoRepositorioJpa produtoRepositorioJpa;
	private final TransactionTemplate transacao;

	public AvisoReposicaoRepositorio(IAvisoReposicaoRepositorioJpa repositorioJpa,
			IProdutoCatalogoRepositorioJpa produtoRepositorioJpa, PlatformTransactionManager transactionManager) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.produtoRepositorioJpa = Objects.requireNonNull(produtoRepositorioJpa);
		this.transacao = new TransactionTemplate(Objects.requireNonNull(transactionManager));
	}

	@Override
	public AvisoReposicao incluir(AvisoReposicao aviso) {
		Objects.requireNonNull(aviso);
		return Objects.requireNonNull(transacao.execute(status -> {
			var produto = produtoRepositorioJpa.findBySku(aviso.getProduto().toString()).orElseThrow(
					() -> new IllegalArgumentException(PRODUTO_INEXISTENTE_MODELO.formatted(aviso.getProduto())));
			return repositorioJpa.saveAndFlush(new AvisoReposicaoJpa(aviso, produto)).paraDominio();
		}));
	}

	@Override
	public boolean existe(UsuarioIdentificador cliente, Sku produto) {
		return repositorioJpa.existsByClienteAndProdutoSku(cliente.toString(), produto.toString());
	}

	@Override
	public Optional<AvisoReposicao> buscar(UsuarioIdentificador cliente, Sku produto) {
		return repositorioJpa.findByClienteAndProdutoSku(cliente.toString(), produto.toString())
				.map(AvisoReposicaoJpa::paraDominio);
	}

	@Override
	public List<AvisoReposicao> fila(Sku produto, int limite) {
		return repositorioJpa.findByProdutoSkuOrderByInscritoEmAscIdentificadorAsc(produto.toString(),
				Limit.of(Math.max(1, limite))).stream().map(AvisoReposicaoJpa::paraDominio).toList();
	}

	@Override
	public int contar(Sku produto) {
		return Math.toIntExact(repositorioJpa.countByProdutoSku(produto.toString()));
	}

	@Override
	public Map<Sku, Integer> contarPorProduto() {
		var mapa = new LinkedHashMap<Sku, Integer>();
		for (var linha : repositorioJpa.contarPorProduto()) {
			mapa.put(new Sku((String) linha[0]), Math.toIntExact((Long) linha[1]));
		}
		return mapa;
	}

	@Override
	public boolean excluir(AvisoReposicaoId identificador) {
		Objects.requireNonNull(identificador);
		return Objects.requireNonNull(
				transacao.execute(status -> repositorioJpa.excluirPorIdentificador(identificador.valor()))) > 0;
	}

	@Override
	public int excluirPorProduto(Sku produto) {
		Objects.requireNonNull(produto);
		return Objects.requireNonNull(transacao.execute(status -> repositorioJpa.excluirPorSku(produto.toString())));
	}
}

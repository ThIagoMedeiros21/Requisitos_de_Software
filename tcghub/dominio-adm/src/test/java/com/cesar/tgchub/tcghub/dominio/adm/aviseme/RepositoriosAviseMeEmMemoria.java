package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.IAvisoReposicaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.ILoteDisparoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.INotificacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.FiltroProdutoCatalogo;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Produto;
import com.cesar.tgchub.tcghub.dominio.adm.produto.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IProdutoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

/** Repositórios em memória do Avise-me e do catálogo, com a mesma semântica das consultas JPA. */
final class RepositoriosAviseMeEmMemoria {
	private final Avisos avisos = new Avisos();
	private final Lotes lotes = new Lotes();
	private final Notificacoes notificacoes = new Notificacoes();
	private final Produtos produtos = new Produtos();

	IAvisoReposicaoRepositorio avisos() {
		return avisos;
	}

	ILoteDisparoRepositorio lotes() {
		return lotes;
	}

	INotificacaoRepositorio notificacoes() {
		return notificacoes;
	}

	IProdutoRepositorio produtos() {
		return produtos;
	}

	static final Comparator<AvisoReposicao> ORDEM_FILA = Comparator.comparing(AvisoReposicao::getInscritoEm)
			.thenComparing(a -> a.getIdentificador().orElseThrow().valor());

	private static final class Avisos implements IAvisoReposicaoRepositorio {
		private final Map<Long, AvisoReposicao> dados = new LinkedHashMap<>();
		private final AtomicLong sequencia = new AtomicLong();

		@Override
		public AvisoReposicao incluir(AvisoReposicao aviso) {
			if (existe(aviso.getCliente(), aviso.getProduto())) {
				throw new IllegalStateException("aviso duplicado");
			}
			var gravado = aviso.comIdentificador(new AvisoReposicaoId(sequencia.incrementAndGet()));
			dados.put(gravado.getIdentificador().orElseThrow().valor(), gravado);
			return gravado;
		}

		@Override
		public boolean existe(UsuarioIdentificador cliente, Sku produto) {
			return buscar(cliente, produto).isPresent();
		}

		@Override
		public Optional<AvisoReposicao> buscar(UsuarioIdentificador cliente, Sku produto) {
			return dados.values().stream().filter(a -> a.pertenceA(cliente) && a.getProduto().equals(produto))
					.findFirst();
		}

		@Override
		public List<AvisoReposicao> fila(Sku produto, int limite) {
			return dados.values().stream().filter(a -> a.getProduto().equals(produto)).sorted(ORDEM_FILA)
					.limit(limite).toList();
		}

		@Override
		public int contar(Sku produto) {
			return fila(produto, Integer.MAX_VALUE).size();
		}

		@Override
		public Map<Sku, Integer> contarPorProduto() {
			var mapa = new TreeMap<Sku, Integer>(Comparator.comparing(Sku::toString));
			dados.values().forEach(a -> mapa.merge(a.getProduto(), 1, Integer::sum));
			return mapa;
		}

		@Override
		public boolean excluir(AvisoReposicaoId identificador) {
			return dados.remove(identificador.valor()) != null;
		}

		@Override
		public int excluirPorProduto(Sku produto) {
			var antes = dados.size();
			dados.values().removeIf(a -> a.getProduto().equals(produto));
			return antes - dados.size();
		}
	}

	private static final class Lotes implements ILoteDisparoRepositorio {
		private final Map<Long, LoteDisparo> dados = new LinkedHashMap<>();
		private final AtomicLong sequencia = new AtomicLong();

		@Override
		public LoteDisparo incluir(LoteDisparo lote) {
			var gravado = lote.comIdentificador(new LoteDisparoId(sequencia.incrementAndGet()));
			dados.put(gravado.getIdentificador().orElseThrow().valor(), gravado);
			return gravado;
		}

		@Override
		public Optional<LoteDisparo> buscar(LoteDisparoId identificador) {
			return Optional.ofNullable(dados.get(identificador.valor()));
		}

		@Override
		public List<LoteDisparo> listar(Optional<Sku> produto) {
			return dados.values().stream().filter(l -> produto.map(l.getProduto()::equals).orElse(true))
					.sorted(Comparator.comparing(LoteDisparo::getDisparadoEm)
							.thenComparing(l -> l.getIdentificador().orElseThrow().valor()).reversed())
					.toList();
		}
	}

	private static final class Notificacoes implements INotificacaoRepositorio {
		private final Map<Long, Notificacao> dados = new LinkedHashMap<>();
		private final AtomicLong sequencia = new AtomicLong();

		@Override
		public Notificacao incluir(Notificacao notificacao) {
			var gravada = notificacao.comIdentificador(new NotificacaoId(sequencia.incrementAndGet()));
			dados.put(gravada.getIdentificador().orElseThrow().valor(), gravada);
			return gravada;
		}

		@Override
		public void alterar(Notificacao notificacao) {
			var id = notificacao.getIdentificador().orElseThrow().valor();
			if (!dados.containsKey(id)) {
				throw new IllegalStateException("notificação inexistente");
			}
			dados.put(id, notificacao);
		}

		@Override
		public Optional<Notificacao> buscar(NotificacaoId identificador) {
			return Optional.ofNullable(dados.get(identificador.valor()));
		}

		@Override
		public int contarNaoLidas(UsuarioIdentificador cliente) {
			return (int) dados.values().stream().filter(n -> n.pertenceA(cliente) && n.naoLida()).count();
		}

		@Override
		public List<Notificacao> listarDoCliente(UsuarioIdentificador cliente) {
			return filtrar(n -> n.pertenceA(cliente) && n.visivelNaLista()).sorted(Comparator
					.comparing(Notificacao::getCriadaEm).thenComparing(n -> n.getIdentificador().orElseThrow().valor())
					.reversed()).toList();
		}

		@Override
		public List<Notificacao> reservasAtivas(Sku produto) {
			return filtrar(n -> n.getProduto().equals(produto)
					&& n.getReserva().status() == StatusReserva.ATIVA).toList();
		}

		@Override
		public int contarReservasVigentes(Sku produto, Instant agora) {
			return (int) filtrar(n -> n.getProduto().equals(produto) && n.getReserva().vigente(agora)).count();
		}

		@Override
		public List<Notificacao> reservasVencidas(Instant agora) {
			return filtrar(n -> n.getReserva().vencida(agora)).toList();
		}

		@Override
		public List<Notificacao> conversiveis(UsuarioIdentificador cliente, Sku produto, Instant desde, Instant ate) {
			return filtrar(n -> n.pertenceA(cliente) && n.getProduto().equals(produto) && !n.convertida()
					&& !n.getCriadaEm().isBefore(desde) && !n.getCriadaEm().isAfter(ate)).toList();
		}

		@Override
		public List<Notificacao> doLote(LoteDisparoId lote) {
			return filtrar(n -> n.getLote().equals(Optional.of(lote))).toList();
		}

		@Override
		public long contarEnviadas(Optional<Instant> desde, Optional<Instant> ate) {
			return filtrar(noPeriodo(desde, ate)).count();
		}

		@Override
		public long contarConvertidas(Optional<Instant> desde, Optional<Instant> ate) {
			return filtrar(noPeriodo(desde, ate).and(Notificacao::convertida)).count();
		}

		private static Predicate<Notificacao> noPeriodo(Optional<Instant> desde, Optional<Instant> ate) {
			return n -> desde.map(d -> !n.getCriadaEm().isBefore(d)).orElse(true)
					&& ate.map(a -> !n.getCriadaEm().isAfter(a)).orElse(true);
		}

		private java.util.stream.Stream<Notificacao> filtrar(Predicate<Notificacao> filtro) {
			return dados.values().stream().filter(filtro);
		}
	}

	private static final class Produtos implements IProdutoRepositorio {
		private final Map<ProdutoIdentificador, Produto> dados = new LinkedHashMap<>();

		@Override
		public Produto incluir(Produto produto) {
			dados.put(produto.getIdentificador().orElseThrow(), produto);
			return produto;
		}

		@Override
		public boolean existePorIdentificador(ProdutoIdentificador identificador) {
			return dados.containsKey(identificador);
		}

		@Override
		public Produto buscarPorIdentificador(ProdutoIdentificador identificador) {
			var produto = dados.get(identificador);
			if (produto == null) {
				throw new AgregadoInexistenteExcecao("produto inexistente");
			}
			return produto;
		}

		@Override
		public void alterar(Produto produto) {
			dados.put(produto.getIdentificador().orElseThrow(), produto);
		}

		@Override
		public void excluir(ProdutoIdentificador identificador) {
			dados.remove(identificador);
		}

		@Override
		public boolean existePorSku(Sku sku, Optional<ProdutoIdentificador> identificadorIgnorado) {
			return dados.values().stream().anyMatch(
					p -> p.getSku().equals(sku) && !p.getIdentificador().equals(identificadorIgnorado));
		}

		@Override
		public Optional<Produto> buscarPorSku(Sku sku) {
			return dados.values().stream().filter(p -> p.getSku().equals(sku)).findFirst();
		}

		@Override
		public List<Produto> listar(FiltroProdutoCatalogo filtro) {
			return new ArrayList<>(dados.values());
		}
	}
}

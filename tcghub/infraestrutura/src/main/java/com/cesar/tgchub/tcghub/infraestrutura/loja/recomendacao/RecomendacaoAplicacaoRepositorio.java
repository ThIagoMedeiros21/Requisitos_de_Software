package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.OpcoesFiltroRecomendacao;
import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.PreferenciasUsuarioProjecao;
import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.RecomendacaoConsulta;
import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.RecomendacaoOrdenacao;
import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.RecomendacaoResumoProjecao;
import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.spi.IRecomendacaoAplicacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.FiltroCatalogoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.TipoProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.StatusReservaEstoque;
import com.cesar.tgchub.tcghub.infraestrutura.loja.catalogo.IProdutoLojaRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.loja.catalogo.ProdutoLojaJpa;
import com.cesar.tgchub.tcghub.infraestrutura.loja.estoque.DisponibilidadeProdutoJpa;
import com.cesar.tgchub.tcghub.infraestrutura.loja.estoque.IDisponibilidadeProdutoRepositorioJpa;
import com.cesar.tgchub.tcghub.infraestrutura.loja.estoque.ReservaEstoqueJpa;

import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class RecomendacaoAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<RecomendacaoResumoProjecao, RecomendacaoOrdenacao, RecomendacaoConsulta>
		implements IRecomendacaoAplicacaoRepositorio {
	private final ICartaPopularRepositorioJpa cartaPopularRepositorioJpa;
	private final IPreferenciasUsuarioRepositorioJpa preferenciasRepositorioJpa;
	private final IProdutoLojaRepositorioJpa produtoRepositorioJpa;
	private final IDisponibilidadeProdutoRepositorioJpa disponibilidadeRepositorioJpa;
	private final @Nullable TransactionTemplate transactionTemplate;

	public RecomendacaoAplicacaoRepositorio(ICartaPopularRepositorioJpa cartaPopularRepositorioJpa,
			IPreferenciasUsuarioRepositorioJpa preferenciasRepositorioJpa,
			IProdutoLojaRepositorioJpa produtoRepositorioJpa,
			IDisponibilidadeProdutoRepositorioJpa disponibilidadeRepositorioJpa) {
		this.cartaPopularRepositorioJpa = Objects.requireNonNull(cartaPopularRepositorioJpa);
		this.preferenciasRepositorioJpa = Objects.requireNonNull(preferenciasRepositorioJpa);
		this.produtoRepositorioJpa = Objects.requireNonNull(produtoRepositorioJpa);
		this.disponibilidadeRepositorioJpa = Objects.requireNonNull(disponibilidadeRepositorioJpa);
		this.transactionTemplate = null;
	}

	public RecomendacaoAplicacaoRepositorio(ICartaPopularRepositorioJpa cartaPopularRepositorioJpa,
			IPreferenciasUsuarioRepositorioJpa preferenciasRepositorioJpa,
			IProdutoLojaRepositorioJpa produtoRepositorioJpa,
			IDisponibilidadeProdutoRepositorioJpa disponibilidadeRepositorioJpa,
			PlatformTransactionManager transactionManager) {
		this.cartaPopularRepositorioJpa = Objects.requireNonNull(cartaPopularRepositorioJpa);
		this.preferenciasRepositorioJpa = Objects.requireNonNull(preferenciasRepositorioJpa);
		this.produtoRepositorioJpa = Objects.requireNonNull(produtoRepositorioJpa);
		this.disponibilidadeRepositorioJpa = Objects.requireNonNull(disponibilidadeRepositorioJpa);
		this.transactionTemplate = new TransactionTemplate(Objects.requireNonNull(transactionManager));
	}

	@Override
	protected Page<RecomendacaoResumoProjecao> pesquisar(RecomendacaoConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);

		var colecaoFiltro = consulta.getColecao().map(s -> s.toLowerCase(Locale.ROOT)).orElse(null);
		var corFiltro = consulta.getCor().map(FiltroCatalogoLoja::normalizarCor).orElse(null);
		var raridadeFiltro = consulta.getRaridade().map(s -> s.toLowerCase(Locale.ROOT)).orElse(null);
		var tipoFiltro = consulta.getTipo().map(s -> s.toLowerCase(Locale.ROOT)).orElse(null);
		var precoMin = consulta.getPrecoMinimo().orElse(null);
		var precoMax = consulta.getPrecoMaximo().orElse(null);

		var filtrados = listarCartasPopularesDisponiveisInterno().stream()
				.filter(item -> colecaoFiltro == null || (item.getColecaoId() != null
						&& item.getColecaoId().toLowerCase(Locale.ROOT).equals(colecaoFiltro)))
				.filter(item -> corFiltro == null || corCorresponde(item.getCor(), corFiltro))
				.filter(item -> raridadeFiltro == null || (item.getRaridade() != null
						&& item.getRaridade().toLowerCase(Locale.ROOT).equals(raridadeFiltro)))
				.filter(item -> tipoFiltro == null || (item.getTipoCarta() != null
						&& item.getTipoCarta().toLowerCase(Locale.ROOT).equals(tipoFiltro)))
				.filter(item -> precoMin == null || item.getPrecoAtual().compareTo(precoMin) >= 0)
				.filter(item -> precoMax == null || item.getPrecoAtual().compareTo(precoMax) <= 0)
				.sorted(comparadorPara(consulta))
				.toList();

		int inicio = (int) Math.min(pageable.getOffset(), filtrados.size());
		int fim = Math.min(inicio + pageable.getPageSize(), filtrados.size());
		return new PageImpl<>(filtrados.subList(inicio, fim), pageable, filtrados.size());
	}

	@Override
	protected String paraPropriedadeOrdenacao(RecomendacaoOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case RELEVANCIA -> "posicaoPopular";
		case MENOR_PRECO, MAIOR_PRECO -> "precoAtual";
		case NOME_AZ -> "nome";
		};
	}

	@Override
	public Optional<PreferenciasUsuarioProjecao> buscarPreferenciasPorUsuario(String usuarioId) {
		Objects.requireNonNull(usuarioId, "O identificador do usuário é obrigatório");
		if (transactionTemplate != null) {
			return Objects.requireNonNull(
					transactionTemplate.execute(status -> buscarPreferenciasInterno(usuarioId)));
		}
		return buscarPreferenciasInterno(usuarioId);
	}

	@Override
	public List<RecomendacaoResumoProjecao> listarCartasPopularesDisponiveis() {
		if (transactionTemplate != null) {
			return Objects.requireNonNull(
					transactionTemplate.execute(status -> listarCartasPopularesDisponiveisInterno()));
		}
		return listarCartasPopularesDisponiveisInterno();
	}

	@Override
	public OpcoesFiltroRecomendacao listarOpcoesFiltroDisponiveis() {
		if (transactionTemplate != null) {
			return Objects.requireNonNull(
					transactionTemplate.execute(status -> listarOpcoesFiltroInterno()));
		}
		return listarOpcoesFiltroInterno();
	}

	private Optional<PreferenciasUsuarioProjecao> buscarPreferenciasInterno(String usuarioId) {
		return preferenciasRepositorioJpa.findByUsuario(usuarioId)
				.map(jpa -> new PreferenciasUsuarioProjecao(true,
						jpa.getColecoes().stream().map(PreferenciaColecaoJpa::getColecao).toList(),
						jpa.getCores().stream().map(PreferenciaCorJpa::getCor).toList(),
						jpa.getTipos().stream().map(PreferenciaTipoJpa::getTipoCarta).toList(),
						jpa.getRaridades().stream().map(PreferenciaRaridadeJpa::getRaridade).toList(),
						jpa.getPrecoMinimo(), jpa.getPrecoMaximo()));
	}

	private List<RecomendacaoResumoProjecao> listarCartasPopularesDisponiveisInterno() {
		var populares = cartaPopularRepositorioJpa.findByAtivoTrueOrderByPosicaoAsc();
		if (populares.isEmpty()) {
			return List.of();
		}
		var produtosAtivos = produtoRepositorioJpa.findByAtivoTrueOrderByCodigoAsc();
		var disponibilidadesPorProduto = mapearDisponibilidades();

		var produtosPorCarta = new LinkedHashMap<String, List<ProdutoLojaJpa>>();
		for (var produto : produtosAtivos) {
			if (produto.getTipoProduto() != TipoProdutoLoja.CARTA_AVULSA || produto.getCarta() == null) {
				continue;
			}
			int disponivel = disponibilidadesPorProduto.getOrDefault(produto.getCodigo(), 0);
			if (disponivel <= 0) {
				continue;
			}
			produtosPorCarta.computeIfAbsent(produto.getCarta(), ignored -> new java.util.ArrayList<>()).add(produto);
		}

		var comparadorVariante = Comparator.comparing(ProdutoLojaJpa::getPrecoAtual)
				.thenComparing(
						p -> p.getCondicao() != null && p.getCondicao().equalsIgnoreCase("Near Mint"),
						Comparator.reverseOrder())
				.thenComparing(ProdutoLojaJpa::getCodigo);

		var resultado = new java.util.ArrayList<RecomendacaoResumoProjecao>();
		for (var popular : populares) {
			var variantes = produtosPorCarta.get(popular.getCarta());
			if (variantes == null || variantes.isEmpty()) {
				continue;
			}
			var eleita = variantes.stream().min(comparadorVariante).orElseThrow();
			int disponivel = disponibilidadesPorProduto.getOrDefault(eleita.getCodigo(), 0);
			resultado.add(new RecomendacaoResumoProjecao(eleita.getCodigo(), popular.getCarta(), eleita.getColecao(),
					eleita.getNome(), eleita.getCondicao(), eleita.getCor(), eleita.getRaridade(),
					eleita.getTipoCarta(), eleita.getPrecoAtual(), disponivel, popular.getPosicao()));
		}
		return List.copyOf(resultado);
	}

	private OpcoesFiltroRecomendacao listarOpcoesFiltroInterno() {
		var produtosAtivos = produtoRepositorioJpa.findByAtivoTrueOrderByCodigoAsc();
		var disponibilidadesPorProduto = mapearDisponibilidades();

		var colecoes = new LinkedHashSet<String>();
		var cores = new LinkedHashSet<String>();
		var raridades = new LinkedHashSet<String>();
		var tipos = new LinkedHashSet<String>();

		for (var produto : produtosAtivos) {
			if (produto.getTipoProduto() != TipoProdutoLoja.CARTA_AVULSA || produto.getCarta() == null) {
				continue;
			}
			if (disponibilidadesPorProduto.getOrDefault(produto.getCodigo(), 0) <= 0) {
				continue;
			}
			if (produto.getColecao() != null && !produto.getColecao().isBlank()) {
				colecoes.add(produto.getColecao());
			}
			if (produto.getCor() != null && !produto.getCor().isBlank()) {
				for (var token : produto.getCor().split("[/,;]+")) {
					var limpo = token.trim();
					if (!limpo.isEmpty()) {
						cores.add(limpo);
					}
				}
			}
			if (produto.getRaridade() != null && !produto.getRaridade().isBlank()) {
				raridades.add(produto.getRaridade());
			}
			if (produto.getTipoCarta() != null && !produto.getTipoCarta().isBlank()) {
				tipos.add(produto.getTipoCarta());
			}
		}
		return new OpcoesFiltroRecomendacao(List.copyOf(colecoes), List.copyOf(cores), List.copyOf(raridades),
				List.copyOf(tipos));
	}

	private Map<String, Integer> mapearDisponibilidades() {
		var mapa = new LinkedHashMap<String, Integer>();
		for (var disp : disponibilidadeRepositorioJpa.findAll()) {
			mapa.put(disp.getProduto(), calcularDisponivel(disp));
		}
		return mapa;
	}

	private static int calcularDisponivel(DisponibilidadeProdutoJpa disp) {
		int reservado = disp.getReservas().stream()
				.filter(r -> r.getStatus() == StatusReservaEstoque.ATIVA)
				.mapToInt(ReservaEstoqueJpa::getQuantidade)
				.sum();
		return Math.max(0, disp.getQuantidadeTotal() - reservado);
	}

	private static Comparator<RecomendacaoResumoProjecao> comparadorPara(RecomendacaoConsulta consulta) {
		var ordenacao = consulta.getOrdenacao().orElse(RecomendacaoOrdenacao.RELEVANCIA);
		Comparator<RecomendacaoResumoProjecao> base = switch (ordenacao) {
		case RELEVANCIA -> Comparator
				.comparing((RecomendacaoResumoProjecao p) -> Objects.requireNonNullElse(p.getPosicaoPopular(),
						Integer.MAX_VALUE))
				.thenComparing(RecomendacaoResumoProjecao::getCartaId);
		case MENOR_PRECO -> Comparator.comparing(RecomendacaoResumoProjecao::getPrecoAtual)
				.thenComparing(RecomendacaoResumoProjecao::getCartaId);
		case MAIOR_PRECO -> Comparator.comparing(RecomendacaoResumoProjecao::getPrecoAtual, Comparator.reverseOrder())
				.thenComparing(RecomendacaoResumoProjecao::getCartaId);
		case NOME_AZ -> Comparator
				.comparing((RecomendacaoResumoProjecao p) -> p.getNome().toLowerCase(Locale.ROOT))
				.thenComparing(RecomendacaoResumoProjecao::getCartaId);
		};
		return consulta.isDescendente() && ordenacao != RecomendacaoOrdenacao.MAIOR_PRECO ? base.reversed() : base;
	}

	private static boolean corCorresponde(@Nullable String corProduto, String corFiltroNormalizada) {
		if (corProduto == null || corProduto.isBlank()) {
			return false;
		}
		for (var token : corProduto.split("[/,;]+")) {
			var limpo = token.trim();
			if (!limpo.isEmpty() && FiltroCatalogoLoja.normalizarCor(limpo).equals(corFiltroNormalizada)) {
				return true;
			}
		}
		return false;
	}
}

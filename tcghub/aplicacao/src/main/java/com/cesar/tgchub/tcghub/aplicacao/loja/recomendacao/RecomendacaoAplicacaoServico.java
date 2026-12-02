package com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.spi.IRecomendacaoAplicacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.FiltroCatalogoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.CartaPopular;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.CartaPopularAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.CartaPopularIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.CorId;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.FaixaPreco;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PreferenciasUsuarioServico;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.RaridadeId;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.Recomendacao;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.RecomendacaoServico;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.TipoCartaId;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.ICartaPopularRepositorio;

import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.IAgregadoServico;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public final class RecomendacaoAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<CartaPopularIdentificador, CartaPopular, CartaPopularAutorizacoes, RecomendacaoResumoProjecao, RecomendacaoConsulta> {
	private static final Locale LOCALE_PT_BR = Locale.forLanguageTag("pt-BR");

	private final IRecomendacaoAplicacaoRepositorio aplicacaoRepositorio;
	private final ICartaPopularRepositorio cartaPopularRepositorio;
	private final RecomendacaoServico recomendacaoServico;
	private final PreferenciasUsuarioServico preferenciasServico;
	private final IProdutoLojaRepositorio produtoRepositorio;
	private final IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio;
	private final ISegurancaServico segurancaServico;

	public RecomendacaoAplicacaoServico(IRecomendacaoAplicacaoRepositorio repositorio,
			ICartaPopularRepositorio cartaPopularRepositorio, RecomendacaoServico recomendacaoServico,
			PreferenciasUsuarioServico preferenciasServico, IProdutoLojaRepositorio produtoRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio, ISegurancaServico segurancaServico) {
		super(repositorio, new CartaPopularLeituraServico(cartaPopularRepositorio, recomendacaoServico));
		this.aplicacaoRepositorio = Objects.requireNonNull(repositorio, "O repositório de aplicação é obrigatório");
		this.cartaPopularRepositorio = Objects.requireNonNull(cartaPopularRepositorio,
				"O repositório de cartas populares é obrigatório");
		this.recomendacaoServico = Objects.requireNonNull(recomendacaoServico,
				"O serviço de recomendação é obrigatório");
		this.preferenciasServico = Objects.requireNonNull(preferenciasServico,
				"O serviço de preferências é obrigatório");
		this.produtoRepositorio = Objects.requireNonNull(produtoRepositorio, "O repositório de produtos é obrigatório");
		this.disponibilidadeRepositorio = Objects.requireNonNull(disponibilidadeRepositorio,
				"O repositório de disponibilidade é obrigatório");
		this.segurancaServico = Objects.requireNonNull(segurancaServico, "O serviço de segurança é obrigatório");
	}

	public ResultadoRecomendacaoConsulta recomendarParaUsuarioAutenticado(RecomendacaoConsulta filtro) {
		Objects.requireNonNull(filtro, "O filtro da consulta é obrigatório");
		var usuarioId = new UsuarioIdentificador(segurancaServico.getUsuario());
		var resultado = recomendacaoServico.recomendar(usuarioId);
		var preferencias = preferenciasServico.consultarOuInstanciar(usuarioId);

		var itensEnriquecidos = enriquecerRecomendacoes(resultado.getItens());
		var filtrados = filtrarRecomendacoes(itensEnriquecidos, filtro);
		var ordenados = ordenarRecomendacoes(filtrados, filtro);

		var pesoHistorico = calcularPesoHistorico(resultado.getFonte());
		var pesoPreferencias = calcularPesoPreferencias(resultado.getFonte());
		var precoMedio = resultado.getPrecoMedioHistorico().orElse(null);
		var faixaPreferida = formatarFaixaPrecoPreferida(preferencias.getFaixaPreco(), precoMedio);

		return new ResultadoRecomendacaoConsulta(resultado.getFonte(), pesoHistorico, pesoPreferencias,
				resultado.getColecaoFavorita().orElse(null), resultado.getCategoriaMaisComprada().orElse(null),
				faixaPreferida, precoMedio, PreferenciasUsuarioProjecao.de(preferencias), ordenados,
				aplicacaoRepositorio.listarOpcoesFiltroDisponiveis());
	}

	public List<RecomendacaoResumoProjecao> listarPopularesDisponiveis() {
		if (!recomendacaoServico.criarAutorizacoes().getBuscar()) {
			throw new NaoAutorizadoExcecao("Usuário não autorizado a consultar recomendações");
		}
		return enriquecerRecomendacoes(recomendacaoServico.recomendarPopulares());
	}

	public PreferenciasUsuarioProjecao consultarPreferencias() {
		var usuarioId = new UsuarioIdentificador(segurancaServico.getUsuario());
		return PreferenciasUsuarioProjecao.de(preferenciasServico.consultarOuInstanciar(usuarioId));
	}

	public PreferenciasUsuarioProjecao salvarPreferencias(List<String> colecoes, List<String> cores, List<String> tipos,
			List<String> raridades, @Nullable BigDecimal precoMinimo, @Nullable BigDecimal precoMaximo) {
		Objects.requireNonNull(colecoes, "As coleções não podem ser nulas");
		Objects.requireNonNull(cores, "As cores não podem ser nulas");
		Objects.requireNonNull(tipos, "Os tipos não podem ser nulos");
		Objects.requireNonNull(raridades, "As raridades não podem ser nulas");
		var usuarioId = new UsuarioIdentificador(segurancaServico.getUsuario());
		var faixa = FaixaPreco.deOpcionais(precoMinimo, precoMaximo);
		var salvo = preferenciasServico.salvar(usuarioId, colecoes.stream().map(ColecaoIdentificador::new).toList(),
				cores.stream().map(CorId::new).toList(), tipos.stream().map(TipoCartaId::new).toList(),
				raridades.stream().map(RaridadeId::new).toList(), faixa);
		return PreferenciasUsuarioProjecao.de(salvo);
	}

	public PreferenciasUsuarioProjecao removerPreferencias() {
		var usuarioId = new UsuarioIdentificador(segurancaServico.getUsuario());
		preferenciasServico.remover(usuarioId);
		return PreferenciasUsuarioProjecao.vazia();
	}

	private List<RecomendacaoResumoProjecao> enriquecerRecomendacoes(List<Recomendacao> recomendacoes) {
		if (recomendacoes.isEmpty()) {
			return List.of();
		}
		var produtosPorId = new LinkedHashMap<ProdutoIdentificador, ProdutoLoja>();
		for (var produto : produtoRepositorio.listarTodosAtivos()) {
			produto.getIdentificador().ifPresent(id -> produtosPorId.put(id, produto));
		}
		var posicoesPopulares = new LinkedHashMap<CartaIdentificador, Integer>();
		for (var popular : cartaPopularRepositorio.listarAtivasOrdenadas()) {
			posicoesPopulares.putIfAbsent(popular.getCarta(), popular.getPosicao());
		}

		var lista = new ArrayList<RecomendacaoResumoProjecao>(recomendacoes.size());
		for (var rec : recomendacoes) {
			var produto = produtosPorId.get(rec.getProduto());
			if (produto == null) {
				if (!produtoRepositorio.existePorIdentificador(rec.getProduto())) {
					continue;
				}
				produto = produtoRepositorio.buscarPorIdentificador(rec.getProduto());
			}
			int disponivel = disponibilidadeRepositorio.existePorProduto(rec.getProduto())
					? disponibilidadeRepositorio.buscarPorProduto(rec.getProduto()).quantidadeDisponivel()
					: 0;
			Integer posicao = RecomendacaoServico.FONTE_POPULARES.equals(rec.getFonte())
					? posicoesPopulares.get(rec.getCarta())
					: null;
			lista.add(new RecomendacaoResumoProjecao(rec.getProduto().toString(), rec.getCarta().toString(),
					produto.getColecao().map(Object::toString).orElse(null), produto.getNome(),
					produto.getCondicao().orElse(null), produto.getCor().orElse(null),
					produto.getRaridade().orElse(null), produto.getTipoCarta().orElse(null), produto.getPrecoAtual(),
					disponivel, rec.getPontuacao(), rec.getPontuacaoHistorico(), rec.getPontuacaoPreferencias(),
					rec.isJaComprada(), rec.getFonte(), rec.getMotivo(), rec.getCriteriosAtendidos(), posicao));
		}
		return List.copyOf(lista);
	}

	private static List<RecomendacaoResumoProjecao> filtrarRecomendacoes(List<RecomendacaoResumoProjecao> itens,
			RecomendacaoConsulta filtro) {
		var colecaoFiltro = filtro.getColecao().map(s -> s.toLowerCase(Locale.ROOT)).orElse(null);
		var corFiltro = filtro.getCor().map(FiltroCatalogoLoja::normalizarCor).orElse(null);
		var raridadeFiltro = filtro.getRaridade().map(s -> s.toLowerCase(Locale.ROOT)).orElse(null);
		var tipoFiltro = filtro.getTipo().map(s -> s.toLowerCase(Locale.ROOT)).orElse(null);
		var precoMin = filtro.getPrecoMinimo().orElse(null);
		var precoMax = filtro.getPrecoMaximo().orElse(null);

		return itens.stream().filter(item -> {
			if (colecaoFiltro != null && (item.getColecaoId() == null
					|| !item.getColecaoId().toLowerCase(Locale.ROOT).equals(colecaoFiltro))) {
				return false;
			}
			if (corFiltro != null && !corCorresponde(item.getCor(), corFiltro)) {
				return false;
			}
			if (raridadeFiltro != null && (item.getRaridade() == null
					|| !item.getRaridade().toLowerCase(Locale.ROOT).equals(raridadeFiltro))) {
				return false;
			}
			if (tipoFiltro != null && (item.getTipoCarta() == null
					|| !item.getTipoCarta().toLowerCase(Locale.ROOT).equals(tipoFiltro))) {
				return false;
			}
			if (precoMin != null && item.getPrecoAtual().compareTo(precoMin) < 0) {
				return false;
			}
			if (precoMax != null && item.getPrecoAtual().compareTo(precoMax) > 0) {
				return false;
			}
			return true;
		}).toList();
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

	private static List<RecomendacaoResumoProjecao> ordenarRecomendacoes(List<RecomendacaoResumoProjecao> itens,
			RecomendacaoConsulta filtro) {
		var ordenacao = filtro.getOrdenacao().orElse(RecomendacaoOrdenacao.RELEVANCIA);
		if (ordenacao == RecomendacaoOrdenacao.RELEVANCIA) {
			return itens;
		}
		Comparator<RecomendacaoResumoProjecao> comparador = switch (ordenacao) {
		case RELEVANCIA -> Comparator.comparing(RecomendacaoResumoProjecao::getCartaId);
		case MENOR_PRECO -> Comparator.comparing(RecomendacaoResumoProjecao::getPrecoAtual)
				.thenComparing(RecomendacaoResumoProjecao::getCartaId);
		case MAIOR_PRECO -> Comparator.comparing(RecomendacaoResumoProjecao::getPrecoAtual, Comparator.reverseOrder())
				.thenComparing(RecomendacaoResumoProjecao::getCartaId);
		case NOME_AZ -> Comparator
				.comparing((RecomendacaoResumoProjecao item) -> item.getNome().toLowerCase(Locale.ROOT))
				.thenComparing(RecomendacaoResumoProjecao::getCartaId);
		};
		return itens.stream().sorted(comparador).toList();
	}

	private static BigDecimal calcularPesoHistorico(String fonte) {
		return switch (fonte) {
		case RecomendacaoServico.FONTE_COMBINADO -> RecomendacaoServico.PESO_HISTORICO;
		case RecomendacaoServico.FONTE_HISTORICO -> BigDecimal.ONE;
		default -> BigDecimal.ZERO;
		};
	}

	private static BigDecimal calcularPesoPreferencias(String fonte) {
		return switch (fonte) {
		case RecomendacaoServico.FONTE_COMBINADO -> RecomendacaoServico.PESO_PREFERENCIAS;
		case RecomendacaoServico.FONTE_PREFERENCIAS -> BigDecimal.ONE;
		default -> BigDecimal.ZERO;
		};
	}

	private static @Nullable String formatarFaixaPrecoPreferida(Optional<FaixaPreco> faixaPreferida,
			@Nullable BigDecimal precoMedioHistorico) {
		if (faixaPreferida.isPresent()) {
			var faixa = faixaPreferida.get();
			return formatarBrl(faixa.getMinimo()) + " – " + formatarBrl(faixa.getMaximo());
		}
		if (precoMedioHistorico != null) {
			return "Média " + formatarBrl(precoMedioHistorico);
		}
		return null;
	}

	private static String formatarBrl(BigDecimal valor) {
		return "R$ " + String.format(LOCALE_PT_BR, "%,.2f", valor);
	}

	private static final class CartaPopularLeituraServico
			implements IAgregadoServico<CartaPopularIdentificador, CartaPopular, CartaPopularAutorizacoes> {
		private final ICartaPopularRepositorio cartaPopularRepositorio;
		private final RecomendacaoServico recomendacaoServico;

		private CartaPopularLeituraServico(ICartaPopularRepositorio cartaPopularRepositorio,
				RecomendacaoServico recomendacaoServico) {
			this.cartaPopularRepositorio = cartaPopularRepositorio;
			this.recomendacaoServico = recomendacaoServico;
		}

		@Override
		public CartaPopular incluir(CartaPopular agregado) {
			throw new NaoAutorizadoExcecao("Operação de escrita não suportada pelo serviço de leitura");
		}

		@Override
		public CartaPopular buscar(CartaPopularIdentificador identificador) {
			if (!criarAutorizacoes(Optional.of(identificador)).getBuscar()) {
				throw new NaoAutorizadoExcecao("Ação não autorizada");
			}
			return cartaPopularRepositorio.buscarPorIdentificador(identificador);
		}

		@Override
		public void alterar(CartaPopular agregado) {
			throw new NaoAutorizadoExcecao("Operação de escrita não suportada pelo serviço de leitura");
		}

		@Override
		public void excluir(CartaPopularIdentificador identificador) {
			throw new NaoAutorizadoExcecao("Operação de escrita não suportada pelo serviço de leitura");
		}

		@Override
		public CartaPopularAutorizacoes criarAutorizacoes(Optional<CartaPopularIdentificador> identificador) {
			var buscar = recomendacaoServico.criarAutorizacoes().getBuscar();
			return new CartaPopularAutorizacoes(false, buscar, false, false);
		}
	}
}

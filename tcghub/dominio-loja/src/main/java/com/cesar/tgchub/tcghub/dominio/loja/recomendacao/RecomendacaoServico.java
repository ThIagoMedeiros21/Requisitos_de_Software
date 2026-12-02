package com.cesar.tgchub.tcghub.dominio.loja.recomendacao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.FiltroCatalogoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.TipoProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.ICartaPopularRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IPerfilConsumoCartaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi.IPreferenciasUsuarioRepositorio;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public final class RecomendacaoServico {
	public static final BigDecimal PESO_HISTORICO = new BigDecimal("0.40");
	public static final BigDecimal PESO_PREFERENCIAS = new BigDecimal("0.60");
	public static final BigDecimal PESO_COLECAO = new BigDecimal("0.30");
	public static final BigDecimal PESO_COR = new BigDecimal("0.25");
	public static final BigDecimal PESO_TIPO = new BigDecimal("0.15");
	public static final BigDecimal PESO_RARIDADE = new BigDecimal("0.15");
	public static final BigDecimal PESO_PRECO = new BigDecimal("0.15");
	public static final BigDecimal PENALIZACAO_JA_COMPRADA = new BigDecimal("0.10");
	public static final BigDecimal TOLERANCIA_PRECO_UNICO = new BigDecimal("0.20");

	public static final String FONTE_COMBINADO = "COMBINADO";
	public static final String FONTE_HISTORICO = "HISTORICO";
	public static final String FONTE_PREFERENCIAS = "PREFERENCIAS";
	public static final String FONTE_POPULARES = "POPULARES";
	public static final String USUARIO_PROPRIO_OBRIGATORIO = "Apenas o proprietário pode consultar suas recomendações";

	private final ISegurancaServico segurancaServico;
	private final IProdutoLojaRepositorio produtoRepositorio;
	private final IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio;
	private final IPreferenciasUsuarioRepositorio preferenciasRepositorio;
	private final IPerfilConsumoCartaRepositorio perfilConsumoRepositorio;
	private final ICartaPopularRepositorio cartaPopularRepositorio;

	public RecomendacaoServico(ISegurancaServico segurancaServico, IProdutoLojaRepositorio produtoRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio,
			IPreferenciasUsuarioRepositorio preferenciasRepositorio,
			IPerfilConsumoCartaRepositorio perfilConsumoRepositorio, ICartaPopularRepositorio cartaPopularRepositorio) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico, "O serviço de segurança é obrigatório");
		this.produtoRepositorio = Objects.requireNonNull(produtoRepositorio, "O repositório de produtos é obrigatório");
		this.disponibilidadeRepositorio = Objects.requireNonNull(disponibilidadeRepositorio,
				"O repositório de disponibilidade é obrigatório");
		this.preferenciasRepositorio = Objects.requireNonNull(preferenciasRepositorio,
				"O repositório de preferências é obrigatório");
		this.perfilConsumoRepositorio = Objects.requireNonNull(perfilConsumoRepositorio,
				"O repositório de perfil de consumo é obrigatório");
		this.cartaPopularRepositorio = Objects.requireNonNull(cartaPopularRepositorio,
				"O repositório de cartas populares é obrigatório");
	}

	public RecomendacaoAutorizacoes criarAutorizacoes() {
		var possuiPapel = segurancaServico.possuiAutorizacao(Autorizacao.USUARIO.name())
				|| segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		return new RecomendacaoAutorizacoes(false, possuiPapel, false, false);
	}

	public ResultadoRecomendacao recomendar(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario, "O identificador do usuário é obrigatório");
		exigirProprietario(usuario);
		exigirPermissaoLeitura();

		var perfilAtivo = perfilConsumoRepositorio.listarPorUsuario(usuario).stream()
				.filter(p -> p.getQuantidadeLiquida() > 0)
				.toList();
		var preferenciasOpt = carregarPreferencias(usuario);

		var resumoHistorico = ResumoHistorico.de(perfilAtivo);
		boolean hasH = resumoHistorico.possuiDados();
		boolean hasP = preferenciasOpt.map(PreferenciasUsuario::possuiCriterios).orElse(false);

		if (!hasH && !hasP) {
			return new ResultadoRecomendacao(FONTE_POPULARES, recomendarPopularesSemVerificacaoPapel(),
					Optional.empty(), Optional.empty(), Optional.empty());
		}

		String fonte = determinarFonte(hasH, hasP);
		var faixaPreferencia = preferenciasOpt.flatMap(PreferenciasUsuario::getFaixaPreco);
		var variantesPorCarta = agruparVariantesElegiveisPorCarta(produtoRepositorio.listarTodosAtivos());

		var candidatos = new ArrayList<CandidatoPontuado>(variantesPorCarta.size());
		for (var entry : variantesPorCarta.entrySet()) {
			var variante = elegerVariante(entry.getValue(), faixaPreferencia);
			candidatos.add(avaliarVariante(entry.getKey(), variante, fonte, resumoHistorico, preferenciasOpt));
		}

		candidatos.sort(Comparator
				.comparing(CandidatoPontuado::pontuacaoFinal, Comparator.reverseOrder())
				.thenComparing(CandidatoPontuado::pontuacaoBruta, Comparator.reverseOrder())
				.thenComparing(CandidatoPontuado::jaComprada)
				.thenComparing(c -> c.variante().getPrecoAtual())
				.thenComparing(c -> c.recomendacao().getCarta().toString()));

		var itens = candidatos.stream().map(CandidatoPontuado::recomendacao).toList();
		return new ResultadoRecomendacao(fonte, itens, resumoHistorico.colecaoFavorita(),
				resumoHistorico.categoriaMaisComprada(), resumoHistorico.precoMedioHistorico());
	}

	public BigDecimal calcularCompatibilidade(UsuarioIdentificador usuario, CartaIdentificador carta) {
		Objects.requireNonNull(usuario, "O identificador do usuário é obrigatório");
		Objects.requireNonNull(carta, "O identificador da carta é obrigatório");
		exigirProprietario(usuario);
		exigirPermissaoLeitura();

		var perfilAtivo = perfilConsumoRepositorio.listarPorUsuario(usuario).stream()
				.filter(p -> p.getQuantidadeLiquida() > 0)
				.toList();
		var preferenciasOpt = carregarPreferencias(usuario);
		var resumoHistorico = ResumoHistorico.de(perfilAtivo);
		boolean hasH = resumoHistorico.possuiDados();
		boolean hasP = preferenciasOpt.map(PreferenciasUsuario::possuiCriterios).orElse(false);
		if (!hasH && !hasP) {
			return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
		}

		var variantesElegiveis = produtoRepositorio.listarPorCarta(carta).stream()
				.filter(this::produtoElegivel)
				.toList();
		if (variantesElegiveis.isEmpty()) {
			return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
		}

		var variante = elegerVariante(variantesElegiveis, preferenciasOpt.flatMap(PreferenciasUsuario::getFaixaPreco));
		var avaliado = avaliarVariante(carta, variante, determinarFonte(hasH, hasP), resumoHistorico, preferenciasOpt);
		return Objects.requireNonNullElse(avaliado.recomendacao().getPontuacao(),
				BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
	}

	public List<Recomendacao> recomendarPopulares() {
		exigirPermissaoLeitura();
		return recomendarPopularesSemVerificacaoPapel();
	}

	public List<CartaPopular> listarPopulares() {
		exigirPermissaoLeitura();
		return cartaPopularRepositorio.listarAtivasOrdenadas();
	}

	public BigDecimal calcularContribuicaoCorPreferencias(PreferenciasUsuario preferencias, ProdutoLoja produto) {
		Objects.requireNonNull(preferencias, "As preferências são obrigatórias");
		Objects.requireNonNull(produto, "O produto é obrigatório");
		if (preferencias.getCores().isEmpty() || produto.getCor().isEmpty()) {
			return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
		}
		var coresPreferidas = preferencias.getCores().stream()
				.map(CorId::normalizada)
				.collect(Collectors.toSet());
		var coresProduto = extrairCoresNormalizadas(produto.getCor());
		if (Collections.disjoint(coresProduto, coresPreferidas)) {
			return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
		}
		return PESO_COR.setScale(2, RoundingMode.HALF_UP);
	}

	public BigDecimal aplicarPenalizacao(BigDecimal pontuacaoBruta, boolean jaComprada) {
		Objects.requireNonNull(pontuacaoBruta, "A pontuação bruta é obrigatória");
		Validate.isTrue(pontuacaoBruta.compareTo(BigDecimal.ZERO) >= 0, "A pontuação bruta não pode ser negativa");
		if (!jaComprada) {
			return pontuacaoBruta.setScale(2, RoundingMode.HALF_UP);
		}
		var penalizada = pontuacaoBruta.subtract(PENALIZACAO_JA_COMPRADA);
		if (penalizada.compareTo(BigDecimal.ZERO) < 0) {
			penalizada = BigDecimal.ZERO;
		}
		return penalizada.setScale(2, RoundingMode.HALF_UP);
	}

	private List<Recomendacao> recomendarPopularesSemVerificacaoPapel() {
		var populares = cartaPopularRepositorio.listarAtivasOrdenadas();
		if (populares.isEmpty()) {
			return List.of();
		}
		var variantesPorCarta = agruparVariantesElegiveisPorCarta(produtoRepositorio.listarTodosAtivos());
		var resultado = new ArrayList<Recomendacao>();
		for (var popular : populares) {
			var variantes = variantesPorCarta.get(popular.getCarta());
			if (variantes == null || variantes.isEmpty()) {
				continue;
			}
			var eleita = elegerVariante(variantes, Optional.empty());
			var produtoId = eleita.getIdentificador().orElseThrow();
			var motivo = "Carta popular em destaque (#%d).".formatted(popular.getPosicao());
			resultado.add(new Recomendacao(popular.getCarta(), produtoId, null, null, null, false, FONTE_POPULARES,
					motivo, List.of("Populares #" + popular.getPosicao())));
		}
		return List.copyOf(resultado);
	}

	private Optional<PreferenciasUsuario> carregarPreferencias(UsuarioIdentificador usuario) {
		if (!preferenciasRepositorio.existePorUsuario(usuario)) {
			return Optional.empty();
		}
		return Optional.of(preferenciasRepositorio.buscarPorUsuario(usuario));
	}

	private Map<CartaIdentificador, List<ProdutoLoja>> agruparVariantesElegiveisPorCarta(List<ProdutoLoja> produtos) {
		var agrupado = new LinkedHashMap<CartaIdentificador, List<ProdutoLoja>>();
		for (var produto : produtos) {
			if (!produtoElegivel(produto)) {
				continue;
			}
			var cartaId = produto.getCarta().orElseThrow();
			agrupado.computeIfAbsent(cartaId, ignored -> new ArrayList<>()).add(produto);
		}
		return agrupado;
	}

	private boolean produtoElegivel(ProdutoLoja produto) {
		if (!produto.isAtivo() || produto.getTipoProduto() != TipoProdutoLoja.CARTA_AVULSA
				|| !produto.pertenceCarta()) {
			return false;
		}
		return quantidadeDisponivel(produto) > 0;
	}

	private int quantidadeDisponivel(ProdutoLoja produto) {
		var produtoIdOpt = produto.getIdentificador();
		if (produtoIdOpt.isEmpty()) {
			return 0;
		}
		var produtoId = produtoIdOpt.get();
		if (!disponibilidadeRepositorio.existePorProduto(produtoId)) {
			return 0;
		}
		return disponibilidadeRepositorio.buscarPorProduto(produtoId).quantidadeDisponivel();
	}

	private ProdutoLoja elegerVariante(List<ProdutoLoja> variantes, Optional<FaixaPreco> faixaPreco) {
		Comparator<ProdutoLoja> comparador = Comparator
				.<ProdutoLoja, Boolean>comparing(
						v -> faixaPreco.map(f -> f.contem(v.getPrecoAtual())).orElse(false),
						Comparator.reverseOrder())
				.thenComparing(ProdutoLoja::getPrecoAtual)
				.thenComparing(
						v -> v.getCondicao().map(c -> c.equalsIgnoreCase("Near Mint")).orElse(false),
						Comparator.reverseOrder())
				.thenComparing(v -> v.getIdentificador().map(Object::toString).orElse(""));
		return variantes.stream().min(comparador).orElseThrow();
	}

	private CandidatoPontuado avaliarVariante(CartaIdentificador cartaId, ProdutoLoja variante, String fonte,
			ResumoHistorico resumoHistorico, Optional<PreferenciasUsuario> preferenciasOpt) {
		var criterios = new LinkedHashSet<String>();

		@Nullable BigDecimal hBruto = null;
		if (resumoHistorico.possuiDados()) {
			hBruto = calcularH(variante, resumoHistorico, criterios);
		}

		@Nullable BigDecimal pBruto = null;
		if (preferenciasOpt.isPresent() && preferenciasOpt.get().possuiCriterios()) {
			pBruto = calcularP(variante, preferenciasOpt.get(), criterios);
		}

		BigDecimal sBruto;
		if (hBruto != null && pBruto != null) {
			sBruto = PESO_HISTORICO.multiply(hBruto)
					.add(PESO_PREFERENCIAS.multiply(pBruto))
					.setScale(4, RoundingMode.HALF_UP);
		} else if (hBruto != null) {
			sBruto = hBruto;
		} else if (pBruto != null) {
			sBruto = pBruto;
		} else {
			sBruto = BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
		}

		boolean jaComprada = resumoHistorico.contemCarta(cartaId);
		BigDecimal sComPenalidade = sBruto;
		if (jaComprada) {
			sComPenalidade = sComPenalidade.subtract(PENALIZACAO_JA_COMPRADA);
			if (sComPenalidade.compareTo(BigDecimal.ZERO) < 0) {
				sComPenalidade = BigDecimal.ZERO;
			}
		}

		BigDecimal pontuacaoFinal = sComPenalidade.setScale(2, RoundingMode.HALF_UP);
		@Nullable BigDecimal pontuacaoH = hBruto == null ? null : hBruto.setScale(2, RoundingMode.HALF_UP);
		@Nullable BigDecimal pontuacaoP = pBruto == null ? null : pBruto.setScale(2, RoundingMode.HALF_UP);

		var criteriosLista = List.copyOf(criterios);
		String motivo = montarMotivo(criteriosLista, jaComprada);
		ProdutoIdentificador produtoId = variante.getIdentificador().orElseThrow();

		var recomendacao = new Recomendacao(cartaId, produtoId, pontuacaoFinal, pontuacaoH, pontuacaoP, jaComprada,
				fonte, motivo, criteriosLista);
		return new CandidatoPontuado(recomendacao, variante, pontuacaoFinal, sBruto, jaComprada);
	}

	private BigDecimal calcularH(ProdutoLoja variante, ResumoHistorico historico, Set<String> criterios) {
		BigDecimal numerador = BigDecimal.ZERO;
		BigDecimal denominador = BigDecimal.ZERO;

		if (!historico.qtdPorColecao().isEmpty()) {
			denominador = denominador.add(PESO_COLECAO);
			if (variante.getColecao().isPresent()) {
				var chave = normalizarTexto(variante.getColecao().get().toString());
				int qtd = historico.qtdPorColecao().getOrDefault(chave, 0);
				if (qtd > 0) {
					var freq = frequenciaLimitada(qtd, historico.quantidadeTotal());
					numerador = numerador.add(PESO_COLECAO.multiply(freq));
					criterios.add("Coleção " + variante.getColecao().get());
				}
			}
		}

		if (!historico.qtdPorCor().isEmpty()) {
			denominador = denominador.add(PESO_COR);
			var coresVariante = extrairCoresNormalizadas(variante.getCor());
			if (!coresVariante.isEmpty()) {
				BigDecimal maxFreq = BigDecimal.ZERO;
				for (var cor : coresVariante) {
					int qtd = historico.qtdPorCor().getOrDefault(cor, 0);
					if (qtd > 0) {
						var freq = frequenciaLimitada(qtd, historico.quantidadeTotal());
						if (freq.compareTo(maxFreq) > 0) {
							maxFreq = freq;
						}
					}
				}
				if (maxFreq.compareTo(BigDecimal.ZERO) > 0) {
					numerador = numerador.add(PESO_COR.multiply(maxFreq));
					variante.getCor().ifPresent(c -> criterios.add("Cor " + c));
				}
			}
		}

		if (!historico.qtdPorTipo().isEmpty()) {
			denominador = denominador.add(PESO_TIPO);
			if (variante.getTipoCarta().isPresent()) {
				var chave = normalizarTexto(variante.getTipoCarta().get());
				int qtd = historico.qtdPorTipo().getOrDefault(chave, 0);
				if (qtd > 0) {
					var freq = frequenciaLimitada(qtd, historico.quantidadeTotal());
					numerador = numerador.add(PESO_TIPO.multiply(freq));
					criterios.add("Tipo " + variante.getTipoCarta().get());
				}
			}
		}

		if (!historico.qtdPorRaridade().isEmpty()) {
			denominador = denominador.add(PESO_RARIDADE);
			if (variante.getRaridade().isPresent()) {
				var chave = normalizarTexto(variante.getRaridade().get());
				int qtd = historico.qtdPorRaridade().getOrDefault(chave, 0);
				if (qtd > 0) {
					var freq = frequenciaLimitada(qtd, historico.quantidadeTotal());
					numerador = numerador.add(PESO_RARIDADE.multiply(freq));
					criterios.add("Raridade " + variante.getRaridade().get());
				}
			}
		}

		var faixaImplicita = historico.faixaImplicita();
		if (faixaImplicita != null) {
			denominador = denominador.add(PESO_PRECO);
			if (faixaImplicita.contem(variante.getPrecoAtual())) {
				numerador = numerador.add(PESO_PRECO);
				criterios.add("Faixa de preço");
			}
		}

		if (denominador.compareTo(BigDecimal.ZERO) == 0) {
			return BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
		}
		return numerador.divide(denominador, 4, RoundingMode.HALF_UP);
	}

	private BigDecimal calcularP(ProdutoLoja variante, PreferenciasUsuario preferencias, Set<String> criterios) {
		BigDecimal numerador = BigDecimal.ZERO;
		BigDecimal denominador = BigDecimal.ZERO;

		if (!preferencias.getColecoes().isEmpty()) {
			denominador = denominador.add(PESO_COLECAO);
			if (variante.getColecao().isPresent()) {
				var colecaoVariante = normalizarTexto(variante.getColecao().get().toString());
				boolean bate = preferencias.getColecoes().stream()
						.map(ColecaoIdentificador::toString)
						.map(RecomendacaoServico::normalizarTexto)
						.anyMatch(colecaoVariante::equals);
				if (bate) {
					numerador = numerador.add(PESO_COLECAO);
					criterios.add("Coleção " + variante.getColecao().get());
				}
			}
		}

		if (!preferencias.getCores().isEmpty()) {
			denominador = denominador.add(PESO_COR);
			var coresPreferidas = preferencias.getCores().stream()
					.map(CorId::normalizada)
					.collect(Collectors.toSet());
			var coresVariante = extrairCoresNormalizadas(variante.getCor());
			if (!Collections.disjoint(coresVariante, coresPreferidas)) {
				numerador = numerador.add(PESO_COR);
				variante.getCor().ifPresent(c -> criterios.add("Cor " + c));
			}
		}

		if (!preferencias.getTipos().isEmpty()) {
			denominador = denominador.add(PESO_TIPO);
			if (variante.getTipoCarta().isPresent()) {
				var tipoVariante = normalizarTexto(variante.getTipoCarta().get());
				boolean bate = preferencias.getTipos().stream()
						.map(TipoCartaId::toString)
						.map(RecomendacaoServico::normalizarTexto)
						.anyMatch(tipoVariante::equals);
				if (bate) {
					numerador = numerador.add(PESO_TIPO);
					criterios.add("Tipo " + variante.getTipoCarta().get());
				}
			}
		}

		if (!preferencias.getRaridades().isEmpty()) {
			denominador = denominador.add(PESO_RARIDADE);
			if (variante.getRaridade().isPresent()) {
				var raridadeVariante = normalizarTexto(variante.getRaridade().get());
				boolean bate = preferencias.getRaridades().stream()
						.map(RaridadeId::toString)
						.map(RecomendacaoServico::normalizarTexto)
						.anyMatch(raridadeVariante::equals);
				if (bate) {
					numerador = numerador.add(PESO_RARIDADE);
					criterios.add("Raridade " + variante.getRaridade().get());
				}
			}
		}

		if (preferencias.getFaixaPreco().isPresent()) {
			denominador = denominador.add(PESO_PRECO);
			if (preferencias.getFaixaPreco().get().contem(variante.getPrecoAtual())) {
				numerador = numerador.add(PESO_PRECO);
				criterios.add("Faixa de preço");
			}
		}

		if (denominador.compareTo(BigDecimal.ZERO) == 0) {
			return BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
		}
		return numerador.divide(denominador, 4, RoundingMode.HALF_UP);
	}

	private static BigDecimal frequenciaLimitada(int quantidade, int quantidadeTotal) {
		if (quantidadeTotal <= 0) {
			return BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
		}
		var freq = BigDecimal.valueOf(quantidade)
				.divide(BigDecimal.valueOf(quantidadeTotal), 4, RoundingMode.HALF_UP);
		return freq.compareTo(BigDecimal.ONE) > 0 ? BigDecimal.ONE.setScale(4, RoundingMode.HALF_UP) : freq;
	}

	private static String determinarFonte(boolean hasH, boolean hasP) {
		if (hasH && hasP) {
			return FONTE_COMBINADO;
		}
		if (hasH) {
			return FONTE_HISTORICO;
		}
		return FONTE_PREFERENCIAS;
	}

	private static String montarMotivo(List<String> criterios, boolean jaComprada) {
		if (criterios.isEmpty()) {
			return jaComprada
					? "Carta já adquirida anteriormente (penalização de 10%)."
					: "Sugestão calculada com base no seu perfil de recomendações.";
		}
		var base = "Compatível com " + String.join(", ", criterios) + ".";
		return jaComprada ? base + " Já adquirida anteriormente (-10% no score)." : base;
	}

	private static Set<String> extrairCoresNormalizadas(Optional<String> corOpt) {
		if (corOpt.isEmpty()) {
			return Set.of();
		}
		var tokens = corOpt.get().split("[/,;]+");
		var cores = new LinkedHashSet<String>();
		for (var token : tokens) {
			var limpo = token.trim();
			if (!limpo.isEmpty()) {
				cores.add(FiltroCatalogoLoja.normalizarCor(limpo));
			}
		}
		return Set.copyOf(cores);
	}

	private static String normalizarTexto(String texto) {
		return texto.trim().toLowerCase(Locale.ROOT);
	}

	private void exigirProprietario(UsuarioIdentificador usuario) {
		if (!segurancaServico.getUsuario().equals(usuario.toString())
				&& !segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())) {
			throw new NaoAutorizadoExcecao(USUARIO_PROPRIO_OBRIGATORIO);
		}
	}

	private void exigirPermissaoLeitura() {
		if (!criarAutorizacoes().getBuscar()) {
			throw new NaoAutorizadoExcecao("Usuário não autorizado a consultar recomendações");
		}
	}

	private record CandidatoPontuado(Recomendacao recomendacao, ProdutoLoja variante, BigDecimal pontuacaoFinal,
			BigDecimal pontuacaoBruta, boolean jaComprada) {
	}

	private record ResumoHistorico(int quantidadeTotal, Set<CartaIdentificador> cartasCompradas,
			Map<String, Integer> qtdPorColecao, Map<String, Integer> qtdPorCor, Map<String, Integer> qtdPorTipo,
			Map<String, Integer> qtdPorRaridade, @Nullable FaixaPreco faixaImplicita,
			Optional<String> colecaoFavorita, Optional<String> categoriaMaisComprada,
			Optional<BigDecimal> precoMedioHistorico) {

		private boolean possuiDados() {
			return quantidadeTotal > 0;
		}

		private boolean contemCarta(CartaIdentificador carta) {
			return cartasCompradas.contains(carta);
		}

		private static ResumoHistorico de(List<PerfilConsumoCarta> linhas) {
			if (linhas.isEmpty()) {
				return new ResumoHistorico(0, Set.of(), Map.of(), Map.of(), Map.of(), Map.of(), null,
						Optional.empty(), Optional.empty(), Optional.empty());
			}
			int qTotal = 0;
			var cartas = new LinkedHashSet<CartaIdentificador>();
			var porColecao = new LinkedHashMap<String, Integer>();
			var rotuloColecao = new LinkedHashMap<String, Integer>();
			var porCor = new LinkedHashMap<String, Integer>();
			var porTipo = new LinkedHashMap<String, Integer>();
			var rotuloTipo = new LinkedHashMap<String, Integer>();
			var porRaridade = new LinkedHashMap<String, Integer>();

			@Nullable BigDecimal minPreco = null;
			@Nullable BigDecimal maxPreco = null;
			BigDecimal somaPonderada = BigDecimal.ZERO;

			for (var linha : linhas) {
				int qtd = linha.getQuantidadeLiquida();
				if (qtd <= 0) {
					continue;
				}
				qTotal = Math.addExact(qTotal, qtd);
				cartas.add(linha.getCarta());

				linha.getColecao().ifPresent(col -> {
					var bruto = col.toString();
					var chave = normalizarTexto(bruto);
					porColecao.merge(chave, qtd, Integer::sum);
					rotuloColecao.merge(bruto, qtd, Integer::sum);
				});

				for (var corToken : extrairCoresNormalizadas(linha.getCor())) {
					porCor.merge(corToken, qtd, Integer::sum);
				}

				linha.getTipoCarta().ifPresent(tipo -> {
					var chave = normalizarTexto(tipo);
					porTipo.merge(chave, qtd, Integer::sum);
					rotuloTipo.merge(tipo, qtd, Integer::sum);
				});

				linha.getRaridade().ifPresent(raridade -> {
					var chave = normalizarTexto(raridade);
					porRaridade.merge(chave, qtd, Integer::sum);
				});

				var preco = linha.getPrecoUnitario();
				if (minPreco == null || preco.compareTo(minPreco) < 0) {
					minPreco = preco;
				}
				if (maxPreco == null || preco.compareTo(maxPreco) > 0) {
					maxPreco = preco;
				}
				somaPonderada = somaPonderada.add(preco.multiply(BigDecimal.valueOf(qtd)));
			}

			if (qTotal == 0 || minPreco == null || maxPreco == null) {
				return new ResumoHistorico(0, Set.of(), Map.of(), Map.of(), Map.of(), Map.of(), null,
						Optional.empty(), Optional.empty(), Optional.empty());
			}

			FaixaPreco faixa;
			if (minPreco.compareTo(maxPreco) == 0) {
				var minTol = minPreco.multiply(BigDecimal.ONE.subtract(TOLERANCIA_PRECO_UNICO))
						.setScale(2, RoundingMode.HALF_UP);
				var maxTol = maxPreco.multiply(BigDecimal.ONE.add(TOLERANCIA_PRECO_UNICO))
						.setScale(2, RoundingMode.HALF_UP);
				faixa = new FaixaPreco(minTol, maxTol);
			} else {
				faixa = new FaixaPreco(minPreco, maxPreco);
			}

			var precoMedio = somaPonderada.divide(BigDecimal.valueOf(qTotal), 2, RoundingMode.HALF_UP);
			return new ResumoHistorico(qTotal, Set.copyOf(cartas), Map.copyOf(porColecao), Map.copyOf(porCor),
					Map.copyOf(porTipo), Map.copyOf(porRaridade), faixa, escolherMaisFrequente(rotuloColecao),
					escolherMaisFrequente(rotuloTipo), Optional.of(precoMedio));
		}

		private static Optional<String> escolherMaisFrequente(Map<String, Integer> contagens) {
			return contagens.entrySet().stream()
					.max(Comparator.<Map.Entry<String, Integer>>comparingInt(Map.Entry::getValue)
							.thenComparing(Map.Entry::getKey, Comparator.reverseOrder()))
					.map(Map.Entry::getKey);
		}
	}
}

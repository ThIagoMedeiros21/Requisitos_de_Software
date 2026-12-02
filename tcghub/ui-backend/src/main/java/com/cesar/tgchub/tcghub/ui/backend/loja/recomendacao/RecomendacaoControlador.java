package com.cesar.tgchub.tcghub.ui.backend.loja.recomendacao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.RecomendacaoAplicacaoServico;
import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.RecomendacaoConsulta;
import com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao.RecomendacaoOrdenacao;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICatalogoCartaConsulta;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;
import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "loja/recomendacoes")
public class RecomendacaoControlador {
	private final RecomendacaoAplicacaoServico recomendacaoAplicacaoServico;
	private final ICatalogoCartaConsulta catalogoCartaConsulta;

	public RecomendacaoControlador(RecomendacaoAplicacaoServico recomendacaoAplicacaoServico,
			ICatalogoCartaConsulta catalogoCartaConsulta) {
		this.recomendacaoAplicacaoServico = Objects.requireNonNull(recomendacaoAplicacaoServico,
				"O serviço de aplicação de recomendações é obrigatório");
		this.catalogoCartaConsulta = Objects.requireNonNull(catalogoCartaConsulta,
				"A consulta ao catálogo de cartas é obrigatória");
	}

	@GetMapping
	public RecomendacoesPaginaRecurso recomendar(@RequestParam(required = false) @Nullable String colecao,
			@RequestParam(required = false) @Nullable String cor,
			@RequestParam(required = false) @Nullable String raridade,
			@RequestParam(required = false) @Nullable String tipo,
			@RequestParam(required = false) @Nullable BigDecimal precoMin,
			@RequestParam(required = false) @Nullable BigDecimal precoMax,
			@RequestParam(required = false) @Nullable String ordenacao) {
		var consulta = new RecomendacaoConsulta(Optional.of(resolverOrdenacao(ordenacao)), Optional.of(false),
				Optional.of(0), Optional.of(Consulta.TAMANHO_PAGINA_MAXIMO), Optional.ofNullable(colecao),
				Optional.ofNullable(cor), Optional.ofNullable(raridade), Optional.ofNullable(tipo),
				Optional.ofNullable(precoMin), Optional.ofNullable(precoMax));
		var resultado = recomendacaoAplicacaoServico.recomendarParaUsuarioAutenticado(consulta);

		var itens = resultado.getRecomendacoes().stream()
				.map(item -> RecomendacaoItemRecurso.de(item, catalogoCartaConsulta))
				.toList();
		var insights = new InsightsRecurso(resultado.getColecaoFavorita(), resultado.getCategoriaMaisComprada(),
				resultado.getFaixaPrecoPreferida(), resultado.getPrecoMedioHistorico());

		return new RecomendacoesPaginaRecurso(resultado.getFonte(), resultado.getPesoHistorico(),
				resultado.getPesoPreferencias(), insights, PreferenciasUsuarioRecurso.de(resultado.getPreferencias()),
				itens, OpcoesFiltroRecurso.de(resultado.getOpcoesFiltro()));
	}

	@GetMapping("populares")
	public List<RecomendacaoItemRecurso> listarPopulares() {
		return recomendacaoAplicacaoServico.listarPopularesDisponiveis().stream()
				.map(item -> RecomendacaoItemRecurso.de(item, catalogoCartaConsulta))
				.toList();
	}

	@GetMapping("preferencias")
	public PreferenciasUsuarioRecurso consultarPreferencias() {
		return PreferenciasUsuarioRecurso.de(recomendacaoAplicacaoServico.consultarPreferencias());
	}

	@PutMapping("preferencias")
	public PreferenciasUsuarioRecurso atualizarPreferencias(@RequestBody PreferenciasUsuarioRequisicao requisicao) {
		return salvarPreferenciasInterno(requisicao);
	}

	@PostMapping("preferencias")
	public PreferenciasUsuarioRecurso salvarPreferencias(@RequestBody PreferenciasUsuarioRequisicao requisicao) {
		return salvarPreferenciasInterno(requisicao);
	}

	@DeleteMapping("preferencias")
	public PreferenciasUsuarioRecurso removerPreferenciasDelete() {
		return PreferenciasUsuarioRecurso.de(recomendacaoAplicacaoServico.removerPreferencias());
	}

	@PostMapping("preferencias/excluir")
	public PreferenciasUsuarioRecurso removerPreferenciasPost() {
		return PreferenciasUsuarioRecurso.de(recomendacaoAplicacaoServico.removerPreferencias());
	}

	private PreferenciasUsuarioRecurso salvarPreferenciasInterno(PreferenciasUsuarioRequisicao requisicao) {
		Objects.requireNonNull(requisicao, "O corpo da requisição de preferências é obrigatório");
		var salvo = recomendacaoAplicacaoServico.salvarPreferencias(
				Objects.requireNonNullElse(requisicao.colecoes(), List.of()),
				Objects.requireNonNullElse(requisicao.cores(), List.of()),
				Objects.requireNonNullElse(requisicao.tipos(), List.of()),
				Objects.requireNonNullElse(requisicao.raridades(), List.of()), requisicao.precoMinimo(),
				requisicao.precoMaximo());
		return PreferenciasUsuarioRecurso.de(salvo);
	}

	private static RecomendacaoOrdenacao resolverOrdenacao(@Nullable String ordenacao) {
		if (ordenacao == null || ordenacao.isBlank()) {
			return RecomendacaoOrdenacao.RELEVANCIA;
		}
		var normalizado = ordenacao.trim().toUpperCase(Locale.ROOT);
		for (var valor : RecomendacaoOrdenacao.values()) {
			if (valor.name().equals(normalizado)) {
				return valor;
			}
		}
		return RecomendacaoOrdenacao.RELEVANCIA;
	}
}

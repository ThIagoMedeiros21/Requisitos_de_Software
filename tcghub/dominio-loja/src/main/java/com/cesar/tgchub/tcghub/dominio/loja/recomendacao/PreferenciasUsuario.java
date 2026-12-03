package com.cesar.tgchub.tcghub.dominio.loja.recomendacao;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class PreferenciasUsuario implements IAgregado<PreferenciasUsuarioIdentificador> {
	private final Optional<PreferenciasUsuarioIdentificador> identificador;
	private final UsuarioIdentificador usuario;
	private final List<ColecaoIdentificador> colecoes;
	private final List<CorId> cores;
	private final List<TipoCartaId> tipos;
	private final List<RaridadeId> raridades;
	private final Optional<FaixaPreco> faixaPreco;
	private final Instant criadoEm;
	private final Instant atualizadoEm;

	public PreferenciasUsuario(Optional<PreferenciasUsuarioIdentificador> identificador, UsuarioIdentificador usuario,
			List<ColecaoIdentificador> colecoes, List<CorId> cores, List<TipoCartaId> tipos,
			List<RaridadeId> raridades, Optional<FaixaPreco> faixaPreco, Instant criadoEm, Instant atualizadoEm) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador não pode ser nulo");
		this.usuario = Objects.requireNonNull(usuario, "O identificador do usuário é obrigatório");
		this.colecoes = copiarSemDuplicatas(colecoes, "coleções");
		this.cores = copiarSemDuplicatas(cores, "cores");
		this.tipos = copiarSemDuplicatas(tipos, "tipos de carta");
		this.raridades = copiarSemDuplicatas(raridades, "raridades");
		this.faixaPreco = Objects.requireNonNull(faixaPreco, "A faixa de preço opcional não pode ser nula");
		this.criadoEm = Objects.requireNonNull(criadoEm, "A data de criação é obrigatória");
		this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "A data de atualização é obrigatória");
	}

	public static PreferenciasUsuario vazia(UsuarioIdentificador usuario, Instant agora) {
		Objects.requireNonNull(usuario, "O identificador do usuário é obrigatório");
		Objects.requireNonNull(agora, "O instante atual é obrigatório");
		return new PreferenciasUsuario(Optional.empty(), usuario, List.of(), List.of(), List.of(), List.of(),
				Optional.empty(), agora, agora);
	}

	private static <T> List<T> copiarSemDuplicatas(List<T> entrada, String nomeCampo) {
		Objects.requireNonNull(entrada, "A lista de " + nomeCampo + " não pode ser nula");
		var unicos = new LinkedHashSet<T>(entrada.size());
		for (var item : entrada) {
			unicos.add(Objects.requireNonNull(item, "Item nulo não é permitido na lista de " + nomeCampo));
		}
		return List.copyOf(unicos);
	}

	public PreferenciasUsuario adicionarColecao(ColecaoIdentificador colecao, Instant agora) {
		Objects.requireNonNull(colecao, "A coleção é obrigatória");
		Objects.requireNonNull(agora, "O instante atual é obrigatório");
		var atualizadas = new ArrayList<>(colecoes);
		atualizadas.add(colecao);
		return atualizar(atualizadas, cores, tipos, raridades, faixaPreco, agora);
	}

	public PreferenciasUsuario removerColecao(ColecaoIdentificador colecao, Instant agora) {
		Objects.requireNonNull(colecao, "A coleção é obrigatória");
		Objects.requireNonNull(agora, "O instante atual é obrigatório");
		var atualizadas = colecoes.stream().filter(c -> !c.equals(colecao)).toList();
		return atualizar(atualizadas, cores, tipos, raridades, faixaPreco, agora);
	}

	public PreferenciasUsuario adicionarCor(CorId cor, Instant agora) {
		Objects.requireNonNull(cor, "A cor é obrigatória");
		Objects.requireNonNull(agora, "O instante atual é obrigatório");
		var atualizadas = new ArrayList<>(cores);
		atualizadas.add(cor);
		return atualizar(colecoes, atualizadas, tipos, raridades, faixaPreco, agora);
	}

	public PreferenciasUsuario removerCor(CorId cor, Instant agora) {
		Objects.requireNonNull(cor, "A cor é obrigatória");
		Objects.requireNonNull(agora, "O instante atual é obrigatório");
		var atualizadas = cores.stream().filter(c -> !c.equals(cor)).toList();
		return atualizar(colecoes, atualizadas, tipos, raridades, faixaPreco, agora);
	}

	public PreferenciasUsuario adicionarTipo(TipoCartaId tipo, Instant agora) {
		Objects.requireNonNull(tipo, "O tipo de carta é obrigatório");
		Objects.requireNonNull(agora, "O instante atual é obrigatório");
		var atualizados = new ArrayList<>(tipos);
		atualizados.add(tipo);
		return atualizar(colecoes, cores, atualizados, raridades, faixaPreco, agora);
	}

	public PreferenciasUsuario removerTipo(TipoCartaId tipo, Instant agora) {
		Objects.requireNonNull(tipo, "O tipo de carta é obrigatório");
		Objects.requireNonNull(agora, "O instante atual é obrigatório");
		var atualizados = tipos.stream().filter(t -> !t.equals(tipo)).toList();
		return atualizar(colecoes, cores, atualizados, raridades, faixaPreco, agora);
	}

	public PreferenciasUsuario adicionarRaridade(RaridadeId raridade, Instant agora) {
		Objects.requireNonNull(raridade, "A raridade é obrigatória");
		Objects.requireNonNull(agora, "O instante atual é obrigatório");
		var atualizadas = new ArrayList<>(raridades);
		atualizadas.add(raridade);
		return atualizar(colecoes, cores, tipos, atualizadas, faixaPreco, agora);
	}

	public PreferenciasUsuario removerRaridade(RaridadeId raridade, Instant agora) {
		Objects.requireNonNull(raridade, "A raridade é obrigatória");
		Objects.requireNonNull(agora, "O instante atual é obrigatório");
		var atualizadas = raridades.stream().filter(r -> !r.equals(raridade)).toList();
		return atualizar(colecoes, cores, tipos, atualizadas, faixaPreco, agora);
	}

	public PreferenciasUsuario definirFaixaPreco(FaixaPreco novaFaixa, Instant agora) {
		Objects.requireNonNull(novaFaixa, "A faixa de preço é obrigatória");
		Objects.requireNonNull(agora, "O instante atual é obrigatório");
		return atualizar(colecoes, cores, tipos, raridades, Optional.of(novaFaixa), agora);
	}

	public PreferenciasUsuario removerFaixaPreco(Instant agora) {
		Objects.requireNonNull(agora, "O instante atual é obrigatório");
		return atualizar(colecoes, cores, tipos, raridades, Optional.empty(), agora);
	}

	public PreferenciasUsuario atualizar(List<ColecaoIdentificador> novasColecoes, List<CorId> novasCores,
			List<TipoCartaId> novosTipos, List<RaridadeId> novasRaridades, Optional<FaixaPreco> novaFaixaPreco,
			Instant agora) {
		return new PreferenciasUsuario(identificador, usuario, novasColecoes, novasCores, novosTipos, novasRaridades,
				novaFaixaPreco, criadoEm, agora);
	}

	public boolean possuiCriterios() {
		return !colecoes.isEmpty() || !cores.isEmpty() || !tipos.isEmpty() || !raridades.isEmpty()
				|| faixaPreco.isPresent();
	}

	@Override
	public Optional<PreferenciasUsuarioIdentificador> getIdentificador() {
		return identificador;
	}

	public UsuarioIdentificador getUsuario() {
		return usuario;
	}

	public List<ColecaoIdentificador> getColecoes() {
		return colecoes;
	}

	public List<CorId> getCores() {
		return cores;
	}

	public List<TipoCartaId> getTipos() {
		return tipos;
	}

	public List<RaridadeId> getRaridades() {
		return raridades;
	}

	public Optional<FaixaPreco> getFaixaPreco() {
		return faixaPreco;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (PreferenciasUsuario) objeto;
		return identificador.equals(outro.identificador) && usuario.equals(outro.usuario)
				&& colecoes.equals(outro.colecoes) && cores.equals(outro.cores) && tipos.equals(outro.tipos)
				&& raridades.equals(outro.raridades) && faixaPreco.equals(outro.faixaPreco)
				&& criadoEm.equals(outro.criadoEm) && atualizadoEm.equals(outro.atualizadoEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, usuario, colecoes, cores, tipos, raridades, faixaPreco, criadoEm,
				atualizadoEm);
	}
}

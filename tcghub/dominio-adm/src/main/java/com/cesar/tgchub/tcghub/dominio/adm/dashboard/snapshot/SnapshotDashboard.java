package com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.FiltroDashboard;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.Granularidade;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.Percentual;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Snapshot imutável do dashboard exportado para o banco analítico (RN007).
 * Guarda o tipo, os filtros, as métricas, a tabela de destino, o total de
 * registros, o hash SHA-256 de integridade e a versão do esquema. Não há
 * operação que o altere: {@link #alterarMetricas(List)} sempre rejeita.
 */
public final class SnapshotDashboard implements IAgregado<CodigoSnapshot> {
	public static final String VERSAO_ESQUEMA = "1.0";
	public static final String IMUTAVEL_MODELO = "o snapshot %s é imutável";
	public static final String HASH_NAO_CONFERE_MODELO = "o hash de integridade do snapshot %s não confere com os dados gravados";
	public static final String TIPOS_DIFERENTES = "os snapshots devem ser do mesmo tipo de dashboard";

	private final CodigoSnapshot codigo;
	private final TipoDashboard tipo;
	private final FiltroDashboard filtro;
	private final Granularidade granularidade;
	private final List<Metrica> metricas;
	private final TabelaDestino destino;
	private final long totalRegistros;
	private final String hash;
	private final String versaoEsquema;
	private final Instant exportadoEm;
	private final UsuarioIdentificador exportadoPor;

	/** Reconstituição; o hash gravado precisa conferir com os dados (integridade). */
	public SnapshotDashboard(CodigoSnapshot codigo, TipoDashboard tipo, FiltroDashboard filtro,
			Granularidade granularidade, List<Metrica> metricas, TabelaDestino destino, long totalRegistros,
			String hash, String versaoEsquema, Instant exportadoEm, UsuarioIdentificador exportadoPor) {
		this.codigo = Objects.requireNonNull(codigo, "O código do snapshot é obrigatório");
		this.tipo = Objects.requireNonNull(tipo, "O tipo de dashboard é obrigatório");
		this.filtro = Objects.requireNonNull(filtro, "Os filtros do snapshot são obrigatórios");
		this.granularidade = Objects.requireNonNull(granularidade, "A granularidade do snapshot é obrigatória");
		this.metricas = List.copyOf(Objects.requireNonNull(metricas));
		Validate.isTrue(!this.metricas.isEmpty(), "O snapshot precisa de ao menos uma métrica");
		var nomes = new HashSet<String>();
		this.metricas.forEach(m -> Validate.isTrue(nomes.add(m.nome()), "A métrica %s aparece mais de uma vez",
				m.nome()));
		this.destino = Objects.requireNonNull(destino, "A tabela de destino é obrigatória");
		Validate.isTrue(totalRegistros >= 0, "O total de registros não pode ser negativo");
		this.totalRegistros = totalRegistros;
		this.versaoEsquema = Objects.requireNonNull(versaoEsquema);
		this.exportadoEm = Objects.requireNonNull(exportadoEm);
		this.exportadoPor = Objects.requireNonNull(exportadoPor);
		this.hash = Objects.requireNonNull(hash);
		Validate.validState(hash.equals(calcularHash(tipo, filtro, granularidade, this.metricas, versaoEsquema)),
				HASH_NAO_CONFERE_MODELO, codigo);
	}

	/** RN007: exporta o painel visto, calculando o hash sobre o tipo, os filtros e as métricas. */
	public static SnapshotDashboard exportar(CodigoSnapshot codigo, TipoDashboard tipo, FiltroDashboard filtro,
			Granularidade granularidade, List<Metrica> metricas, TabelaDestino destino, long totalRegistros,
			UsuarioIdentificador administrador, Instant agora) {
		var copia = List.copyOf(Objects.requireNonNull(metricas));
		return new SnapshotDashboard(codigo, tipo, filtro, granularidade, copia, destino, totalRegistros,
				calcularHash(tipo, filtro, granularidade, copia, VERSAO_ESQUEMA), VERSAO_ESQUEMA, agora,
				administrador);
	}

	/**
	 * Serialização canônica (métricas ordenadas por nome, valores com duas
	 * casas) para que o mesmo painel gere sempre o mesmo hash.
	 */
	public static String calcularHash(TipoDashboard tipo, FiltroDashboard filtro, Granularidade granularidade,
			List<Metrica> metricas, String versaoEsquema) {
		var canonico = new StringBuilder().append("versao=").append(versaoEsquema).append("|tipo=").append(tipo)
				.append("|inicio=").append(filtro.periodo().inicio()).append("|fim=").append(filtro.periodo().fim())
				.append("|colecao=").append(filtro.colecao().orElse("")).append("|tipoEvento=")
				.append(filtro.tipoEvento().map(Enum::name).orElse("")).append("|categoria=")
				.append(filtro.categoria().map(Enum::name).orElse("")).append("|granularidade=")
				.append(granularidade).append("|metricas=")
				.append(metricas.stream().sorted(Comparator.comparing(Metrica::nome))
						.map(m -> m.nome() + "=" + m.valor().toPlainString()).collect(Collectors.joining(";")))
				.toString();
		try {
			var digest = MessageDigest.getInstance("SHA-256").digest(canonico.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(digest);
		} catch (NoSuchAlgorithmException excecao) {
			throw new IllegalStateException("SHA-256 indisponível", excecao);
		}
	}

	/** RN007: nenhum dado do snapshot pode ser alterado depois de gravado. */
	public SnapshotDashboard alterarMetricas(List<Metrica> novasMetricas) {
		Objects.requireNonNull(novasMetricas);
		throw new IllegalStateException(IMUTAVEL_MODELO.formatted(codigo));
	}

	/** RN008: só snapshots do mesmo tipo; variação vazia quando o valor do primeiro é zero. */
	public ComparacaoSnapshots compararCom(SnapshotDashboard segundo) {
		Objects.requireNonNull(segundo);
		Validate.isTrue(tipo == segundo.tipo, TIPOS_DIFERENTES);
		var linhas = metricas.stream().flatMap(m -> segundo.metrica(m.nome())
				.map(outra -> new ComparacaoSnapshots.Linha(m.nome(), m.valor(), outra.valor(),
						Percentual.variacao(m.valor(), outra.valor())))
				.stream()).toList();
		return new ComparacaoSnapshots(this, segundo, linhas);
	}

	public Optional<Metrica> metrica(String nome) {
		return metricas.stream().filter(m -> m.nome().equals(nome)).findFirst();
	}

	@Override
	public Optional<CodigoSnapshot> getIdentificador() {
		return Optional.of(codigo);
	}

	public CodigoSnapshot getCodigo() {
		return codigo;
	}

	public TipoDashboard getTipo() {
		return tipo;
	}

	public FiltroDashboard getFiltro() {
		return filtro;
	}

	public Granularidade getGranularidade() {
		return granularidade;
	}

	public List<Metrica> getMetricas() {
		return metricas;
	}

	public TabelaDestino getDestino() {
		return destino;
	}

	public long getTotalRegistros() {
		return totalRegistros;
	}

	public String getHash() {
		return hash;
	}

	public String getVersaoEsquema() {
		return versaoEsquema;
	}

	public Instant getExportadoEm() {
		return exportadoEm;
	}

	public UsuarioIdentificador getExportadoPor() {
		return exportadoPor;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		return objeto instanceof SnapshotDashboard outro && codigo.equals(outro.codigo);
	}

	@Override
	public int hashCode() {
		return codigo.hashCode();
	}
}

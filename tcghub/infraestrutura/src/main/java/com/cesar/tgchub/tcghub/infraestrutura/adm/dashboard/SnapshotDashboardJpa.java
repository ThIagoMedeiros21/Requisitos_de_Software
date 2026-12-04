package com.cesar.tgchub.tcghub.infraestrutura.adm.dashboard;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.FiltroDashboard;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.Granularidade;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.Periodo;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.TipoEventoNegocio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.CodigoSnapshot;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.SnapshotDashboard;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.TabelaDestino;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.snapshot.TipoDashboard;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

/**
 * Snapshot exportado para o banco analítico (RN007). Todas as colunas são
 * {@code updatable = false}: a imutabilidade vale também no mapeamento.
 */
@Entity
@Table(name = "SNP_SNAPSHOT_DASHBOARD")
public class SnapshotDashboardJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "SNP_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "SNP_CODIGO", nullable = false, unique = true, updatable = false, length = 20)
	@NotNull
	private String codigo;

	@Enumerated(EnumType.STRING)
	@Column(name = "SNP_TIPO", nullable = false, updatable = false, length = 30)
	@NotNull
	private TipoDashboard tipo;

	@Column(name = "SNP_INICIO", nullable = false, updatable = false)
	@NotNull
	private LocalDate inicio;

	@Column(name = "SNP_FIM", nullable = false, updatable = false)
	@NotNull
	private LocalDate fim;

	@Column(name = "SNP_COLECAO", updatable = false, length = 50)
	private @Nullable String colecao;

	@Enumerated(EnumType.STRING)
	@Column(name = "SNP_TIPO_EVENTO", updatable = false, length = 30)
	private @Nullable TipoEventoNegocio tipoEvento;

	@Enumerated(EnumType.STRING)
	@Column(name = "SNP_CATEGORIA", updatable = false, length = 20)
	private @Nullable CategoriaProduto categoria;

	@Enumerated(EnumType.STRING)
	@Column(name = "SNP_GRANULARIDADE", nullable = false, updatable = false, length = 10)
	@NotNull
	private Granularidade granularidade;

	@Column(name = "SNP_TABELA_DESTINO", nullable = false, updatable = false, length = 100)
	@NotNull
	private String tabelaDestino;

	@Column(name = "SNP_TOTAL_REGISTROS", nullable = false, updatable = false)
	private long totalRegistros;

	@Column(name = "SNP_HASH", nullable = false, unique = true, updatable = false, length = 64)
	@NotNull
	private String hash;

	@Column(name = "SNP_VERSAO_ESQUEMA", nullable = false, updatable = false, length = 10)
	@NotNull
	private String versaoEsquema;

	@Column(name = "SNP_EXPORTADO_EM", nullable = false, updatable = false)
	@NotNull
	private Instant exportadoEm;

	@Column(name = "SNP_EXPORTADO_POR", nullable = false, updatable = false, length = 100)
	@NotNull
	private String exportadoPor;

	@OneToMany(mappedBy = "snapshot", cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
	@OrderBy("indice")
	private List<SnapshotMetricaJpa> metricas = new ArrayList<>();

	protected SnapshotDashboardJpa() {
	}

	public SnapshotDashboardJpa(SnapshotDashboard snapshot) {
		var filtro = snapshot.getFiltro();
		this.codigo = snapshot.getCodigo().toString();
		this.tipo = snapshot.getTipo();
		this.inicio = filtro.periodo().inicio();
		this.fim = filtro.periodo().fim();
		this.colecao = filtro.colecao().orElse(null);
		this.tipoEvento = filtro.tipoEvento().orElse(null);
		this.categoria = filtro.categoria().orElse(null);
		this.granularidade = snapshot.getGranularidade();
		this.tabelaDestino = snapshot.getDestino().nome();
		this.totalRegistros = snapshot.getTotalRegistros();
		this.hash = snapshot.getHash();
		this.versaoEsquema = snapshot.getVersaoEsquema();
		this.exportadoEm = snapshot.getExportadoEm();
		this.exportadoPor = snapshot.getExportadoPor().toString();
		var lista = snapshot.getMetricas();
		for (var indice = 0; indice < lista.size(); indice++) {
			metricas.add(new SnapshotMetricaJpa(this, indice, lista.get(indice)));
		}
	}

	/** Reconstitui o agregado, que confere o hash gravado contra os dados (integridade). */
	public SnapshotDashboard paraDominio() {
		var filtro = new FiltroDashboard(new Periodo(inicio, fim), Optional.ofNullable(colecao),
				Optional.ofNullable(tipoEvento), Optional.ofNullable(categoria));
		return new SnapshotDashboard(new CodigoSnapshot(codigo), tipo, filtro, granularidade,
				metricas.stream().map(SnapshotMetricaJpa::paraDominio).toList(), new TabelaDestino(tabelaDestino),
				totalRegistros, hash, versaoEsquema, exportadoEm, new UsuarioIdentificador(exportadoPor));
	}
}

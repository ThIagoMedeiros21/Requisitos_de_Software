package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.CorId;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PreferenciasUsuario;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.RaridadeId;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.TipoCartaId;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "PRE_PREFERENCIAS_USUARIO")
public class PreferenciasUsuarioJpa implements IAgregadoJpa<PreferenciasUsuario> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PRE_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "PRE_USR_ID", unique = true, nullable = false, length = UsuarioIdentificador.TAMANHO)
	@NotNull
	@Size(max = UsuarioIdentificador.TAMANHO)
	private String usuario;

	@Column(name = "PRE_PRECO_MINIMO", precision = 12, scale = 2)
	private @Nullable BigDecimal precoMinimo;

	@Column(name = "PRE_PRECO_MAXIMO", precision = 12, scale = 2)
	private @Nullable BigDecimal precoMaximo;

	@Column(name = "PRE_CRIADO_EM", nullable = false)
	@NotNull
	private Instant criadoEm;

	@Column(name = "PRE_ATUALIZADO_EM", nullable = false)
	@NotNull
	private Instant atualizadoEm;

	@OneToMany(mappedBy = "preferencias", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	@OrderBy("indice ASC")
	private List<PreferenciaColecaoJpa> colecoes = new ArrayList<>();

	@OneToMany(mappedBy = "preferencias", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	@OrderBy("indice ASC")
	private List<PreferenciaCorJpa> cores = new ArrayList<>();

	@OneToMany(mappedBy = "preferencias", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	@OrderBy("indice ASC")
	private List<PreferenciaTipoJpa> tipos = new ArrayList<>();

	@OneToMany(mappedBy = "preferencias", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	@OrderBy("indice ASC")
	private List<PreferenciaRaridadeJpa> raridades = new ArrayList<>();

	protected PreferenciasUsuarioJpa() {
	}

	public PreferenciasUsuarioJpa(@Nullable Long identificador, String usuario, @Nullable BigDecimal precoMinimo,
			@Nullable BigDecimal precoMaximo, Instant criadoEm, Instant atualizadoEm) {
		this.identificador = identificador;
		this.usuario = usuario;
		this.precoMinimo = precoMinimo;
		this.precoMaximo = precoMaximo;
		this.criadoEm = criadoEm;
		this.atualizadoEm = atualizadoEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getUsuario() {
		return usuario;
	}

	public @Nullable BigDecimal getPrecoMinimo() {
		return precoMinimo;
	}

	public @Nullable BigDecimal getPrecoMaximo() {
		return precoMaximo;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}

	public List<PreferenciaColecaoJpa> getColecoes() {
		return colecoes;
	}

	public List<PreferenciaCorJpa> getCores() {
		return cores;
	}

	public List<PreferenciaTipoJpa> getTipos() {
		return tipos;
	}

	public List<PreferenciaRaridadeJpa> getRaridades() {
		return raridades;
	}

	public void atualizarDados(@Nullable BigDecimal precoMinimo, @Nullable BigDecimal precoMaximo, Instant atualizadoEm,
			List<ColecaoIdentificador> novasColecoes, List<CorId> novasCores, List<TipoCartaId> novosTipos,
			List<RaridadeId> novasRaridades) {
		this.precoMinimo = precoMinimo;
		this.precoMaximo = precoMaximo;
		this.atualizadoEm = atualizadoEm;
		substituirFilhos(novasColecoes, novasCores, novosTipos, novasRaridades);
	}

	public void substituirFilhos(List<ColecaoIdentificador> novasColecoes, List<CorId> novasCores,
			List<TipoCartaId> novosTipos, List<RaridadeId> novasRaridades) {
		this.colecoes.clear();
		for (int i = 0; i < novasColecoes.size(); i++) {
			this.colecoes.add(new PreferenciaColecaoJpa(this, i, novasColecoes.get(i).toString()));
		}

		this.cores.clear();
		for (int i = 0; i < novasCores.size(); i++) {
			this.cores.add(new PreferenciaCorJpa(this, i, novasCores.get(i).toString()));
		}

		this.tipos.clear();
		for (int i = 0; i < novosTipos.size(); i++) {
			this.tipos.add(new PreferenciaTipoJpa(this, i, novosTipos.get(i).toString()));
		}

		this.raridades.clear();
		for (int i = 0; i < novasRaridades.size(); i++) {
			this.raridades.add(new PreferenciaRaridadeJpa(this, i, novasRaridades.get(i).toString()));
		}
	}
}

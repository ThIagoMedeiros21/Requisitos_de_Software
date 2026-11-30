package com.cesar.tgchub.tcghub.infraestrutura.comunidade.colecaopessoal;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ItemColecaoPessoal;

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
@Table(name = "CPE_COLECAO_PESSOAL")
public class ColecaoPessoalJpa implements IAgregadoJpa<ColecaoPessoal> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CPE_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "CPE_USR_ID", unique = true, nullable = false)
	@NotNull
	@Size(max = UsuarioIdentificador.TAMANHO)
	private String usuario;

	@Column(name = "CPE_RESUMO_PUBLICO", nullable = false)
	private boolean resumoPublico;

	@Column(name = "CPE_CRIADO_EM", nullable = false)
	@NotNull
	private Instant criadoEm;

	@Column(name = "CPE_ATUALIZADO_EM", nullable = false)
	@NotNull
	private Instant atualizadoEm;

	@OneToMany(mappedBy = "colecao", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@OrderBy("indice ASC")
	private List<ItemColecaoPessoalJpa> itens = new ArrayList<>();

	protected ColecaoPessoalJpa() {
	}

	public ColecaoPessoalJpa(@Nullable Long identificador, String usuario, boolean resumoPublico, Instant criadoEm,
			Instant atualizadoEm) {
		this.identificador = identificador;
		this.usuario = usuario;
		this.resumoPublico = resumoPublico;
		this.criadoEm = criadoEm;
		this.atualizadoEm = atualizadoEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getUsuario() {
		return usuario;
	}

	public boolean isResumoPublico() {
		return resumoPublico;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}

	public List<ItemColecaoPessoalJpa> getItens() {
		return itens;
	}

	public void atualizarDados(boolean resumoPublico, Instant atualizadoEm, List<ItemColecaoPessoal> novosItens) {
		this.resumoPublico = resumoPublico;
		this.atualizadoEm = atualizadoEm;
		substituirItens(novosItens);
	}

	public void substituirItens(List<ItemColecaoPessoal> novosItens) {
		this.itens.clear();
		for (int i = 0; i < novosItens.size(); i++) {
			var item = novosItens.get(i);
			this.itens.add(new ItemColecaoPessoalJpa(this, i, item.getCarta().toString(), item.getIdioma(),
					item.getCondicao(), item.getQuantidade(), item.getObservacoes().orElse(null), item.getCriadoEm(),
					item.getAtualizadoEm()));
		}
	}
}

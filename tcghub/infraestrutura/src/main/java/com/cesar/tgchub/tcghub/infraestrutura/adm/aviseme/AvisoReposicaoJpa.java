package com.cesar.tgchub.tcghub.infraestrutura.adm.aviseme;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.AvisoReposicao;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.AvisoReposicaoId;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo.ProdutoCatalogoJpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

/** Inscrição na fila de aviso (RN002: um aviso por cliente e produto). */
@Entity
@Table(name = "AVR_AVISO_REPOSICAO", uniqueConstraints = @UniqueConstraint(columnNames = { "AVR_CLIENTE",
		"PCT_ID" }), indexes = @Index(name = "IX_AVR_FILA", columnList = "PCT_ID, AVR_INSCRITO_EM, AVR_ID"))
public class AvisoReposicaoJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "AVR_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "AVR_CLIENTE", nullable = false, updatable = false, length = UsuarioIdentificador.TAMANHO)
	@NotNull
	private String cliente;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "PCT_ID", nullable = false, updatable = false)
	@NotNull
	private ProdutoCatalogoJpa produto;

	@Column(name = "AVR_INSCRITO_EM", nullable = false, updatable = false)
	@NotNull
	private Instant inscritoEm;

	protected AvisoReposicaoJpa() {
	}

	public AvisoReposicaoJpa(AvisoReposicao aviso, ProdutoCatalogoJpa produto) {
		this.cliente = aviso.getCliente().toString();
		this.produto = Objects.requireNonNull(produto);
		this.inscritoEm = aviso.getInscritoEm();
	}

	public AvisoReposicao paraDominio() {
		return new AvisoReposicao(Optional.ofNullable(identificador).map(AvisoReposicaoId::new),
				new UsuarioIdentificador(cliente), new Sku(produto.getSku()), inscritoEm);
	}
}

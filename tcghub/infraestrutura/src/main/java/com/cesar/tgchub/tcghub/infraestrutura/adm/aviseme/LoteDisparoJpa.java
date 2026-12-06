package com.cesar.tgchub.tcghub.infraestrutura.adm.aviseme;

import java.time.Instant;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.aviseme.LoteDisparo;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.LoteDisparoId;
import com.cesar.tgchub.tcghub.dominio.adm.produto.OrigemReposicao;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

/**
 * Lote de disparo (RN003). Todas as colunas são {@code updatable = false}. O
 * produto é guardado pelo SKU e pelo nome, como cópia histórica: o lote continua
 * legível mesmo se o produto for excluído do catálogo.
 */
@Entity
@Table(name = "LDS_LOTE_DISPARO", indexes = @Index(name = "IX_LDS_PRODUTO", columnList = "LDS_PRODUTO_SKU, LDS_DISPARADO_EM"))
public class LoteDisparoJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "LDS_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "LDS_PRODUTO_SKU", nullable = false, updatable = false, length = Sku.TAMANHO)
	@NotNull
	private String produtoSku;

	@Column(name = "LDS_PRODUTO_NOME", nullable = false, updatable = false, length = 150)
	@NotNull
	private String produtoNome;

	@Enumerated(EnumType.STRING)
	@Column(name = "LDS_ORIGEM", nullable = false, updatable = false, length = 20)
	@NotNull
	private OrigemReposicao origem;

	@Column(name = "LDS_QUANTIDADE_REPOSTA", nullable = false, updatable = false)
	private int quantidadeReposta;

	@Column(name = "LDS_ATENDIDOS", nullable = false, updatable = false)
	private int atendidos;

	@Column(name = "LDS_RESTANTES_NA_FILA", nullable = false, updatable = false)
	private int restantesNaFila;

	@Column(name = "LDS_DISPARADO_EM", nullable = false, updatable = false)
	@NotNull
	private Instant disparadoEm;

	protected LoteDisparoJpa() {
	}

	public LoteDisparoJpa(LoteDisparo lote) {
		this.produtoSku = lote.getProduto().toString();
		this.produtoNome = lote.getProdutoNome();
		this.origem = lote.getOrigem();
		this.quantidadeReposta = lote.getQuantidadeReposta();
		this.atendidos = lote.getAtendidos();
		this.restantesNaFila = lote.getRestantesNaFila();
		this.disparadoEm = lote.getDisparadoEm();
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public LoteDisparo paraDominio() {
		return new LoteDisparo(Optional.ofNullable(identificador).map(LoteDisparoId::new), new Sku(produtoSku),
				produtoNome, origem, quantidadeReposta, atendidos, restantesNaFila, disparadoEm);
	}
}

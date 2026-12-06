package com.cesar.tgchub.tcghub.infraestrutura.adm.aviseme;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.LoteDisparoId;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.Notificacao;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.NotificacaoId;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.ReservaAviso;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.SituacaoLeitura;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.StatusReserva;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

/**
 * Notificação de reposição (RN003, RN004, RN006). Só a leitura, a reserva e a
 * conversão mudam depois da inclusão; os demais campos e os envios são fixos.
 * O produto é guardado pelo SKU e pelo nome, como cópia histórica.
 */
@Entity
@Table(name = "NTF_NOTIFICACAO", indexes = {
		@Index(name = "IX_NTF_LEITURA", columnList = "NTF_CLIENTE, NTF_LEITURA"),
		@Index(name = "IX_NTF_RESERVA", columnList = "NTF_PRODUTO_SKU, NTF_RESERVA_STATUS, NTF_RESERVA_EXPIRA_EM"),
		@Index(name = "IX_NTF_CONVERSAO", columnList = "NTF_CLIENTE, NTF_PRODUTO_SKU, NTF_CRIADA_EM"),
		@Index(name = "IX_NTF_CRIADA", columnList = "NTF_CRIADA_EM") })
public class NotificacaoJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "NTF_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "NTF_CLIENTE", nullable = false, updatable = false, length = UsuarioIdentificador.TAMANHO)
	@NotNull
	private String cliente;

	@Column(name = "NTF_PRODUTO_SKU", nullable = false, updatable = false, length = Sku.TAMANHO)
	@NotNull
	private String produtoSku;

	@Column(name = "NTF_PRODUTO_NOME", nullable = false, updatable = false, length = 150)
	@NotNull
	private String produtoNome;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "LDS_ID", nullable = false, updatable = false)
	@NotNull
	private LoteDisparoJpa lote;

	@Column(name = "NTF_LINK", nullable = false, updatable = false, length = 200)
	@NotNull
	private String link;

	@Column(name = "NTF_CRIADA_EM", nullable = false, updatable = false)
	@NotNull
	private Instant criadaEm;

	@Enumerated(EnumType.STRING)
	@Column(name = "NTF_LEITURA", nullable = false, length = 15)
	@NotNull
	private SituacaoLeitura leitura;

	@Enumerated(EnumType.STRING)
	@Column(name = "NTF_RESERVA_STATUS", nullable = false, length = 15)
	@NotNull
	private StatusReserva reservaStatus;

	@Column(name = "NTF_RESERVA_EXPIRA_EM", nullable = false, updatable = false)
	@NotNull
	private Instant reservaExpiraEm;

	@Column(name = "NTF_CONVERTIDA_EM")
	private @Nullable Instant convertidaEm;

	@OneToMany(mappedBy = "notificacao", cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
	@OrderBy("canal")
	private List<EnvioCanalJpa> envios = new ArrayList<>();

	protected NotificacaoJpa() {
	}

	public NotificacaoJpa(Notificacao notificacao, LoteDisparoJpa lote) {
		this.cliente = notificacao.getCliente().toString();
		this.produtoSku = notificacao.getProduto().toString();
		this.produtoNome = notificacao.getProdutoNome();
		this.lote = lote;
		this.link = notificacao.link();
		this.criadaEm = notificacao.getCriadaEm();
		this.reservaExpiraEm = notificacao.getReserva().expiraEm();
		this.leitura = notificacao.getLeitura();
		this.reservaStatus = notificacao.getReserva().status();
		this.convertidaEm = notificacao.getConvertidaEm().orElse(null);
		notificacao.getEnvios().forEach(envio -> envios.add(new EnvioCanalJpa(this, envio)));
	}

	/** Só o que pode mudar: leitura (RN004), reserva (RN003, RN005) e conversão (RN006). */
	public void atualizar(Notificacao notificacao) {
		this.leitura = notificacao.getLeitura();
		this.reservaStatus = notificacao.getReserva().status();
		this.convertidaEm = notificacao.getConvertidaEm().orElse(null);
	}

	public Notificacao paraDominio() {
		return new Notificacao(Optional.ofNullable(identificador).map(NotificacaoId::new),
				new UsuarioIdentificador(cliente), new Sku(produtoSku), produtoNome,
				Optional.ofNullable(lote.getIdentificador()).map(LoteDisparoId::new), criadaEm, leitura,
				new ReservaAviso(reservaStatus, reservaExpiraEm),
				envios.stream().map(EnvioCanalJpa::paraDominio).toList(), Optional.ofNullable(convertidaEm));
	}
}

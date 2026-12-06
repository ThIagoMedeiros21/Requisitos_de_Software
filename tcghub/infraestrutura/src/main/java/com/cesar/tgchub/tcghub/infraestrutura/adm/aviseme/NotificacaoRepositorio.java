package com.cesar.tgchub.tcghub.infraestrutura.adm.aviseme;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.LoteDisparoId;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.Notificacao;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.NotificacaoId;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.SituacaoLeitura;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.StatusReserva;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.INotificacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;

/** Notificações em NTF_NOTIFICACAO, com os envios por canal em ECN_ENVIO_CANAL. */
public class NotificacaoRepositorio implements INotificacaoRepositorio {
	public static final String LOTE_INEXISTENTE_MODELO = "Não existe lote de disparo com o identificador %s";
	public static final String INEXISTENTE_MODELO = "Não existe notificação com o identificador %s";
	/** Limites usados quando o período não é informado. */
	private static final Instant INICIO = Instant.parse("2000-01-01T00:00:00Z");
	private static final Instant FIM = Instant.parse("9999-12-31T23:59:59Z");

	private final INotificacaoRepositorioJpa repositorioJpa;
	private final ILoteDisparoRepositorioJpa loteRepositorioJpa;
	private final TransactionTemplate transacao;

	public NotificacaoRepositorio(INotificacaoRepositorioJpa repositorioJpa,
			ILoteDisparoRepositorioJpa loteRepositorioJpa, PlatformTransactionManager transactionManager) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.loteRepositorioJpa = Objects.requireNonNull(loteRepositorioJpa);
		this.transacao = new TransactionTemplate(Objects.requireNonNull(transactionManager));
	}

	@Override
	public Notificacao incluir(Notificacao notificacao) {
		Objects.requireNonNull(notificacao);
		var idLote = notificacao.getLote()
				.orElseThrow(() -> new IllegalArgumentException("A notificação precisa de um lote de disparo"));
		return ler(() -> {
			var lote = loteRepositorioJpa.findById(idLote.valor()).orElseThrow(
					() -> new IllegalArgumentException(LOTE_INEXISTENTE_MODELO.formatted(idLote)));
			return repositorioJpa.saveAndFlush(new NotificacaoJpa(notificacao, lote)).paraDominio();
		});
	}

	@Override
	public void alterar(Notificacao notificacao) {
		Objects.requireNonNull(notificacao);
		var id = notificacao.getIdentificador().orElseThrow().valor();
		transacao.executeWithoutResult(status -> {
			var entidade = repositorioJpa.findById(id)
					.orElseThrow(() -> new IllegalArgumentException(INEXISTENTE_MODELO.formatted(id)));
			entidade.atualizar(notificacao);
			repositorioJpa.saveAndFlush(entidade);
		});
	}

	@Override
	public Optional<Notificacao> buscar(NotificacaoId identificador) {
		return ler(() -> repositorioJpa.findById(identificador.valor()).map(NotificacaoJpa::paraDominio));
	}

	@Override
	public int contarNaoLidas(UsuarioIdentificador cliente) {
		return Math.toIntExact(repositorioJpa.countByClienteAndLeitura(cliente.toString(), SituacaoLeitura.NAO_LIDA));
	}

	@Override
	public List<Notificacao> listarDoCliente(UsuarioIdentificador cliente) {
		return ler(() -> dominio(repositorioJpa.findByClienteAndLeituraNotOrderByCriadaEmDescIdentificadorDesc(
				cliente.toString(), SituacaoLeitura.DISPENSADA)));
	}

	@Override
	public List<Notificacao> reservasAtivas(Sku produto) {
		return ler(() -> dominio(repositorioJpa.findByProdutoSkuAndReservaStatus(produto.toString(),
				StatusReserva.ATIVA)));
	}

	@Override
	public int contarReservasVigentes(Sku produto, Instant agora) {
		return Math.toIntExact(repositorioJpa.countByProdutoSkuAndReservaStatusAndReservaExpiraEmAfter(
				produto.toString(), StatusReserva.ATIVA, agora));
	}

	@Override
	public List<Notificacao> reservasVencidas(Instant agora) {
		return ler(() -> dominio(
				repositorioJpa.findByReservaStatusAndReservaExpiraEmLessThanEqual(StatusReserva.ATIVA, agora)));
	}

	@Override
	public List<Notificacao> conversiveis(UsuarioIdentificador cliente, Sku produto, Instant desde, Instant ate) {
		return ler(() -> dominio(repositorioJpa.conversiveis(cliente.toString(), produto.toString(), desde, ate)));
	}

	@Override
	public List<Notificacao> doLote(LoteDisparoId lote) {
		return ler(() -> dominio(repositorioJpa.findByLoteIdentificadorOrderByIdentificador(lote.valor())));
	}

	@Override
	public long contarEnviadas(Optional<Instant> desde, Optional<Instant> ate) {
		return repositorioJpa.countByCriadaEmBetween(desde.orElse(INICIO), ate.orElse(FIM));
	}

	@Override
	public long contarConvertidas(Optional<Instant> desde, Optional<Instant> ate) {
		return repositorioJpa.countByConvertidaEmIsNotNullAndCriadaEmBetween(desde.orElse(INICIO), ate.orElse(FIM));
	}

	/** O lote é LAZY: a conversão para o domínio roda dentro da transação. */
	private <T> T ler(Supplier<T> leitura) {
		return Objects.requireNonNull(transacao.execute(status -> leitura.get()));
	}

	private static List<Notificacao> dominio(List<NotificacaoJpa> entidades) {
		return entidades.stream().map(NotificacaoJpa::paraDominio).toList();
	}
}

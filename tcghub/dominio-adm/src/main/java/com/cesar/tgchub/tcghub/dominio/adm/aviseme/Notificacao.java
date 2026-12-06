package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Notificação de reposição de um cliente atendido (RN003): link direto do
 * produto, reserva de 30 minutos, envios por canal, situação de leitura (RN004)
 * e marca de conversão (RN006). O estado muda só pelos comportamentos abaixo,
 * que devolvem uma nova instância.
 */
public final class Notificacao implements IAgregado<NotificacaoId> {
	public static final Duration JANELA_CONVERSAO = Duration.ofHours(24);
	public static final String PREFIXO_LINK = "/catalogo/";
	public static final String CANAL_REPETIDO_MODELO = "A notificação já foi enviada pelo canal %s";
	public static final String DISPENSADA = "a notificação foi dispensada";

	private final Optional<NotificacaoId> identificador;
	private final UsuarioIdentificador cliente;
	private final Sku produto;
	private final String produtoNome;
	private final Optional<LoteDisparoId> lote;
	private final Instant criadaEm;
	private final SituacaoLeitura leitura;
	private final ReservaAviso reserva;
	private final List<EnvioCanal> envios;
	private final Optional<Instant> convertidaEm;

	public Notificacao(Optional<NotificacaoId> identificador, UsuarioIdentificador cliente, Sku produto,
			String produtoNome, Optional<LoteDisparoId> lote, Instant criadaEm, SituacaoLeitura leitura,
			ReservaAviso reserva, List<EnvioCanal> envios, Optional<Instant> convertidaEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.cliente = Objects.requireNonNull(cliente, "O cliente da notificação é obrigatório");
		this.produto = Objects.requireNonNull(produto, "O produto da notificação é obrigatório");
		this.produtoNome = Validate.notBlank(produtoNome, "O nome do produto da notificação é obrigatório");
		this.lote = Objects.requireNonNull(lote);
		this.criadaEm = Objects.requireNonNull(criadaEm, "A data da notificação é obrigatória");
		this.leitura = Objects.requireNonNull(leitura, "A situação de leitura é obrigatória");
		this.reserva = Objects.requireNonNull(reserva, "A reserva da notificação é obrigatória");
		this.envios = List.copyOf(Objects.requireNonNull(envios));
		var canais = this.envios.stream().map(EnvioCanal::canal).distinct().count();
		Validate.isTrue(canais == this.envios.size(), "A notificação tem mais de um envio pelo mesmo canal");
		this.convertidaEm = Objects.requireNonNull(convertidaEm);
		this.convertidaEm.ifPresent(data -> Validate.isTrue(dentroDaJanela(data),
				"A conversão precisa estar dentro de 24 horas da notificação"));
	}

	/** RN003: notificação de um cliente atendido, não lida e com a reserva de 30 minutos ativa. */
	public static Notificacao criar(UsuarioIdentificador cliente, ProdutoAvisavel produto, LoteDisparoId lote,
			Instant agora) {
		Objects.requireNonNull(produto);
		return new Notificacao(Optional.empty(), cliente, produto.sku(), produto.nome(), Optional.of(lote), agora,
				SituacaoLeitura.NAO_LIDA, ReservaAviso.iniciar(agora), List.of(), Optional.empty());
	}

	public static String linkDoProduto(Sku sku) {
		return PREFIXO_LINK + sku;
	}

	public Notificacao comIdentificador(NotificacaoId novo) {
		Validate.validState(identificador.isEmpty(), "A notificação já tem identificador");
		return new Notificacao(Optional.of(novo), cliente, produto, produtoNome, lote, criadaEm, leitura, reserva,
				envios, convertidaEm);
	}

	/** RN003: registra a entrega por um canal; cada canal entrega uma única vez. */
	public Notificacao comEnvio(EnvioCanal envio) {
		Objects.requireNonNull(envio);
		Validate.isTrue(envios.stream().noneMatch(e -> e.canal() == envio.canal()), CANAL_REPETIDO_MODELO,
				envio.canal());
		var novos = new ArrayList<>(envios);
		novos.add(envio);
		return com(leitura, reserva, novos, convertidaEm);
	}

	/** RN004: a notificação dispensada não volta para a lista. */
	public Notificacao marcarComoLida() {
		Validate.validState(leitura != SituacaoLeitura.DISPENSADA, DISPENSADA);
		return leitura == SituacaoLeitura.LIDA ? this : com(SituacaoLeitura.LIDA, reserva, envios, convertidaEm);
	}

	/** RN004: sai da lista e do contador, mas continua valendo para a conversão (RN006). */
	public Notificacao dispensar() {
		return leitura == SituacaoLeitura.DISPENSADA ? this
				: com(SituacaoLeitura.DISPENSADA, reserva, envios, convertidaEm);
	}

	/** RN003: o cliente usa a reserva dentro do prazo; a notificação passa a contar como lida. */
	public Notificacao usarReserva(Instant agora) {
		var lida = leitura == SituacaoLeitura.NAO_LIDA ? SituacaoLeitura.LIDA : leitura;
		return com(lida, reserva.usar(agora), envios, convertidaEm);
	}

	/** RN003: 30 minutos sem uso, a unidade volta ao estoque disponível. */
	public Notificacao expirarReserva(Instant agora) {
		return com(leitura, reserva.expirar(agora), envios, convertidaEm);
	}

	/** RN005: ocultar o produto encerra a reserva ativa. */
	public Notificacao encerrarReserva() {
		return com(leitura, reserva.encerrar(), envios, convertidaEm);
	}

	/**
	 * RN006: pedido pago com o produto em até 24 horas (inclusive) depois da
	 * notificação. Fora da janela, ou já convertida, nada muda.
	 */
	public Notificacao registrarConversao(Instant pagoEm) {
		Objects.requireNonNull(pagoEm);
		if (convertidaEm.isPresent() || !dentroDaJanela(pagoEm)) {
			return this;
		}
		return com(leitura, reserva, envios, Optional.of(pagoEm));
	}

	public boolean dentroDaJanela(Instant pagoEm) {
		return !pagoEm.isBefore(criadaEm) && !pagoEm.isAfter(criadaEm.plus(JANELA_CONVERSAO));
	}

	public boolean pertenceA(UsuarioIdentificador outro) {
		return cliente.equals(outro);
	}

	public boolean naoLida() {
		return leitura == SituacaoLeitura.NAO_LIDA;
	}

	public boolean visivelNaLista() {
		return leitura != SituacaoLeitura.DISPENSADA;
	}

	public boolean convertida() {
		return convertidaEm.isPresent();
	}

	public boolean enviadaPor(CanalNotificacao canal) {
		return envios.stream().anyMatch(e -> e.canal() == canal);
	}

	public String link() {
		return linkDoProduto(produto);
	}

	private Notificacao com(SituacaoLeitura novaLeitura, ReservaAviso novaReserva, List<EnvioCanal> novosEnvios,
			Optional<Instant> novaConversao) {
		return new Notificacao(identificador, cliente, produto, produtoNome, lote, criadaEm, novaLeitura, novaReserva,
				novosEnvios, novaConversao);
	}

	@Override
	public Optional<NotificacaoId> getIdentificador() {
		return identificador;
	}

	public UsuarioIdentificador getCliente() {
		return cliente;
	}

	public Sku getProduto() {
		return produto;
	}

	public String getProdutoNome() {
		return produtoNome;
	}

	public Optional<LoteDisparoId> getLote() {
		return lote;
	}

	public Instant getCriadaEm() {
		return criadaEm;
	}

	public SituacaoLeitura getLeitura() {
		return leitura;
	}

	public ReservaAviso getReserva() {
		return reserva;
	}

	public List<EnvioCanal> getEnvios() {
		return envios;
	}

	public Optional<Instant> getConvertidaEm() {
		return convertidaEm;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		return objeto instanceof Notificacao outra && identificador.isPresent()
				&& identificador.equals(outra.identificador);
	}

	@Override
	public int hashCode() {
		return identificador.map(NotificacaoId::hashCode).orElseGet(() -> System.identityHashCode(this));
	}
}

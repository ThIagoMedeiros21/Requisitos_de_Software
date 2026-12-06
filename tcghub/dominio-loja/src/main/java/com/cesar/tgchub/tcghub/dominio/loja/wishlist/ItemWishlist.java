package com.cesar.tgchub.tcghub.dominio.loja.wishlist;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CondicaoCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class ItemWishlist implements IObjetoValor {
	public static final int TAMANHO_CONDICAO = 50;

	private final ItemWishlistIdentificador identificador;
	private final CartaIdentificador carta;
	private final String condicaoDesejada;
	private final int quantidadeDesejada;
	private final Optional<BigDecimal> precoAlvo;
	private final boolean alertaPrecoAtivo;
	private final boolean alertaEstoqueAtivo;
	private final boolean precoCondicaoAtendida;
	private final boolean estoqueCondicaoAtendida;
	private final List<ReservaPresente> reservas;
	private final List<NotificacaoWishlist> notificacoes;
	private final Instant criadoEm;
	private final Instant atualizadoEm;

	public ItemWishlist(ItemWishlistIdentificador identificador, CartaIdentificador carta, String condicaoDesejada,
			int quantidadeDesejada, Optional<BigDecimal> precoAlvo, boolean alertaPrecoAtivo,
			boolean alertaEstoqueAtivo, boolean precoCondicaoAtendida, boolean estoqueCondicaoAtendida,
			List<ReservaPresente> reservas, List<NotificacaoWishlist> notificacoes, Instant criadoEm,
			Instant atualizadoEm) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador do item é obrigatório");
		this.carta = Objects.requireNonNull(carta, "O identificador da carta é obrigatório");
		this.condicaoDesejada = normalizarCondicao(condicaoDesejada);
		Validate.isTrue(quantidadeDesejada >= 1, "A quantidade desejada deve ser um inteiro positivo");
		this.quantidadeDesejada = quantidadeDesejada;
		this.precoAlvo = validarPrecoAlvo(precoAlvo);
		this.alertaPrecoAtivo = alertaPrecoAtivo;
		this.alertaEstoqueAtivo = alertaEstoqueAtivo;
		this.precoCondicaoAtendida = precoCondicaoAtendida;
		this.estoqueCondicaoAtendida = estoqueCondicaoAtendida;
		Objects.requireNonNull(reservas, "A lista de reservas de presente não pode ser nula");
		validarUnicidadeReservas(reservas);
		this.reservas = List.copyOf(reservas);
		Objects.requireNonNull(notificacoes, "A lista de notificações não pode ser nula");
		validarUnicidadeNotificacoes(notificacoes);
		this.notificacoes = List.copyOf(notificacoes);
		this.criadoEm = Objects.requireNonNull(criadoEm, "A data de criação do item é obrigatória");
		this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "A data de atualização do item é obrigatória");
	}

	public static String normalizarCondicao(String condicao) {
		Objects.requireNonNull(condicao, "A condição desejada é obrigatória");
		var limpa = condicao.trim().replaceAll("\\s+", " ");
		Validate.notBlank(limpa, "A condição desejada é obrigatória");
		try {
			limpa = CondicaoCarta.deTexto(limpa).getRotulo();
		} catch (IllegalArgumentException ignored) {
			// Mantém condição textual customizada dentro do limite do schema
		}
		Validate.isTrue(limpa.length() <= TAMANHO_CONDICAO,
				"A condição desejada deve ter no máximo %d caracteres", TAMANHO_CONDICAO);
		return limpa;
	}

	public static String normalizarChaveCondicao(String condicao) {
		return normalizarCondicao(condicao).toLowerCase(Locale.ROOT);
	}

	private static Optional<BigDecimal> validarPrecoAlvo(Optional<BigDecimal> precoAlvo) {
		Objects.requireNonNull(precoAlvo, "O preço-alvo opcional não pode ser nulo");
		return precoAlvo.map(valor -> {
			Validate.isTrue(valor.compareTo(BigDecimal.ZERO) > 0, "O preço-alvo deve ser maior que zero");
			return valor.setScale(2, RoundingMode.HALF_UP);
		});
	}

	private static void validarUnicidadeReservas(List<ReservaPresente> reservas) {
		Set<PedidoIdentificador> pedidos = new HashSet<>();
		for (var reserva : reservas) {
			Objects.requireNonNull(reserva, "A reserva de presente não pode ser nula");
			Validate.isTrue(pedidos.add(reserva.getPedido()),
					"Já existe reserva de presente registrada para o pedido %s", reserva.getPedido());
		}
	}

	private static void validarUnicidadeNotificacoes(List<NotificacaoWishlist> notificacoes) {
		Set<NotificacaoWishlistIdentificador> ids = new HashSet<>();
		for (var notificacao : notificacoes) {
			Objects.requireNonNull(notificacao, "A notificação não pode ser nula");
			Validate.isTrue(ids.add(notificacao.getIdentificador()),
					"Já existe notificação registrada com o identificador %s", notificacao.getIdentificador());
		}
	}

	public boolean mesmaChave(CartaIdentificador carta, String condicao) {
		Objects.requireNonNull(carta, "A carta é obrigatória");
		return this.carta.equals(carta)
				&& normalizarChaveCondicao(this.condicaoDesejada).equals(normalizarChaveCondicao(condicao));
	}

	public boolean correspondeCondicao(Optional<String> condicaoProduto) {
		Objects.requireNonNull(condicaoProduto, "A condição opcional do produto não pode ser nula");
		return condicaoProduto.map(String::trim).filter(c -> !c.isEmpty())
				.map(c -> normalizarChaveCondicao(c).equals(normalizarChaveCondicao(this.condicaoDesejada)))
				.orElse(false);
	}

	public int quantidadeReservada() {
		return reservas.stream().filter(ReservaPresente::estaAtiva).mapToInt(ReservaPresente::getQuantidade).sum();
	}

	public int quantidadeAdquirida() {
		return reservas.stream().filter(ReservaPresente::estaAdquirida).mapToInt(ReservaPresente::getQuantidade).sum();
	}

	public int quantidadeRestante() {
		return Math.max(0, quantidadeDesejada - quantidadeReservada() - quantidadeAdquirida());
	}

	public ItemWishlist editar(int novaQuantidadeDesejada, Optional<BigDecimal> novoPrecoAlvo,
			boolean novoAlertaPrecoAtivo, boolean novoAlertaEstoqueAtivo, Instant momento) {
		Objects.requireNonNull(momento, "O momento da edição é obrigatório");
		Validate.isTrue(novaQuantidadeDesejada >= 1, "A quantidade desejada deve ser um inteiro positivo");
		var precoNormalizado = validarPrecoAlvo(novoPrecoAlvo);

		boolean novoPrecoAtendido = novoAlertaPrecoAtivo && this.alertaPrecoAtivo
				&& this.precoAlvo.equals(precoNormalizado) && this.precoCondicaoAtendida;
		boolean novoEstoqueAtendido = novoAlertaEstoqueAtivo && this.alertaEstoqueAtivo
				&& this.estoqueCondicaoAtendida;

		return new ItemWishlist(identificador, carta, condicaoDesejada, novaQuantidadeDesejada, precoNormalizado,
				novoAlertaPrecoAtivo, novoAlertaEstoqueAtivo, novoPrecoAtendido, novoEstoqueAtendido, reservas,
				notificacoes, criadoEm, momento);
	}

	public ItemWishlist registrarReserva(ReservaPresente reserva, Instant momento) {
		Objects.requireNonNull(reserva, "A reserva de presente é obrigatória");
		Objects.requireNonNull(momento, "O momento do registro da reserva é obrigatório");
		Validate.isTrue(reserva.getQuantidade() <= quantidadeRestante(),
				"Não há quantidade restante suficiente para presentear: resta(m) %d unidade(s)",
				quantidadeRestante());
		var atualizadas = new ArrayList<>(reservas);
		atualizadas.add(reserva);
		return new ItemWishlist(identificador, carta, condicaoDesejada, quantidadeDesejada, precoAlvo, alertaPrecoAtivo,
				alertaEstoqueAtivo, precoCondicaoAtendida, estoqueCondicaoAtendida, atualizadas, notificacoes,
				criadoEm, momento);
	}

	public ItemWishlist efetivarReserva(PedidoIdentificador pedido, Instant momento) {
		Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
		Objects.requireNonNull(momento, "O momento da efetivação é obrigatório");
		int indice = indiceReserva(pedido);
		if (indice < 0) {
			return this;
		}
		var existente = reservas.get(indice);
		var efetivada = existente.efetivar(momento);
		if (efetivada.equals(existente)) {
			return this;
		}
		var atualizadas = new ArrayList<>(reservas);
		atualizadas.set(indice, efetivada);
		return new ItemWishlist(identificador, carta, condicaoDesejada, quantidadeDesejada, precoAlvo, alertaPrecoAtivo,
				alertaEstoqueAtivo, precoCondicaoAtendida, estoqueCondicaoAtendida, atualizadas, notificacoes,
				criadoEm, momento);
	}

	public ItemWishlist liberarReserva(PedidoIdentificador pedido, Instant momento) {
		Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
		Objects.requireNonNull(momento, "O momento da liberação é obrigatório");
		int indice = indiceReserva(pedido);
		if (indice < 0) {
			return this;
		}
		var existente = reservas.get(indice);
		var liberada = existente.liberar(momento);
		if (liberada.equals(existente)) {
			return this;
		}
		var atualizadas = new ArrayList<>(reservas);
		atualizadas.set(indice, liberada);
		return new ItemWishlist(identificador, carta, condicaoDesejada, quantidadeDesejada, precoAlvo, alertaPrecoAtivo,
				alertaEstoqueAtivo, precoCondicaoAtendida, estoqueCondicaoAtendida, atualizadas, notificacoes,
				criadoEm, momento);
	}

	public ItemWishlist atualizarAlertas(Optional<NotificacaoWishlist> novaNotificacao,
			boolean novoPrecoCondicaoAtendida, boolean novoEstoqueCondicaoAtendida, Instant momento) {
		Objects.requireNonNull(novaNotificacao, "A notificação opcional não pode ser nula");
		Objects.requireNonNull(momento, "O momento da atualização é obrigatório");
		if (novaNotificacao.isEmpty() && precoCondicaoAtendida == novoPrecoCondicaoAtendida
				&& estoqueCondicaoAtendida == novoEstoqueCondicaoAtendida) {
			return this;
		}
		var novasNotificacoes = new ArrayList<>(notificacoes);
		novaNotificacao.ifPresent(novasNotificacoes::add);
		return new ItemWishlist(identificador, carta, condicaoDesejada, quantidadeDesejada, precoAlvo, alertaPrecoAtivo,
				alertaEstoqueAtivo, novoPrecoCondicaoAtendida, novoEstoqueCondicaoAtendida, reservas, novasNotificacoes,
				criadoEm, momento);
	}

	public ItemWishlist marcarNotificacaoComoLida(NotificacaoWishlistIdentificador notificacaoId, Instant momento) {
		Objects.requireNonNull(notificacaoId, "O identificador da notificação é obrigatório");
		Objects.requireNonNull(momento, "O momento da leitura é obrigatório");
		int indice = indiceNotificacao(notificacaoId);
		if (indice < 0) {
			throw new AgregadoInexistenteExcecao("Notificação não encontrada na wishlist: " + notificacaoId);
		}
		var existente = notificacoes.get(indice);
		var marcada = existente.marcarComoLida(momento);
		if (marcada.equals(existente)) {
			return this;
		}
		var atualizadas = new ArrayList<>(notificacoes);
		atualizadas.set(indice, marcada);
		return new ItemWishlist(identificador, carta, condicaoDesejada, quantidadeDesejada, precoAlvo, alertaPrecoAtivo,
				alertaEstoqueAtivo, precoCondicaoAtendida, estoqueCondicaoAtendida, reservas, atualizadas, criadoEm,
				momento);
	}

	public boolean contemPedidoPresente(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido, "O identificador do pedido é obrigatório");
		return indiceReserva(pedido) >= 0;
	}

	public boolean contemNotificacao(NotificacaoWishlistIdentificador notificacaoId) {
		Objects.requireNonNull(notificacaoId, "O identificador da notificação é obrigatório");
		return indiceNotificacao(notificacaoId) >= 0;
	}

	private int indiceReserva(PedidoIdentificador pedido) {
		for (int i = 0; i < reservas.size(); i++) {
			if (reservas.get(i).getPedido().equals(pedido)) {
				return i;
			}
		}
		return -1;
	}

	private int indiceNotificacao(NotificacaoWishlistIdentificador notificacaoId) {
		for (int i = 0; i < notificacoes.size(); i++) {
			if (notificacoes.get(i).getIdentificador().equals(notificacaoId)) {
				return i;
			}
		}
		return -1;
	}

	public ItemWishlistIdentificador getIdentificador() {
		return identificador;
	}

	public CartaIdentificador getCarta() {
		return carta;
	}

	public String getCondicaoDesejada() {
		return condicaoDesejada;
	}

	public int getQuantidadeDesejada() {
		return quantidadeDesejada;
	}

	public Optional<BigDecimal> getPrecoAlvo() {
		return precoAlvo;
	}

	public boolean isAlertaPrecoAtivo() {
		return alertaPrecoAtivo;
	}

	public boolean isAlertaEstoqueAtivo() {
		return alertaEstoqueAtivo;
	}

	public boolean isPrecoCondicaoAtendida() {
		return precoCondicaoAtendida;
	}

	public boolean isEstoqueCondicaoAtendida() {
		return estoqueCondicaoAtendida;
	}

	public List<ReservaPresente> getReservas() {
		return reservas;
	}

	public List<NotificacaoWishlist> getNotificacoes() {
		return notificacoes;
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
		var outro = (ItemWishlist) objeto;
		return quantidadeDesejada == outro.quantidadeDesejada && alertaPrecoAtivo == outro.alertaPrecoAtivo
				&& alertaEstoqueAtivo == outro.alertaEstoqueAtivo
				&& precoCondicaoAtendida == outro.precoCondicaoAtendida
				&& estoqueCondicaoAtendida == outro.estoqueCondicaoAtendida
				&& identificador.equals(outro.identificador) && carta.equals(outro.carta)
				&& condicaoDesejada.equals(outro.condicaoDesejada) && precoAlvo.equals(outro.precoAlvo)
				&& reservas.equals(outro.reservas) && notificacoes.equals(outro.notificacoes)
				&& criadoEm.equals(outro.criadoEm) && atualizadoEm.equals(outro.atualizadoEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, carta, condicaoDesejada, quantidadeDesejada, precoAlvo, alertaPrecoAtivo,
				alertaEstoqueAtivo, precoCondicaoAtendida, estoqueCondicaoAtendida, reservas, notificacoes, criadoEm,
				atualizadoEm);
	}
}

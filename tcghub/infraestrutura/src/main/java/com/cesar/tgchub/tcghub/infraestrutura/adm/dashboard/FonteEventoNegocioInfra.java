package com.cesar.tgchub.tcghub.infraestrutura.adm.dashboard;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.FonteSincronizacao;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.RegistroFonte;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi.IFonteEventoNegocio;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.NumeroPedido;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.ResumoPedidoLoja;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.TipoEventoPedidoAdm;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoLojaConsulta;
import com.cesar.tgchub.tcghub.dominio.loja.compra.StatusTentativaPagamento;

import jakarta.persistence.EntityManager;

/**
 * Lê as fontes da projeção analítica, sempre em modo leitura: pedidos e
 * eventos administrativos (T2, {@code PAD_} e {@code EPA_}), itens e desconto
 * do pedido da loja pela SPI {@link IPedidoLojaConsulta} já usada na T2,
 * tentativas recusadas da loja ({@code TPA_}) e histórico de preço (T1,
 * {@code HPR_}). Nenhum arquivo de outra equipe é alterado.
 */
public class FonteEventoNegocioInfra implements IFonteEventoNegocio {
	private final EntityManager entityManager;
	private final IPedidoLojaConsulta pedidoLojaConsulta;

	public FonteEventoNegocioInfra(EntityManager entityManager, IPedidoLojaConsulta pedidoLojaConsulta) {
		this.entityManager = Objects.requireNonNull(entityManager);
		this.pedidoLojaConsulta = Objects.requireNonNull(pedidoLojaConsulta);
	}

	@Override
	public List<RegistroFonte> ler(FonteSincronizacao fonte, long ultimoId, int limite) {
		Objects.requireNonNull(fonte);
		return switch (fonte) {
			case PEDIDO_CRIADO -> pedidosCriados(ultimoId, limite);
			case EVENTO_PEDIDO -> eventosDoPedido(ultimoId, limite);
			case FALHA_PAGAMENTO -> falhasDePagamento(ultimoId, limite);
			case ALTERACAO_PRECO -> alteracoesDePreco(ultimoId, limite);
		};
	}

	private List<RegistroFonte> pedidosCriados(long ultimoId, int limite) {
		return linhas("select p.identificador, p.numero, p.criadoEm from PedidoAdmJpa p where p.identificador > :ultimo "
				+ "order by p.identificador", ultimoId, limite).stream()
				.<RegistroFonte>map(l -> new RegistroFonte.PedidoCriado((Long) l[0], (String) l[1], (Instant) l[2]))
				.toList();
	}

	private List<RegistroFonte> eventosDoPedido(long ultimoId, int limite) {
		var resumos = new HashMap<String, Optional<ResumoPedidoLoja>>();
		return linhas("select e.identificador, e.tipo, e.pedido.numero, e.valor, e.data from EventoPedidoAdmJpa e "
				+ "where e.identificador > :ultimo order by e.identificador", ultimoId, limite).stream()
				.flatMap(l -> tipoPorNome((String) l[1]).map(tipo -> {
					var numero = (String) l[2];
					var resumo = resumos.computeIfAbsent(numero,
							n -> pedidoLojaConsulta.consultar(new NumeroPedido(n)));
					var itens = resumo.map(r -> r.itens().stream()
							.map(i -> new RegistroFonte.ItemVendido(i.produto(), i.nome(), i.quantidade(),
									i.precoUnitario().multiply(BigDecimal.valueOf(i.quantidade()))))
							.toList()).orElse(List.of());
					var desconto = resumo.map(ResumoPedidoLoja::desconto).orElse(BigDecimal.ZERO);
					return (RegistroFonte) new RegistroFonte.EventoPedido((Long) l[0], tipo, numero,
							(BigDecimal) l[3], (Instant) l[4], itens, desconto);
				}).stream())
				.toList();
	}

	/**
	 * Só avança até antes da tentativa pendente mais antiga de um pedido ainda
	 * aberto: se ela for recusada depois, a marca d'água ainda não passou dela.
	 */
	private List<RegistroFonte> falhasDePagamento(long ultimoId, int limite) {
		var pendenteMaisAntiga = entityManager.createQuery("select min(t.identificador) from TentativaPagamentoJpa t "
				+ "where t.status = :pendente and t.pedido.status = 'PENDENTE'", Long.class)
				.setParameter("pendente", StatusTentativaPagamento.PENDENTE).getSingleResult();
		var teto = pendenteMaisAntiga == null ? Long.MAX_VALUE : pendenteMaisAntiga;
		return entityManager.createQuery("select t.identificador, t.pedido.codigo, t.valor, t.criadoEm, t.finalizadoEm "
				+ "from TentativaPagamentoJpa t where t.identificador > :ultimo and t.identificador < :teto "
				+ "and t.status = :recusada order by t.identificador", Object[].class)
				.setParameter("ultimo", ultimoId).setParameter("teto", teto)
				.setParameter("recusada", StatusTentativaPagamento.RECUSADA).setMaxResults(limite).getResultList()
				.stream()
				.<RegistroFonte>map(l -> new RegistroFonte.FalhaPagamento((Long) l[0], Optional.of((String) l[1]),
						(BigDecimal) l[2], l[4] == null ? (Instant) l[3] : (Instant) l[4]))
				.toList();
	}

	private List<RegistroFonte> alteracoesDePreco(long ultimoId, int limite) {
		return linhas("select h.identificador, h.produto.sku, h.produto.nome, h.precoNovo, h.data "
				+ "from HistoricoPrecoJpa h where h.identificador > :ultimo order by h.identificador", ultimoId, limite)
				.stream()
				.<RegistroFonte>map(l -> new RegistroFonte.AlteracaoPreco((Long) l[0], (String) l[1], (String) l[2],
						(BigDecimal) l[3], (Instant) l[4]))
				.toList();
	}

	private List<Object[]> linhas(String jpql, long ultimoId, int limite) {
		return entityManager.createQuery(jpql, Object[].class).setParameter("ultimo", ultimoId)
				.setMaxResults(limite).getResultList();
	}

	/** EPA_TIPO guarda o nome do evento na linguagem do negócio (exemplo: PedidoPago). */
	private static final Map<String, TipoEventoPedidoAdm> TIPOS = new HashMap<>();
	static {
		Arrays.stream(TipoEventoPedidoAdm.values()).forEach(t -> TIPOS.put(t.getNome(), t));
	}

	private static Optional<TipoEventoPedidoAdm> tipoPorNome(String nome) {
		return Optional.ofNullable(TIPOS.get(nome));
	}
}

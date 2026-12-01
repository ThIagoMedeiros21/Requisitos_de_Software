package com.cesar.tgchub.tcghub.infraestrutura.loja.compra;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ConciliacaoPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.EnderecoEntrega;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Envio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.EventoPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.ItemPedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.TentativaPagamento;
import com.cesar.tgchub.tcghub.dominio.loja.compra.TentativaPagamentoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.frete.TarifaFrete;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "PED_PEDIDO")
public class PedidoJpa implements IAgregadoJpa<Pedido> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PED_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "PED_CODIGO", unique = true, nullable = false, length = PedidoIdentificador.TAMANHO)
	@NotNull
	@Size(max = PedidoIdentificador.TAMANHO)
	private String codigo;

	@Column(name = "PED_COMPRADOR_ID", nullable = false, length = UsuarioIdentificador.TAMANHO)
	@NotNull
	@Size(max = UsuarioIdentificador.TAMANHO)
	private String comprador;

	@Column(name = "PED_DESTINATARIO_ID", length = UsuarioIdentificador.TAMANHO)
	@Size(max = UsuarioIdentificador.TAMANHO)
	private @Nullable String destinatario;

	@Column(name = "PED_TIPO", nullable = false, length = 30)
	@NotNull
	@Size(max = 30)
	private String tipo;

	@Column(name = "PED_STATUS", nullable = false, length = 30)
	@NotNull
	@Size(max = 30)
	private String status;

	@Column(name = "PED_METODO_PAGAMENTO", nullable = false, length = 30)
	@NotNull
	@Size(max = 30)
	private String metodoPagamentoAtual;

	@Column(name = "PED_TENTATIVA_VIGENTE_ID", length = TentativaPagamentoIdentificador.TAMANHO)
	@Size(max = TentativaPagamentoIdentificador.TAMANHO)
	private @Nullable String tentativaVigente;

	@Column(name = "PED_SUBTOTAL_PRODUTOS", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal subtotalProdutos;

	@Column(name = "PED_VALOR_FRETE", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal valorFrete;

	@Column(name = "PED_VALOR_DESCONTO", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal valorDesconto;

	@Column(name = "PED_VALOR_TOTAL", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal valorTotal;

	@Column(name = "PED_FRETE_MODALIDADE", nullable = false, length = 20)
	@NotNull
	@Size(max = 20)
	private String freteModalidade;

	@Column(name = "PED_FRETE_PRAZO_DIAS", nullable = false)
	private int fretePrazoDias;

	@Column(name = "PED_ENDERECO_CEP", nullable = false, length = 20)
	@NotNull
	@Size(max = 20)
	private String enderecoCep;

	@Column(name = "PED_ENDERECO_LOGRADOURO", nullable = false, length = 200)
	@NotNull
	@Size(max = 200)
	private String enderecoLogradouro;

	@Column(name = "PED_ENDERECO_NUMERO", nullable = false, length = 30)
	@NotNull
	@Size(max = 30)
	private String enderecoNumero;

	@Column(name = "PED_ENDERECO_COMPLEMENTO", length = 120)
	@Size(max = 120)
	private @Nullable String enderecoComplemento;

	@Column(name = "PED_ENDERECO_BAIRRO", nullable = false, length = 100)
	@NotNull
	@Size(max = 100)
	private String enderecoBairro;

	@Column(name = "PED_ENDERECO_CIDADE", nullable = false, length = 100)
	@NotNull
	@Size(max = 100)
	private String enderecoCidade;

	@Column(name = "PED_ENDERECO_UF", nullable = false, length = 2)
	@NotNull
	@Size(max = 2)
	private String enderecoUf;

	@Column(name = "PED_CRIADO_EM", nullable = false)
	@NotNull
	private Instant criadoEm;

	@Column(name = "PED_EXPIRA_EM", nullable = false)
	@NotNull
	private Instant expiraEm;

	@Column(name = "PED_PAGO_EM")
	private @Nullable Instant pagoEm;

	@OneToOne(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
	private @Nullable EnvioJpa envio;

	@OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	@OrderBy("indice ASC")
	private List<ItemPedidoJpa> itens = new ArrayList<>();

	@OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	@OrderBy("indice ASC")
	private List<TentativaPagamentoJpa> tentativas = new ArrayList<>();

	@OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	@OrderBy("indice ASC")
	private List<EventoPedidoJpa> eventos = new ArrayList<>();

	@OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	@OrderBy("indice ASC")
	private List<ConciliacaoPagamentoJpa> conciliacoes = new ArrayList<>();

	protected PedidoJpa() {
	}

	public PedidoJpa(@Nullable Long identificador, String codigo, String comprador, @Nullable String destinatario,
			String tipo, String status, String metodoPagamentoAtual, @Nullable String tentativaVigente,
			BigDecimal subtotalProdutos, BigDecimal valorFrete, BigDecimal valorDesconto, BigDecimal valorTotal,
			String freteModalidade, int fretePrazoDias, EnderecoEntrega enderecoEntrega, Instant criadoEm,
			Instant expiraEm, @Nullable Instant pagoEm) {
		this.identificador = identificador;
		this.codigo = codigo;
		this.comprador = comprador;
		this.destinatario = destinatario;
		this.tipo = tipo;
		this.status = status;
		this.metodoPagamentoAtual = metodoPagamentoAtual;
		this.tentativaVigente = tentativaVigente;
		this.subtotalProdutos = subtotalProdutos;
		this.valorFrete = valorFrete;
		this.valorDesconto = valorDesconto;
		this.valorTotal = valorTotal;
		this.freteModalidade = freteModalidade;
		this.fretePrazoDias = fretePrazoDias;
		this.enderecoCep = enderecoEntrega.getCep();
		this.enderecoLogradouro = enderecoEntrega.getLogradouro();
		this.enderecoNumero = enderecoEntrega.getNumero();
		this.enderecoComplemento = enderecoEntrega.getComplemento().orElse(null);
		this.enderecoBairro = enderecoEntrega.getBairro();
		this.enderecoCidade = enderecoEntrega.getCidade();
		this.enderecoUf = enderecoEntrega.getUf();
		this.criadoEm = criadoEm;
		this.expiraEm = expiraEm;
		this.pagoEm = pagoEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getCodigo() {
		return codigo;
	}

	public String getComprador() {
		return comprador;
	}

	public @Nullable String getDestinatario() {
		return destinatario;
	}

	public String getTipo() {
		return tipo;
	}

	public String getStatus() {
		return status;
	}

	public String getMetodoPagamentoAtual() {
		return metodoPagamentoAtual;
	}

	public @Nullable String getTentativaVigente() {
		return tentativaVigente;
	}

	public BigDecimal getSubtotalProdutos() {
		return subtotalProdutos;
	}

	public BigDecimal getValorFrete() {
		return valorFrete;
	}

	public BigDecimal getValorDesconto() {
		return valorDesconto;
	}

	public BigDecimal getValorTotal() {
		return valorTotal;
	}

	public String getFreteModalidade() {
		return freteModalidade;
	}

	public int getFretePrazoDias() {
		return fretePrazoDias;
	}

	public String getEnderecoCep() {
		return enderecoCep;
	}

	public String getEnderecoLogradouro() {
		return enderecoLogradouro;
	}

	public String getEnderecoNumero() {
		return enderecoNumero;
	}

	public @Nullable String getEnderecoComplemento() {
		return enderecoComplemento;
	}

	public String getEnderecoBairro() {
		return enderecoBairro;
	}

	public String getEnderecoCidade() {
		return enderecoCidade;
	}

	public String getEnderecoUf() {
		return enderecoUf;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Instant getExpiraEm() {
		return expiraEm;
	}

	public @Nullable Instant getPagoEm() {
		return pagoEm;
	}

	public @Nullable EnvioJpa getEnvio() {
		return envio;
	}

	public List<ItemPedidoJpa> getItens() {
		return itens;
	}

	public List<TentativaPagamentoJpa> getTentativas() {
		return tentativas;
	}

	public List<EventoPedidoJpa> getEventos() {
		return eventos;
	}

	public List<ConciliacaoPagamentoJpa> getConciliacoes() {
		return conciliacoes;
	}

	public void atualizarCodigo(String codigo) {
		this.codigo = codigo;
	}

	public void atualizarDados(Pedido pedido) {
		this.status = pedido.getStatus().name();
		this.metodoPagamentoAtual = pedido.getMetodoPagamentoAtual().name();
		this.tentativaVigente = pedido.getTentativaVigente().map(Object::toString).orElse(null);
		this.subtotalProdutos = pedido.getSubtotalProdutos();
		this.valorFrete = pedido.getValorFrete();
		this.valorDesconto = pedido.getValorDesconto();
		this.valorTotal = pedido.getValorTotal();
		TarifaFrete frete = pedido.getFrete();
		this.freteModalidade = frete.getModalidade().name();
		this.fretePrazoDias = frete.getPrazoDias();
		this.pagoEm = pedido.getPagoEm().orElse(null);
		atualizarEnvio(pedido.getEnvio());
		substituirFilhos(pedido.getItens(), pedido.getTentativas(), pedido.getEventos(), pedido.getConciliacoes());
	}

	public void atualizarEnvio(Envio envioDominio) {
		if (this.envio == null) {
			this.envio = new EnvioJpa(this, envioDominio.getStatus().name(),
					envioDominio.getCodigoRastreio().orElse(null), envioDominio.getPostadoEm().orElse(null),
					envioDominio.getEntregueEm().orElse(null));
			return;
		}
		this.envio.atualizar(envioDominio.getStatus().name(), envioDominio.getCodigoRastreio().orElse(null),
				envioDominio.getPostadoEm().orElse(null), envioDominio.getEntregueEm().orElse(null));
	}

	public void substituirFilhos(List<ItemPedido> novosItens, List<TentativaPagamento> novasTentativas,
			List<EventoPedido> novosEventos, List<ConciliacaoPagamento> novasConciliacoes) {
		this.itens.clear();
		for (int i = 0; i < novosItens.size(); i++) {
			var item = novosItens.get(i);
			this.itens.add(new ItemPedidoJpa(this, i, item.getProduto().toString(),
					item.getCarta().map(Object::toString).orElse(null), item.getNomeProduto(), item.getQuantidade(),
					item.getPrecoUnitario()));
		}

		this.tentativas.clear();
		for (int i = 0; i < novasTentativas.size(); i++) {
			var t = novasTentativas.get(i);
			this.tentativas.add(new TentativaPagamentoJpa(this, i, t.getIdentificador().toString(), t.getMetodo(),
					t.getValor(), t.getStatus(), t.getReferenciaExterna().orElse(null), t.getCriadoEm(),
					t.getFinalizadoEm().orElse(null)));
		}

		this.eventos.clear();
		for (int i = 0; i < novosEventos.size(); i++) {
			var ev = novosEventos.get(i);
			this.eventos.add(new EventoPedidoJpa(this, i, ev.getTipoEvento(), ev.getDescricao(), ev.getOcorridoEm()));
		}

		this.conciliacoes.clear();
		for (int i = 0; i < novasConciliacoes.size(); i++) {
			var c = novasConciliacoes.get(i);
			this.conciliacoes.add(new ConciliacaoPagamentoJpa(this, i, c.getIdentificador().toString(),
					c.getTentativa().map(Object::toString).orElse(null), c.getMetodo(), c.getValorRecebido(),
					c.getValorEsperado().orElse(null), c.getMotivo(), c.getStatus(),
					c.getReferenciaExterna().orElse(null), c.getRegistradoEm()));
		}
	}
}

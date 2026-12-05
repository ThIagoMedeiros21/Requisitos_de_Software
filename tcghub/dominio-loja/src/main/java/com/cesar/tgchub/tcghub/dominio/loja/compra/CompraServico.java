package com.cesar.tgchub.tcghub.dominio.loja.compra;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.Carrinho;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.spi.ICarrinhoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.DisponibilidadeProduto;
import com.cesar.tgchub.tcghub.dominio.loja.estoque.spi.IDisponibilidadeProdutoRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.frete.FreteServico;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public final class CompraServico
		extends AgregadoServicoAbstrato<PedidoIdentificador, Pedido, PedidoAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe pedido com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe um pedido com o identificador %s";
	public static final String USUARIO_PROPRIO_OBRIGATORIO = "Apenas o proprietário pode acessar ou operar seus pedidos";
	public static final String CARRINHO_VAZIO_MENSAGEM = "O carrinho está vazio para fechamento do pedido";

	private final IPedidoRepositorio pedidoRepositorio;
	private final ICarrinhoRepositorio carrinhoRepositorio;
	private final IProdutoLojaRepositorio produtoRepositorio;
	private final IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio;
	private final FreteServico freteServico;
	private final PedidoEventoObserver pedidoEventoObserver;
	private final Clock relogio;

	public CompraServico(ISegurancaServico segurancaServico, IPedidoRepositorio pedidoRepositorio,
			ICarrinhoRepositorio carrinhoRepositorio, IProdutoLojaRepositorio produtoRepositorio,
			IDisponibilidadeProdutoRepositorio disponibilidadeRepositorio, FreteServico freteServico,
			PedidoEventoObserver pedidoEventoObserver, Clock relogio) {
		super(segurancaServico, pedidoRepositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.pedidoRepositorio = Objects.requireNonNull(pedidoRepositorio);
		this.carrinhoRepositorio = Objects.requireNonNull(carrinhoRepositorio);
		this.produtoRepositorio = Objects.requireNonNull(produtoRepositorio);
		this.disponibilidadeRepositorio = Objects.requireNonNull(disponibilidadeRepositorio);
		this.freteServico = Objects.requireNonNull(freteServico);
		this.pedidoEventoObserver = Objects.requireNonNull(pedidoEventoObserver);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public PedidoAutorizacoes criarAutorizacoes(Optional<PedidoIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var ehAdmin = getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		var ehUsuario = getSegurancaServico().possuiAutorizacao(Autorizacao.USUARIO.name());
		var possuiPapel = ehAdmin || ehUsuario;
		if (identificador.isEmpty() || !pedidoRepositorio.existePorIdentificador(identificador.get())) {
			return new PedidoAutorizacoes(possuiPapel, possuiPapel, possuiPapel, false, possuiPapel);
		}
		var pedido = pedidoRepositorio.buscarPorIdentificador(identificador.get());
		var ehProprietario = possuiPapel
				&& (ehAdmin || getSegurancaServico().getUsuario().equals(pedido.getComprador().toString()));
		return new PedidoAutorizacoes(possuiPapel, ehProprietario, ehProprietario, false, ehProprietario);
	}

	public ResumoCheckout calcularResumoCheckout(UsuarioIdentificador comprador, String cep, ModalidadeFrete modalidade,
			MetodoPagamento metodoPagamento) {
		Objects.requireNonNull(comprador, "O comprador é obrigatório");
		Objects.requireNonNull(cep, "O CEP de destino é obrigatório");
		Objects.requireNonNull(modalidade, "A modalidade de frete é obrigatória");
		Objects.requireNonNull(metodoPagamento, "O método de pagamento é obrigatório");
		exigirProprietario(comprador);
		validarAutorizacao(Optional.empty(), PedidoAutorizacoes::getBuscar);

		Validate.isTrue(carrinhoRepositorio.existePorUsuario(comprador), CARRINHO_VAZIO_MENSAGEM);
		var carrinho = carrinhoRepositorio.buscarPorUsuario(comprador);
		Validate.isTrue(!carrinho.getItens().isEmpty(), CARRINHO_VAZIO_MENSAGEM);

		var itensPedido = new ArrayList<ItemPedido>(carrinho.getItens().size());
		long pesoTotalGramas = 0L;
		for (var item : carrinho.getItens()) {
			var produto = produtoRepositorio.buscarPorIdentificador(item.getProduto());
			Validate.isTrue(produto.isAtivo(), "O produto %s não está ativo", item.getProduto());
			long pesoItem = (long) produto.getPesoGramas() * item.getQuantidade();
			Validate.isTrue(pesoItem <= Integer.MAX_VALUE - pesoTotalGramas,
					FreteServico.SEM_TARIFA_DISPONIVEL_MENSAGEM);
			pesoTotalGramas += pesoItem;
			itensPedido.add(new ItemPedido(item.getProduto(), produto.getCarta(), produto.getNome(),
					item.getQuantidade(), produto.getPrecoAtual()));
		}

		var tarifa = freteServico.calcular(cep, (int) pesoTotalGramas, modalidade);
		var subtotal = Pedido.calcularSubtotal(itensPedido);
		var desconto = Pedido.calcularDesconto(metodoPagamento, subtotal);
		var total = Pedido.calcularTotal(subtotal, tarifa.getValor(), desconto);
		return new ResumoCheckout(subtotal, tarifa.getValor(), desconto, total, tarifa.getPrazoDias(), metodoPagamento,
				modalidade);
	}

	public Pedido criarPedido(UsuarioIdentificador comprador, EnderecoEntrega endereco, ModalidadeFrete modalidade,
			MetodoPagamento metodoPagamento) {
		Objects.requireNonNull(comprador, "O comprador é obrigatório");
		Objects.requireNonNull(endereco, "O endereço de entrega é obrigatório");
		Objects.requireNonNull(modalidade, "A modalidade de frete é obrigatória");
		Objects.requireNonNull(metodoPagamento, "O método de pagamento é obrigatório");
		exigirProprietario(comprador);
		validarAutorizacao(Optional.empty(), PedidoAutorizacoes::getIncluir);

		Validate.isTrue(carrinhoRepositorio.existePorUsuario(comprador), CARRINHO_VAZIO_MENSAGEM);
		var carrinho = carrinhoRepositorio.buscarPorUsuario(comprador);
		Validate.isTrue(!carrinho.getItens().isEmpty(), CARRINHO_VAZIO_MENSAGEM);

		var itensPedido = new ArrayList<ItemPedido>(carrinho.getItens().size());
		long pesoTotalGramas = 0L;
		for (var item : carrinho.getItens()) {
			var produto = produtoRepositorio.buscarPorIdentificador(item.getProduto());
			Validate.isTrue(produto.isAtivo(), "O produto %s não está ativo", item.getProduto());
			var disponibilidade = disponibilidadeRepositorio.buscarPorProduto(item.getProduto());
			Validate.isTrue(item.getQuantidade() <= disponibilidade.quantidadeDisponivel(),
					DisponibilidadeProduto.ESTOQUE_INSUFICIENTE_MENSAGEM);
			long pesoItem = (long) produto.getPesoGramas() * item.getQuantidade();
			Validate.isTrue(pesoItem <= Integer.MAX_VALUE - pesoTotalGramas,
					FreteServico.SEM_TARIFA_DISPONIVEL_MENSAGEM);
			pesoTotalGramas += pesoItem;
			itensPedido.add(new ItemPedido(item.getProduto(), produto.getCarta(), produto.getNome(),
					item.getQuantidade(), produto.getPrecoAtual()));
		}

		var tarifa = freteServico.calcular(endereco.getCep(), (int) pesoTotalGramas, modalidade);
		var agora = relogio.instant();
		var novoPedido = Pedido.criar(comprador, Optional.empty(), itensPedido, endereco, tarifa, metodoPagamento,
				agora);

		var pedidoSalvo = pedidoRepositorio.incluir(novoPedido);
		var pedidoId = pedidoSalvo.getIdentificador().orElseThrow();
		limparCarrinho(carrinho, agora);
		pedidoEventoObserver.notificarPedidoCriado(pedidoId);
		return pedidoSalvo;
	}

	public Pedido criarPedidoPresente(UsuarioIdentificador comprador, UsuarioIdentificador destinatario,
			ProdutoIdentificador produtoId, int quantidade, EnderecoEntrega endereco, ModalidadeFrete modalidade,
			MetodoPagamento metodoPagamento) {
		Objects.requireNonNull(comprador, "O comprador é obrigatório");
		Objects.requireNonNull(destinatario, "O destinatário é obrigatório");
		Objects.requireNonNull(produtoId, "O identificador do produto é obrigatório");
		Validate.isTrue(quantidade >= 1, "A quantidade do presente deve ser um inteiro positivo");
		Objects.requireNonNull(endereco, "O endereço de entrega é obrigatório");
		Objects.requireNonNull(modalidade, "A modalidade de frete é obrigatória");
		Objects.requireNonNull(metodoPagamento, "O método de pagamento é obrigatório");
		exigirProprietario(comprador);
		validarAutorizacao(Optional.empty(), PedidoAutorizacoes::getIncluir);
		Validate.isTrue(!comprador.equals(destinatario), "Não é permitido criar pedido de presente para si mesmo");

		var produto = produtoRepositorio.buscarPorIdentificador(produtoId);
		Validate.isTrue(produto.isAtivo(), "O produto %s não está ativo", produtoId);
		var disponibilidade = disponibilidadeRepositorio.buscarPorProduto(produtoId);
		Validate.isTrue(quantidade <= disponibilidade.quantidadeDisponivel(),
				DisponibilidadeProduto.ESTOQUE_INSUFICIENTE_MENSAGEM);
		long pesoItem = (long) produto.getPesoGramas() * quantidade;
		Validate.isTrue(pesoItem <= Integer.MAX_VALUE, FreteServico.SEM_TARIFA_DISPONIVEL_MENSAGEM);

		var itemPedido = new ItemPedido(produtoId, produto.getCarta(), produto.getNome(), quantidade,
				produto.getPrecoAtual());
		var tarifa = freteServico.calcular(endereco.getCep(), (int) pesoItem, modalidade);
		var agora = relogio.instant();
		var novoPedido = Pedido.criarPresente(comprador, destinatario, List.of(itemPedido), endereco, tarifa,
				metodoPagamento, agora);

		var pedidoSalvo = pedidoRepositorio.incluir(novoPedido);
		var pedidoId = pedidoSalvo.getIdentificador().orElseThrow();
		pedidoEventoObserver.notificarPedidoCriado(pedidoId);
		return pedidoSalvo;
	}

	public Pedido iniciarNovaTentativa(UsuarioIdentificador comprador, PedidoIdentificador pedidoId,
			MetodoPagamento metodo) {
		Objects.requireNonNull(comprador, "O comprador é obrigatório");
		Objects.requireNonNull(pedidoId, "O identificador do pedido é obrigatório");
		Objects.requireNonNull(metodo, "O método de pagamento é obrigatório");
		exigirProprietario(comprador);

		var pedido = pedidoRepositorio.buscarPorIdentificador(pedidoId);
		exigirDonoDoPedido(pedido, comprador);
		validarAutorizacao(Optional.of(pedidoId), PedidoAutorizacoes::getAlterar);

		var atualizado = pedido.iniciarTentativa(metodo, relogio.instant());
		pedidoRepositorio.alterar(atualizado);
		return atualizado;
	}

	public Pedido confirmarPagamento(PedidoIdentificador pedidoId,
			Optional<TentativaPagamentoIdentificador> tentativaId, MetodoPagamento metodo, BigDecimal valorRecebido,
			Optional<String> referenciaExterna) {
		Objects.requireNonNull(pedidoId, "O identificador do pedido é obrigatório");
		Objects.requireNonNull(tentativaId, "A tentativa opcional não pode ser nula");
		Objects.requireNonNull(metodo, "O método de pagamento é obrigatório");
		Objects.requireNonNull(valorRecebido, "O valor recebido é obrigatório");
		Objects.requireNonNull(referenciaExterna, "A referência externa não pode ser nula");

		var pedido = pedidoRepositorio.buscarPorIdentificador(pedidoId);
		var resultado = pedido.confirmarPagamento(tentativaId, metodo, valorRecebido, referenciaExterna,
				relogio.instant());
		var atualizado = resultado.getPedido();
		if (!atualizado.equals(pedido)) {
			pedidoRepositorio.alterar(atualizado);
		}
		if (resultado.isAprovadoAgora()) {
			pedidoEventoObserver.notificarPagamentoAprovado(pedidoId);
		}
		return atualizado;
	}

	public Pedido recusarPagamento(PedidoIdentificador pedidoId, TentativaPagamentoIdentificador tentativaId,
			Optional<String> motivo) {
		Objects.requireNonNull(pedidoId, "O identificador do pedido é obrigatório");
		Objects.requireNonNull(tentativaId, "O identificador da tentativa é obrigatório");
		Objects.requireNonNull(motivo, "O motivo opcional não pode ser nulo");

		var pedido = pedidoRepositorio.buscarPorIdentificador(pedidoId);
		var atualizado = pedido.recusarTentativa(tentativaId, motivo, relogio.instant());
		pedidoRepositorio.alterar(atualizado);
		return atualizado;
	}

	public Pedido cancelarPedido(UsuarioIdentificador comprador, PedidoIdentificador pedidoId) {
		Objects.requireNonNull(comprador, "O comprador é obrigatório");
		Objects.requireNonNull(pedidoId, "O identificador do pedido é obrigatório");
		exigirProprietario(comprador);

		var pedido = pedidoRepositorio.buscarPorIdentificador(pedidoId);
		exigirDonoDoPedido(pedido, comprador);
		validarAutorizacao(Optional.of(pedidoId), PedidoAutorizacoes::getAlterar);

		var atualizado = pedido.cancelar(relogio.instant());
		pedidoRepositorio.alterar(atualizado);
		pedidoEventoObserver.notificarPedidoCanceladoOuExpirado(pedidoId);
		return atualizado;
	}

	public Pedido reembolsarPedido(UsuarioIdentificador solicitante, PedidoIdentificador pedidoId) {
		Objects.requireNonNull(solicitante, "O solicitante é obrigatório");
		Objects.requireNonNull(pedidoId, "O identificador do pedido é obrigatório");
		exigirProprietario(solicitante);

		var pedido = pedidoRepositorio.buscarPorIdentificador(pedidoId);
		exigirDonoDoPedido(pedido, solicitante);
		validarAutorizacao(Optional.of(pedidoId), PedidoAutorizacoes::getReembolsar);

		var atualizado = pedido.reembolsar(relogio.instant());
		pedidoRepositorio.alterar(atualizado);
		pedidoEventoObserver.notificarPedidoReembolsado(pedidoId);
		return atualizado;
	}

	public List<Pedido> expirarPedidosPendentes() {
		var agora = relogio.instant();
		var expirados = pedidoRepositorio.buscarPendentesExpirados(agora);
		var atualizados = new ArrayList<Pedido>(expirados.size());
		for (var pedido : expirados) {
			var pedidoId = pedido.getIdentificador().orElseThrow();
			var expirado = pedido.expirar(agora);
			pedidoRepositorio.alterar(expirado);
			pedidoEventoObserver.notificarPedidoCanceladoOuExpirado(pedidoId);
			atualizados.add(expirado);
		}
		return List.copyOf(atualizados);
	}

	public Pedido postarEnvio(PedidoIdentificador pedidoId, String codigoRastreio) {
		Objects.requireNonNull(pedidoId, "O identificador do pedido é obrigatório");
		Objects.requireNonNull(codigoRastreio, "O código de rastreio é obrigatório");
		validarAutorizacao(Optional.of(pedidoId), PedidoAutorizacoes::getAlterar);

		var pedido = pedidoRepositorio.buscarPorIdentificador(pedidoId);
		var atualizado = pedido.postarEnvio(codigoRastreio, relogio.instant());
		pedidoRepositorio.alterar(atualizado);
		return atualizado;
	}

	public Pedido marcarEntregue(PedidoIdentificador pedidoId) {
		Objects.requireNonNull(pedidoId, "O identificador do pedido é obrigatório");
		validarAutorizacao(Optional.of(pedidoId), PedidoAutorizacoes::getAlterar);

		var pedido = pedidoRepositorio.buscarPorIdentificador(pedidoId);
		var atualizado = pedido.marcarEntregue(relogio.instant());
		pedidoRepositorio.alterar(atualizado);
		return atualizado;
	}

	public List<Pedido> listarPedidosUsuario(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), PedidoAutorizacoes::getBuscar);
		return pedidoRepositorio.buscarPorUsuario(usuario);
	}

	public Pedido consultarPedidoUsuario(UsuarioIdentificador usuario, PedidoIdentificador pedidoId) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(pedidoId, "O identificador do pedido é obrigatório");
		exigirProprietario(usuario);

		var pedido = pedidoRepositorio.buscarPorIdentificador(pedidoId);
		exigirDonoDoPedido(pedido, usuario);
		validarAutorizacao(Optional.of(pedidoId), PedidoAutorizacoes::getBuscar);
		return pedido;
	}

	private void limparCarrinho(Carrinho carrinho, java.time.Instant agora) {
		var limpo = carrinho.limpar(agora);
		carrinhoRepositorio.alterar(limpo);
	}

	private void exigirProprietario(UsuarioIdentificador usuario) {
		if (!getSegurancaServico().getUsuario().equals(usuario.toString())
				&& !getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())) {
			throw new NaoAutorizadoExcecao(USUARIO_PROPRIO_OBRIGATORIO);
		}
	}

	private void exigirDonoDoPedido(Pedido pedido, UsuarioIdentificador solicitante) {
		if (!pedido.getComprador().equals(solicitante)
				&& !getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())) {
			throw new NaoAutorizadoExcecao(USUARIO_PROPRIO_OBRIGATORIO);
		}
	}
}

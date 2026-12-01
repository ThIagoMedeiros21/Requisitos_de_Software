package com.cesar.tgchub.tcghub.aplicacao.loja.compra;

import java.util.List;
import java.util.Objects;

import com.cesar.tgchub.tcghub.aplicacao.loja.compra.spi.IPedidoAplicacaoRepositorio;
import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.loja.compra.CompraServico;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoAutorizacoes;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;

import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public final class PedidoAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<PedidoIdentificador, Pedido, PedidoAutorizacoes, PedidoProjecao, PedidoConsulta> {
	private final IPedidoAplicacaoRepositorio pedidoAplicacaoRepositorio;
	private final CompraServico compraServico;
	private final ISegurancaServico segurancaServico;

	public PedidoAplicacaoServico(IPedidoAplicacaoRepositorio repositorio, CompraServico servico,
			ISegurancaServico segurancaServico) {
		super(repositorio, servico);
		this.pedidoAplicacaoRepositorio = Objects.requireNonNull(repositorio);
		this.compraServico = Objects.requireNonNull(servico);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	@Override
	public IConsultaResultado<PedidoProjecao> pesquisar(PedidoConsulta consulta) {
		Objects.requireNonNull(consulta);

		var usuarioAutenticado = segurancaServico.getUsuario();
		var ehAdmin = segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		var ehUsuario = segurancaServico.possuiAutorizacao(Autorizacao.USUARIO.name());
		if (!ehAdmin && !ehUsuario) {
			throw new NaoAutorizadoExcecao("Ação não autorizada");
		}

		var consultaAutorizada = ehAdmin ? consulta.semRestricaoVisibilidade()
				: consulta.comCompradorVisivel(usuarioAutenticado);
		return super.pesquisar(consultaAutorizada);
	}

	public List<ItemPedidoProjecao> listarItensDoPedido(PedidoIdentificador pedidoId) {
		Objects.requireNonNull(pedidoId, "O identificador do pedido é obrigatório");
		compraServico.buscar(pedidoId);
		return pedidoAplicacaoRepositorio.listarItensPorPedido(pedidoId.toString());
	}
}

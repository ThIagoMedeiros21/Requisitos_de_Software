package com.cesar.tgchub.tcghub.ui.backend.loja.compra;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.carrinho.CarrinhoServico;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;
import com.cesar.tgchub.tcghub.dominio.loja.frete.FreteServico;
import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.RegraTarifaFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.TarifaFrete;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "loja/frete")
public class FreteControlador {
	private final ISegurancaServico segurancaServico;
	private final FreteServico freteServico;
	private final IProdutoLojaRepositorio produtoLojaRepositorio;
	private final CarrinhoServico carrinhoServico;

	public FreteControlador(ISegurancaServico segurancaServico, FreteServico freteServico,
			IProdutoLojaRepositorio produtoLojaRepositorio, CarrinhoServico carrinhoServico) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.freteServico = Objects.requireNonNull(freteServico);
		this.produtoLojaRepositorio = Objects.requireNonNull(produtoLojaRepositorio);
		this.carrinhoServico = Objects.requireNonNull(carrinhoServico);
	}

	@GetMapping("simular")
	public SimulacaoFreteRecurso simular(@RequestParam String cep,
			@RequestParam(required = false) @Nullable String modalidade,
			@RequestParam(required = false) @Nullable String produtoId,
			@RequestParam(required = false) @Nullable Integer quantidade,
			@RequestParam(required = false) @Nullable Integer pesoGramas) {
		var cepDigitos = RegraTarifaFrete.normalizarCepDigitos(Objects.requireNonNullElse(cep, ""),
				"O CEP de destino é obrigatório");
		var cepFormatado = RegraTarifaFrete.formatarCep(cepDigitos);
		int pesoTotalGramas = resolverPesoTotal(produtoId, quantidade, pesoGramas);

		if (modalidade != null && !modalidade.isBlank()) {
			var modalidadeEnum = ModalidadeFrete.deTexto(modalidade);
			var tarifa = freteServico.calcular(cepFormatado, pesoTotalGramas, modalidadeEnum);
			var opcoes = List.of(paraOpcao(tarifa));
			return new SimulacaoFreteRecurso(cepFormatado, pesoTotalGramas, tarifa.getModalidade().name(),
					tarifa.getValor(), tarifa.getPrazoDias(), opcoes);
		}

		var opcoes = freteServico.simularOpcoes(cepFormatado, pesoTotalGramas);
		var principal = opcoes.getFirst();
		return new SimulacaoFreteRecurso(cepFormatado, pesoTotalGramas, principal.getModalidade().name(),
				principal.getValor(), principal.getPrazoDias(),
				opcoes.stream().map(FreteControlador::paraOpcao).toList());
	}

	private int resolverPesoTotal(@Nullable String produtoId, @Nullable Integer quantidade,
			@Nullable Integer pesoGramas) {
		if (pesoGramas != null) {
			Validate.isTrue(pesoGramas > 0, "O peso total para cálculo do frete deve ser positivo");
			return pesoGramas;
		}
		if (produtoId != null && !produtoId.isBlank()) {
			int qtd = quantidade != null ? quantidade : 1;
			Validate.isTrue(qtd > 0, "A quantidade para simulação de frete deve ser positiva");
			var produto = produtoLojaRepositorio.buscarPorIdentificador(new ProdutoIdentificador(produtoId.trim()));
			long pesoTotal = (long) produto.getPesoGramas() * qtd;
			Validate.isTrue(pesoTotal <= Integer.MAX_VALUE, FreteServico.SEM_TARIFA_DISPONIVEL_MENSAGEM);
			return (int) pesoTotal;
		}
		var carrinho = carrinhoServico.consultarOuCriar(new UsuarioIdentificador(segurancaServico.getUsuario()));
		long peso = 0L;
		for (var item : carrinho.getItens()) {
			var produto = produtoLojaRepositorio.buscarPorIdentificador(item.getProduto());
			long pesoItem = (long) produto.getPesoGramas() * item.getQuantidade();
			Validate.isTrue(pesoItem <= Integer.MAX_VALUE - peso, FreteServico.SEM_TARIFA_DISPONIVEL_MENSAGEM);
			peso += pesoItem;
		}
		Validate.isTrue(peso > 0, "Informe um produto, peso ou adicione itens ao carrinho para simular o frete");
		return (int) peso;
	}

	private static OpcaoFreteRecurso paraOpcao(TarifaFrete tarifa) {
		return new OpcaoFreteRecurso(tarifa.getModalidade().name(), tarifa.getValor(), tarifa.getPrazoDias());
	}

	public record OpcaoFreteRecurso(String modalidade, BigDecimal valor, int prazoDias) {
	}

	public record SimulacaoFreteRecurso(String cep, int pesoTotalGramas, String modalidade, BigDecimal valor,
			int prazoDias, List<OpcaoFreteRecurso> opcoes) {
	}
}

package com.cesar.tgchub.tcghub.ui.backend.adm.catalogo;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cesar.tgchub.tcghub.dominio.adm.carta.Carta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CartaServico;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CodigoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.CorCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.RaridadeCarta;
import com.cesar.tgchub.tcghub.dominio.adm.carta.TipoCarta;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;

import dev.sauloaraujo.d5.framework.ui.Backend;

/** Cartas oficiais (RN001: o código da carta é único). */
@RestController
@RequestMapping(Backend.PREFIXO + "adm/carta")
public class CartaControlador {
	private final CartaServico servico;

	public CartaControlador(CartaServico servico) {
		this.servico = Objects.requireNonNull(servico);
	}

	@GetMapping("pesquisa")
	public List<CartaRecurso> pesquisar(@RequestParam(required = false) @Nullable String termo) {
		return servico.pesquisar(Objects.requireNonNullElse(termo, "").trim()).stream()
				.map(CartaControlador::paraRecurso).toList();
	}

	@GetMapping("{codigo}/visualizacao")
	public CartaRecurso visualizar(@PathVariable CodigoCarta codigo) {
		return paraRecurso(servico.buscar(Objects.requireNonNull(codigo)));
	}

	@PostMapping("incluir")
	public CartaRecurso incluir(@RequestBody SalvarCartaRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var carta = new Carta(new CodigoCarta(Objects.requireNonNullElse(requisicao.codigo(), "")),
				Objects.requireNonNullElse(requisicao.nome(), ""), requisicao.tipo(), requisicao.raridade(),
				requisicao.cores(), new ColecaoIdentificador(Objects.requireNonNullElse(requisicao.colecao(), "")),
				Optional.ofNullable(requisicao.imagem()).filter(imagem -> !imagem.isBlank()));
		return paraRecurso(servico.incluir(carta));
	}

	static CartaRecurso paraRecurso(Carta carta) {
		return new CartaRecurso(carta.getCodigo().toString(), carta.getNome(), carta.getTipo(), carta.getRaridade(),
				carta.getCores(), carta.getColecao().toString(), carta.getImagem().orElse(null), carta.ehLider());
	}

	public record SalvarCartaRequisicao(@Nullable String codigo, @Nullable String nome, TipoCarta tipo,
			RaridadeCarta raridade, List<CorCarta> cores, @Nullable String colecao, @Nullable String imagem) {
	}

	public record CartaRecurso(String codigo, String nome, TipoCarta tipo, RaridadeCarta raridade,
			List<CorCarta> cores, String colecao, @Nullable String imagem, boolean lider) {
	}
}

package com.cesar.tgchub.tcghub.ui.backend.adm.catalogo;

import java.util.List;
import java.util.Objects;

import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cesar.tgchub.tcghub.dominio.adm.colecao.Colecao;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoServico;

import dev.sauloaraujo.d5.framework.ui.Backend;

/** Coleções do catálogo (RN008: não se exclui coleção com cartas ou produtos vinculados). */
@RestController
@RequestMapping(Backend.PREFIXO + "adm/colecao")
public class ColecaoControlador {
	private final ColecaoServico servico;

	public ColecaoControlador(ColecaoServico servico) {
		this.servico = Objects.requireNonNull(servico);
	}

	@GetMapping("pesquisa")
	public List<ColecaoRecurso> pesquisar() {
		return servico.listar().stream().map(ColecaoControlador::paraRecurso).toList();
	}

	@PostMapping("incluir")
	public ColecaoRecurso incluir(@RequestBody SalvarColecaoRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		var codigo = new ColecaoIdentificador(Objects.requireNonNullElse(requisicao.codigo(), ""));
		return paraRecurso(servico.incluir(new Colecao(codigo, Objects.requireNonNullElse(requisicao.nome(), ""))));
	}

	@PostMapping("{codigo}/alterar")
	public ColecaoRecurso alterar(@PathVariable ColecaoIdentificador codigo,
			@RequestBody SalvarColecaoRequisicao requisicao) {
		Objects.requireNonNull(codigo);
		Objects.requireNonNull(requisicao);
		return paraRecurso(servico.renomear(codigo, Objects.requireNonNullElse(requisicao.nome(), "")));
	}

	@PostMapping("{codigo}/excluir")
	public void excluir(@PathVariable ColecaoIdentificador codigo) {
		servico.excluir(Objects.requireNonNull(codigo));
	}

	private static ColecaoRecurso paraRecurso(Colecao colecao) {
		return new ColecaoRecurso(colecao.getCodigo().toString(), colecao.getNome());
	}

	public record SalvarColecaoRequisicao(@Nullable String codigo, @Nullable String nome) {
	}

	public record ColecaoRecurso(String codigo, String nome) {
	}
}

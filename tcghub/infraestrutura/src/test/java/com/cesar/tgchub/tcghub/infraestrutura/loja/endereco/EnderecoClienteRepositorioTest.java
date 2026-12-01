package com.cesar.tgchub.tcghub.infraestrutura.loja.endereco;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoCliente;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoClienteIdentificador;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

@DataJpaTest
class EnderecoClienteRepositorioTest {
	@Autowired
	private IEnderecoClienteRepositorioJpa repositorioJpa;

	private EnderecoClienteRepositorio repositorio;

	@BeforeEach
	void configurar() {
		repositorio = new EnderecoClienteRepositorio(repositorioJpa);
	}

	@Test
	void incluiListaOrdenadoPorPrincipalAlteraEExclui() {
		var t1 = Instant.parse("2026-11-30T10:00:00Z");
		var t2 = Instant.parse("2026-11-30T11:00:00Z");
		var ricardo = new UsuarioIdentificador("ricardo");

		var secundario = repositorio.incluir(new EnderecoCliente(Optional.empty(), ricardo, "Ricardo Freitas",
				"01310-100", "Av. Paulista", "1000", Optional.of("Apto 42"), "Bela Vista", "São Paulo", "SP", false, t1,
				t1));
		var principal = repositorio.incluir(new EnderecoCliente(Optional.empty(), ricardo, "Ricardo Freitas",
				"50030-230", "Rua do Bom Jesus", "150", Optional.empty(), "Recife", "Recife", "PE", true, t2, t2));

		var listados = repositorio.listarPorUsuario(ricardo);
		assertEquals(2, listados.size());
		assertTrue(listados.get(0).isPrincipal());
		assertEquals("50030-230", listados.get(0).getCep());

		var alterado = secundario.atualizar("Ricardo Freitas", "01305-000", "Rua Augusta", "500", Optional.empty(),
				"Consolação", "São Paulo", "SP", false, t2);
		repositorio.alterar(alterado);
		assertEquals("Rua Augusta",
				repositorio.buscarPorIdentificador(secundario.getIdentificador().orElseThrow()).getLogradouro());

		repositorio.excluir(principal.getIdentificador().orElseThrow());
		assertEquals(1, repositorio.listarPorUsuario(ricardo).size());

		assertFalse(repositorio.existePorIdentificador(new EnderecoClienteIdentificador("nao-numerico")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new EnderecoClienteIdentificador("99999")));
	}
}

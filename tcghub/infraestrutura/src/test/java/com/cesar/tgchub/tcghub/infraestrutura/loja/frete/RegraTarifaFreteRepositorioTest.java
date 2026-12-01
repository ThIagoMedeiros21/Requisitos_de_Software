package com.cesar.tgchub.tcghub.infraestrutura.loja.frete;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import com.cesar.tgchub.tcghub.dominio.loja.frete.ModalidadeFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.RegraTarifaFrete;
import com.cesar.tgchub.tcghub.dominio.loja.frete.RegraTarifaFreteIdentificador;

@DataJpaTest
class RegraTarifaFreteRepositorioTest {
	@Autowired
	private IRegraTarifaFreteRepositorioJpa repositorioJpa;

	private RegraTarifaFreteRepositorio repositorio;

	@BeforeEach
	void configurar() {
		repositorio = new RegraTarifaFreteRepositorio(repositorioJpa);
	}

	@Test
	void incluiListaApenasAtivasEGaranteUnicidade() {
		repositorio.incluir(new RegraTarifaFrete(Optional.empty(), "01000-000", "19999-999", 500, ModalidadeFrete.PAC,
				new BigDecimal("18.00"), 5, true));
		repositorio.incluir(new RegraTarifaFrete(Optional.empty(), "01000-000", "19999-999", 500,
				ModalidadeFrete.SEDEX, new BigDecimal("32.00"), 2, true));
		repositorio.incluir(new RegraTarifaFrete(Optional.empty(), "01000-000", "19999-999", 1000, ModalidadeFrete.PAC,
				new BigDecimal("25.00"), 5, false));

		var ativas = repositorio.listarAtivas();
		assertEquals(2, ativas.size());
		assertFalse(repositorio.existePorIdentificador(new RegraTarifaFreteIdentificador("abc")));

		assertThrows(DataIntegrityViolationException.class, () -> {
			repositorioJpa.saveAndFlush(new RegraTarifaFreteJpa(null, "01000-000", "19999-999", 500,
					ModalidadeFrete.PAC, new BigDecimal("19.00"), 5, true));
		});
	}
}

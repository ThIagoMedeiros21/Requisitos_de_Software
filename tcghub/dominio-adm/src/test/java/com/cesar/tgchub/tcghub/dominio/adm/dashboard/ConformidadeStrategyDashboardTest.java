package com.cesar.tgchub.tcghub.dominio.adm.dashboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi.IEventoNegocioRepositorio;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Conformidade com a trava GoF do AGENTS.md para a T3 (Strategy de Thiago, sem Observer). */
class ConformidadeStrategyDashboardTest {
	private static final Path FONTES_DASHBOARD = Path
			.of("src/main/java/com/cesar/tgchub/tcghub/dominio/adm/dashboard");
	private static final Periodo SEMANA_16_A_22 = new Periodo(LocalDate.parse("2026-11-16"),
			LocalDate.parse("2026-11-22"));

	private static List<IGranularidadeTemporalStrategy> estrategias() {
		return List.of(new PorDiaGranularidadeStrategy(), new PorSemanaGranularidadeStrategy());
	}

	private static DashboardVendasServico servico(List<IGranularidadeTemporalStrategy> lista) {
		return new DashboardVendasServico(mock(ISegurancaServico.class), mock(IEventoNegocioRepositorio.class), lista);
	}

	@Test
	void cadaGranularidadeTemExatamenteUmaEstrategia() {
		var tipos = estrategias().stream().map(IGranularidadeTemporalStrategy::tipo)
				.collect(Collectors.toCollection(() -> EnumSet.noneOf(Granularidade.class)));
		assertEquals(EnumSet.allOf(Granularidade.class), tipos);
		assertEquals(Granularidade.values().length, estrategias().size());
		var servico = servico(estrategias());
		estrategias().forEach(e -> assertEquals(e.getClass(), servico.estrategia(e.tipo()).getClass()));
	}

	@Test
	void servicoRejeitaEstrategiaDuplicadaOuAusente() {
		var duplicadas = List.<IGranularidadeTemporalStrategy>of(new PorDiaGranularidadeStrategy(),
				new PorDiaGranularidadeStrategy(), new PorSemanaGranularidadeStrategy());
		var erroDuplicada = assertThrows(IllegalArgumentException.class, () -> servico(duplicadas));
		assertEquals(DashboardVendasServico.ESTRATEGIA_DUPLICADA_MODELO.formatted(Granularidade.DIA),
				erroDuplicada.getMessage());
		var erroAusente = assertThrows(IllegalArgumentException.class,
				() -> servico(List.of(new PorDiaGranularidadeStrategy())));
		assertEquals(DashboardVendasServico.ESTRATEGIA_AUSENTE_MODELO.formatted(Granularidade.SEMANA),
				erroAusente.getMessage());
	}

	@Test
	void asEstrategiasVariamAgrupamentoEPeriodoAnterior() {
		var dia = new PorDiaGranularidadeStrategy();
		var semana = new PorSemanaGranularidadeStrategy();
		var quarta = LocalDate.parse("2026-11-18");

		assertEquals(quarta, dia.grupo(quarta));
		assertEquals(LocalDate.parse("2026-11-16"), semana.grupo(quarta));
		assertEquals(7, dia.grupos(SEMANA_16_A_22).size());
		assertEquals(List.of(LocalDate.parse("2026-11-16")), semana.grupos(SEMANA_16_A_22));
		assertEquals(LocalDate.parse("2026-11-11"), dia.grupoAnterior(quarta, SEMANA_16_A_22));
		assertEquals(LocalDate.parse("2026-11-09"), semana.grupoAnterior(LocalDate.parse("2026-11-16"), SEMANA_16_A_22));

		// Novembro inteiro: 30 grupos por dia e 6 semanas que tocam o período (de 26/10 a 30/11).
		var novembro = new Periodo(LocalDate.parse("2026-11-01"), LocalDate.parse("2026-11-30"));
		assertEquals(30, dia.grupos(novembro).size());
		assertEquals(6, semana.grupos(novembro).size());
		assertEquals(LocalDate.parse("2026-10-26"), semana.grupos(novembro).getFirst());
		assertEquals(LocalDate.parse("2026-10-02"), dia.grupoAnterior(LocalDate.parse("2026-11-01"), novembro));
		assertEquals(semana.grupo(LocalDate.parse("2026-10-02")),
				semana.grupoAnterior(LocalDate.parse("2026-10-26"), novembro));
	}

	@Test
	void contextoNaoDecidePorGranularidadeComSwitchOuIf() throws IOException {
		var fonte = Files.readString(FONTES_DASHBOARD.resolve("DashboardVendasServico.java"));
		assertFalse(fonte.matches("(?s).*\\bswitch\\s*\\(.*"), "O contexto não pode usar switch");
		assertFalse(fonte.matches("(?s).*(==|!=)\\s*Granularidade\\.\\w+.*"),
				"O contexto não pode comparar a granularidade");
		assertFalse(fonte.matches("(?s).*Granularidade\\.(DIA|SEMANA)\\s*(==|!=|\\?).*"),
				"O contexto não pode comparar a granularidade");
	}

	@Test
	void dashboardNaoUsaObserver() throws IOException {
		try (var arquivos = Files.walk(FONTES_DASHBOARD)) {
			var fontes = arquivos.filter(p -> p.toString().endsWith(".java")).toList();
			assertTrue(fontes.size() > 10);
			for (var fonte : fontes) {
				assertFalse(fonte.getFileName().toString().contains("Observer"), fonte.toString());
				assertFalse(Files.readString(fonte).matches("(?s).*\\b(implements|extends)\\s+\\w*Observer\\b.*"),
						fonte.toString());
			}
		}
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Visibilidade;

/** Limites das regras do agregado Notificacao que os cenários não cobrem com o valor exato. */
class NotificacaoTest {
	private static final Instant CRIADA = Instant.parse("2026-11-20T10:00:00Z");
	private static final ProdutoAvisavel PRODUTO = new ProdutoAvisavel(new Sku("BB-OP01"), "Booster Box OP-01", 0,
			Visibilidade.ESGOTADO, true);

	private static Notificacao nova() {
		return Notificacao.criar(new UsuarioIdentificador("Nami"), PRODUTO, new LoteDisparoId(1), CRIADA);
	}

	@Test
	void conversaoNoLimiteExatoDe24HorasConta() {
		assertTrue(nova().registrarConversao(CRIADA.plus(Duration.ofHours(24))).convertida());
		assertFalse(nova().registrarConversao(CRIADA.plus(Duration.ofHours(24)).plusSeconds(1)).convertida());
		assertFalse(nova().registrarConversao(CRIADA.minusSeconds(1)).convertida());
	}

	@Test
	void conversaoNaoMudaDepoisDeRegistrada() {
		var primeira = nova().registrarConversao(CRIADA.plusSeconds(60));
		var segunda = primeira.registrarConversao(CRIADA.plusSeconds(120));
		assertEquals(primeira.getConvertidaEm(), segunda.getConvertidaEm());
	}

	@Test
	void reservaSoEUsadaDentroDoPrazo() {
		var usada = nova().usarReserva(CRIADA.plus(Duration.ofMinutes(29)));
		assertEquals(StatusReserva.USADA, usada.getReserva().status());
		assertEquals(SituacaoLeitura.LIDA, usada.getLeitura());
		var erro = assertThrows(IllegalStateException.class,
				() -> nova().usarReserva(CRIADA.plus(Duration.ofMinutes(30))));
		assertEquals(ReservaAviso.RESERVA_INDISPONIVEL, erro.getMessage());
		assertThrows(IllegalStateException.class, () -> usada.usarReserva(CRIADA.plusSeconds(1)));
	}

	@Test
	void reservaEncerradaNaoExpiraNemEUsada() {
		var encerrada = nova().encerrarReserva();
		assertEquals(StatusReserva.ENCERRADA, encerrada.getReserva().status());
		assertEquals(StatusReserva.ENCERRADA,
				encerrada.expirarReserva(CRIADA.plus(Duration.ofHours(1))).getReserva().status());
		assertThrows(IllegalStateException.class, () -> encerrada.usarReserva(CRIADA.plusSeconds(1)));
	}

	@Test
	void dispensadaNaoVoltaParaALista() {
		var dispensada = nova().dispensar();
		assertFalse(dispensada.visivelNaLista());
		assertFalse(dispensada.naoLida());
		assertThrows(IllegalStateException.class, dispensada::marcarComoLida);
		assertTrue(dispensada.registrarConversao(CRIADA.plusSeconds(60)).convertida());
	}

	@Test
	void cadaCanalEntregaUmaUnicaVez() {
		var enviada = nova().comEnvio(new EnvioCanal(CanalNotificacao.EMAIL, "nami@tcghub.test", CRIADA));
		assertThrows(IllegalArgumentException.class,
				() -> enviada.comEnvio(new EnvioCanal(CanalNotificacao.EMAIL, "outro@tcghub.test", CRIADA)));
	}
}

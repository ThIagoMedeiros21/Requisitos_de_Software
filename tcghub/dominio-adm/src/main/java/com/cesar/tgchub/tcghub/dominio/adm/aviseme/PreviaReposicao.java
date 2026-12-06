package com.cesar.tgchub.tcghub.dominio.adm.aviseme;

import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * RN003, antes de repor: quem seria atendido (em ordem), quantos continuariam
 * na fila e quantas unidades ficariam livres.
 */
public record PreviaReposicao(int quantidade, List<UsuarioIdentificador> atendidos, int restantes)
		implements IObjetoValor {
	public PreviaReposicao {
		Validate.isTrue(quantidade > 0, "A quantidade da prévia deve ser maior que zero");
		atendidos = List.copyOf(Objects.requireNonNull(atendidos));
		Validate.isTrue(restantes >= 0, "Os restantes na fila não podem ser negativos");
	}

	public int livres() {
		return quantidade - atendidos.size();
	}
}

package com.cesar.tgchub.tcghub.infraestrutura.adm.catalogo;

import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import com.cesar.tgchub.tcghub.dominio.adm.produto.EventoCatalogo;
import com.cesar.tgchub.tcghub.dominio.adm.produto.spi.IEventoCatalogoRegistro;

/** Grava cada evento do catálogo em EVC_EVENTO_CATALOGO, com os dados em JSON. */
public class EventoCatalogoRegistroInfra implements IEventoCatalogoRegistro {
	private final IEventoCatalogoRepositorioJpa repositorioJpa;

	public EventoCatalogoRegistroInfra(IEventoCatalogoRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	public void registrar(EventoCatalogo evento) {
		Objects.requireNonNull(evento);
		repositorioJpa.save(new EventoCatalogoJpa(evento.tipo().getNome(), evento.sku().toString(),
				paraJson(evento.dados()), evento.data()));
	}

	static String paraJson(Map<String, String> dados) {
		return dados.entrySet().stream()
				.map(entrada -> texto(entrada.getKey()) + ":" + texto(entrada.getValue()))
				.collect(Collectors.joining(",", "{", "}"));
	}

	private static String texto(String valor) {
		var escapado = new StringBuilder("\"");
		for (var caractere : valor.toCharArray()) {
			switch (caractere) {
			case '"' -> escapado.append("\\\"");
			case '\\' -> escapado.append("\\\\");
			case '\n' -> escapado.append("\\n");
			case '\r' -> escapado.append("\\r");
			case '\t' -> escapado.append("\\t");
			default -> escapado.append(caractere < 0x20 ? "\\u%04x".formatted((int) caractere) : caractere);
			}
		}
		return escapado.append('"').toString();
	}
}

package com.cesar.tgchub.tcghub.dominio.adm.abertura;

import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class AberturaCatalogoExterno implements IObjetoValor {
	public static final String ORIGEM_API = "ANIMETHEMES_API";
	public static final String ORIGEM_FALLBACK = "CATALOGO_OFICIAL_FALLBACK";

	private final int numero;
	private final String nome;
	private final String artista;
	private final String episodios;
	private final String imagem;
	private final String video;
	private final String origem;

	public AberturaCatalogoExterno(int numero, String nome, String artista, String episodios, String imagem,
			String video, String origem) {
		Validate.isTrue(numero > 0, "O número da abertura deve ser maior que zero");
		this.numero = numero;
		this.nome = Validate.notBlank(nome, "O nome da abertura é obrigatório").trim();
		this.artista = Validate.notBlank(artista, "O artista da abertura é obrigatório").trim();
		this.episodios = Validate.notBlank(episodios, "Os episódios da abertura são obrigatórios").trim();
		this.imagem = Validate.notBlank(imagem, "A imagem da abertura é obrigatória").trim();
		this.video = Validate.notBlank(video, "O vídeo da abertura é obrigatório").trim();
		this.origem = Validate.notBlank(origem, "A origem dos dados é obrigatória").trim();
	}

	public int getNumero() {
		return numero;
	}

	public String getNome() {
		return nome;
	}

	public String getArtista() {
		return artista;
	}

	public String getEpisodios() {
		return episodios;
	}

	public String getImagem() {
		return imagem;
	}

	public String getVideo() {
		return video;
	}

	public String getOrigem() {
		return origem;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outra = (AberturaCatalogoExterno) objeto;
		return numero == outra.numero && Objects.equals(nome, outra.nome) && Objects.equals(artista, outra.artista);
	}

	@Override
	public int hashCode() {
		return Objects.hash(numero, nome, artista);
	}
}

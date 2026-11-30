package com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ColecaoPessoalIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.CondicaoCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.IdiomaCarta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ItemColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

public final class ItemColecaoPessoalProjecao implements IProjecao<ColecaoPessoal> {
	private final ColecaoPessoalIdentificador colecaoIdentificador;
	private final UsuarioIdentificador usuario;
	private final CartaIdentificador carta;
	private final IdiomaCarta idioma;
	private final CondicaoCarta condicao;
	private final int quantidade;
	private final Optional<String> observacoes;
	private final Instant criadoEm;
	private final Instant atualizadoEm;

	public ItemColecaoPessoalProjecao(ColecaoPessoalIdentificador colecaoIdentificador, UsuarioIdentificador usuario,
			CartaIdentificador carta, IdiomaCarta idioma, CondicaoCarta condicao, int quantidade,
			Optional<String> observacoes, Instant criadoEm, Instant atualizadoEm) {
		this.colecaoIdentificador = Objects.requireNonNull(colecaoIdentificador,
				"O identificador da coleção é obrigatório");
		this.usuario = Objects.requireNonNull(usuario, "O usuário proprietário é obrigatório");
		this.carta = Objects.requireNonNull(carta, "A carta do item é obrigatória");
		this.idioma = Objects.requireNonNull(idioma, "O idioma do item é obrigatório");
		this.condicao = Objects.requireNonNull(condicao, "A condição de conservação é obrigatória");
		Validate.isTrue(quantidade >= 1, ItemColecaoPessoal.QUANTIDADE_POSITIVA_MENSAGEM);
		this.quantidade = quantidade;
		this.observacoes = Objects.requireNonNull(observacoes, "As observações não podem ser nulas");
		this.criadoEm = Objects.requireNonNull(criadoEm, "A data de criação é obrigatória");
		this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "A data de atualização é obrigatória");
	}

	public ItemColecaoPessoalProjecao(Long colecaoIdentificador, String usuario, String carta, IdiomaCarta idioma,
			CondicaoCarta condicao, int quantidade, @Nullable String observacoes, Instant criadoEm,
			Instant atualizadoEm) {
		this(new ColecaoPessoalIdentificador(Objects.requireNonNull(colecaoIdentificador).toString()),
				new UsuarioIdentificador(usuario), new CartaIdentificador(carta), idioma, condicao, quantidade,
				Optional.ofNullable(observacoes), criadoEm, atualizadoEm);
	}

	public ColecaoPessoalIdentificador getColecaoIdentificador() {
		return colecaoIdentificador;
	}

	public UsuarioIdentificador getUsuario() {
		return usuario;
	}

	public CartaIdentificador getCarta() {
		return carta;
	}

	public IdiomaCarta getIdioma() {
		return idioma;
	}

	public CondicaoCarta getCondicao() {
		return condicao;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public Optional<String> getObservacoes() {
		return observacoes;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}
}

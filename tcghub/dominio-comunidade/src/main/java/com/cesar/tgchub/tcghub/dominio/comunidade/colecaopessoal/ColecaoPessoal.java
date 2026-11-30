package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class ColecaoPessoal implements IAgregado<ColecaoPessoalIdentificador> {
	public static final String ITEM_INEXISTENTE_MODELO = "Não existe item na coleção pessoal para a carta %s (%s, %s)";
	public static final String ITEM_DUPLICADO_MODELO = "Já existe um item na coleção pessoal para a carta %s (%s, %s)";
	public static final String QUANTIDADE_NEGATIVA_MENSAGEM = "A quantidade não pode ser negativa";

	private final Optional<ColecaoPessoalIdentificador> identificador;
	private final UsuarioIdentificador usuario;
	private final boolean resumoPublico;
	private final List<ItemColecaoPessoal> itens;
	private final Instant criadoEm;
	private final Instant atualizadoEm;

	public ColecaoPessoal(Optional<ColecaoPessoalIdentificador> identificador, UsuarioIdentificador usuario,
			boolean resumoPublico, List<ItemColecaoPessoal> itens, Instant criadoEm, Instant atualizadoEm) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador não pode ser nulo");
		this.usuario = Objects.requireNonNull(usuario, "O usuário proprietário da coleção é obrigatório");
		this.resumoPublico = resumoPublico;
		Objects.requireNonNull(itens, "A lista de itens da coleção não pode ser nula");
		validarUnicidadeItens(itens);
		this.itens = List.copyOf(itens);
		this.criadoEm = Objects.requireNonNull(criadoEm, "A data de criação da coleção é obrigatória");
		this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "A data de atualização da coleção é obrigatória");
	}

	public static ColecaoPessoal nova(UsuarioIdentificador usuario, Instant momento) {
		Objects.requireNonNull(usuario, "O usuário proprietário da coleção é obrigatório");
		Objects.requireNonNull(momento, "O momento da criação é obrigatório");
		return new ColecaoPessoal(Optional.empty(), usuario, false, List.of(), momento, momento);
	}

	private static void validarUnicidadeItens(List<ItemColecaoPessoal> itens) {
		Set<ChaveItem> chaves = new HashSet<>();
		for (var item : itens) {
			Objects.requireNonNull(item, "Os itens da coleção não podem conter elementos nulos");
			var chave = new ChaveItem(item.getCarta(), item.getIdioma(), item.getCondicao());
			Validate.isTrue(chaves.add(chave), ITEM_DUPLICADO_MODELO, item.getCarta(), item.getIdioma().getRotulo(),
					item.getCondicao().getRotulo());
		}
	}

	@Override
	public Optional<ColecaoPessoalIdentificador> getIdentificador() {
		return identificador;
	}

	public UsuarioIdentificador getUsuario() {
		return usuario;
	}

	public boolean isResumoPublico() {
		return resumoPublico;
	}

	public List<ItemColecaoPessoal> getItens() {
		return itens;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}

	public Optional<ItemColecaoPessoal> buscarItem(CartaIdentificador carta, IdiomaCarta idioma,
			CondicaoCarta condicao) {
		Objects.requireNonNull(carta);
		Objects.requireNonNull(idioma);
		Objects.requireNonNull(condicao);
		return itens.stream().filter(item -> item.mesmaChave(carta, idioma, condicao)).findFirst();
	}

	public ColecaoPessoal adicionarCarta(ItemColecaoPessoal novoItem) {
		Objects.requireNonNull(novoItem, "O item a ser adicionado é obrigatório");
		var atualizados = new ArrayList<>(itens);
		int indice = indiceItem(novoItem.getCarta(), novoItem.getIdioma(), novoItem.getCondicao());
		if (indice >= 0) {
			var existente = atualizados.get(indice);
			atualizados.set(indice, existente.consolidar(novoItem.getQuantidade(), novoItem.getObservacoes(),
					novoItem.getAtualizadoEm()));
		} else {
			atualizados.add(novoItem);
		}
		return new ColecaoPessoal(identificador, usuario, resumoPublico, atualizados, criadoEm,
				novoItem.getAtualizadoEm());
	}

	public ColecaoPessoal alterarItem(CartaIdentificador carta, IdiomaCarta idioma, CondicaoCarta condicao,
			int quantidade, Optional<String> observacoes, Instant momento) {
		Objects.requireNonNull(carta, "A carta é obrigatória");
		Objects.requireNonNull(idioma, "O idioma é obrigatório");
		Objects.requireNonNull(condicao, "A condição de conservação é obrigatória");
		Objects.requireNonNull(observacoes, "As observações não podem ser nulas");
		Objects.requireNonNull(momento, "O momento da alteração é obrigatório");

		int indice = indiceItem(carta, idioma, condicao);
		if (indice < 0) {
			throw new AgregadoInexistenteExcecao(
					ITEM_INEXISTENTE_MODELO.formatted(carta, idioma.getRotulo(), condicao.getRotulo()));
		}
		Validate.isTrue(quantidade >= 0, QUANTIDADE_NEGATIVA_MENSAGEM);

		var atualizados = new ArrayList<>(itens);
		if (quantidade == 0) {
			atualizados.remove(indice);
		} else {
			var existente = atualizados.get(indice);
			atualizados.set(indice, existente.alterar(quantidade, observacoes, momento));
		}
		return new ColecaoPessoal(identificador, usuario, resumoPublico, atualizados, criadoEm, momento);
	}

	public ColecaoPessoal removerCarta(CartaIdentificador carta, IdiomaCarta idioma, CondicaoCarta condicao,
			Instant momento) {
		Objects.requireNonNull(carta, "A carta é obrigatória");
		Objects.requireNonNull(idioma, "O idioma é obrigatório");
		Objects.requireNonNull(condicao, "A condição de conservação é obrigatória");
		Objects.requireNonNull(momento, "O momento da remoção é obrigatório");

		int indice = indiceItem(carta, idioma, condicao);
		if (indice < 0) {
			throw new AgregadoInexistenteExcecao(
					ITEM_INEXISTENTE_MODELO.formatted(carta, idioma.getRotulo(), condicao.getRotulo()));
		}
		var atualizados = new ArrayList<>(itens);
		atualizados.remove(indice);
		return new ColecaoPessoal(identificador, usuario, resumoPublico, atualizados, criadoEm, momento);
	}

	public ColecaoPessoal alterarVisibilidade(boolean publico, Instant momento) {
		Objects.requireNonNull(momento, "O momento da alteração é obrigatório");
		return new ColecaoPessoal(identificador, usuario, publico, itens, criadoEm, momento);
	}

	public int contarExemplares(CartaIdentificador carta) {
		Objects.requireNonNull(carta, "A carta é obrigatória");
		return itens.stream().filter(item -> item.getCarta().equals(carta))
				.mapToInt(ItemColecaoPessoal::getQuantidade).sum();
	}

	public int contarTotalExemplares() {
		return itens.stream().mapToInt(ItemColecaoPessoal::getQuantidade).sum();
	}

	public int contarCartasDistintasTotal() {
		return (int) itens.stream().map(ItemColecaoPessoal::getCarta).distinct().count();
	}

	public int contarCartasDistintas(List<CartaIdentificador> cartasDaColecao) {
		Objects.requireNonNull(cartasDaColecao, "A lista de cartas da coleção é obrigatória");
		var conjunto = Set.copyOf(cartasDaColecao);
		return (int) itens.stream().map(ItemColecaoPessoal::getCarta).filter(conjunto::contains).distinct().count();
	}

	private int indiceItem(CartaIdentificador carta, IdiomaCarta idioma, CondicaoCarta condicao) {
		for (int i = 0; i < itens.size(); i++) {
			if (itens.get(i).mesmaChave(carta, idioma, condicao)) {
				return i;
			}
		}
		return -1;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (ColecaoPessoal) objeto;
		return resumoPublico == outro.resumoPublico && identificador.equals(outro.identificador)
				&& usuario.equals(outro.usuario) && itens.equals(outro.itens)
				&& criadoEm.equals(outro.criadoEm) && atualizadoEm.equals(outro.atualizadoEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, usuario, resumoPublico, itens, criadoEm, atualizadoEm);
	}

	private record ChaveItem(CartaIdentificador carta, IdiomaCarta idioma, CondicaoCarta condicao) {
	}
}

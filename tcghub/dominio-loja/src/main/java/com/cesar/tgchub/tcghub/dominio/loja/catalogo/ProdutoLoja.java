package com.cesar.tgchub.tcghub.dominio.loja.catalogo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class ProdutoLoja implements IAgregado<ProdutoIdentificador> {
	public static final int TAMANHO_NOME = 200;
	public static final int TAMANHO_CONDICAO = 40;
	public static final int TAMANHO_COR = 40;
	public static final int TAMANHO_RARIDADE = 30;
	public static final int TAMANHO_TIPO_CARTA = 40;

	private final Optional<ProdutoIdentificador> identificador;
	private final Optional<CartaIdentificador> carta;
	private final Optional<ColecaoIdentificador> colecao;
	private final String nome;
	private final TipoProdutoLoja tipoProduto;
	private final Optional<String> condicao;
	private final Optional<String> cor;
	private final Optional<String> raridade;
	private final Optional<String> tipoCarta;
	private final BigDecimal precoAtual;
	private final int pesoGramas;
	private final boolean ativo;

	public ProdutoLoja(Optional<ProdutoIdentificador> identificador, Optional<CartaIdentificador> carta,
			Optional<ColecaoIdentificador> colecao, String nome, TipoProdutoLoja tipoProduto,
			Optional<String> condicao, Optional<String> cor, Optional<String> raridade, Optional<String> tipoCarta,
			BigDecimal precoAtual, int pesoGramas, boolean ativo) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador não pode ser nulo");
		this.carta = Objects.requireNonNull(carta, "A carta opcional não pode ser nula");
		this.colecao = Objects.requireNonNull(colecao, "A coleção opcional não pode ser nula");
		Objects.requireNonNull(nome, "O nome do produto é obrigatório");
		var nomeLimpo = nome.trim();
		Validate.notBlank(nomeLimpo, "O nome do produto é obrigatório");
		Validate.isTrue(nomeLimpo.length() <= TAMANHO_NOME, "O nome do produto deve ter no máximo %d caracteres",
				TAMANHO_NOME);
		this.nome = nomeLimpo;
		this.tipoProduto = Objects.requireNonNull(tipoProduto, "O tipo de produto é obrigatório");
		this.condicao = normalizarOpcional(condicao, TAMANHO_CONDICAO, "A condição");
		this.cor = normalizarOpcional(cor, TAMANHO_COR, "A cor");
		this.raridade = normalizarOpcional(raridade, TAMANHO_RARIDADE, "A raridade");
		this.tipoCarta = normalizarOpcional(tipoCarta, TAMANHO_TIPO_CARTA, "O tipo de carta");
		Objects.requireNonNull(precoAtual, "O preço atual é obrigatório");
		Validate.isTrue(precoAtual.compareTo(BigDecimal.ZERO) >= 0, "O preço atual não pode ser negativo");
		this.precoAtual = precoAtual.setScale(2, RoundingMode.HALF_UP);
		Validate.isTrue(pesoGramas > 0, "O peso em gramas deve ser positivo");
		this.pesoGramas = pesoGramas;
		this.ativo = ativo;
	}

	private static Optional<String> normalizarOpcional(Optional<String> valor, int tamanhoMaximo, String campo) {
		Objects.requireNonNull(valor, campo + " não pode ser nulo");
		return valor.map(String::trim).filter(v -> !v.isEmpty()).map(v -> {
			Validate.isTrue(v.length() <= tamanhoMaximo, "%s deve ter no máximo %d caracteres", campo,
					tamanhoMaximo);
			return v;
		});
	}

	@Override
	public Optional<ProdutoIdentificador> getIdentificador() {
		return identificador;
	}

	public Optional<CartaIdentificador> getCarta() {
		return carta;
	}

	public Optional<ColecaoIdentificador> getColecao() {
		return colecao;
	}

	public String getNome() {
		return nome;
	}

	public TipoProdutoLoja getTipoProduto() {
		return tipoProduto;
	}

	public Optional<String> getCondicao() {
		return condicao;
	}

	public Optional<String> getCor() {
		return cor;
	}

	public Optional<String> getRaridade() {
		return raridade;
	}

	public Optional<String> getTipoCarta() {
		return tipoCarta;
	}

	public BigDecimal getPrecoAtual() {
		return precoAtual;
	}

	public int getPesoGramas() {
		return pesoGramas;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public boolean pertenceCarta() {
		return carta.isPresent();
	}

	public ProdutoLoja atualizarPreco(BigDecimal novoPreco) {
		Objects.requireNonNull(novoPreco, "O novo preço é obrigatório");
		Validate.isTrue(novoPreco.compareTo(BigDecimal.ZERO) >= 0, "O preço atual não pode ser negativo");
		return new ProdutoLoja(identificador, carta, colecao, nome, tipoProduto, condicao, cor, raridade, tipoCarta,
				novoPreco.setScale(2, RoundingMode.HALF_UP), pesoGramas, ativo);
	}

	public boolean correspondeFiltro(FiltroCatalogoLoja filtro) {
		Objects.requireNonNull(filtro, "O filtro não pode ser nulo");
		if (!ativo) {
			return false;
		}
		if (filtro.getTermo().isPresent()) {
			var termo = filtro.getTermo().get().toLowerCase(Locale.ROOT);
			boolean bateNome = nome.toLowerCase(Locale.ROOT).contains(termo);
			boolean bateCodigo = identificador.map(id -> id.toString().toLowerCase(Locale.ROOT).contains(termo))
					.orElse(false);
			boolean bateCarta = carta.map(c -> c.toString().toLowerCase(Locale.ROOT).contains(termo)).orElse(false);
			if (!bateNome && !bateCodigo && !bateCarta) {
				return false;
			}
		}
		if (filtro.getColecao().isPresent()) {
			var colecaoFiltro = filtro.getColecao().get();
			if (colecao.isEmpty() || !colecao.get().toString().equalsIgnoreCase(colecaoFiltro)) {
				return false;
			}
		}
		if (filtro.getCor().isPresent()) {
			var corFiltro = FiltroCatalogoLoja.normalizarCor(filtro.getCor().get());
			if (cor.isEmpty() || !FiltroCatalogoLoja.normalizarCor(cor.get()).equals(corFiltro)) {
				return false;
			}
		}
		if (filtro.getRaridade().isPresent()) {
			var raridadeFiltro = filtro.getRaridade().get();
			if (raridade.isEmpty() || !raridade.get().equalsIgnoreCase(raridadeFiltro)) {
				return false;
			}
		}
		if (filtro.getTipo().isPresent() && !correspondeTipo(filtro.getTipo().get())) {
			return false;
		}
		if (filtro.getPrecoMinimo().isPresent() && precoAtual.compareTo(filtro.getPrecoMinimo().get()) < 0) {
			return false;
		}
		if (filtro.getPrecoMaximo().isPresent() && precoAtual.compareTo(filtro.getPrecoMaximo().get()) > 0) {
			return false;
		}
		return true;
	}

	private boolean correspondeTipo(String tipoFiltro) {
		if (tipoCarta.isPresent() && tipoCarta.get().equalsIgnoreCase(tipoFiltro)) {
			return true;
		}
		if (tipoProduto.name().equalsIgnoreCase(tipoFiltro) || tipoProduto.getRotulo().equalsIgnoreCase(tipoFiltro)) {
			return true;
		}
		try {
			return TipoProdutoLoja.deTexto(tipoFiltro) == tipoProduto;
		} catch (IllegalArgumentException ignored) {
			return false;
		}
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (ProdutoLoja) objeto;
		return pesoGramas == outro.pesoGramas && ativo == outro.ativo && identificador.equals(outro.identificador)
				&& carta.equals(outro.carta) && colecao.equals(outro.colecao) && nome.equals(outro.nome)
				&& tipoProduto == outro.tipoProduto && condicao.equals(outro.condicao) && cor.equals(outro.cor)
				&& raridade.equals(outro.raridade) && tipoCarta.equals(outro.tipoCarta)
				&& precoAtual.equals(outro.precoAtual);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificador, carta, colecao, nome, tipoProduto, condicao, cor, raridade, tipoCarta,
				precoAtual, pesoGramas, ativo);
	}
}

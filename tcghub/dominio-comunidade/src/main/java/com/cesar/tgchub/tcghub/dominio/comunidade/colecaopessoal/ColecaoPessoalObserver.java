package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.IColecaoPessoalObserver;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

public class ColecaoPessoalObserver implements IColecaoPessoalObserver {
	private final Map<ChaveCotacao, BigDecimal> ultimasCotacoes = new ConcurrentHashMap<>();
	private final Map<ChaveAcervo, Instant> ultimasAlteracoesAcervo = new ConcurrentHashMap<>();
	private final List<IColecaoPessoalObserver> observadoresAdicionais;

	public ColecaoPessoalObserver() {
		this(List.of());
	}

	public ColecaoPessoalObserver(List<IColecaoPessoalObserver> observadoresAdicionais) {
		this.observadoresAdicionais = List.copyOf(Objects.requireNonNull(observadoresAdicionais,
				"A lista de observadores adicionais não pode ser nula"));
	}

	@Override
	public void aoAtualizarCotacao(CotacaoReferencia cotacao) {
		Objects.requireNonNull(cotacao, "A cotação atualizada é obrigatória");
		var chave = new ChaveCotacao(cotacao.getCarta(), cotacao.getIdioma(), cotacao.getCondicao());
		ultimasCotacoes.put(chave, cotacao.getValorReferencia());
		for (var observador : observadoresAdicionais) {
			observador.aoAtualizarCotacao(cotacao);
		}
	}

	@Override
	public void aoAlterarAcervo(UsuarioIdentificador usuario, CartaIdentificador carta) {
		Objects.requireNonNull(usuario, "O usuário do acervo é obrigatório");
		Objects.requireNonNull(carta, "A carta alterada é obrigatória");
		var chave = new ChaveAcervo(usuario, carta);
		ultimasAlteracoesAcervo.put(chave, Instant.now());
		for (var observador : observadoresAdicionais) {
			observador.aoAlterarAcervo(usuario, carta);
		}
	}

	public Optional<BigDecimal> consultarUltimaCotacaoObservada(CartaIdentificador carta, IdiomaCarta idioma,
			CondicaoCarta condicao) {
		Objects.requireNonNull(carta);
		Objects.requireNonNull(idioma);
		Objects.requireNonNull(condicao);
		var chave = new ChaveCotacao(carta, idioma, condicao);
		return Optional.ofNullable(ultimasCotacoes.get(chave));
	}

	public Optional<Instant> consultarUltimaAlteracaoAcervo(UsuarioIdentificador usuario, CartaIdentificador carta) {
		Objects.requireNonNull(usuario);
		Objects.requireNonNull(carta);
		var chave = new ChaveAcervo(usuario, carta);
		return Optional.ofNullable(ultimasAlteracoesAcervo.get(chave));
	}

	private record ChaveCotacao(CartaIdentificador carta, IdiomaCarta idioma, CondicaoCarta condicao) {
	}

	private record ChaveAcervo(UsuarioIdentificador usuario, CartaIdentificador carta) {
	}
}

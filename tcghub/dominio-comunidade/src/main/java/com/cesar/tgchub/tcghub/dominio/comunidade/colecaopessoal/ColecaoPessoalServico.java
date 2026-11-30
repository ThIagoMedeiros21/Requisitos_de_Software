package com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.Validate;

import com.cesar.tgchub.tcghub.dominio.Autorizacao;
import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICatalogoCartaConsulta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.IColecaoPessoalObserver;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.IColecaoPessoalRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICotacaoReferenciaRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaColecaoResumo;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public final class ColecaoPessoalServico extends
		AgregadoServicoAbstrato<ColecaoPessoalIdentificador, ColecaoPessoal, ColecaoPessoalAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe coleção pessoal com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma coleção pessoal com o identificador %s";
	public static final String IDENTIFICADOR_INFORMADO = "O identificador da coleção pessoal é gerado na inclusão e não deve ser informado";
	public static final String USUARIO_EXISTENTE_MODELO = "Já existe uma coleção pessoal para o usuário %s";
	public static final String COLECAO_INEXISTENTE_MODELO = "Não existe coleção pessoal cadastrada para o usuário %s";
	public static final String USUARIO_PROPRIO_OBRIGATORIO = "Apenas o proprietário pode acessar ou gerenciar sua coleção pessoal";

	private final IColecaoPessoalRepositorio repositorio;
	private final ICotacaoReferenciaRepositorio cotacaoRepositorio;
	private final ICatalogoCartaConsulta catalogoCartaConsulta;
	private final IColecaoPessoalObserver observer;

	public ColecaoPessoalServico(ISegurancaServico segurancaServico, IColecaoPessoalRepositorio repositorio,
			ICotacaoReferenciaRepositorio cotacaoRepositorio, ICatalogoCartaConsulta catalogoCartaConsulta,
			IColecaoPessoalObserver observer) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.cotacaoRepositorio = Objects.requireNonNull(cotacaoRepositorio);
		this.catalogoCartaConsulta = Objects.requireNonNull(catalogoCartaConsulta);
		this.observer = Objects.requireNonNull(observer);
	}

	@Override
	public ColecaoPessoalAutorizacoes criarAutorizacoes(Optional<ColecaoPessoalIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var possuiPapelUsuario = getSegurancaServico().possuiAutorizacao(Autorizacao.USUARIO.name());
		if (identificador.isEmpty() || !repositorio.existePorIdentificador(identificador.get())) {
			return new ColecaoPessoalAutorizacoes(possuiPapelUsuario, true, possuiPapelUsuario, possuiPapelUsuario,
					possuiPapelUsuario);
		}
		var colecao = repositorio.buscarPorIdentificador(identificador.get());
		var ehProprietario = possuiPapelUsuario
				&& getSegurancaServico().getUsuario().equals(colecao.getUsuario().toString());
		return new ColecaoPessoalAutorizacoes(possuiPapelUsuario, true, ehProprietario, ehProprietario,
				ehProprietario);
	}

	@Override
	protected void validarInclusao(ColecaoPessoal agregado) {
		Objects.requireNonNull(agregado);
		Validate.isTrue(agregado.getIdentificador().isEmpty(), IDENTIFICADOR_INFORMADO);
		exigirProprietario(agregado.getUsuario());
		validarInexistencia(repositorio::existePorUsuario, agregado.getUsuario(), USUARIO_EXISTENTE_MODELO);
	}

	@Override
	protected void validarAlteracao(ColecaoPessoal agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().orElseThrow();
		var existente = repositorio.buscarPorIdentificador(identificador);
		exigirProprietario(existente.getUsuario());
		Validate.isTrue(existente.getUsuario().equals(agregado.getUsuario()),
				"O proprietário da coleção pessoal não pode ser alterado");
	}

	public ColecaoPessoal cadastrarOuConsolidarItem(UsuarioIdentificador usuario, CartaIdentificador carta,
			IdiomaCarta idioma, CondicaoCarta condicao, int quantidade, Optional<String> observacoes) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(carta, "A carta é obrigatória");
		Objects.requireNonNull(idioma, "O idioma é obrigatório");
		Objects.requireNonNull(condicao, "A condição de conservação é obrigatória");
		Objects.requireNonNull(observacoes, "As observações não podem ser nulas");

		exigirProprietario(usuario);
		var agora = Instant.now();
		if (repositorio.existePorUsuario(usuario)) {
			var existente = repositorio.buscarPorUsuario(usuario);
			validarAutorizacao(existente.getIdentificador(), ColecaoPessoalAutorizacoes::getAlterar);
			var novoItem = new ItemColecaoPessoal(carta, idioma, condicao, quantidade, observacoes, agora, agora);
			var atualizada = existente.adicionarCarta(novoItem);
			repositorio.alterar(atualizada);
			observer.aoAlterarAcervo(usuario, carta);
			return atualizada;
		}

		validarAutorizacao(Optional.empty(), ColecaoPessoalAutorizacoes::getIncluir);
		var novoItem = new ItemColecaoPessoal(carta, idioma, condicao, quantidade, observacoes, agora, agora);
		var novaColecao = ColecaoPessoal.nova(usuario, agora).adicionarCarta(novoItem);
		var salva = repositorio.incluir(novaColecao);
		observer.aoAlterarAcervo(usuario, carta);
		return salva;
	}

	public ColecaoPessoal alterarItem(UsuarioIdentificador usuario, CartaIdentificador carta, IdiomaCarta idioma,
			CondicaoCarta condicao, int quantidade, Optional<String> observacoes) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(carta, "A carta é obrigatória");
		Objects.requireNonNull(idioma, "O idioma é obrigatório");
		Objects.requireNonNull(condicao, "A condição de conservação é obrigatória");
		Objects.requireNonNull(observacoes, "As observações não podem ser nulas");

		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), ColecaoPessoalAutorizacoes::getAlterar);
		if (!repositorio.existePorUsuario(usuario)) {
			throw new AgregadoInexistenteExcecao(COLECAO_INEXISTENTE_MODELO.formatted(usuario));
		}
		var existente = repositorio.buscarPorUsuario(usuario);
		validarAutorizacao(existente.getIdentificador(), ColecaoPessoalAutorizacoes::getAlterar);
		var atualizada = existente.alterarItem(carta, idioma, condicao, quantidade, observacoes, Instant.now());
		repositorio.alterar(atualizada);
		observer.aoAlterarAcervo(usuario, carta);
		return atualizada;
	}

	public ColecaoPessoal removerItem(UsuarioIdentificador usuario, CartaIdentificador carta, IdiomaCarta idioma,
			CondicaoCarta condicao) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(carta, "A carta é obrigatória");
		Objects.requireNonNull(idioma, "O idioma é obrigatório");
		Objects.requireNonNull(condicao, "A condição de conservação é obrigatória");

		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), ColecaoPessoalAutorizacoes::getExcluir);
		if (!repositorio.existePorUsuario(usuario)) {
			throw new AgregadoInexistenteExcecao(COLECAO_INEXISTENTE_MODELO.formatted(usuario));
		}
		var existente = repositorio.buscarPorUsuario(usuario);
		validarAutorizacao(existente.getIdentificador(), ColecaoPessoalAutorizacoes::getExcluir);
		var atualizada = existente.removerCarta(carta, idioma, condicao, Instant.now());
		repositorio.alterar(atualizada);
		observer.aoAlterarAcervo(usuario, carta);
		return atualizada;
	}

	public ColecaoPessoal alterarVisibilidadeResumo(UsuarioIdentificador usuario, boolean resumoPublico) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");

		exigirProprietario(usuario);
		var agora = Instant.now();
		if (repositorio.existePorUsuario(usuario)) {
			var existente = repositorio.buscarPorUsuario(usuario);
			validarAutorizacao(existente.getIdentificador(), ColecaoPessoalAutorizacoes::getAlterarVisibilidade);
			var atualizada = existente.alterarVisibilidade(resumoPublico, agora);
			repositorio.alterar(atualizada);
			return atualizada;
		}

		validarAutorizacao(Optional.empty(), ColecaoPessoalAutorizacoes::getAlterarVisibilidade);
		var nova = ColecaoPessoal.nova(usuario, agora).alterarVisibilidade(resumoPublico, agora);
		return repositorio.incluir(nova);
	}

	public ColecaoPessoal consultarColecao(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), ColecaoPessoalAutorizacoes::getBuscar);
		return consultarColecaoOuNova(usuario);
	}

	public ProgressoColecao calcularProgresso(UsuarioIdentificador usuario, ColecaoIdentificador colecao) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(colecao, "A coleção é obrigatória");
		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), ColecaoPessoalAutorizacoes::getBuscar);

		var acervo = consultarColecaoOuNova(usuario);
		var catalogo = catalogoCartaConsulta.listarCatalogoCartas();
		var colecoesCatalogadas = catalogoCartaConsulta.listarColecoesCatalogadas();
		return calcularProgressoInterno(acervo, colecao, catalogo, colecoesCatalogadas);
	}

	public List<ProgressoColecao> listarProgressos(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), ColecaoPessoalAutorizacoes::getBuscar);

		var acervo = consultarColecaoOuNova(usuario);
		return listarProgressosInterno(acervo);
	}

	public Valuation calcularValuation(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), ColecaoPessoalAutorizacoes::getBuscar);

		var acervo = consultarColecaoOuNova(usuario);
		return calcularValuationItens(acervo.getItens());
	}

	public Valuation calcularValuationPorColecao(UsuarioIdentificador usuario, ColecaoIdentificador colecao) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(colecao, "A coleção é obrigatória");
		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), ColecaoPessoalAutorizacoes::getBuscar);

		var acervo = consultarColecaoOuNova(usuario);
		Set<CartaIdentificador> cartasDaColecao = catalogoCartaConsulta.listarCatalogoCartas().stream()
				.filter(carta -> carta.getColecao().equalsIgnoreCase(colecao.toString()))
				.map(CartaColecaoResumo::getCarta)
				.collect(Collectors.toSet());
		var itensDaColecao = acervo.getItens().stream()
				.filter(item -> cartasDaColecao.contains(item.getCarta()))
				.toList();
		return calcularValuationItens(itensDaColecao);
	}

	public ResumoPublicoColecao consultarResumoPublico(UsuarioIdentificador solicitante, UsuarioIdentificador alvo) {
		Objects.requireNonNull(solicitante, "O solicitante é obrigatório");
		Objects.requireNonNull(alvo, "O usuário alvo é obrigatório");

		if (!getSegurancaServico().getUsuario().equals(solicitante.toString())) {
			throw new NaoAutorizadoExcecao(USUARIO_PROPRIO_OBRIGATORIO);
		}
		validarAutorizacao(Optional.empty(), ColecaoPessoalAutorizacoes::getBuscar);

		if (!repositorio.existePorUsuario(alvo)) {
			return ResumoPublicoColecao.oculto();
		}
		var colecao = repositorio.buscarPorUsuario(alvo);
		if (!colecao.isResumoPublico()) {
			return ResumoPublicoColecao.oculto();
		}

		var progressos = listarProgressosInterno(colecao);
		var valuation = calcularValuationItens(colecao.getItens()).semDetalhesItens();
		return new ResumoPublicoColecao(true, true, progressos, valuation);
	}

	public int contarExemplaresUsuario(UsuarioIdentificador usuario, CartaIdentificador carta) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(carta, "A carta é obrigatória");
		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), ColecaoPessoalAutorizacoes::getBuscar);
		return consultarColecaoOuNova(usuario).contarExemplares(carta);
	}

	public AvisoPosseColecao consultarAvisoPosseWishlist(UsuarioIdentificador usuario, CartaIdentificador carta) {
		Objects.requireNonNull(usuario, "O usuário é obrigatório");
		Objects.requireNonNull(carta, "A carta é obrigatória");
		exigirProprietario(usuario);
		validarAutorizacao(Optional.empty(), ColecaoPessoalAutorizacoes::getBuscar);

		int quantidade = consultarColecaoOuNova(usuario).contarExemplares(carta);
		boolean possui = quantidade > 0;
		Optional<String> mensagem = possui
				? Optional.of("Você já possui %d %s desta carta na sua coleção pessoal".formatted(quantidade,
						quantidade == 1 ? "exemplar" : "exemplares"))
				: Optional.empty();
		return new AvisoPosseColecao(carta, quantidade, possui, mensagem);
	}

	private ColecaoPessoal consultarColecaoOuNova(UsuarioIdentificador usuario) {
		if (!repositorio.existePorUsuario(usuario)) {
			return ColecaoPessoal.nova(usuario, Instant.now());
		}
		return repositorio.buscarPorUsuario(usuario);
	}

	private List<ProgressoColecao> listarProgressosInterno(ColecaoPessoal acervo) {
		var catalogo = catalogoCartaConsulta.listarCatalogoCartas();
		var colecoesCatalogadas = catalogoCartaConsulta.listarColecoesCatalogadas();
		var progressos = new ArrayList<ProgressoColecao>();
		for (var colecaoResumo : colecoesCatalogadas) {
			progressos.add(calcularProgressoInterno(acervo, colecaoResumo.getColecao(), catalogo,
					colecoesCatalogadas));
		}
		return List.copyOf(progressos);
	}

	private ProgressoColecao calcularProgressoInterno(ColecaoPessoal acervo, ColecaoIdentificador colecao,
			List<CartaColecaoResumo> catalogo, List<ColecaoCatalogoResumo> colecoesCatalogadas) {
		var resumoOpt = colecoesCatalogadas.stream()
				.filter(c -> c.getColecao().toString().equalsIgnoreCase(colecao.toString()))
				.findFirst();
		var colecaoResolvida = resumoOpt.map(ColecaoCatalogoResumo::getColecao).orElse(colecao);

		var cartasDaColecao = catalogo.stream()
				.filter(carta -> carta.getColecao().equalsIgnoreCase(colecaoResolvida.toString()))
				.map(CartaColecaoResumo::getCarta)
				.toList();
		int distintas = acervo.contarCartasDistintas(cartasDaColecao);

		int totalCatalogado = catalogoCartaConsulta.contarCartasCatalogadasPorColecao(colecaoResolvida);
		if (totalCatalogado == 0 && !colecaoResolvida.equals(colecao)) {
			totalCatalogado = catalogoCartaConsulta.contarCartasCatalogadasPorColecao(colecao);
		}
		if (totalCatalogado == 0 && resumoOpt.isPresent()) {
			totalCatalogado = resumoOpt.get().getTotalCatalogado();
		}
		String nomeColecao = resumoOpt.map(ColecaoCatalogoResumo::getNomeColecao).orElse(colecaoResolvida.toString());
		return ProgressoColecao.calcular(colecaoResolvida, nomeColecao, distintas, totalCatalogado);
	}

	private Valuation calcularValuationItens(List<ItemColecaoPessoal> itens) {
		BigDecimal valorTotal = BigDecimal.ZERO;
		List<ItemColecaoPessoal> itensSemCotacao = new ArrayList<>();
		for (var item : itens) {
			if (cotacaoRepositorio.existePorChave(item.getCarta(), item.getIdioma(), item.getCondicao())) {
				var cotacao = cotacaoRepositorio.buscarPorChave(item.getCarta(), item.getIdioma(),
						item.getCondicao());
				var subtotal = cotacao.getValorReferencia().multiply(BigDecimal.valueOf(item.getQuantidade()));
				valorTotal = valorTotal.add(subtotal);
			} else {
				itensSemCotacao.add(item);
			}
		}
		boolean parcial = !itensSemCotacao.isEmpty();
		return new Valuation(valorTotal.setScale(2, RoundingMode.HALF_UP), parcial, itensSemCotacao);
	}

	private void exigirProprietario(UsuarioIdentificador usuario) {
		if (!getSegurancaServico().getUsuario().equals(usuario.toString())) {
			throw new NaoAutorizadoExcecao(USUARIO_PROPRIO_OBRIGATORIO);
		}
	}
}

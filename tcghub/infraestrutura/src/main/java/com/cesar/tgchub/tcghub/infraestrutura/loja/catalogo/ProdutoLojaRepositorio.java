package com.cesar.tgchub.tcghub.infraestrutura.loja.catalogo;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.jspecify.annotations.Nullable;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.CatalogoLojaServico;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.FiltroCatalogoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoLoja;
import com.cesar.tgchub.tcghub.dominio.loja.catalogo.spi.IProdutoLojaRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class ProdutoLojaRepositorio
		extends AgregadoRepositorioAbstrato<ProdutoIdentificador, ProdutoLoja, Long, ProdutoLojaJpa>
		implements IProdutoLojaRepositorio {
	private final IProdutoLojaRepositorioJpa repositorioJpa;
	private final @Nullable TransactionTemplate transactionTemplate;

	public ProdutoLojaRepositorio(IProdutoLojaRepositorioJpa repositorioJpa) {
		super(repositorioJpa, CatalogoLojaServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transactionTemplate = null;
	}

	public ProdutoLojaRepositorio(IProdutoLojaRepositorioJpa repositorioJpa,
			PlatformTransactionManager transactionManager) {
		super(repositorioJpa, CatalogoLojaServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transactionTemplate = new TransactionTemplate(Objects.requireNonNull(transactionManager));
	}

	@Override
	public ProdutoLoja incluir(ProdutoLoja agregado) {
		Objects.requireNonNull(agregado);
		if (transactionTemplate != null) {
			return Objects.requireNonNull(transactionTemplate.execute(status -> incluirInterno(agregado)));
		}
		return incluirInterno(agregado);
	}

	private ProdutoLoja incluirInterno(ProdutoLoja agregado) {
		if (agregado.getIdentificador().isPresent()) {
			var salvo = repositorioJpa.saveAndFlush(paraJpa(agregado));
			return paraAgregado(salvo);
		}
		var codigoTemporario = "TMP-" + UUID.randomUUID();
		var inicial = new ProdutoLojaJpa(null, codigoTemporario,
				agregado.getCarta().map(Object::toString).orElse(null),
				agregado.getColecao().map(Object::toString).orElse(null), agregado.getNome(), agregado.getTipoProduto(),
				agregado.getCondicao().orElse(null), agregado.getCor().orElse(null),
				agregado.getRaridade().orElse(null), agregado.getTipoCarta().orElse(null), agregado.getPrecoAtual(),
				agregado.getPesoGramas(), agregado.isAtivo());
		var salvo = repositorioJpa.saveAndFlush(inicial);
		long base = 1000L + Objects.requireNonNull(salvo.getIdentificador());
		var codigo = "PRD-" + base;
		while (repositorioJpa.existsByCodigo(codigo)) {
			base++;
			codigo = "PRD-" + base;
		}
		salvo.atualizarCodigo(codigo);
		return paraAgregado(repositorioJpa.saveAndFlush(salvo));
	}

	@Override
	protected ProdutoLojaJpa paraJpa(ProdutoLoja agregado) {
		Objects.requireNonNull(agregado);

		var codigo = agregado.getIdentificador().map(Object::toString).orElse(null);
		if (codigo != null && repositorioJpa.existsByCodigo(codigo)) {
			var existente = repositorioJpa.findByCodigo(codigo).orElseThrow(
					() -> new AgregadoInexistenteExcecao(
							CatalogoLojaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(codigo)));
			existente.atualizar(agregado.getCarta().map(Object::toString).orElse(null),
					agregado.getColecao().map(Object::toString).orElse(null), agregado.getNome(),
					agregado.getTipoProduto(), agregado.getCondicao().orElse(null), agregado.getCor().orElse(null),
					agregado.getRaridade().orElse(null), agregado.getTipoCarta().orElse(null),
					agregado.getPrecoAtual(), agregado.getPesoGramas(), agregado.isAtivo());
			return existente;
		}

		var codigoFinal = Objects.requireNonNullElseGet(codigo, () -> "TMP-" + UUID.randomUUID());
		return new ProdutoLojaJpa(null, codigoFinal, agregado.getCarta().map(Object::toString).orElse(null),
				agregado.getColecao().map(Object::toString).orElse(null), agregado.getNome(), agregado.getTipoProduto(),
				agregado.getCondicao().orElse(null), agregado.getCor().orElse(null),
				agregado.getRaridade().orElse(null), agregado.getTipoCarta().orElse(null), agregado.getPrecoAtual(),
				agregado.getPesoGramas(), agregado.isAtivo());
	}

	@Override
	protected ProdutoLoja paraAgregado(ProdutoLojaJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var identificador = new ProdutoIdentificador(agregadoJpa.getCodigo());
		var carta = Optional.ofNullable(agregadoJpa.getCarta()).map(CartaIdentificador::new);
		var colecao = Optional.ofNullable(agregadoJpa.getColecao()).map(ColecaoIdentificador::new);
		return new ProdutoLoja(Optional.of(identificador), carta, colecao, agregadoJpa.getNome(),
				agregadoJpa.getTipoProduto(), Optional.ofNullable(agregadoJpa.getCondicao()),
				Optional.ofNullable(agregadoJpa.getCor()), Optional.ofNullable(agregadoJpa.getRaridade()),
				Optional.ofNullable(agregadoJpa.getTipoCarta()), agregadoJpa.getPrecoAtual(),
				agregadoJpa.getPesoGramas(), agregadoJpa.isAtivo());
	}

	@Override
	protected Long paraIdentificadorJpa(ProdutoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return repositorioJpa.findByCodigo(identificador.toString())
				.map(ProdutoLojaJpa::getIdentificador)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						CatalogoLojaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	@Override
	public boolean existePorIdentificador(ProdutoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return repositorioJpa.existsByCodigo(identificador.toString());
	}

	@Override
	public ProdutoLoja buscarPorIdentificador(ProdutoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return repositorioJpa.findByCodigo(identificador.toString()).map(this::paraAgregado)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						CatalogoLojaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	@Override
	public List<ProdutoLoja> listarAtivosPorFiltro(FiltroCatalogoLoja filtro) {
		Objects.requireNonNull(filtro);
		return repositorioJpa.findByAtivoTrueOrderByCodigoAsc().stream()
				.map(this::paraAgregado)
				.filter(produto -> produto.correspondeFiltro(filtro))
				.toList();
	}

	@Override
	public List<ProdutoLoja> listarPorCarta(CartaIdentificador carta) {
		Objects.requireNonNull(carta);
		return repositorioJpa.findByCartaAndAtivoTrueOrderByCodigoAsc(carta.toString()).stream()
				.map(this::paraAgregado)
				.toList();
	}

	@Override
	public List<ProdutoLoja> listarTodosAtivos() {
		return repositorioJpa.findByAtivoTrueOrderByCodigoAsc().stream()
				.map(this::paraAgregado)
				.toList();
	}
}

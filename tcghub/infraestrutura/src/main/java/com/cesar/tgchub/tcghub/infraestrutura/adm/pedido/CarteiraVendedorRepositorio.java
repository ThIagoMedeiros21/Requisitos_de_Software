package com.cesar.tgchub.tcghub.infraestrutura.adm.pedido;

import java.util.Objects;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cesar.tgchub.tcghub.dominio.adm.carteira.CarteiraVendedor;
import com.cesar.tgchub.tcghub.dominio.adm.carteira.CodigoCarteira;
import com.cesar.tgchub.tcghub.dominio.adm.carteira.spi.ICarteiraVendedorRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

/** Persistência da carteira do vendedor; os lançamentos são só de acréscimo. */
public class CarteiraVendedorRepositorio
		extends AgregadoRepositorioAbstrato<CodigoCarteira, CarteiraVendedor, Long, CarteiraVendedorJpa>
		implements ICarteiraVendedorRepositorio {
	private static final String INEXISTENTE_MODELO = "Não existe carteira com o código %s";

	private final ICarteiraVendedorRepositorioJpa repositorioJpa;
	private final TransactionTemplate transacao;

	public CarteiraVendedorRepositorio(ICarteiraVendedorRepositorioJpa repositorioJpa,
			PlatformTransactionManager transactionManager) {
		super(repositorioJpa, INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transacao = new TransactionTemplate(Objects.requireNonNull(transactionManager));
	}

	@Override
	public CarteiraVendedor incluir(CarteiraVendedor carteira) {
		Objects.requireNonNull(carteira);
		return Objects.requireNonNull(transacao.execute(status -> super.incluir(carteira)));
	}

	@Override
	public void alterar(CarteiraVendedor carteira) {
		Objects.requireNonNull(carteira);
		transacao.executeWithoutResult(status -> {
			var entidade = repositorioJpa.findByCodigo(carteira.getCodigo().toString())
					.orElseThrow(() -> inexistente(carteira.getCodigo()));
			entidade.atualizar(carteira);
			repositorioJpa.save(entidade);
		});
	}

	@Override
	public boolean existePorIdentificador(CodigoCarteira codigo) {
		return repositorioJpa.existsByCodigo(Objects.requireNonNull(codigo).toString());
	}

	@Override
	protected CarteiraVendedorJpa paraJpa(CarteiraVendedor carteira) {
		return new CarteiraVendedorJpa(Objects.requireNonNull(carteira));
	}

	@Override
	protected CarteiraVendedor paraAgregado(CarteiraVendedorJpa entidade) {
		Objects.requireNonNull(entidade);
		return new CarteiraVendedor(new CodigoCarteira(entidade.getCodigo()), entidade.getSaldo(),
				entidade.getLancamentos().stream().map(LancamentoCarteiraJpa::paraValor).toList());
	}

	@Override
	protected Long paraIdentificadorJpa(CodigoCarteira codigo) {
		Objects.requireNonNull(codigo);
		return repositorioJpa.findByCodigo(codigo.toString()).map(CarteiraVendedorJpa::getIdentificador)
				.map(Objects::requireNonNull).orElseThrow(() -> inexistente(codigo));
	}

	private static AgregadoInexistenteExcecao inexistente(CodigoCarteira codigo) {
		return new AgregadoInexistenteExcecao(INEXISTENTE_MODELO.formatted(codigo));
	}
}

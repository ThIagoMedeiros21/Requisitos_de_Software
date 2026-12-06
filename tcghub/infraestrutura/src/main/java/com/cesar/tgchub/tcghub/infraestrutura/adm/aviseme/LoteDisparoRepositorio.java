package com.cesar.tgchub.tcghub.infraestrutura.adm.aviseme;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cesar.tgchub.tcghub.dominio.adm.aviseme.LoteDisparo;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.LoteDisparoId;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi.ILoteDisparoRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;

/** Lotes de disparo: só inclui e consulta, sem alteração nem exclusão. */
public class LoteDisparoRepositorio implements ILoteDisparoRepositorio {
	private final ILoteDisparoRepositorioJpa repositorioJpa;
	private final TransactionTemplate transacao;

	public LoteDisparoRepositorio(ILoteDisparoRepositorioJpa repositorioJpa,
			PlatformTransactionManager transactionManager) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transacao = new TransactionTemplate(Objects.requireNonNull(transactionManager));
	}

	@Override
	public LoteDisparo incluir(LoteDisparo lote) {
		Objects.requireNonNull(lote);
		return Objects.requireNonNull(
				transacao.execute(status -> repositorioJpa.saveAndFlush(new LoteDisparoJpa(lote)).paraDominio()));
	}

	@Override
	public Optional<LoteDisparo> buscar(LoteDisparoId identificador) {
		return repositorioJpa.findById(identificador.valor()).map(LoteDisparoJpa::paraDominio);
	}

	@Override
	public List<LoteDisparo> listar(Optional<Sku> produto) {
		var entidades = produto.map(sku -> repositorioJpa
				.findByProdutoSkuOrderByDisparadoEmDescIdentificadorDesc(sku.toString()))
				.orElseGet(repositorioJpa::findAllByOrderByDisparadoEmDescIdentificadorDesc);
		return entidades.stream().map(LoteDisparoJpa::paraDominio).toList();
	}
}

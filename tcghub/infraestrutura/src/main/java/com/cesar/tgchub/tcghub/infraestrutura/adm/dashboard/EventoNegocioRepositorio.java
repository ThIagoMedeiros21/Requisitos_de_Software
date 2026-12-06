package com.cesar.tgchub.tcghub.infraestrutura.adm.dashboard;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.EventoNegocio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.ProdutoAnalitico;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.TipoEventoNegocio;
import com.cesar.tgchub.tcghub.dominio.adm.dashboard.spi.IEventoNegocioRepositorio;
import com.cesar.tgchub.tcghub.dominio.adm.produto.CategoriaProduto;

/**
 * Projeção analítica em EVN_EVENTO_NEGOCIO. A inclusão ignora as origens já
 * gravadas; se outra sincronização gravar a mesma origem ao mesmo tempo, o
 * índice único rejeita o lote, que é refeito um evento por vez.
 */
public class EventoNegocioRepositorio implements IEventoNegocioRepositorio {
	private final IEventoNegocioRepositorioJpa repositorioJpa;
	private final TransactionTemplate transacao;

	public EventoNegocioRepositorio(IEventoNegocioRepositorioJpa repositorioJpa,
			PlatformTransactionManager transactionManager) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transacao = new TransactionTemplate(Objects.requireNonNull(transactionManager));
	}

	@Override
	public int incluirNovos(List<EventoNegocio> eventos) {
		Objects.requireNonNull(eventos);
		if (eventos.isEmpty()) {
			return 0;
		}
		var existentes = new HashSet<>(
				repositorioJpa.origensExistentes(eventos.stream().map(EventoNegocio::origem).toList()));
		var novos = eventos.stream().filter(e -> existentes.add(e.origem())).map(EventoNegocioJpa::new).toList();
		if (novos.isEmpty()) {
			return 0;
		}
		try {
			transacao.executeWithoutResult(status -> repositorioJpa.saveAllAndFlush(novos));
			return novos.size();
		} catch (DataIntegrityViolationException concorrencia) {
			var gravados = 0;
			for (var evento : eventos) {
				try {
					transacao.executeWithoutResult(
							status -> repositorioJpa.saveAndFlush(new EventoNegocioJpa(evento)));
					gravados++;
				} catch (DataIntegrityViolationException jaGravado) {
					// Outra sincronização gravou esta origem: nada a fazer.
				}
			}
			return gravados;
		}
	}

	@Override
	public List<EventoNegocio> listarEntre(LocalDate inicio, LocalDate fim) {
		return repositorioJpa.listarEntre(inicio, fim).stream().map(EventoNegocioJpa::paraDominio).toList();
	}

	@Override
	public List<EventoNegocio> listarAlteracoesDePreco(String sku) {
		return repositorioJpa.listarPorTipoESku(TipoEventoNegocio.PRECO_ALTERADO, sku).stream()
				.map(EventoNegocioJpa::paraDominio).toList();
	}

	/** Um produto por SKU, com o nome, a coleção e a categoria do evento mais recente. */
	@Override
	public List<ProdutoAnalitico> listarProdutos() {
		var porSku = new LinkedHashMap<String, ProdutoAnalitico>();
		for (var linha : repositorioJpa.produtosMaisRecentesPrimeiro()) {
			var sku = (String) linha[0];
			porSku.computeIfAbsent(sku, s -> new ProdutoAnalitico(s, linha[1] == null ? s : (String) linha[1],
					Optional.ofNullable((String) linha[2]), Optional.ofNullable((CategoriaProduto) linha[3])));
		}
		return List.copyOf(porSku.values());
	}
}

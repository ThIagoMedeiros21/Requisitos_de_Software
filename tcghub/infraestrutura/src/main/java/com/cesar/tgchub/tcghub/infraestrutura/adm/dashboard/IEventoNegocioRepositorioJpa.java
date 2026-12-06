package com.cesar.tgchub.tcghub.infraestrutura.adm.dashboard;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.TipoEventoNegocio;

public interface IEventoNegocioRepositorioJpa extends JpaRepository<EventoNegocioJpa, Long> {
	@Query("select e.origem from EventoNegocioJpa e where e.origem in :origens")
	List<String> origensExistentes(Collection<String> origens);

	@Query("select e from EventoNegocioJpa e where e.data between :inicio and :fim order by e.data, e.identificador")
	List<EventoNegocioJpa> listarEntre(LocalDate inicio, LocalDate fim);

	@Query("select e from EventoNegocioJpa e where e.tipo = :tipo and e.sku = :sku order by e.data, e.identificador")
	List<EventoNegocioJpa> listarPorTipoESku(TipoEventoNegocio tipo, String sku);

	@Query("select e.sku, e.produtoNome, e.colecao, e.categoria from EventoNegocioJpa e where e.sku is not null "
			+ "order by e.identificador desc")
	List<Object[]> produtosMaisRecentesPrimeiro();
}

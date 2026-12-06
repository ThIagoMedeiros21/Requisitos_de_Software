package com.cesar.tgchub.tcghub.infraestrutura.adm.aviseme;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.cesar.tgchub.tcghub.dominio.adm.aviseme.SituacaoLeitura;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.StatusReserva;

public interface INotificacaoRepositorioJpa extends JpaRepository<NotificacaoJpa, Long> {
	long countByClienteAndLeitura(String cliente, SituacaoLeitura leitura);

	List<NotificacaoJpa> findByClienteAndLeituraNotOrderByCriadaEmDescIdentificadorDesc(String cliente,
			SituacaoLeitura leitura);

	List<NotificacaoJpa> findByProdutoSkuAndReservaStatus(String sku, StatusReserva status);

	long countByProdutoSkuAndReservaStatusAndReservaExpiraEmAfter(String sku, StatusReserva status, Instant agora);

	List<NotificacaoJpa> findByReservaStatusAndReservaExpiraEmLessThanEqual(StatusReserva status, Instant agora);

	@Query("""
			select n from NotificacaoJpa n
			 where n.cliente = :cliente and n.produtoSku = :sku and n.convertidaEm is null
			   and n.criadaEm >= :desde and n.criadaEm <= :ate
			""")
	List<NotificacaoJpa> conversiveis(String cliente, String sku, Instant desde, Instant ate);

	List<NotificacaoJpa> findByLoteIdentificadorOrderByIdentificador(long lote);

	long countByCriadaEmBetween(Instant desde, Instant ate);

	long countByConvertidaEmIsNotNullAndCriadaEmBetween(Instant desde, Instant ate);
}

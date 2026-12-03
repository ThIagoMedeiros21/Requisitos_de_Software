package com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IEventoPerfilRecomendacaoRepositorioJpa extends JpaRepository<EventoPerfilRecomendacaoJpa, Long> {
	boolean existsByEventoId(String eventoId);
}

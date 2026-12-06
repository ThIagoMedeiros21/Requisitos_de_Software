package com.cesar.tgchub.tcghub.infraestrutura.adm.dashboard;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cesar.tgchub.tcghub.dominio.adm.dashboard.FonteSincronizacao;

public interface IMarcaSincronizacaoRepositorioJpa extends JpaRepository<MarcaSincronizacaoJpa, FonteSincronizacao> {
}

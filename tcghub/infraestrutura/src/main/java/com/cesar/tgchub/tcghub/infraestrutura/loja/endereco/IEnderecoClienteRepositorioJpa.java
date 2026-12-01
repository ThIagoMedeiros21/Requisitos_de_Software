package com.cesar.tgchub.tcghub.infraestrutura.loja.endereco;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IEnderecoClienteRepositorioJpa extends JpaRepository<EnderecoClienteJpa, Long> {
	List<EnderecoClienteJpa> findByUsuarioOrderByPrincipalDescAtualizadoEmDesc(String usuario);
}

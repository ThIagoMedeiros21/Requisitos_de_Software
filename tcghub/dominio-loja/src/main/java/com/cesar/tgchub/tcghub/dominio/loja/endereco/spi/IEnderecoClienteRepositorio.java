package com.cesar.tgchub.tcghub.dominio.loja.endereco.spi;

import java.util.List;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoCliente;
import com.cesar.tgchub.tcghub.dominio.loja.endereco.EnderecoClienteIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IEnderecoClienteRepositorio
		extends IAgregadoRepositorio<EnderecoClienteIdentificador, EnderecoCliente> {
	List<EnderecoCliente> listarPorUsuario(UsuarioIdentificador usuario);
}

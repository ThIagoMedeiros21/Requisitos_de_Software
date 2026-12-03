package com.cesar.tgchub.tcghub.dominio.loja.recomendacao.spi;

import java.util.List;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PerfilConsumoCarta;
import com.cesar.tgchub.tcghub.dominio.loja.recomendacao.PerfilConsumoCartaIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IPerfilConsumoCartaRepositorio
		extends IAgregadoRepositorio<PerfilConsumoCartaIdentificador, PerfilConsumoCarta> {
	List<PerfilConsumoCarta> listarPorUsuario(UsuarioIdentificador usuario);

	boolean existePorChave(UsuarioIdentificador usuario, PedidoIdentificador pedido, CartaIdentificador carta);

	PerfilConsumoCarta buscarPorChave(UsuarioIdentificador usuario, PedidoIdentificador pedido,
			CartaIdentificador carta);
}

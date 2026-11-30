package com.cesar.tgchub.tcghub.infraestrutura.comunidade.perfil;

import java.util.List;
import java.util.Objects;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.ItemColecaoPessoal;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICatalogoCartaConsulta;
import com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.IColecaoPessoalRepositorio;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaColecaoResumo;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.CartaIdentificador;
import com.cesar.tgchub.tcghub.dominio.comunidade.perfil.spi.IColecaoCartaConsulta;

public class ColecaoCartaConsultaInfra implements IColecaoCartaConsulta {
	private final IColecaoPessoalRepositorio colecaoPessoalRepositorio;
	private final ICatalogoCartaConsulta catalogoCartaConsulta;

	public ColecaoCartaConsultaInfra(IColecaoPessoalRepositorio colecaoPessoalRepositorio,
			ICatalogoCartaConsulta catalogoCartaConsulta) {
		this.colecaoPessoalRepositorio = Objects.requireNonNull(colecaoPessoalRepositorio,
				"O repositório de coleção pessoal é obrigatório");
		this.catalogoCartaConsulta = Objects.requireNonNull(catalogoCartaConsulta,
				"O catálogo de cartas é obrigatório");
	}

	@Override
	public boolean usuarioPossuiCarta(UsuarioIdentificador usuario, CartaIdentificador carta) {
		Objects.requireNonNull(usuario);
		Objects.requireNonNull(carta);

		return colecaoPessoalRepositorio.existePorUsuario(usuario)
				&& colecaoPessoalRepositorio.buscarPorUsuario(usuario).contarExemplares(carta) > 0;
	}

	@Override
	public List<CartaColecaoResumo> listarCartasDisponiveis(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario);

		if (!colecaoPessoalRepositorio.existePorUsuario(usuario)) {
			return List.of();
		}
		var colecao = colecaoPessoalRepositorio.buscarPorUsuario(usuario);
		if (colecao.getItens().isEmpty()) {
			return List.of();
		}
		return colecao.getItens().stream()
				.map(ItemColecaoPessoal::getCarta)
				.distinct()
				.map(carta -> catalogoCartaConsulta.buscarCartaPorIdentificador(carta)
						.orElseGet(() -> new CartaColecaoResumo(carta, carta.toString(), "OP-01")))
				.toList();
	}
}

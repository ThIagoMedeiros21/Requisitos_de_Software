package com.cesar.tgchub.tcghub.infraestrutura.adm.pedido;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.cesar.tgchub.tcghub.dominio.adm.pedido.ClientePedido;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.NumeroPedido;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.ResumoPedidoLoja;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoLojaConsulta;
import com.cesar.tgchub.tcghub.dominio.loja.compra.Pedido;
import com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador;
import com.cesar.tgchub.tcghub.dominio.loja.compra.spi.IPedidoRepositorio;

import jakarta.persistence.EntityManager;

/**
 * Lê da loja (Ricardo) os dados do pedido que o subdomínio adm não copia
 * (decisão D2): itens, valores e endereço pelo repositório do pedido da loja, e
 * o cliente pela conta (e-mail) e pelo perfil comunitário (apelido, do Lucas),
 * sempre em modo leitura.
 */
public class PedidoLojaConsultaInfra implements IPedidoLojaConsulta {
	private final IPedidoRepositorio pedidoRepositorio;
	private final EntityManager entityManager;

	public PedidoLojaConsultaInfra(IPedidoRepositorio pedidoRepositorio, EntityManager entityManager) {
		this.pedidoRepositorio = Objects.requireNonNull(pedidoRepositorio);
		this.entityManager = Objects.requireNonNull(entityManager);
	}

	@Override
	public Optional<ResumoPedidoLoja> consultar(NumeroPedido numero) {
		Objects.requireNonNull(numero);
		var identificador = new PedidoIdentificador(numero.toString());
		if (!pedidoRepositorio.existePorIdentificador(identificador)) {
			return Optional.empty();
		}
		var pedido = pedidoRepositorio.buscarPorIdentificador(identificador);
		var cliente = clientesPorUsuario(Set.of(pedido.getComprador().toString()))
				.get(pedido.getComprador().toString());
		return Optional.of(resumir(numero, pedido, Objects.requireNonNull(cliente)));
	}

	private static ResumoPedidoLoja resumir(NumeroPedido numero, Pedido pedido, ClientePedido cliente) {
		var itens = pedido.getItens().stream().map(item -> new ResumoPedidoLoja.Item(item.getProduto().toString(),
				item.getNomeProduto(), item.getQuantidade(), item.getPrecoUnitario())).toList();
		var endereco = pedido.getEnderecoEntrega();
		return new ResumoPedidoLoja(numero, cliente, itens, pedido.getSubtotalProdutos(), pedido.getValorFrete(),
				pedido.getValorDesconto(), pedido.getValorTotal(),
				new ResumoPedidoLoja.Endereco(endereco.getLogradouro(), endereco.getNumero(),
						endereco.getComplemento(), endereco.getBairro(), endereco.getCidade(), endereco.getUf(),
						endereco.getCep()));
	}

	@Override
	public Map<NumeroPedido, ClientePedido> clientes(Collection<NumeroPedido> numeros) {
		Objects.requireNonNull(numeros);
		if (numeros.isEmpty()) {
			return Map.of();
		}
		var codigos = numeros.stream().map(NumeroPedido::toString).toList();
		var compradores = entityManager
				.createQuery("select p.codigo, p.comprador from PedidoJpa p where p.codigo in :codigos", Object[].class)
				.setParameter("codigos", codigos).getResultList().stream()
				.collect(Collectors.toMap(linha -> (String) linha[0], linha -> (String) linha[1]));
		var clientes = clientesPorUsuario(new HashSet<>(compradores.values()));
		var resultado = new HashMap<NumeroPedido, ClientePedido>();
		compradores.forEach((codigo, comprador) -> resultado.put(new NumeroPedido(codigo),
				clientes.getOrDefault(comprador, new ClientePedido(comprador, comprador))));
		return resultado;
	}

	@Override
	public Set<NumeroPedido> buscarPorCliente(String termo) {
		var padrao = "%" + Objects.requireNonNull(termo).trim().toLowerCase(Locale.ROOT) + "%";
		var usuarios = new HashSet<String>(entityManager.createQuery("""
				select c.usuario from UsuarioContaJpa c
				 where lower(c.usuario) like :padrao or lower(c.email) like :padrao
				""", String.class).setParameter("padrao", padrao).getResultList());
		usuarios.addAll(entityManager
				.createQuery("select p.usuario from PerfilComunitarioJpa p where lower(p.apelido) like :padrao",
						String.class)
				.setParameter("padrao", padrao).getResultList());
		if (usuarios.isEmpty()) {
			return Set.of();
		}
		return entityManager
				.createQuery("select p.codigo from PedidoJpa p where p.comprador in :usuarios", String.class)
				.setParameter("usuarios", usuarios).getResultList().stream().filter(NumeroPedido::ehNumero)
				.map(NumeroPedido::new).collect(Collectors.toSet());
	}

	@Override
	public List<NumeroPedido> listarNumeros() {
		return entityManager.createQuery("select p.codigo from PedidoJpa p order by p.codigo", String.class)
				.getResultList().stream().filter(NumeroPedido::ehNumero).map(NumeroPedido::new).toList();
	}

	/** Nome exibido: o apelido do perfil comunitário, ou o usuário quando não há perfil. */
	private Map<String, ClientePedido> clientesPorUsuario(Set<String> usuarios) {
		if (usuarios.isEmpty()) {
			return Map.of();
		}
		var emails = linhas("select c.usuario, c.email from UsuarioContaJpa c where c.usuario in :usuarios",
				usuarios);
		var apelidos = linhas("select p.usuario, p.apelido from PerfilComunitarioJpa p where p.usuario in :usuarios",
				usuarios);
		var resultado = new HashMap<String, ClientePedido>();
		for (var usuario : usuarios) {
			resultado.put(usuario, new ClientePedido(apelidos.getOrDefault(usuario, usuario),
					emails.getOrDefault(usuario, usuario)));
		}
		return resultado;
	}

	private Map<String, String> linhas(String consulta, Set<String> usuarios) {
		List<Object[]> resultado = entityManager.createQuery(consulta, Object[].class)
				.setParameter("usuarios", usuarios).getResultList();
		return resultado.stream().collect(Collectors.toMap(l -> (String) l[0], l -> (String) l[1], (a, b) -> a));
	}
}

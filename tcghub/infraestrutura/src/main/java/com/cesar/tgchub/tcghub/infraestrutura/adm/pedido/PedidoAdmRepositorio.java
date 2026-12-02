package com.cesar.tgchub.tcghub.infraestrutura.adm.pedido;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.ComprovanteEntrega;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.Custodia;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.Despacho;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.Encerramento;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.NumeroPedido;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.PedidoAdm;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.PedidoAdmServico;
import com.cesar.tgchub.tcghub.dominio.adm.pedido.spi.IPedidoAdmRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

/**
 * Persistência do agregado {@link PedidoAdm}. A chave do domínio é o número do
 * pedido; o identificador JPA é interno. O rastreio é só de acréscimo.
 */
public class PedidoAdmRepositorio extends AgregadoRepositorioAbstrato<NumeroPedido, PedidoAdm, Long, PedidoAdmJpa>
		implements IPedidoAdmRepositorio {
	private final IPedidoAdmRepositorioJpa repositorioJpa;
	private final TransactionTemplate transacao;

	public PedidoAdmRepositorio(IPedidoAdmRepositorioJpa repositorioJpa,
			PlatformTransactionManager transactionManager) {
		super(repositorioJpa, PedidoAdmServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.transacao = new TransactionTemplate(Objects.requireNonNull(transactionManager));
	}

	@Override
	public PedidoAdm incluir(PedidoAdm pedido) {
		Objects.requireNonNull(pedido);
		return Objects.requireNonNull(transacao.execute(status -> super.incluir(pedido)));
	}

	@Override
	public void alterar(PedidoAdm pedido) {
		Objects.requireNonNull(pedido);
		transacao.executeWithoutResult(status -> {
			var entidade = repositorioJpa.findByNumero(pedido.getNumero().toString())
					.orElseThrow(() -> inexistente(pedido.getNumero()));
			entidade.atualizar(pedido);
			repositorioJpa.save(entidade);
		});
	}

	@Override
	public boolean existePorIdentificador(NumeroPedido numero) {
		return repositorioJpa.existsByNumero(Objects.requireNonNull(numero).toString());
	}

	@Override
	public List<PedidoAdm> listarCriadosEntre(Optional<Instant> inicio, Optional<Instant> fimExclusivo) {
		Objects.requireNonNull(inicio);
		Objects.requireNonNull(fimExclusivo);
		return repositorioJpa.findAll(Sort.by(Sort.Direction.DESC, "criadoEm")).stream()
				.filter(p -> inicio.map(i -> !p.getCriadoEm().isBefore(i)).orElse(true))
				.filter(p -> fimExclusivo.map(f -> p.getCriadoEm().isBefore(f)).orElse(true))
				.map(this::paraAgregado).toList();
	}

	@Override
	protected PedidoAdmJpa paraJpa(PedidoAdm pedido) {
		return new PedidoAdmJpa(Objects.requireNonNull(pedido));
	}

	@Override
	protected PedidoAdm paraAgregado(PedidoAdmJpa e) {
		Objects.requireNonNull(e);
		Optional<Custodia> custodia = Optional.ofNullable(e.getCustodiaStatus())
				.map(s -> new Custodia(s, Objects.requireNonNull(e.getCustodiaValor())));
		Optional<Despacho> despacho = Optional.ofNullable(e.getTransportadora())
				.map(t -> new Despacho(t, Objects.requireNonNull(e.getCodigoRastreio()),
						Objects.requireNonNull(e.getDataEnvio()), Objects.requireNonNull(e.getPrevisaoEntrega())));
		Optional<ComprovanteEntrega> comprovante = Optional.ofNullable(e.getRecebedor())
				.map(r -> new ComprovanteEntrega(r, Objects.requireNonNull(e.getEntregueEm()),
						Objects.requireNonNull(e.getAssinatura())));
		Optional<Encerramento> encerramento = Optional.ofNullable(e.getTipoEncerramento())
				.map(t -> new Encerramento(t, Optional.ofNullable(e.getMotivoEncerramento()),
						Optional.ofNullable(e.getEncerradoPor()).map(UsuarioIdentificador::new),
						Objects.requireNonNull(e.getEncerradoEm())));
		var rastreio = e.getRastreio().stream().map(EventoRastreioJpa::paraValor).toList();
		return new PedidoAdm(new NumeroPedido(e.getNumero()), new UsuarioIdentificador(e.getComprador()),
				e.getMetodoPagamento(), e.getValorTotal(), e.getCriadoEm(), e.getStatus(), e.getStatusPagamento(),
				Optional.ofNullable(e.getPagoEm()), custodia, despacho, rastreio, comprovante, encerramento);
	}

	@Override
	protected Long paraIdentificadorJpa(NumeroPedido numero) {
		Objects.requireNonNull(numero);
		return repositorioJpa.buscarIdentificadorPorNumero(numero.toString()).orElseThrow(() -> inexistente(numero));
	}

	private static AgregadoInexistenteExcecao inexistente(NumeroPedido numero) {
		return new AgregadoInexistenteExcecao(PedidoAdmServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(numero));
	}

}

package com.cesar.tgchub.tcghub.dominio.adm.aviseme.spi;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.cesar.tgchub.tcghub.dominio.UsuarioIdentificador;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.LoteDisparoId;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.Notificacao;
import com.cesar.tgchub.tcghub.dominio.adm.aviseme.NotificacaoId;
import com.cesar.tgchub.tcghub.dominio.adm.produto.Sku;

/** Notificações de reposição, com a reserva, a leitura, os envios por canal e a conversão. */
public interface INotificacaoRepositorio {
	/** Grava a notificação com os envios e a devolve com o identificador gerado. */
	Notificacao incluir(Notificacao notificacao);

	/** Grava a leitura, a reserva e a conversão; os envios não mudam depois da inclusão. */
	void alterar(Notificacao notificacao);

	Optional<Notificacao> buscar(NotificacaoId identificador);

	int contarNaoLidas(UsuarioIdentificador cliente);

	/** RN004: notificações do cliente sem as dispensadas, mais recentes primeiro. */
	List<Notificacao> listarDoCliente(UsuarioIdentificador cliente);

	/** Reservas com status ATIVA do produto (mesmo vencidas, que ainda serão expiradas). */
	List<Notificacao> reservasAtivas(Sku produto);

	/** Reservas ativas e dentro do prazo: as unidades que a vitrine não pode vender. */
	int contarReservasVigentes(Sku produto, Instant agora);

	/** Reservas ativas com o prazo vencido em {@code agora}. */
	List<Notificacao> reservasVencidas(Instant agora);

	/** RN006: notificações do cliente para o produto, ainda não convertidas, criadas no intervalo (inclusive). */
	List<Notificacao> conversiveis(UsuarioIdentificador cliente, Sku produto, Instant desde, Instant ate);

	List<Notificacao> doLote(LoteDisparoId lote);

	/** Notificações enviadas no intervalo; sem limites, todas. */
	long contarEnviadas(Optional<Instant> desde, Optional<Instant> ate);

	/** Notificações convertidas entre as enviadas no intervalo. */
	long contarConvertidas(Optional<Instant> desde, Optional<Instant> ate);
}

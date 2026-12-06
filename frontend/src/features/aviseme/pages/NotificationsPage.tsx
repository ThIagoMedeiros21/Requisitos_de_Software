import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router';
import { Icon } from '../../../components/ui/Icon';
import {
  consultaNotificacoes,
  useDispensar,
  useMarcarComoLida,
  useUsarReserva,
} from '../api/aviseMeQueries';
import { ReservaStatus } from '../components/ReservaStatus';
import { formatarDataHora, type NotificacaoDto } from '../types/aviseMe.types';

function ItemNotificacao({ notificacao: n }: { notificacao: NotificacaoDto }) {
  const marcarComoLida = useMarcarComoLida();
  const dispensar = useDispensar();
  const usarReserva = useUsarReserva();
  const naoLida = n.leitura === 'NAO_LIDA';

  return (
    <li
      className={`rounded-xl border bg-pure-white p-space-md shadow-sm ${
        naoLida ? 'border-ocean-blue/40' : 'border-ice-border'
      }`}
    >
      <div className="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
        <div className="space-y-1.5">
          <p className="flex items-center gap-1.5 font-label-md text-label-md font-semibold text-deep-navy">
            <Icon
              nome={naoLida ? 'mark_email_unread' : 'drafts'}
              className="text-[18px] text-ocean-blue"
            />
            <span>{n.produtoNome}</span>
            <span className="font-label-sm text-[11px] font-normal text-secondary">
              {naoLida ? '· Não lida' : '· Lida'}
            </span>
          </p>
          <p className="font-body-sm text-body-sm text-on-surface-variant">
            O produto voltou ao estoque e uma unidade foi reservada para você por 30 minutos.
          </p>
          <p className="font-body-sm text-[12px] text-secondary">{formatarDataHora(n.criadaEm)}</p>
          <div className="flex flex-wrap items-center gap-2">
            <ReservaStatus status={n.reservaStatus} expiraEm={n.reservaExpiraEm} />
            {n.convertida && (
              <span className="inline-flex items-center gap-1 rounded-full bg-status-positive-bg px-2.5 py-0.5 font-label-sm text-[11px] font-semibold text-status-positive-text">
                <Icon nome="verified" className="text-[14px]" />
                Compra realizada
              </span>
            )}
          </div>
        </div>

        <div className="flex flex-wrap gap-2 sm:justify-end">
          <Link
            to={n.link}
            className="inline-flex items-center gap-1 rounded-lg border border-steel-border px-3 py-1.5 font-label-sm text-label-sm font-semibold text-deep-navy no-underline hover:bg-surface-container-low"
          >
            <Icon nome="open_in_new" className="text-[16px]" />
            Ver produto
          </Link>
          {n.reservaStatus === 'ATIVA' && (
            <button
              type="button"
              disabled={usarReserva.isPending}
              onClick={() => usarReserva.mutate(n.id)}
              className="inline-flex items-center gap-1 rounded-lg bg-ocean-blue px-3 py-1.5 font-label-sm text-label-sm font-semibold text-pure-white hover:bg-deep-navy disabled:opacity-50"
            >
              <Icon nome="shopping_cart_checkout" className="text-[16px]" />
              Usar minha reserva
            </button>
          )}
          {naoLida && (
            <button
              type="button"
              onClick={() => marcarComoLida.mutate(n.id)}
              className="inline-flex items-center gap-1 rounded-lg bg-sky-tint px-3 py-1.5 font-label-sm text-label-sm font-semibold text-ocean-blue hover:bg-sky-tint/70"
            >
              <Icon nome="done" className="text-[16px]" />
              Marcar como lida
            </button>
          )}
          <button
            type="button"
            onClick={() => dispensar.mutate(n.id)}
            className="inline-flex items-center gap-1 rounded-lg px-3 py-1.5 font-label-sm text-label-sm font-semibold text-secondary hover:bg-surface-container-low"
          >
            <Icon nome="close" className="text-[16px]" />
            Dispensar
          </button>
        </div>
      </div>
    </li>
  );
}

/** Tela T-P23: "Minhas notificações" do Avise-me (RN003 e RN004). */
export function NotificationsPage() {
  const { data: notificacoes, isPending, isError } = useQuery(consultaNotificacoes());

  return (
    <div className="mx-auto max-w-4xl space-y-space-lg px-margin py-space-lg md:px-margin-lg">
      <header className="space-y-1">
        <h1 className="flex items-center gap-2 font-headline-lg text-headline-lg text-deep-navy">
          <Icon nome="notifications" className="text-[28px] text-ocean-blue" />
          Minhas notificações
        </h1>
        <p className="font-body-md text-body-md text-secondary">
          Avisos de reposição dos produtos que você pediu para acompanhar.
        </p>
      </header>

      {isPending && <p className="font-body-sm text-secondary">Carregando notificações...</p>}
      {isError && (
        <p role="alert" className="rounded-lg bg-error-container px-3 py-2 text-on-error-container">
          Não foi possível carregar as notificações.
        </p>
      )}
      {notificacoes && notificacoes.length === 0 && (
        <div className="rounded-xl border border-ice-border bg-pure-white p-space-lg text-center">
          <Icon nome="notifications_off" className="text-[36px] text-outline" />
          <p className="mt-2 font-label-md text-label-md font-semibold text-deep-navy">
            Nenhuma notificação por aqui.
          </p>
          <p className="font-body-sm text-body-sm text-secondary">
            Use "Avise-me quando chegar" na página de um produto esgotado.
          </p>
        </div>
      )}
      {notificacoes && notificacoes.length > 0 && (
        <ul className="space-y-space-sm">
          {notificacoes.map((n) => (
            <ItemNotificacao key={n.id} notificacao={n} />
          ))}
        </ul>
      )}
    </div>
  );
}

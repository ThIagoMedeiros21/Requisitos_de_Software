import { useQuery } from '@tanstack/react-query';
import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router';
import { Icon } from '../../../components/ui/Icon';
import { useAutenticacao } from '../../auth/api/authApi';
import {
  consultaResumo,
  useAutorizacoesAviseMe,
  useDispensar,
  useMarcarComoLida,
} from '../api/aviseMeQueries';
import { useAlertaNavegador } from '../hooks/useAlertaNavegador';
import { formatarDataHora, rotuloContador } from '../types/aviseMe.types';
import { ReservaStatus } from './ReservaStatus';

/**
 * Tela T-P22: sino autocontido do Avise-me, inserido no menu compartilhado (decisão D4).
 * Mostra as não lidas (RN004) e as 5 mais recentes.
 */
export function NotificationBell() {
  const { autenticado } = useAutenticacao();
  const autorizacoes = useAutorizacoesAviseMe();
  const habilitado = autenticado && autorizacoes?.inscrever === true;
  const { data: resumo } = useQuery({ ...consultaResumo(), enabled: habilitado });
  const marcarComoLida = useMarcarComoLida();
  const dispensar = useDispensar();
  const { permissao, pedirPermissao } = useAlertaNavegador(habilitado ? resumo?.recentes : undefined);
  const [aberto, definirAberto] = useState(false);
  const raiz = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    if (!aberto) return undefined;
    function aoClicarFora(evento: MouseEvent) {
      if (raiz.current && !raiz.current.contains(evento.target as Node)) definirAberto(false);
    }
    document.addEventListener('mousedown', aoClicarFora);
    return () => document.removeEventListener('mousedown', aoClicarFora);
  }, [aberto]);

  if (!habilitado) {
    return null;
  }

  const naoLidas = resumo?.naoLidas ?? 0;
  const selo = rotuloContador(naoLidas);
  const recentes = resumo?.recentes ?? [];

  return (
    <div ref={raiz} className="relative">
      <button
        type="button"
        aria-label={`Notificações do Avise-me: ${naoLidas} não lidas`}
        aria-expanded={aberto}
        onClick={() => definirAberto((atual) => !atual)}
        className="relative rounded-lg p-2 text-on-surface-variant transition-colors hover:bg-surface-container-low hover:text-on-surface"
      >
        <Icon nome="notifications" className="text-[24px]" />
        {selo && (
          <span
            data-testid="badge-notificacoes"
            className="absolute top-1 right-1 flex h-4 min-w-4 items-center justify-center rounded-full bg-ocean-blue px-1 font-label-sm text-[10px] leading-tight font-bold text-pure-white"
          >
            {selo}
          </span>
        )}
      </button>

      {aberto && (
        <div
          role="dialog"
          aria-label="Notificações recentes"
          className="absolute right-0 z-50 mt-2 w-80 max-w-[90vw] rounded-xl border border-ice-border bg-pure-white shadow-level-4"
        >
          <div className="flex items-center justify-between border-b border-ice-border px-4 py-3">
            <p className="font-label-md text-label-md font-semibold text-deep-navy">Avise-me</p>
            {permissao === 'default' && (
              <button
                type="button"
                onClick={() => void pedirPermissao()}
                className="inline-flex items-center gap-1 font-label-sm text-[11px] font-semibold text-ocean-blue hover:underline"
              >
                <Icon nome="notification_add" className="text-[14px]" />
                Ativar alertas do navegador
              </button>
            )}
          </div>

          {recentes.length === 0 ? (
            <p className="px-4 py-6 text-center font-body-sm text-body-sm text-secondary">
              Nenhuma notificação não lida.
            </p>
          ) : (
            <ul className="max-h-96 divide-y divide-ice-border overflow-y-auto">
              {recentes.map((n) => (
                <li key={n.id} className="space-y-1.5 px-4 py-3">
                  <Link
                    to={n.link}
                    onClick={() => definirAberto(false)}
                    className="block font-label-md text-label-md font-semibold text-deep-navy no-underline hover:text-ocean-blue"
                  >
                    {n.produtoNome} voltou ao estoque
                  </Link>
                  <p className="font-body-sm text-[11px] text-secondary">{formatarDataHora(n.criadaEm)}</p>
                  <ReservaStatus status={n.reservaStatus} expiraEm={n.reservaExpiraEm} />
                  <div className="flex gap-3 pt-1">
                    <button
                      type="button"
                      onClick={() => marcarComoLida.mutate(n.id)}
                      className="font-label-sm text-[11px] font-semibold text-ocean-blue hover:underline"
                    >
                      Marcar como lida
                    </button>
                    <button
                      type="button"
                      onClick={() => dispensar.mutate(n.id)}
                      className="font-label-sm text-[11px] font-semibold text-secondary hover:underline"
                    >
                      Dispensar
                    </button>
                  </div>
                </li>
              ))}
            </ul>
          )}

          <Link
            to="/notificacoes"
            onClick={() => definirAberto(false)}
            className="block border-t border-ice-border px-4 py-2.5 text-center font-label-sm text-label-sm font-semibold text-ocean-blue no-underline hover:bg-surface-container-low"
          >
            Ver todas
          </Link>
        </div>
      )}
    </div>
  );
}

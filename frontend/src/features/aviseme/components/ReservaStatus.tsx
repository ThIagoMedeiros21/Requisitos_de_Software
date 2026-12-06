import { useEffect, useState } from 'react';
import { Icon } from '../../../components/ui/Icon';
import {
  formatarHora,
  ICONE_RESERVA,
  ROTULO_RESERVA,
  type StatusReserva,
} from '../types/aviseMe.types';

const ESTILO: Record<StatusReserva, string> = {
  ATIVA: 'bg-status-positive-bg text-status-positive-text',
  USADA: 'bg-sky-tint text-ocean-blue',
  EXPIRADA: 'bg-status-warning-bg text-status-warning-text',
  ENCERRADA: 'bg-surface-container text-secondary',
};

/** Tempo restante "mm:ss" da reserva de 30 minutos, atualizado a cada segundo. */
export function useTempoRestante(expiraEm: string, ativo: boolean): string | null {
  const [agora, definirAgora] = useState(() => Date.now());
  useEffect(() => {
    if (!ativo) return undefined;
    const intervalo = window.setInterval(() => definirAgora(Date.now()), 1000);
    return () => window.clearInterval(intervalo);
  }, [ativo]);
  if (!ativo) return null;
  const restante = Math.max(0, new Date(expiraEm).getTime() - agora);
  const minutos = Math.floor(restante / 60_000);
  const segundos = Math.floor((restante % 60_000) / 1000);
  return `${String(minutos).padStart(2, '0')}:${String(segundos).padStart(2, '0')}`;
}

/** Situação da reserva com ícone e texto, nunca só cor (RN003). */
export function ReservaStatus({ status, expiraEm }: { status: StatusReserva; expiraEm: string }) {
  const restante = useTempoRestante(expiraEm, status === 'ATIVA');
  return (
    <span
      className={`inline-flex items-center gap-1 rounded-full px-2.5 py-0.5 font-label-sm text-[11px] font-semibold ${ESTILO[status]}`}
    >
      <Icon nome={ICONE_RESERVA[status]} className="text-[14px]" />
      <span>
        {ROTULO_RESERVA[status]}
        {status === 'ATIVA' && ` até ${formatarHora(expiraEm)}`}
        {restante && ` · ${restante}`}
      </span>
    </span>
  );
}

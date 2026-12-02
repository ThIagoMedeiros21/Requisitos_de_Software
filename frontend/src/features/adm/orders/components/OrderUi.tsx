import type { ReactNode } from 'react';
import { Icon } from '../../../../components/ui/Icon';
import { useOrdersUiStore } from '../../../../stores/ordersUiStore';
import { CLASSE_STATUS, type PrioridadeDespacho, ROTULO_STATUS, type StatusPedidoAdm } from '../types/adminOrders.types';

export function StatusBadge({ status }: { status: StatusPedidoAdm }) {
  return (
    <span
      className={`inline-flex items-center rounded-full px-2.5 py-0.5 font-label-sm text-[11px] font-semibold ${CLASSE_STATUS[status]}`}
    >
      {ROTULO_STATUS[status]}
    </span>
  );
}

/** RN008: selo vermelho do pedido PAGO há mais de 24 horas sem despacho. */
export function PrioridadeBadge({ prioridade }: { prioridade: PrioridadeDespacho }) {
  if (prioridade !== 'ALTA') {
    return <span className="font-body-sm text-[12px] text-text-muted">Normal</span>;
  }
  return (
    <span className="inline-flex items-center gap-1 rounded-full bg-status-critical-bg px-2.5 py-0.5 font-label-sm text-[11px] font-bold text-status-critical-text">
      <Icon nome="priority_high" className="text-[14px]" />
      ALTA · despacho vencido
    </span>
  );
}

const ESTILO_RESULTADO = {
  sucesso: { caixa: 'border-status-positive-text/30 bg-status-positive-bg text-status-positive-text', icone: 'check_circle' },
  aviso: { caixa: 'border-status-warning-text/30 bg-status-warning-bg text-status-warning-text', icone: 'info' },
  critico: { caixa: 'border-status-critical-text/30 bg-status-critical-bg text-status-critical-text', icone: 'currency_exchange' },
} as const;

/** Faixa de resultado das ações sobre o pedido, no padrão da T1. */
export function OrdersResultBanner() {
  const resultado = useOrdersUiStore((estado) => estado.resultado);
  const limpar = useOrdersUiStore((estado) => estado.limparResultado);
  if (!resultado) {
    return null;
  }
  const estilo = ESTILO_RESULTADO[resultado.tipo];
  return (
    <div role="status" className={`flex items-start justify-between gap-3 rounded-xl border px-4 py-3 ${estilo.caixa}`}>
      <div className="flex items-start gap-2.5">
        <Icon nome={estilo.icone} className="mt-0.5 text-[20px]" />
        <p className="font-label-md text-label-md font-semibold">{resultado.mensagem}</p>
      </div>
      <button
        type="button"
        onClick={limpar}
        aria-label="Fechar aviso"
        className="rounded-lg p-1.5 transition-colors hover:bg-pure-white/60"
      >
        <Icon nome="close" className="text-[18px]" />
      </button>
    </div>
  );
}

/** Casca comum dos modais T-P11 a T-P15. */
export function ModalPedido({
  id,
  titulo,
  subtitulo,
  icone,
  critico = false,
  rotuloCritico,
  children,
  rodape,
}: {
  id: string;
  titulo: string;
  subtitulo?: string;
  icone: string;
  critico?: boolean;
  rotuloCritico?: string;
  children: ReactNode;
  rodape: ReactNode;
}) {
  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby={id}
      className="fixed inset-0 z-[60] flex items-center justify-center bg-deep-navy/60 p-4 backdrop-blur-sm"
    >
      <div className="flex max-h-[92vh] w-full max-w-lg flex-col overflow-hidden rounded-2xl border border-ice-border bg-pure-white shadow-level-4">
        <div
          className={`flex items-start gap-3 border-b border-ice-border px-space-lg py-space-md ${
            critico ? 'bg-status-critical-bg' : 'bg-surface-container-low'
          }`}
        >
          <span
            className={`flex h-10 w-10 flex-shrink-0 items-center justify-center rounded-xl bg-pure-white ${
              critico ? 'text-status-critical-text' : 'text-ocean-blue'
            }`}
          >
            <Icon nome={icone} className="text-[22px]" />
          </span>
          <div>
            {rotuloCritico && (
              <p className="font-label-sm text-[11px] font-bold tracking-wide text-status-critical-text uppercase">
                {rotuloCritico}
              </p>
            )}
            <h2
              id={id}
              className={`font-headline-md text-headline-sm ${critico ? 'text-status-critical-text' : 'text-deep-navy'}`}
            >
              {titulo}
            </h2>
            {subtitulo && <p className="font-body-sm text-body-sm text-text-muted">{subtitulo}</p>}
          </div>
        </div>
        <div className="space-y-3 overflow-y-auto px-space-lg py-space-md">{children}</div>
        <div className="flex justify-end gap-2 border-t border-ice-border px-space-lg py-space-md">{rodape}</div>
      </div>
    </div>
  );
}

export function BotaoSecundario({ onClick, children }: { onClick: () => void; children: ReactNode }) {
  return (
    <button
      type="button"
      onClick={onClick}
      className="rounded-xl px-4 py-2 font-label-md text-label-md font-semibold text-secondary hover:bg-surface-container"
    >
      {children}
    </button>
  );
}

export function BotaoPrimario({
  onClick,
  desabilitado,
  critico = false,
  children,
}: {
  onClick: () => void;
  desabilitado: boolean;
  critico?: boolean;
  children: ReactNode;
}) {
  return (
    <button
      type="button"
      onClick={onClick}
      disabled={desabilitado}
      className={`rounded-xl px-4 py-2 font-label-md text-label-md font-semibold text-pure-white shadow-sm transition-colors disabled:cursor-not-allowed disabled:opacity-50 ${
        critico ? 'bg-error hover:opacity-90' : 'bg-ocean-blue hover:bg-deep-navy'
      }`}
    >
      {children}
    </button>
  );
}

export function Campo({ rotulo, obrigatorio = false, children }: { rotulo: string; obrigatorio?: boolean; children: ReactNode }) {
  return (
    <label className="block space-y-1">
      <span className="font-label-md text-label-md font-semibold text-deep-navy">
        {rotulo} {obrigatorio && <span className="text-error">*</span>}
      </span>
      {children}
    </label>
  );
}

export const CLASSE_ENTRADA =
  'w-full rounded-xl border border-steel-border bg-pure-white px-3 py-2 font-body-md text-body-sm text-deep-navy focus:border-ocean-blue focus:outline-none';

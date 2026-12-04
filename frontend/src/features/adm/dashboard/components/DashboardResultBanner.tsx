import { Icon } from '../../../../components/ui/Icon';
import { useDashboardUiStore } from '../../../../stores/dashboardUiStore';

const ESTILO_RESULTADO = {
  sucesso: {
    caixa: 'border-status-positive-text/30 bg-status-positive-bg text-status-positive-text',
    icone: 'check_circle',
  },
  aviso: {
    caixa: 'border-status-warning-text/30 bg-status-warning-bg text-status-warning-text',
    icone: 'info',
  },
  critico: {
    caixa: 'border-status-critical-text/30 bg-status-critical-bg text-status-critical-text',
    icone: 'error',
  },
} as const;

/** Faixa de resultado do dashboard, no padrão da T1 e da T2. */
export function DashboardResultBanner() {
  const resultado = useDashboardUiStore((estado) => estado.resultado);
  const limpar = useDashboardUiStore((estado) => estado.limparResultado);
  if (!resultado) {
    return null;
  }
  const estilo = ESTILO_RESULTADO[resultado.tipo];
  return (
    <div
      role="status"
      className={`flex items-start justify-between gap-3 rounded-xl border px-4 py-3 ${estilo.caixa}`}
    >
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

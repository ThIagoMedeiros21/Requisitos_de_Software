import { Icon } from '../../../../components/ui/Icon';
import { useCatalogUiStore } from '../../../../stores/catalogUiStore';

const ESTILO = {
  sucesso: {
    caixa: 'border-status-positive-text/30 bg-status-positive-bg text-status-positive-text',
    icone: 'check_circle',
  },
  esgotado: {
    caixa: 'border-status-critical-text/30 bg-status-critical-bg text-status-critical-text',
    icone: 'inventory',
  },
  aviso: {
    caixa: 'border-status-warning-text/30 bg-status-warning-bg text-status-warning-text',
    icone: 'warning',
  },
} as const;

/** Faixa de resultado das telas T-P02 (atualizado), T-P05 (esgotado + Auditar Log) e T-P08 (adicionado). */
export function CatalogResultBanner() {
  const resultado = useCatalogUiStore((estado) => estado.resultado);
  const limpar = useCatalogUiStore((estado) => estado.limparResultado);
  const abrirAuditoria = useCatalogUiStore((estado) => estado.abrirAuditoria);

  if (!resultado) {
    return null;
  }
  const estilo = ESTILO[resultado.tipo];

  return (
    <div
      role="status"
      className={`flex flex-col gap-3 rounded-xl border px-4 py-3 sm:flex-row sm:items-center sm:justify-between ${estilo.caixa}`}
    >
      <div className="flex items-start gap-2.5">
        <Icon nome={estilo.icone} className="mt-0.5 text-[20px]" />
        <div>
          <p className="font-label-md text-label-md font-semibold">{resultado.mensagem}</p>
          {resultado.codigoAuditoria && (
            <p className="font-body-sm text-[12px] opacity-90">
              Código de auditoria: <strong>{resultado.codigoAuditoria}</strong>
            </p>
          )}
        </div>
      </div>
      <div className="flex items-center gap-2">
        {resultado.produtoId && resultado.codigoAuditoria && (
          <button
            type="button"
            onClick={() => abrirAuditoria(resultado.produtoId as string)}
            className="inline-flex items-center gap-1 rounded-lg bg-pure-white/70 px-3 py-1.5 font-label-sm text-label-sm font-semibold transition-colors hover:bg-pure-white"
          >
            <Icon nome="receipt_long" className="text-[16px]" />
            <span>Auditar Log</span>
          </button>
        )}
        <button
          type="button"
          onClick={limpar}
          aria-label="Fechar aviso"
          className="rounded-lg p-1.5 transition-colors hover:bg-pure-white/60"
        >
          <Icon nome="close" className="text-[18px]" />
        </button>
      </div>
    </div>
  );
}

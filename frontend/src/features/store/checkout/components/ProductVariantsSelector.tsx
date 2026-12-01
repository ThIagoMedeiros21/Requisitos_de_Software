import type { VarianteProdutoDto } from '../types/store.types';
import { formatarMoedaBrl } from '../utils/storeFormatters';

export function ProductVariantsSelector({
  variantes,
  produtoAtualId,
  aoSelecionarVariante,
}: {
  variantes: VarianteProdutoDto[];
  produtoAtualId: string;
  aoSelecionarVariante: (produtoId: string) => void;
}) {
  if (variantes.length === 0) {
    return null;
  }

  return (
    <div className="space-y-2">
      <span className="block font-label-sm text-xs font-bold tracking-wider text-secondary uppercase">
        Condição / Variante Comercial
      </span>
      <div className="flex flex-wrap gap-2">
        {variantes.map((variante) => {
          const ativa = variante.produtoId === produtoAtualId;
          const esgotada = variante.quantidadeDisponivel <= 0;
          return (
            <button
              key={variante.produtoId}
              type="button"
              aria-pressed={ativa}
              onClick={() => aoSelecionarVariante(variante.produtoId)}
              className={`flex flex-col items-start rounded-xl border px-3.5 py-2 text-left transition-colors ${
                ativa
                  ? 'border-2 border-ocean-blue bg-status-positive-bg/50'
                  : 'border-ice-border bg-surface-container-low/60 hover:border-ocean-blue/60 hover:bg-pure-white'
              }`}
            >
              <span className="font-headline-sm text-xs font-bold text-deep-navy">
                {variante.condicao}
              </span>
              <div className="mt-0.5 flex items-center gap-2">
                <span className="font-tabular-price text-sm font-bold text-ocean-blue">
                  {formatarMoedaBrl(variante.precoAtual)}
                </span>
                <span
                  className={`font-label-sm text-[11px] font-semibold ${
                    esgotada ? 'text-error' : 'text-text-muted'
                  }`}
                >
                  {esgotada ? 'Esgotado' : `(${variante.quantidadeDisponivel} disp.)`}
                </span>
              </div>
            </button>
          );
        })}
      </div>
    </div>
  );
}

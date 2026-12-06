import { ROTULO_CATEGORIA } from '../../catalog/types/adminCatalog.types';
import {
  type CategoriaProduto,
  type FatiaCategoriaDto,
  formatarPercentual,
  formatarReal,
} from '../types/adminDashboard.types';
import { CORES_SERIE, TINTA_PRIMARIA } from './chartUtils';

/** A cor segue a categoria, nunca a posição: filtrar não repinta as demais. */
const COR_CATEGORIA: Record<CategoriaProduto, string> = {
  CARTA_AVULSA: CORES_SERIE[0],
  BOOSTER_BOX: CORES_SERIE[1],
  DECK: CORES_SERIE[2],
};

/**
 * Distribuição da receita por categoria (RN006): barra segmentada alta somando
 * 100%, com rótulo dentro do segmento quando cabe e legenda com valor e percentual.
 */
export function CategoryShareChart({ categorias }: { categorias: FatiaCategoriaDto[] }) {
  const fatias = categorias.filter((f) => Number(f.percentual) > 0);
  if (fatias.length === 0) {
    return (
      <p className="py-space-md text-center font-body-sm text-body-sm text-text-muted">
        Sem receita no período.
      </p>
    );
  }
  const total = categorias.reduce((soma, f) => soma + Number(f.percentual), 0);
  return (
    <div className="space-y-3">
      <div
        className="flex h-12 w-full gap-0.5 overflow-hidden rounded-lg"
        role="img"
        aria-label={`Distribuição por categoria: ${fatias
          .map((f) => `${ROTULO_CATEGORIA[f.categoria]} ${formatarPercentual(f.percentual)}`)
          .join(', ')}`}
      >
        {fatias.map((fatia) => (
          <div
            key={fatia.categoria}
            title={`${ROTULO_CATEGORIA[fatia.categoria]}: ${formatarPercentual(fatia.percentual)} (${formatarReal(fatia.receita)})`}
            className="flex min-w-0 items-center justify-center font-label-sm text-[12px] font-semibold"
            style={{
              width: `${Number(fatia.percentual)}%`,
              background: COR_CATEGORIA[fatia.categoria],
              color: TINTA_PRIMARIA,
            }}
          >
            {Number(fatia.percentual) >= 12 && (
              <span className="truncate px-1">{formatarPercentual(fatia.percentual)}</span>
            )}
          </div>
        ))}
      </div>
      <ul className="space-y-1.5">
        {fatias.map((fatia) => (
          <li
            key={fatia.categoria}
            className="flex items-center justify-between gap-2 font-body-sm text-body-sm"
          >
            <span className="inline-flex items-center gap-2 text-on-surface">
              <span
                className="h-3 w-3 rounded-sm"
                style={{ background: COR_CATEGORIA[fatia.categoria] }}
              />
              {ROTULO_CATEGORIA[fatia.categoria]}
            </span>
            <span className="text-secondary">
              <strong className="text-on-surface">{formatarPercentual(fatia.percentual)}</strong> ·{' '}
              {formatarReal(fatia.receita)}
            </span>
          </li>
        ))}
      </ul>
      <p className="font-body-sm text-[11px] text-text-muted">Total: {formatarPercentual(total)}</p>
    </div>
  );
}

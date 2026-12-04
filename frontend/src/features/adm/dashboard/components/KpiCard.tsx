import { Icon } from '../../../../components/ui/Icon';
import { formatarVariacao } from '../types/adminDashboard.types';

/** Direção desejável da métrica: receita subir é bom; taxa de falha subir é ruim. */
export type Sentido = 'maior-melhor' | 'menor-melhor';

function classeVariacao(variacao: number, sentido: Sentido) {
  if (variacao === 0) return 'text-text-muted';
  const melhorou = sentido === 'maior-melhor' ? variacao > 0 : variacao < 0;
  return melhorou ? 'text-status-positive-text' : 'text-error';
}

/**
 * Indicador do dashboard (T-P16). A variação aparece com seta e texto, nunca só
 * pela cor; sem base no período anterior, mostra "—" (RN003).
 */
export function KpiCard({
  rotulo,
  valor,
  detalhe,
  variacao,
  sentido = 'maior-melhor',
  destaque = false,
  icone,
}: {
  rotulo: string;
  valor: string;
  detalhe?: string;
  variacao?: string | null;
  sentido?: Sentido;
  destaque?: boolean;
  icone: string;
}) {
  const numero = variacao == null ? null : Number(variacao);
  return (
    <article
      aria-label={rotulo}
      className={`flex flex-col gap-2 rounded-2xl border p-4 shadow-sm ${
        destaque ? 'border-ocean-blue/30 bg-sky-tint/40' : 'border-ice-border/60 bg-pure-white'
      }`}
    >
      <div className="flex items-center gap-2 font-label-md text-label-md text-secondary">
        <Icon nome={icone} className="text-[18px] text-ocean-blue" />
        <span>{rotulo}</span>
      </div>
      <p
        className={`font-headline-md text-deep-navy ${destaque ? 'text-headline-lg' : 'text-headline-md'}`}
        data-testid={`kpi-${rotulo}`}
      >
        {valor}
      </p>
      <div className="flex flex-wrap items-center gap-2 font-body-sm text-[12px]">
        {variacao !== undefined && (
          <span
            className={`inline-flex items-center gap-0.5 font-semibold ${numero === null ? 'text-text-muted' : classeVariacao(numero, sentido)}`}
          >
            {numero !== null && numero !== 0 && (
              <Icon nome={numero > 0 ? 'arrow_upward' : 'arrow_downward'} className="text-[14px]" />
            )}
            {numero === null ? '—' : formatarVariacao(numero)}
          </span>
        )}
        {detalhe && <span className="text-text-muted">{detalhe}</span>}
      </div>
    </article>
  );
}

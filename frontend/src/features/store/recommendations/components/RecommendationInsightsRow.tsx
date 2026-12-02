import { Icon } from '../../../../components/ui/Icon';
import { formatarMoedaBrl } from '../../checkout/utils/storeFormatters';
import type { InsightsRecurso, PreferenciasUsuarioRecurso } from '../types/recommendations.types';

function rotuloFonte(fonte: string): string {
  switch (fonte) {
    case 'COMBINADO':
      return '40% Histórico + 60% Preferências';
    case 'HISTORICO':
      return '100% Histórico pago';
    case 'PREFERENCIAS':
      return '100% Preferências explícitas';
    case 'POPULARES':
      return 'Fallback manual de populares';
    default:
      return 'Perfil de consumo';
  }
}

export function RecommendationInsightsRow({
  insights,
  fonte,
  preferencias,
}: {
  insights: InsightsRecurso;
  fonte: string;
  preferencias: PreferenciasUsuarioRecurso;
}) {
  const colecaoDestaque =
    insights.colecaoFavorita ??
    (preferencias.colecoes.length > 0 ? preferencias.colecoes[0]! : null);

  const categoriaDestaque =
    insights.categoriaMaisComprada ??
    (preferencias.tipos.length > 0 ? preferencias.tipos[0]! : null);

  return (
    <section
      aria-label="Resumo do perfil de recomendações"
      className="grid grid-cols-1 gap-space-md md:grid-cols-3"
    >
      <article className="flex flex-col justify-between rounded-2xl border border-ice-border bg-pure-white p-space-md shadow-level-1">
        <div className="flex items-center justify-between gap-2">
          <span className="font-label-sm text-[11px] font-bold tracking-wider text-secondary uppercase">
            COLEÇÃO FAVORITA
          </span>
          <span className="inline-flex items-center gap-1 rounded-full bg-sky-tint px-2.5 py-0.5 font-label-sm text-[11px] font-semibold text-ocean-blue">
            <span>• Relevância</span>
          </span>
        </div>
        <div className="mt-3 flex items-center gap-2">
          <span className="flex h-9 w-9 flex-shrink-0 items-center justify-center rounded-xl bg-surface-container-low text-ocean-blue">
            <Icon nome="collections_bookmark" className="text-[20px]" />
          </span>
          <p className="font-headline-md text-headline-md font-bold text-deep-navy">
            {colecaoDestaque ?? 'Nenhuma definida'}
          </p>
        </div>
        <p className="mt-2 font-tabular-stat text-xs text-text-muted">
          {insights.colecaoFavorita
            ? 'Predominante no seu histórico pago'
            : preferencias.colecoes.length > 0
              ? `Preferência ativa: ${preferencias.colecoes.join(', ')}`
              : 'Aguardando compras pagas ou preferências'}
        </p>
      </article>

      <article className="flex flex-col justify-between rounded-2xl border border-ice-border bg-pure-white p-space-md shadow-level-1">
        <div className="flex items-center justify-between gap-2">
          <span className="font-label-sm text-[11px] font-bold tracking-wider text-secondary uppercase">
            CATEGORIA MAIS COMPRADA
          </span>
          <span className="inline-flex items-center rounded-full bg-surface-container-low px-2.5 py-0.5 font-label-sm text-[11px] font-semibold text-secondary">
            Padrão de Consumo
          </span>
        </div>
        <div className="mt-3 flex items-center gap-2">
          <span className="flex h-9 w-9 flex-shrink-0 items-center justify-center rounded-xl bg-surface-container-low text-ocean-blue">
            <Icon nome="category" className="text-[20px]" />
          </span>
          <p className="font-headline-md text-headline-md font-bold text-deep-navy">
            {categoriaDestaque ?? 'Aguardando compras pagas'}
          </p>
        </div>
        <p className="mt-2 font-tabular-stat text-xs text-text-muted">{rotuloFonte(fonte)}</p>
      </article>

      <article className="flex flex-col justify-between rounded-2xl border border-ice-border bg-pure-white p-space-md shadow-level-1">
        <div className="flex items-center justify-between gap-2">
          <span className="font-label-sm text-[11px] font-bold tracking-wider text-secondary uppercase">
            FAIXA DE PREÇO PREFERIDA
          </span>
          <span className="inline-flex items-center rounded-full bg-surface-container-low px-2.5 py-0.5 font-label-sm text-[11px] font-semibold text-secondary">
            Média de mercado
          </span>
        </div>
        <div className="mt-3 flex items-center gap-2">
          <span className="flex h-9 w-9 flex-shrink-0 items-center justify-center rounded-xl bg-surface-container-low text-ocean-blue">
            <Icon nome="payments" className="text-[20px]" />
          </span>
          <p className="font-headline-md text-headline-md font-bold text-deep-navy">
            {insights.faixaPrecoPreferida ?? 'Livre'}
          </p>
        </div>
        <p className="mt-2 font-tabular-stat text-xs text-text-muted">
          {insights.precoMedioHistorico !== null
            ? `Ticket médio: ${formatarMoedaBrl(insights.precoMedioHistorico)}`
            : 'Sem histórico de pedidos pagos'}
        </p>
      </article>
    </section>
  );
}

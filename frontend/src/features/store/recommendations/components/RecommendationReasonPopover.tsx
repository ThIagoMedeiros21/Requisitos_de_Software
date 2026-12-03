import type { RecomendacaoItemRecurso } from '../types/recommendations.types';

function ehNumeroFinito(valor: unknown): valor is number {
  return typeof valor === 'number' && Number.isFinite(valor);
}

function formatarPercentual(valor: number | null | undefined): string {
  if (!ehNumeroFinito(valor)) {
    return '—';
  }
  return `${Math.round(valor * 100)}%`;
}

function formatarPontuacaoDecimal(valor: number | null | undefined): string {
  if (!ehNumeroFinito(valor)) {
    return '—';
  }
  return valor.toFixed(2).replace('.', ',');
}

function descreverFonte(fonte: string): string {
  switch (fonte) {
    case 'COMBINADO':
      return '40% Histórico + 60% Preferências';
    case 'HISTORICO':
      return '100% Histórico (fonte única ativa)';
    case 'PREFERENCIAS':
      return '100% Preferências (fonte única ativa)';
    case 'POPULARES':
      return 'Lista Manual de Populares';
    default:
      return fonte;
  }
}

export function RecommendationReasonPopover({ item }: { item: RecomendacaoItemRecurso }) {
  const pontuacaoValida = ehNumeroFinito(item.pontuacao);
  const posicaoPopularValida = ehNumeroFinito(item.posicaoPopular);
  const ehPopular = item.fonte === 'POPULARES' || !pontuacaoValida;

  return (
    <div
      role="region"
      aria-label={`Detalhamento da recomendação de ${item.card_name || item.nome}`}
      className="border-b border-ice-border bg-surface-container-low/80 px-3 py-3 text-xs text-deep-navy"
    >
      <div className="flex items-center justify-between gap-2">
        <span className="font-label-sm text-[11px] font-bold tracking-wider text-ocean-blue uppercase">
          Composição do Score
        </span>
        <span className="rounded bg-sky-tint px-2 py-0.5 font-label-sm text-[11px] font-bold text-ocean-blue">
          {descreverFonte(item.fonte)}
        </span>
      </div>

      {!ehPopular ? (
        <div className="mt-2 grid grid-cols-2 gap-2 rounded-lg border border-ice-border bg-pure-white p-2">
          <div>
            <span className="block text-[10px] font-semibold text-secondary uppercase">
              Histórico (H)
            </span>
            <span className="font-tabular-stat text-xs font-bold text-deep-navy">
              {formatarPercentual(item.pontuacaoHistorico)}
            </span>
          </div>
          <div>
            <span className="block text-[10px] font-semibold text-secondary uppercase">
              Preferências (P)
            </span>
            <span className="font-tabular-stat text-xs font-bold text-deep-navy">
              {formatarPercentual(item.pontuacaoPreferencias)}
            </span>
          </div>
        </div>
      ) : (
        <p className="mt-2 rounded-lg border border-ice-border bg-pure-white p-2 text-[11px] text-text-muted">
          Exibição por curadoria manual de cartas populares disponíveis em estoque
          {posicaoPopularValida ? ` (posição #${item.posicaoPopular}).` : '.'}
        </p>
      )}

      <div className="mt-2">
        <span className="block font-label-sm text-[10px] font-bold tracking-wider text-secondary uppercase">
          Pesos por atributo
        </span>
        <p className="mt-0.5 text-[11px] text-text-muted">
          Coleção 30% • Cor 25% • Tipo 15% • Raridade 15% • Preço 15%
        </p>
      </div>

      {item.criteriosAtendidos.length > 0 && (
        <div className="mt-2 flex flex-wrap gap-1">
          {item.criteriosAtendidos.map((criterio) => (
            <span
              key={criterio}
              className="rounded-full bg-pure-white px-2 py-0.5 font-label-sm text-[10px] font-semibold text-deep-navy ring-1 ring-ice-border"
            >
              {criterio}
            </span>
          ))}
        </div>
      )}

      <p className="mt-2 text-[11px] leading-snug text-text-muted">
        Atributos não informados nas preferências são excluídos da normalização de P, e cartas
        multicoloridas respeitam o teto máximo de 25% em Cor.
      </p>

      {item.jaComprada && (
        <p className="mt-1.5 rounded-lg bg-status-warning-bg px-2 py-1 font-label-sm text-[11px] font-semibold text-status-warning-text">
          Dedução aplicada: -0,10 (-10 p.p.) por já adquirida anteriormente (piso 0,00).
        </p>
      )}

      <div className="mt-2 flex items-center justify-between border-t border-ice-border pt-2">
        <span className="font-label-sm text-[11px] font-semibold text-secondary">
          Pontuação Final
        </span>
        <span className="font-tabular-stat text-sm font-bold text-deep-navy">
          {pontuacaoValida
            ? `${formatarPercentual(item.pontuacao)} (${formatarPontuacaoDecimal(item.pontuacao)})`
            : 'Lista Popular'}
        </span>
      </div>
    </div>
  );
}

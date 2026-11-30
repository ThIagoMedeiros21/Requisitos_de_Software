import { Icon } from '../../../../components/ui/Icon';
import type { ProgressoColecaoDto, ValuationDto } from '../types/collection.types';
import { ehValuationSemCotacao, formatarPrecoBrl } from '../utils/collectionFormatters';

interface CollectionProgressCardsProps {
  progressos: ProgressoColecaoDto[];
  valuation: ValuationDto;
  totalCartasDistintas: number;
  totalExemplares: number;
}

export function CollectionProgressCards({
  progressos,
  valuation,
  totalCartasDistintas,
  totalExemplares,
}: CollectionProgressCardsProps) {
  return (
    <section aria-label="Progresso e Valuation da Coleção" className="space-y-space-md">
      <div className="rounded-2xl border border-ice-border/60 bg-pure-white p-space-lg shadow-sm">
        <div className="flex flex-col justify-between gap-space-md lg:flex-row lg:items-center">
          <div className="space-y-1">
            <span className="inline-flex items-center gap-1.5 font-label-sm text-label-sm font-bold tracking-wider text-ocean-blue uppercase">
              <Icon nome="account_balance_wallet" className="text-[16px]" />
              <span>Valuation Total Estimado</span>
            </span>
            <div className="flex flex-wrap items-baseline gap-3">
              <p className="font-headline-xl text-2xl font-extrabold text-deep-navy tabular-nums">
                {ehValuationSemCotacao(valuation.valorEstimado, valuation.parcial)
                  ? 'Sem cotação'
                  : formatarPrecoBrl(valuation.valorEstimado)}
              </p>
              {valuation.parcial ? (
                <span className="inline-flex items-center gap-1 rounded-full border border-steel-border bg-status-warning-bg px-3 py-0.5 font-label-sm text-label-sm font-semibold text-status-warning-text">
                  <Icon nome="warning" className="text-[15px]" />
                  <span>
                    Valuation Parcial ({valuation.quantidadeItensSemCotacao}{' '}
                    {valuation.quantidadeItensSemCotacao === 1
                      ? 'item sem cotação'
                      : 'itens sem cotação'}
                    )
                  </span>
                </span>
              ) : (
                <span className="inline-flex items-center gap-1 rounded-full bg-status-positive-bg px-3 py-0.5 font-label-sm text-label-sm font-semibold text-status-positive-text">
                  <Icon nome="verified" className="text-[15px]" />
                  <span>Valuation Completo</span>
                </span>
              )}
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-space-md rounded-xl bg-surface-container-low px-4 py-3">
            <div>
              <span className="block font-label-sm text-[11px] font-semibold tracking-wider text-secondary uppercase">
                Cartas Distintas
              </span>
              <span className="font-tabular-stat text-lg font-bold text-deep-navy">
                {totalCartasDistintas}
              </span>
            </div>
            <div className="h-8 w-px bg-ice-border" aria-hidden="true" />
            <div>
              <span className="block font-label-sm text-[11px] font-semibold tracking-wider text-secondary uppercase">
                Total de Exemplares
              </span>
              <span className="font-tabular-stat text-lg font-bold text-deep-navy">
                {totalExemplares}
              </span>
            </div>
          </div>
        </div>

        {valuation.parcial && valuation.itensSemCotacao.length > 0 && (
          <div
            role="status"
            className="mt-space-md rounded-xl border border-steel-border bg-status-warning-bg p-3.5 text-status-warning-text"
          >
            <div className="flex items-start gap-2.5">
              <Icon nome="info" className="mt-0.5 flex-shrink-0 text-[18px]" />
              <div className="space-y-1.5">
                <p className="font-body-sm text-body-sm font-semibold">
                  Itens sem cotação de referência não recebem valor zerado e ficam sinalizados
                  separadamente:
                </p>
                <ul className="m-0 flex list-none flex-wrap gap-2 p-0">
                  {valuation.itensSemCotacao.map((item) => (
                    <li
                      key={`${item.cartaId}-${item.idioma}-${item.condicao}`}
                      className="inline-flex items-center gap-1.5 rounded-lg border border-steel-border bg-pure-white px-2.5 py-1 font-label-sm text-xs font-medium text-deep-navy"
                    >
                      <span>
                        {item.card_name} ({item.cartaId}) • {item.condicao} • {item.idioma} (
                        {item.quantidade}x)
                      </span>
                      <span className="rounded bg-status-warning-bg px-1.5 py-0.5 text-[10px] font-bold text-status-warning-text">
                        Sem cotação
                      </span>
                    </li>
                  ))}
                </ul>
              </div>
            </div>
          </div>
        )}
      </div>

      <div className="grid grid-cols-1 gap-space-md md:grid-cols-3">
        {progressos.map((progresso, indice) => {
          const larguraBarra = Math.min(100, Math.max(0, progresso.percentual));
          return (
            <article
              key={progresso.colecao}
              className="flex flex-col justify-between rounded-xl border border-ice-border/60 bg-pure-white p-space-md shadow-sm transition-shadow hover:shadow-md"
            >
              <div className="flex items-start justify-between gap-2">
                <div className="flex items-center gap-2.5">
                  <span className="flex h-8 w-8 flex-shrink-0 items-center justify-center rounded-lg bg-surface-container-low font-tabular-stat text-xs font-bold text-ocean-blue">
                    {String(indice + 1).padStart(2, '0')}
                  </span>
                  <div className="min-w-0">
                    <span className="block font-label-sm text-[10px] font-bold tracking-wider text-secondary uppercase">
                      BOOSTER PACK • {progresso.colecao}
                    </span>
                    <h2 className="truncate font-headline-sm text-headline-sm text-deep-navy">
                      {progresso.nomeColecao}
                    </h2>
                  </div>
                </div>
                <span className="flex-shrink-0 rounded-full bg-sky-tint px-2.5 py-0.5 font-tabular-stat text-xs font-bold text-ocean-blue">
                  {progresso.percentual.toFixed(1)}%
                </span>
              </div>

              <div className="mt-space-md space-y-1.5">
                <div className="flex items-center justify-between font-body-sm text-xs text-text-muted">
                  <span>Progresso da Coleção</span>
                  <span className="font-tabular-stat font-semibold text-deep-navy">
                    {progresso.cartasDistintasPossuidas} / {progresso.totalCatalogado}
                  </span>
                </div>
                <div
                  className="h-2 w-full overflow-hidden rounded-full bg-surface-container"
                  role="progressbar"
                  aria-label={`Progresso em ${progresso.nomeColecao}`}
                  aria-valuenow={progresso.percentual}
                  aria-valuemin={0}
                  aria-valuemax={100}
                >
                  <div
                    className="h-full rounded-full bg-ocean-blue transition-all"
                    style={{ width: `${larguraBarra}%` }}
                  />
                </div>
              </div>

              <div className="mt-space-md flex items-center justify-between gap-2 border-t border-ice-border/70 pt-3">
                <span className="font-body-sm text-xs text-text-muted">Valuation estimado</span>
                <div className="flex items-center gap-1.5">
                  {ehValuationSemCotacao(progresso.valorEstimado, progresso.parcial) ? (
                    <>
                      <span className="rounded-full border border-steel-border bg-status-warning-bg px-2.5 py-0.5 font-label-sm text-[11px] font-semibold text-status-warning-text">
                        Sem cotação
                      </span>
                      {progresso.parcial && (
                        <span className="rounded-full border border-steel-border bg-status-warning-bg px-2 py-0.5 font-label-sm text-[10px] font-semibold text-status-warning-text">
                          Parcial
                        </span>
                      )}
                    </>
                  ) : (
                    <>
                      <span className="font-tabular-price text-sm font-bold text-deep-navy">
                        {formatarPrecoBrl(progresso.valorEstimado!)}
                      </span>
                      {progresso.parcial && (
                        <span className="rounded-full border border-steel-border bg-status-warning-bg px-2 py-0.5 font-label-sm text-[10px] font-semibold text-status-warning-text">
                          Parcial
                        </span>
                      )}
                    </>
                  )}
                </div>
              </div>
            </article>
          );
        })}
      </div>
    </section>
  );
}

import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import type { PerfilComunitarioVisaoDto } from '../../profile/types/profile.types';
import { consultaResumoPublicoColecao } from '../api/collectionQueries';
import { ehValuationSemCotacao, formatarPrecoBrl } from '../utils/collectionFormatters';

/**
 * Exibe exclusivamente o resumo público da coleção (`progressos` e `valuation` sanitizado)
 * conforme RN006 e Guardrail 4 (identificado por `perfil.usuario`, nunca por `perfil.id`).
 */
export function CollectionSummaryProfileCard({
  perfil,
}: {
  perfil: PerfilComunitarioVisaoDto;
}) {
  const usuarioId = perfil.usuario.trim();

  const consulta = useQuery({
    ...consultaResumoPublicoColecao(usuarioId),
    enabled: Boolean(usuarioId),
  });

  const dados = consulta.data;
  if (consulta.isLoading || consulta.isError || !dados || !dados.visivel || !dados.resumoPublico) {
    return null;
  }

  return (
    <section
      aria-label="Resumo Público da Coleção"
      className="rounded-xl border border-ice-border/60 bg-pure-white p-space-lg shadow-sm"
    >
      <div className="flex flex-col justify-between gap-space-md sm:flex-row sm:items-center">
        <div className="space-y-1">
          <div className="flex flex-wrap items-center gap-2">
            <Icon nome="auto_stories" className="text-[22px] text-ocean-blue" />
            <h2 className="font-headline-md text-headline-md text-deep-navy">
              Resumo da Coleção Pessoal
            </h2>
            <span className="rounded-full bg-status-positive-bg px-2.5 py-0.5 font-label-sm text-label-sm font-semibold text-status-positive-text">
              Resumo Público
            </span>
          </div>
          <p className="font-body-sm text-body-sm text-text-muted">
            Progresso por expansão e valuation agregado autorizados pelo colecionador.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <div className="rounded-xl bg-surface-container-low px-4 py-2 text-right">
            <span className="block font-label-sm text-[11px] font-semibold tracking-wider text-secondary uppercase">
              Valuation Estimado
            </span>
            <div className="flex items-center justify-end gap-2">
              {ehValuationSemCotacao(dados.valuation.valorEstimado, dados.valuation.parcial) ? (
                <span className="rounded-full border border-steel-border bg-status-warning-bg px-2.5 py-0.5 font-label-sm text-xs font-semibold text-status-warning-text">
                  Sem cotação
                </span>
              ) : (
                <span className="font-tabular-price text-base font-bold text-deep-navy">
                  {formatarPrecoBrl(dados.valuation.valorEstimado)}
                </span>
              )}
              {dados.valuation.parcial && (
                <span className="rounded-full border border-steel-border bg-status-warning-bg px-2 py-0.5 font-label-sm text-[10px] font-semibold text-status-warning-text">
                  Parcial ({dados.valuation.quantidadeItensSemCotacao} sem cotação)
                </span>
              )}
            </div>
          </div>

          {perfil.ehProprietario && (
            <Link
              to="/comunidade/colecao"
              className="inline-flex items-center gap-1.5 rounded-lg bg-ocean-blue px-3.5 py-2 font-label-sm text-label-sm font-semibold text-pure-white no-underline shadow-sm transition-colors hover:bg-deep-navy"
            >
              <Icon nome="tune" className="text-[16px]" />
              <span>Gerenciar Coleção</span>
            </Link>
          )}
        </div>
      </div>

      {dados.progressos.length > 0 && (
        <div className="mt-space-md grid grid-cols-1 gap-space-sm sm:grid-cols-2 lg:grid-cols-3">
          {dados.progressos.map((progresso) => {
            const larguraBarra = Math.min(100, Math.max(0, progresso.percentual));
            return (
              <div
                key={progresso.colecao}
                className="rounded-xl border border-ice-border bg-surface-container-low/50 p-3.5"
              >
                <div className="flex items-center justify-between gap-2">
                  <div className="min-w-0">
                    <span className="block font-label-sm text-[10px] font-bold tracking-wider text-secondary uppercase">
                      {progresso.colecao}
                    </span>
                    <h3 className="truncate font-headline-sm text-sm font-semibold text-deep-navy">
                      {progresso.nomeColecao}
                    </h3>
                  </div>
                  <span className="rounded-full bg-sky-tint px-2 py-0.5 font-tabular-stat text-xs font-bold text-ocean-blue">
                    {progresso.percentual.toFixed(1)}%
                  </span>
                </div>

                <div className="mt-2 space-y-1">
                  <div className="flex items-center justify-between font-body-sm text-xs text-text-muted">
                    <span>Cartas distintas</span>
                    <span className="font-tabular-stat font-semibold text-deep-navy">
                      {progresso.cartasDistintasPossuidas} / {progresso.totalCatalogado}
                    </span>
                  </div>
                  <div className="h-1.5 w-full overflow-hidden rounded-full bg-surface-container">
                    <div
                      className="h-full rounded-full bg-ocean-blue"
                      style={{ width: `${larguraBarra}%` }}
                    />
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </section>
  );
}

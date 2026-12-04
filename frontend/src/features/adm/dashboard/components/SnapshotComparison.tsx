import { useQuery } from '@tanstack/react-query';
import { Icon } from '../../../../components/ui/Icon';
import { mensagemErro } from '../../../../lib/api';
import { consultaComparacao } from '../api/adminDashboardQueries';
import { formatarMetrica, formatarVariacao, rotuloMetrica } from '../types/adminDashboard.types';

/** Comparação de dois snapshots do mesmo tipo (T-P20, RN008). */
export function SnapshotComparison({
  codigos,
  onFechar,
}: {
  codigos: string[];
  onFechar: () => void;
}) {
  const comparacao = useQuery(consultaComparacao(codigos));

  return (
    <section
      aria-label="Comparação de snapshots"
      className="space-y-3 rounded-2xl border border-ocean-blue/30 bg-pure-white p-4 shadow-sm"
    >
      <div className="flex items-center justify-between">
        <h2 className="font-headline-md text-headline-sm text-deep-navy">
          {comparacao.data
            ? `${comparacao.data.primeiro.codigo} → ${comparacao.data.segundo.codigo}`
            : codigos.join(' → ')}
        </h2>
        <button
          type="button"
          onClick={onFechar}
          aria-label="Fechar comparação"
          className="rounded-lg p-1.5 text-secondary hover:bg-surface-container"
        >
          <Icon nome="close" className="text-[18px]" />
        </button>
      </div>
      {comparacao.isPending ? (
        <p className="font-body-sm text-body-sm text-text-muted">Comparando…</p>
      ) : comparacao.isError ? (
        <p
          role="alert"
          className="rounded-xl border border-status-critical-text/30 bg-status-critical-bg px-3 py-2 font-label-md text-label-md font-semibold text-status-critical-text"
        >
          {mensagemErro(comparacao.error)}
        </p>
      ) : (
        <table className="w-full text-left font-body-sm text-body-sm">
          <thead>
            <tr className="border-b border-ice-border font-label-sm text-label-sm text-secondary">
              <th className="px-2 py-2 font-semibold">Métrica</th>
              <th className="px-2 py-2 text-right font-semibold">
                {comparacao.data.primeiro.codigo}
              </th>
              <th className="px-2 py-2 text-right font-semibold">
                {comparacao.data.segundo.codigo}
              </th>
              <th className="px-2 py-2 text-right font-semibold">Variação</th>
            </tr>
          </thead>
          <tbody>
            {comparacao.data.linhas.map((linha) => {
              const variacao = linha.variacao === null ? null : Number(linha.variacao);
              return (
                <tr key={linha.metrica} className="border-b border-ice-border/60 last:border-0">
                  <td className="px-2 py-2 text-on-surface">{rotuloMetrica(linha.metrica)}</td>
                  <td className="px-2 py-2 text-right">
                    {formatarMetrica(linha.metrica, linha.valorPrimeiro)}
                  </td>
                  <td className="px-2 py-2 text-right">
                    {formatarMetrica(linha.metrica, linha.valorSegundo)}
                  </td>
                  <td className="px-2 py-2 text-right">
                    {variacao === null ? (
                      <span className="text-text-muted" title="O primeiro valor é zero">
                        —
                      </span>
                    ) : (
                      <span
                        className={`inline-flex items-center gap-0.5 font-semibold ${
                          variacao > 0
                            ? 'text-ocean-blue'
                            : variacao < 0
                              ? 'text-status-warning-text'
                              : 'text-text-muted'
                        }`}
                      >
                        {variacao !== 0 && (
                          <Icon
                            nome={variacao > 0 ? 'arrow_upward' : 'arrow_downward'}
                            className="text-[14px]"
                          />
                        )}
                        {formatarVariacao(variacao)}
                      </span>
                    )}
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      )}
    </section>
  );
}

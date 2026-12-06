import { Icon } from '../../../../components/ui/Icon';
import { ROTULO_CATEGORIA } from '../../catalog/types/adminCatalog.types';
import { formatarReal, formatarVariacao, type ItemRankingDto } from '../types/adminDashboard.types';
import { COR_SUPERFICIE, CORES_SERIE } from './chartUtils';

/** Mini série das unidades por grupo, sem eixo: só a forma da tendência. */
function Tendencia({ valores, rotulo }: { valores: number[]; rotulo: string }) {
  if (valores.length < 2) return null;
  const maximo = Math.max(1, ...valores);
  const pontos = valores.map(
    (v, i) => `${(i / (valores.length - 1)) * 76 + 2},${22 - (v / maximo) * 18}`,
  );
  const ultimo = pontos[pontos.length - 1].split(',');
  return (
    <svg width="80" height="24" role="img" aria-label={`Tendência de unidades de ${rotulo}`}>
      <polyline
        points={pontos.join(' ')}
        fill="none"
        stroke={CORES_SERIE[0]}
        strokeWidth="1.5"
        strokeLinejoin="round"
      />
      <circle
        cx={ultimo[0]}
        cy={ultimo[1]}
        r="2.5"
        fill={CORES_SERIE[0]}
        stroke={COR_SUPERFICIE}
        strokeWidth="1"
      />
    </svg>
  );
}

/** Ranking de produtos (RN002/RN003): posição, unidades e crescimento sobre o período anterior. */
export function ProductRankingTable({ ranking }: { ranking: ItemRankingDto[] }) {
  if (ranking.length === 0) {
    return (
      <p className="py-space-md text-center font-body-sm text-body-sm text-text-muted">
        Nenhuma venda no período.
      </p>
    );
  }
  return (
    <div className="overflow-x-auto">
      <table className="w-full min-w-[560px] text-left font-body-sm text-body-sm">
        <thead>
          <tr className="border-b border-ice-border font-label-sm text-label-sm text-secondary">
            <th className="px-2 py-2 font-semibold">#</th>
            <th className="px-2 py-2 font-semibold">Produto</th>
            <th className="px-2 py-2 font-semibold">Coleção</th>
            <th className="px-2 py-2 text-right font-semibold">Unidades</th>
            <th className="px-2 py-2 text-right font-semibold">Receita</th>
            <th className="px-2 py-2 text-right font-semibold">Crescimento</th>
            <th className="px-2 py-2 font-semibold">Tendência</th>
          </tr>
        </thead>
        <tbody>
          {ranking.map((item) => {
            const crescimento = item.crescimento === null ? null : Number(item.crescimento);
            return (
              <tr key={item.produto.sku} className="border-b border-ice-border/60 last:border-0">
                <td className="px-2 py-2 font-semibold text-deep-navy">{item.posicao}º</td>
                <td className="px-2 py-2">
                  <p className="font-semibold text-on-surface">{item.produto.nome}</p>
                  <p className="text-[11px] text-text-muted">
                    {item.produto.sku}
                    {item.produto.categoria && ` · ${ROTULO_CATEGORIA[item.produto.categoria]}`}
                  </p>
                </td>
                <td className="px-2 py-2 text-secondary">{item.produto.colecao ?? '—'}</td>
                <td className="px-2 py-2 text-right font-semibold text-on-surface">
                  {item.unidades}
                  <span className="block text-[11px] font-normal text-text-muted">
                    antes: {item.unidadesAnteriores}
                  </span>
                </td>
                <td className="px-2 py-2 text-right text-on-surface">
                  {formatarReal(item.receita)}
                </td>
                <td className="px-2 py-2 text-right">
                  {crescimento === null ? (
                    <span className="text-text-muted" title="Sem vendas no período anterior">
                      —
                    </span>
                  ) : (
                    <span
                      className={`inline-flex items-center gap-0.5 font-semibold ${
                        crescimento > 0
                          ? 'text-status-positive-text'
                          : crescimento < 0
                            ? 'text-error'
                            : 'text-text-muted'
                      }`}
                    >
                      {crescimento !== 0 && (
                        <Icon
                          nome={crescimento > 0 ? 'arrow_upward' : 'arrow_downward'}
                          className="text-[14px]"
                        />
                      )}
                      {formatarVariacao(crescimento)}
                    </span>
                  )}
                </td>
                <td className="px-2 py-2">
                  <Tendencia valores={item.unidadesPorGrupo} rotulo={item.produto.nome} />
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}

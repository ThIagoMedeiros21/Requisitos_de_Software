import { useState } from 'react';
import {
  formatarDataCurta,
  formatarReal,
  formatarRealCurto,
  type Granularidade,
  type PontoReceitaDto,
} from '../types/adminDashboard.types';
import {
  COR_GRADE,
  COR_LINHA_BASE,
  COR_PERIODO_ANTERIOR,
  COR_SUPERFICIE,
  CORES_SERIE,
  escala,
  indiceMaisProximo,
  marcasDoEixo,
  TINTA_SECUNDARIA,
  useLarguraDoContainer,
  xNoViewBox,
} from './chartUtils';

const LARGURA_PADRAO = 720;
const ALTURA = 260;
const MARGEM = { topo: 16, direita: 16, base: 32, esquerda: 64 };
const COR_ATUAL = CORES_SERIE[0];

function rotuloGrupo(grupo: string, granularidade: Granularidade) {
  return granularidade === 'SEMANA' ? `sem. ${formatarDataCurta(grupo)}` : formatarDataCurta(grupo);
}

/**
 * Receita líquida por grupo (RN001): período atual em azul com área a 10% e o
 * período anterior de mesma duração em cinza tracejado. Cruz de leitura com
 * dica ao passar o ponteiro e tabela equivalente para leitores de tela.
 */
export function RevenueChart({
  serie,
  granularidade,
}: {
  serie: PontoReceitaDto[];
  granularidade: Granularidade;
}) {
  const [ativo, definirAtivo] = useState<number | null>(null);
  const [ref, LARGURA] = useLarguraDoContainer<HTMLDivElement>(LARGURA_PADRAO);

  if (serie.length === 0) {
    return (
      <p className="py-space-lg text-center font-body-sm text-body-sm text-text-muted">
        Sem dados no período.
      </p>
    );
  }

  const atuais = serie.map((p) => Number(p.receita));
  const anteriores = serie.map((p) => Number(p.receitaAnterior));
  const marcas = marcasDoEixo(Math.max(...atuais, ...anteriores));
  const topo = marcas[marcas.length - 1];
  const x = escala([0, Math.max(1, serie.length - 1)], [MARGEM.esquerda, LARGURA - MARGEM.direita]);
  const y = escala([0, topo], [ALTURA - MARGEM.base, MARGEM.topo]);
  const posicoes = serie.map((_, i) =>
    serie.length === 1 ? (MARGEM.esquerda + LARGURA - MARGEM.direita) / 2 : x(i),
  );
  const linha = (valores: number[]) =>
    valores.map((v, i) => `${i === 0 ? 'M' : 'L'}${posicoes[i]},${y(v)}`).join(' ');
  const area = `${linha(atuais)} L${posicoes[posicoes.length - 1]},${y(0)} L${posicoes[0]},${y(0)} Z`;
  const passoRotulo = Math.max(1, Math.ceil(serie.length / 8));
  const ponto = ativo === null ? null : serie[ativo];

  return (
    <div className="space-y-2">
      <div
        className="flex flex-wrap items-center gap-4 font-label-sm text-label-sm text-secondary"
        aria-hidden="true"
      >
        <span className="inline-flex items-center gap-1.5">
          <span className="h-0.5 w-5 rounded" style={{ background: COR_ATUAL }} /> Período atual
        </span>
        <span className="inline-flex items-center gap-1.5">
          <svg width="20" height="4">
            <line
              x1="0"
              y1="2"
              x2="20"
              y2="2"
              stroke={COR_PERIODO_ANTERIOR}
              strokeWidth="2"
              strokeDasharray="4 3"
            />
          </svg>
          Período anterior
        </span>
      </div>
      <div className="relative" ref={ref}>
        <svg
          viewBox={`0 0 ${LARGURA} ${ALTURA}`}
          className="h-auto w-full"
          role="img"
          aria-label="Receita líquida por grupo, período atual e anterior"
        >
          {marcas.map((marca) => (
            <g key={marca}>
              <line
                x1={MARGEM.esquerda}
                x2={LARGURA - MARGEM.direita}
                y1={y(marca)}
                y2={y(marca)}
                stroke={marca === 0 ? COR_LINHA_BASE : COR_GRADE}
                strokeWidth={1}
              />
              <text
                x={MARGEM.esquerda - 8}
                y={y(marca) + 4}
                textAnchor="end"
                fontSize="11"
                fill={TINTA_SECUNDARIA}
              >
                {formatarRealCurto(marca)}
              </text>
            </g>
          ))}
          {serie.map((p, i) =>
            i % passoRotulo === 0 ? (
              <text
                key={p.grupo}
                x={posicoes[i]}
                y={ALTURA - 10}
                textAnchor="middle"
                fontSize="11"
                fill={TINTA_SECUNDARIA}
              >
                {rotuloGrupo(p.grupo, granularidade)}
              </text>
            ) : null,
          )}
          <path d={area} fill={COR_ATUAL} fillOpacity={0.1} />
          <path
            d={linha(anteriores)}
            fill="none"
            stroke={COR_PERIODO_ANTERIOR}
            strokeWidth={2}
            strokeDasharray="5 4"
            strokeLinejoin="round"
          />
          <path
            d={linha(atuais)}
            fill="none"
            stroke={COR_ATUAL}
            strokeWidth={2}
            strokeLinejoin="round"
          />
          {ativo !== null && (
            <g>
              <line
                x1={posicoes[ativo]}
                x2={posicoes[ativo]}
                y1={MARGEM.topo}
                y2={ALTURA - MARGEM.base}
                stroke={COR_LINHA_BASE}
                strokeWidth={1}
              />
              <circle
                cx={posicoes[ativo]}
                cy={y(anteriores[ativo])}
                r={4}
                fill={COR_PERIODO_ANTERIOR}
                stroke={COR_SUPERFICIE}
                strokeWidth={2}
              />
              <circle
                cx={posicoes[ativo]}
                cy={y(atuais[ativo])}
                r={5}
                fill={COR_ATUAL}
                stroke={COR_SUPERFICIE}
                strokeWidth={2}
              />
            </g>
          )}
          <rect
            x={MARGEM.esquerda - 8}
            y={MARGEM.topo}
            width={LARGURA - MARGEM.esquerda - MARGEM.direita + 16}
            height={ALTURA - MARGEM.topo - MARGEM.base}
            fill="transparent"
            onMouseMove={(evento) =>
              definirAtivo(indiceMaisProximo(posicoes, xNoViewBox(evento, LARGURA)))
            }
            onMouseLeave={() => definirAtivo(null)}
          />
        </svg>
        {ponto && ativo !== null && (
          <div
            role="tooltip"
            className="pointer-events-none absolute top-2 z-10 w-52 -translate-x-1/2 rounded-xl border border-ice-border bg-pure-white px-3 py-2 shadow-level-2"
            style={{ left: `${Math.min(85, Math.max(15, (posicoes[ativo] / LARGURA) * 100))}%` }}
          >
            <p className="font-label-sm text-label-sm font-semibold text-deep-navy">
              {rotuloGrupo(ponto.grupo, granularidade)}
            </p>
            <p className="flex justify-between font-body-sm text-[12px] text-on-surface">
              <span className="inline-flex items-center gap-1">
                <span className="h-2 w-2 rounded-full" style={{ background: COR_ATUAL }} /> Atual
              </span>
              <span className="font-semibold">{formatarReal(ponto.receita)}</span>
            </p>
            <p className="flex justify-between font-body-sm text-[12px] text-text-muted">
              <span className="inline-flex items-center gap-1">
                <span
                  className="h-2 w-2 rounded-full"
                  style={{ background: COR_PERIODO_ANTERIOR }}
                />
                {rotuloGrupo(ponto.grupoAnterior, granularidade)}
              </span>
              <span>{formatarReal(ponto.receitaAnterior)}</span>
            </p>
          </div>
        )}
      </div>
      <details className="font-body-sm text-body-sm text-text-muted">
        <summary className="cursor-pointer select-none">Ver dados em tabela</summary>
        <table className="mt-2 w-full text-left text-[12px]">
          <thead>
            <tr className="text-secondary">
              <th className="py-1">Grupo</th>
              <th className="py-1 text-right">Receita líquida</th>
              <th className="py-1">Grupo anterior</th>
              <th className="py-1 text-right">Receita anterior</th>
            </tr>
          </thead>
          <tbody>
            {serie.map((p) => (
              <tr key={p.grupo} className="border-t border-ice-border/60">
                <td className="py-1">{rotuloGrupo(p.grupo, granularidade)}</td>
                <td className="py-1 text-right">{formatarReal(p.receita)}</td>
                <td className="py-1">{rotuloGrupo(p.grupoAnterior, granularidade)}</td>
                <td className="py-1 text-right">{formatarReal(p.receitaAnterior)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </details>
    </div>
  );
}

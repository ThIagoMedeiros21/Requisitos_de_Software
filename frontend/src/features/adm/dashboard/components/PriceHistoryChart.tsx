import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { useDashboardUiStore } from '../../../../stores/dashboardUiStore';
import { consultaHistoricoPreco } from '../api/adminDashboardQueries';
import {
  formatarData,
  formatarDataCurta,
  formatarReal,
  formatarRealCurto,
  periodoInvalido,
  type ProdutoAnaliticoDto,
} from '../types/adminDashboard.types';
import {
  COR_GRADE,
  COR_LINHA_BASE,
  COR_SUPERFICIE,
  CORES_SERIE,
  escala,
  indiceMaisProximo,
  marcasDoEixo,
  TINTA_PRIMARIA,
  TINTA_SECUNDARIA,
  useLarguraDoContainer,
  xNoViewBox,
} from './chartUtils';

const LARGURA_PADRAO = 480;
const ALTURA = 200;
const MARGEM = { topo: 20, direita: 72, base: 28, esquerda: 60 };
const COR = CORES_SERIE[0];

function diasEntre(a: string, b: string) {
  return (Date.parse(b) - Date.parse(a)) / 86_400_000;
}

/**
 * Histórico de preço (RN004, T-P17): linha em degrau, um ponto por alteração
 * dentro do período, com o último preço rotulado ao lado.
 */
export function PriceHistoryChart({ produtos }: { produtos: ProdutoAnaliticoDto[] }) {
  const filtros = useDashboardUiStore((estado) => estado.filtros);
  const granularidade = useDashboardUiStore((estado) => estado.granularidade);
  const escolhido = useDashboardUiStore((estado) => estado.produtoPreco);
  const definirProduto = useDashboardUiStore((estado) => estado.definirProdutoPreco);
  const [ativo, definirAtivo] = useState<number | null>(null);
  const sku = escolhido || produtos[0]?.sku || '';
  const historico = useQuery({
    ...consultaHistoricoPreco(sku, { inicio: filtros.inicio, fim: filtros.fim }, granularidade),
    enabled: Boolean(sku) && !periodoInvalido(filtros),
  });
  const pontos = historico.data?.sku === sku ? historico.data.pontos : [];

  return (
    <div className="space-y-3">
      <label className="flex flex-col gap-1 font-label-sm text-label-sm text-secondary">
        Produto
        <select
          value={sku}
          onChange={(evento) => definirProduto(evento.target.value)}
          className="rounded-xl border border-steel-border bg-pure-white px-3 py-2 font-body-sm text-body-sm text-on-surface"
        >
          {produtos.length === 0 && <option value="">Nenhum produto</option>}
          {produtos.map((produto) => (
            <option key={produto.sku} value={produto.sku}>
              {produto.nome} ({produto.sku})
            </option>
          ))}
        </select>
      </label>
      {pontos.length === 0 ? (
        <p className="py-space-md text-center font-body-sm text-body-sm text-text-muted">
          {historico.isPending && sku ? 'Carregando…' : 'Sem alterações de preço no período'}
        </p>
      ) : (
        <GraficoDegrau pontos={pontos} ativo={ativo} definirAtivo={definirAtivo} />
      )}
    </div>
  );
}

function GraficoDegrau({
  pontos,
  ativo,
  definirAtivo,
}: {
  pontos: { data: string; preco: string }[];
  ativo: number | null;
  definirAtivo: (indice: number | null) => void;
}) {
  const [ref, LARGURA] = useLarguraDoContainer<HTMLDivElement>(LARGURA_PADRAO);
  const precos = pontos.map((p) => Number(p.preco));
  const marcas = marcasDoEixo(Math.max(...precos) * 1.1);
  const inicio = pontos[0].data;
  const fim = pontos[pontos.length - 1].data;
  const extensao = Math.max(1, diasEntre(inicio, fim));
  const x = escala([0, extensao], [MARGEM.esquerda, LARGURA - MARGEM.direita]);
  const y = escala([0, marcas[marcas.length - 1]], [ALTURA - MARGEM.base, MARGEM.topo]);
  const posicoes = pontos.map((p) =>
    pontos.length === 1 ? x(extensao / 2) : x(diasEntre(inicio, p.data)),
  );
  // Degrau: o preço vale até a próxima alteração (horizontal, depois vertical).
  const caminho = pontos
    .map((_, i) =>
      i === 0 ? `M${posicoes[0]},${y(precos[0])}` : `H${posicoes[i]} V${y(precos[i])}`,
    )
    .join(' ');
  const ultimo = pontos.length - 1;
  const ponto = ativo === null ? null : pontos[ativo];

  return (
    <div className="relative" ref={ref}>
      <svg
        viewBox={`0 0 ${LARGURA} ${ALTURA}`}
        className="h-auto w-full"
        role="img"
        aria-label="Histórico de preço"
      >
        {marcas.map((marca) => (
          <g key={marca}>
            <line
              x1={MARGEM.esquerda}
              x2={LARGURA - MARGEM.direita}
              y1={y(marca)}
              y2={y(marca)}
              stroke={marca === 0 ? COR_LINHA_BASE : COR_GRADE}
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
        <text
          x={posicoes[0]}
          y={ALTURA - 8}
          textAnchor="middle"
          fontSize="11"
          fill={TINTA_SECUNDARIA}
        >
          {formatarDataCurta(inicio)}
        </text>
        {ultimo > 0 && (
          <text
            x={posicoes[ultimo]}
            y={ALTURA - 8}
            textAnchor="middle"
            fontSize="11"
            fill={TINTA_SECUNDARIA}
          >
            {formatarDataCurta(fim)}
          </text>
        )}
        <path d={caminho} fill="none" stroke={COR} strokeWidth={2} strokeLinejoin="round" />
        {pontos.map((p, i) => (
          <circle
            key={p.data + i}
            cx={posicoes[i]}
            cy={y(precos[i])}
            r={ativo === i ? 6 : 4}
            fill={COR}
            stroke={COR_SUPERFICIE}
            strokeWidth={2}
          />
        ))}
        <text
          x={posicoes[ultimo] + 10}
          y={y(precos[ultimo]) + 4}
          fontSize="12"
          fontWeight={600}
          fill={TINTA_PRIMARIA}
        >
          {formatarReal(precos[ultimo])}
        </text>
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
          className="pointer-events-none absolute top-0 z-10 -translate-x-1/2 rounded-xl border border-ice-border bg-pure-white px-3 py-1.5 shadow-level-2"
          style={{ left: `${Math.min(80, Math.max(20, (posicoes[ativo] / LARGURA) * 100))}%` }}
        >
          <p className="font-label-sm text-[11px] text-text-muted">{formatarData(ponto.data)}</p>
          <p className="font-label-md text-label-md font-semibold text-deep-navy">
            {formatarReal(ponto.preco)}
          </p>
        </div>
      )}
      <p className="font-body-sm text-[12px] text-text-muted">
        Último preço: <strong className="text-on-surface">{formatarReal(precos[ultimo])}</strong> em{' '}
        {formatarData(fim)} · {pontos.length} {pontos.length === 1 ? 'alteração' : 'alterações'}
      </p>
    </div>
  );
}

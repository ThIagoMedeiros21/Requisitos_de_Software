import { useState } from 'react';
import { formatarReal, type VendaColecaoDto } from '../types/adminDashboard.types';
import {
  caminhoBarraHorizontal,
  COR_LINHA_BASE,
  CORES_SERIE,
  TINTA_PRIMARIA,
  TINTA_SECUNDARIA,
  useLarguraDoContainer,
} from './chartUtils';

const LARGURA_PADRAO = 480;
const ALTURA_LINHA = 32;
const ESPESSURA = 20;
const ROTULO = 96;
const VALOR = 96;

/** Receita por coleção (RN005): barras horizontais ordenadas, um só matiz, valor ao lado de cada barra. */
export function CollectionSalesChart({ colecoes }: { colecoes: VendaColecaoDto[] }) {
  const [ativa, definirAtiva] = useState<string | null>(null);
  const [ref, LARGURA] = useLarguraDoContainer<HTMLDivElement>(LARGURA_PADRAO);
  if (colecoes.length === 0) {
    return (
      <p className="py-space-md text-center font-body-sm text-body-sm text-text-muted">
        Nenhuma coleção vendida.
      </p>
    );
  }
  const ordenadas = [...colecoes].sort((a, b) => Number(b.receita) - Number(a.receita));
  const maximo = Math.max(1, ...ordenadas.map((c) => Number(c.receita)));
  const larguraUtil = LARGURA - ROTULO - VALOR;
  const altura = ordenadas.length * ALTURA_LINHA;
  return (
    <div ref={ref}>
      <svg
        viewBox={`0 0 ${LARGURA} ${altura}`}
        className="h-auto w-full"
        role="img"
        aria-label="Receita líquida por coleção"
      >
        <line x1={ROTULO} x2={ROTULO} y1={0} y2={altura} stroke={COR_LINHA_BASE} />
        {ordenadas.map((colecao, i) => {
          const largura = Math.max(0, (Number(colecao.receita) / maximo) * larguraUtil);
          const y = i * ALTURA_LINHA + (ALTURA_LINHA - ESPESSURA) / 2;
          const destacada = ativa === null || ativa === colecao.colecao;
          return (
            <g
              key={colecao.colecao}
              onMouseEnter={() => definirAtiva(colecao.colecao)}
              onMouseLeave={() => definirAtiva(null)}
            >
              <title>{`${colecao.colecao}: ${formatarReal(colecao.receita)}`}</title>
              <rect
                x={0}
                y={i * ALTURA_LINHA}
                width={LARGURA}
                height={ALTURA_LINHA}
                fill="transparent"
              />
              <text
                x={ROTULO - 8}
                y={y + ESPESSURA / 2 + 4}
                textAnchor="end"
                fontSize="12"
                fill={TINTA_SECUNDARIA}
              >
                {colecao.colecao}
              </text>
              {largura > 0 && (
                <path
                  d={caminhoBarraHorizontal(ROTULO, y, largura, ESPESSURA)}
                  fill={CORES_SERIE[0]}
                  fillOpacity={destacada ? 1 : 0.35}
                />
              )}
              <text
                x={ROTULO + largura + 6}
                y={y + ESPESSURA / 2 + 4}
                fontSize="12"
                fontWeight={600}
                fill={TINTA_PRIMARIA}
              >
                {formatarReal(colecao.receita)}
              </text>
            </g>
          );
        })}
      </svg>
    </div>
  );
}

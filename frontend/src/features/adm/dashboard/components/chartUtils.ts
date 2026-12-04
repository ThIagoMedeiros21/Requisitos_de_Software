import { type MouseEvent, useLayoutEffect, useRef, useState } from 'react';

/**
 * Base comum dos gráficos SVG do dashboard (skill dataviz): paleta validada,
 * tintas de texto e grade, escala linear e marcas de eixo "redondas".
 */
export const CORES_SERIE = ['#257de0', '#f47230', '#00b894'] as const;
export const COR_PERIODO_ANTERIOR = '#a3a3a3';
export const TINTA_PRIMARIA = '#191919';
export const TINTA_SECUNDARIA = '#666666';
export const COR_GRADE = '#e7e7e7';
export const COR_LINHA_BASE = '#c2c2c2';
export const COR_SUPERFICIE = '#ffffff';

/** Marcas de eixo em passos 1, 2, 2,5 ou 5 × 10ⁿ, começando em zero. */
export function marcasDoEixo(maximo: number, quantidade = 4): number[] {
  if (!(maximo > 0)) {
    return [0, 1];
  }
  const passoBruto = maximo / quantidade;
  const magnitude = 10 ** Math.floor(Math.log10(passoBruto));
  const passo =
    [1, 2, 2.5, 5, 10].map((m) => m * magnitude).find((p) => p >= passoBruto) ?? passoBruto;
  const marcas: number[] = [];
  for (let valor = 0; valor < maximo + passo * 0.999; valor += passo) {
    marcas.push(Number(valor.toFixed(6)));
  }
  return marcas;
}

export function escala(dominio: [number, number], faixa: [number, number]) {
  const [d0, d1] = dominio;
  const [f0, f1] = faixa;
  const largura = d1 - d0 || 1;
  return (valor: number) => f0 + ((valor - d0) / largura) * (f1 - f0);
}

/** Índice do ponto mais próximo do ponteiro, a partir da posição relativa (0–1) no SVG. */
export function indiceMaisProximo(posicoes: number[], x: number): number {
  let melhor = 0;
  posicoes.forEach((p, i) => {
    if (Math.abs(p - x) < Math.abs(posicoes[melhor] - x)) melhor = i;
  });
  return melhor;
}

/** Converte a coordenada do evento para o sistema do viewBox. */
export function xNoViewBox(evento: MouseEvent<SVGElement>, larguraViewBox: number): number {
  const svg = evento.currentTarget.ownerSVGElement ?? (evento.currentTarget as SVGSVGElement);
  const caixa = svg.getBoundingClientRect();
  if (caixa.width === 0) return 0;
  return ((evento.clientX - caixa.left) / caixa.width) * larguraViewBox;
}

/** Caminho de barra com cantos arredondados só na ponta (4px), reto na linha de base. */
export function caminhoBarraHorizontal(
  x: number,
  y: number,
  largura: number,
  altura: number,
  raio = 4,
): string {
  const r = Math.min(raio, largura, altura / 2);
  return `M${x},${y} H${x + largura - r} Q${x + largura},${y} ${x + largura},${y + r} V${y + altura - r} Q${x + largura},${y + altura} ${x + largura - r},${y + altura} H${x} Z`;
}

/**
 * Largura real do contêiner, para desenhar o SVG na escala 1:1 (o texto não
 * cresce com a tela). Sem ResizeObserver (testes), fica a largura padrão.
 */
export function useLarguraDoContainer<T extends HTMLElement>(padrao: number) {
  const ref = useRef<T>(null);
  const [largura, definirLargura] = useState(padrao);
  useLayoutEffect(() => {
    const elemento = ref.current;
    if (!elemento || typeof ResizeObserver === 'undefined') return;
    const observador = new ResizeObserver(([entrada]) => {
      if (entrada.contentRect.width > 0)
        definirLargura(Math.max(280, Math.round(entrada.contentRect.width)));
    });
    observador.observe(elemento);
    return () => observador.disconnect();
  }, []);
  return [ref, largura] as const;
}

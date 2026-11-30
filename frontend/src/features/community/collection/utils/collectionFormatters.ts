import type { OpcaoEnumDto } from '../types/collection.types';

const SIGLAS_IDIOMA_PADRAO: Record<string, string> = {
  Português: 'PT-BR',
  PORTUGUES: 'PT-BR',
  Inglês: 'EN',
  INGLES: 'EN',
  Japonês: 'JP',
  JAPONES: 'JP',
};

const SIGLAS_CONDICAO_PADRAO: Record<string, string> = {
  Mint: 'MT',
  MINT: 'MT',
  'Near Mint': 'NM',
  NEAR_MINT: 'NM',
  'Slightly Played': 'SP',
  SLIGHTLY_PLAYED: 'SP',
  'Moderately Played': 'MP',
  MODERATELY_PLAYED: 'MP',
  Played: 'PL',
  PLAYED: 'PL',
};

export function formatarPrecoBrl(valor: number): string {
  return valor.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

export function ehValuationSemCotacao(
  valorEstimado: number | null | undefined,
  parcial: boolean,
): boolean {
  return valorEstimado === null || valorEstimado === undefined || (valorEstimado === 0 && parcial);
}

export function obterSiglaIdioma(valor: string, opcoes?: OpcaoEnumDto[]): string {
  const encontrada = opcoes?.find(
    (opcao) => opcao.rotulo === valor || opcao.codigo === valor || opcao.sigla === valor,
  );
  if (encontrada) {
    return encontrada.sigla;
  }
  return SIGLAS_IDIOMA_PADRAO[valor] ?? valor;
}

export function obterSiglaCondicao(valor: string, opcoes?: OpcaoEnumDto[]): string {
  const encontrada = opcoes?.find(
    (opcao) => opcao.rotulo === valor || opcao.codigo === valor || opcao.sigla === valor,
  );
  if (encontrada) {
    return encontrada.sigla;
  }
  return SIGLAS_CONDICAO_PADRAO[valor] ?? valor;
}

export function classePontoCorCarta(cor: string): string {
  const normalizada = cor.trim().toLowerCase();
  if (normalizada.includes('vermelh') || normalizada.includes('red')) {
    return 'bg-red-500';
  }
  if (normalizada.includes('verd') || normalizada.includes('green')) {
    return 'bg-emerald-500';
  }
  if (normalizada.includes('azul') || normalizada.includes('blue')) {
    return 'bg-blue-600';
  }
  if (normalizada.includes('rox') || normalizada.includes('purple')) {
    return 'bg-purple-600';
  }
  if (normalizada.includes('pret') || normalizada.includes('black')) {
    return 'bg-slate-800';
  }
  if (normalizada.includes('amarel') || normalizada.includes('yellow')) {
    return 'bg-amber-400';
  }
  return 'bg-ocean-blue';
}

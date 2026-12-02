export type FonteRecomendacao = 'COMBINADO' | 'HISTORICO' | 'PREFERENCIAS' | 'POPULARES';

export type OrdenacaoRecomendacao = 'RELEVANCIA' | 'MENOR_PRECO' | 'MAIOR_PRECO' | 'NOME_AZ';

export type AbaRecomendacoes = 'PARA_VOCE' | 'POPULARES';

export type FaixaPrecoPreset = '' | 'ATE_50' | '50_150' | '150_MAIS' | 'PERSONALIZADA';

export interface InsightsRecurso {
  colecaoFavorita: string | null;
  categoriaMaisComprada: string | null;
  faixaPrecoPreferida: string | null;
  precoMedioHistorico: number | null;
}

export interface PreferenciasUsuarioRecurso {
  cadastradas: boolean;
  colecoes: string[];
  cores: string[];
  tipos: string[];
  raridades: string[];
  precoMinimo: number | null;
  precoMaximo: number | null;
}

export interface PreferenciasUsuarioRequisicao {
  colecoes: string[] | null;
  cores: string[] | null;
  tipos: string[] | null;
  raridades: string[] | null;
  precoMinimo: number | null;
  precoMaximo: number | null;
}

export interface OpcoesFiltroRecurso {
  colecoes: string[];
  cores: string[];
  raridades: string[];
  tipos: string[];
}

export interface RecomendacaoItemRecurso {
  produtoId: string;
  cartaId: string;
  colecaoId: string | null;
  nome: string;
  condicao: string | null;
  cor: string | null;
  raridade: string | null;
  tipoCarta: string | null;
  precoAtual: number;
  quantidadeDisponivel: number;
  pontuacao: number | null;
  pontuacaoHistorico: number | null;
  pontuacaoPreferencias: number | null;
  jaComprada: boolean;
  fonte: FonteRecomendacao | string;
  motivo: string;
  criteriosAtendidos: string[];
  posicaoPopular: number | null;
  card_set_id: string;
  card_name: string;
  set_id: string;
  set_name: string;
  rarity: string;
  card_color: string;
  card_type: string;
  card_cost: string;
  card_power: string;
  sub_types: string;
  counter_amount: number;
  attribute: string;
  market_price: number;
  inventory_price: number;
  card_image_id: string;
  card_image: string;
}

export interface RecomendacoesPaginaRecurso {
  fonte: FonteRecomendacao | string;
  pesoHistorico: number;
  pesoPreferencias: number;
  insights: InsightsRecurso;
  preferencias: PreferenciasUsuarioRecurso;
  recomendacoes: RecomendacaoItemRecurso[];
  opcoesFiltro: OpcoesFiltroRecurso;
}

export interface FiltrosRecomendacaoConsulta {
  colecao?: string;
  cor?: string;
  raridade?: string;
  tipo?: string;
  precoMin?: string | number;
  precoMax?: string | number;
  ordenacao?: OrdenacaoRecomendacao;
}

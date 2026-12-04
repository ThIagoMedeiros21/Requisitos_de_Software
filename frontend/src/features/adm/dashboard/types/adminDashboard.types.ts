import type { CategoriaProduto } from '../../catalog/types/adminCatalog.types';

export type { CategoriaProduto };

/** Autorizações do dashboard, publicadas em `/backend/autenticacao` (RN009). */
export interface DashboardAdmAutorizacoes {
  buscar: boolean;
  exportar: boolean;
}

export type Granularidade = 'DIA' | 'SEMANA';

export type TipoEventoNegocio =
  | 'PEDIDO_CRIADO'
  | 'VENDA'
  | 'REEMBOLSO'
  | 'TRANSACAO_REVOGADA'
  | 'FALHA_PAGAMENTO'
  | 'PRECO_ALTERADO';

export type TipoDashboard = 'VENDAS_RECEITA' | 'CATALOGO_ESTOQUE';

/** Filtros da barra única do dashboard (T-P16). Strings vazias significam "sem filtro". */
export interface FiltrosDashboard {
  inicio: string;
  fim: string;
  colecao: string;
  tipoEvento: TipoEventoNegocio | '';
  categoria: CategoriaProduto | '';
}

export interface TaxaDto {
  ocorrencias: number;
  total: number;
  percentual: string;
}

export interface PontoReceitaDto {
  grupo: string;
  receita: string;
  grupoAnterior: string;
  receitaAnterior: string;
}

export interface ProdutoAnaliticoDto {
  sku: string;
  nome: string;
  colecao: string | null;
  categoria: CategoriaProduto | null;
}

export interface ItemRankingDto {
  posicao: number;
  produto: ProdutoAnaliticoDto;
  unidades: number;
  unidadesAnteriores: number;
  crescimento: string | null;
  receita: string;
  unidadesPorGrupo: number[];
}

export interface VendaColecaoDto {
  colecao: string;
  receita: string;
}

export interface FatiaCategoriaDto {
  categoria: CategoriaProduto;
  receita: string;
  percentual: string;
}

export interface PainelDto {
  inicio: string;
  fim: string;
  inicioAnterior: string;
  fimAnterior: string;
  granularidade: Granularidade;
  receitaLiquida: string;
  receitaLiquidaAnterior: string;
  variacaoReceitaLiquida: string | null;
  ticketMedio: string;
  taxaFalha: TaxaDto;
  taxaReembolso: TaxaDto;
  pedidos: number;
  pedidosPagos: number;
  unidadesVendidas: number;
  totalEventos: number;
  serie: PontoReceitaDto[];
  ranking: ItemRankingDto[];
  colecoes: VendaColecaoDto[];
  categorias: FatiaCategoriaDto[];
}

export interface PontoPrecoDto {
  data: string;
  preco: string;
}

export interface HistoricoPrecoDto {
  sku: string;
  pontos: PontoPrecoDto[];
  agrupados: PontoPrecoDto[];
}

export interface OpcoesDashboardDto {
  colecoes: string[];
  categorias: CategoriaProduto[];
  tiposEvento: TipoEventoNegocio[];
  produtos: ProdutoAnaliticoDto[];
  tiposDashboard: TipoDashboard[];
}

export interface MetricaDto {
  nome: string;
  valor: string;
}

export interface PreviaSnapshotDto {
  metricas: MetricaDto[];
  totalRegistros: number;
}

export interface SnapshotDto {
  codigo: string;
  tipo: TipoDashboard;
  inicio: string;
  fim: string;
  colecao: string | null;
  tipoEvento: TipoEventoNegocio | null;
  categoria: CategoriaProduto | null;
  granularidade: Granularidade;
  tabelaDestino: string;
  totalRegistros: number;
  hash: string;
  versaoEsquema: string;
  exportadoEm: string;
  exportadoPor: string;
  metricas: MetricaDto[];
}

export interface LinhaComparacaoDto {
  metrica: string;
  valorPrimeiro: string;
  valorSegundo: string;
  variacao: string | null;
}

export interface ComparacaoSnapshotsDto {
  primeiro: SnapshotDto;
  segundo: SnapshotDto;
  linhas: LinhaComparacaoDto[];
}

export interface ExportacaoEntrada {
  tipo: TipoDashboard;
  tabelaDestino: string;
}

export const PREFIXO_DESTINO = 'analitico.';

export const ROTULO_TIPO_EVENTO: Record<TipoEventoNegocio, string> = {
  PEDIDO_CRIADO: 'Pedido criado',
  VENDA: 'Venda',
  REEMBOLSO: 'Reembolso',
  TRANSACAO_REVOGADA: 'Transação revogada',
  FALHA_PAGAMENTO: 'Falha de pagamento',
  PRECO_ALTERADO: 'Preço alterado',
};

export const ROTULO_TIPO_DASHBOARD: Record<TipoDashboard, string> = {
  VENDAS_RECEITA: 'Vendas e receita',
  CATALOGO_ESTOQUE: 'Catálogo e estoque',
};

export const ROTULO_GRANULARIDADE: Record<Granularidade, string> = {
  DIA: 'Dia',
  SEMANA: 'Semana',
};

/** Métricas monetárias; as demais são contagens ou percentuais. */
const METRICAS_DINHEIRO = new Set([
  'receitaLiquida',
  'receitaLiquidaAnterior',
  'ticketMedio',
  'valorEmEstoque',
]);
const METRICAS_PERCENTUAIS = new Set(['variacaoReceitaLiquida', 'taxaFalha', 'taxaReembolso']);

export const ROTULO_METRICA: Record<string, string> = {
  receitaLiquida: 'Receita líquida',
  receitaLiquidaAnterior: 'Receita líquida do período anterior',
  variacaoReceitaLiquida: 'Variação da receita líquida',
  ticketMedio: 'Ticket médio',
  taxaFalha: 'Taxa de falha',
  taxaReembolso: 'Taxa de reembolso',
  pedidos: 'Pedidos',
  pedidosPagos: 'Pedidos pagos',
  unidadesVendidas: 'Unidades vendidas',
  totalCadastrado: 'Produtos cadastrados',
  valorEmEstoque: 'Valor em estoque',
  estoqueBaixo: 'Produtos com estoque baixo',
  esgotados: 'Produtos esgotados',
  ocultos: 'Produtos ocultos',
};

export function rotuloMetrica(nome: string): string {
  return ROTULO_METRICA[nome] ?? nome;
}

export function formatarReal(valor: string | number): string {
  const numero = typeof valor === 'number' ? valor : Number(valor);
  return numero.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

export function formatarRealCurto(valor: number): string {
  if (Math.abs(valor) >= 1000) {
    return `R$ ${(valor / 1000).toLocaleString('pt-BR', { maximumFractionDigits: 1 })} mil`;
  }
  return `R$ ${valor.toLocaleString('pt-BR', { maximumFractionDigits: 0 })}`;
}

export function formatarPercentual(valor: string | number): string {
  const numero = typeof valor === 'number' ? valor : Number(valor);
  return `${numero.toLocaleString('pt-BR', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}%`;
}

/** Variação com sinal explícito: "+12,50%" ou "−3,10%". */
export function formatarVariacao(valor: string | number): string {
  const numero = typeof valor === 'number' ? valor : Number(valor);
  const sinal = numero > 0 ? '+' : numero < 0 ? '−' : '';
  return `${sinal}${formatarPercentual(Math.abs(numero))}`;
}

export function formatarMetrica(nome: string, valor: string): string {
  if (METRICAS_DINHEIRO.has(nome)) return formatarReal(valor);
  if (METRICAS_PERCENTUAIS.has(nome)) return formatarPercentual(valor);
  return Number(valor).toLocaleString('pt-BR', { maximumFractionDigits: 2 });
}

export function formatarData(data: string): string {
  const [ano, mes, dia] = data.split('-');
  return `${dia}/${mes}/${ano}`;
}

export function formatarDataCurta(data: string): string {
  const [, mes, dia] = data.split('-');
  return `${dia}/${mes}`;
}

export function formatarDataHora(instante: string): string {
  return new Date(instante).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });
}

export function periodoInvalido(filtros: Pick<FiltrosDashboard, 'inicio' | 'fim'>): boolean {
  return Boolean(filtros.inicio && filtros.fim && filtros.inicio > filtros.fim);
}

export const MENSAGEM_PERIODO_INVALIDO = 'A data inicial não pode ser posterior à data final.';

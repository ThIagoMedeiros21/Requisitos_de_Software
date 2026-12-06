import type { IAgregadoAutorizacoes } from '../../../auth/api/authApi';

/** Contratos do BFF da Gestão de pedidos (T2 · adm/F003), rotas `/backend/adm/pedido/**`. */

export type StatusPedidoAdm =
  | 'CRIADO'
  | 'PAGO'
  | 'ENVIADO'
  | 'ENTREGUE'
  | 'CANCELADO'
  | 'REEMBOLSADO'
  | 'ESTORNADO';

export type StatusPagamentoAdm = 'PENDENTE' | 'APROVADO' | 'REEMBOLSADO' | 'REVOGADO';
export type StatusCustodia = 'RETIDA' | 'LIBERADA' | 'DEVOLVIDA';
export type PrioridadeDespacho = 'NORMAL' | 'ALTA';
export type TipoEncerramento = 'CANCELAMENTO' | 'REEMBOLSO' | 'ESTORNO';
export type TipoLancamentoCarteira = 'CREDITO_ENTREGA' | 'DEBITO_REEMBOLSO';

/** Flags `pedidoAdm` de `/backend/autenticacao` (RN009). */
export interface PedidoAdmAutorizacoes extends IAgregadoAutorizacoes {
  despachar: boolean;
  entregar: boolean;
  encerrar: boolean;
}

export interface PedidoItemDto {
  numero: string;
  cliente: string;
  email: string;
  criadoEm: string;
  total: string;
  status: StatusPedidoAdm;
  statusPagamento: StatusPagamentoAdm;
  prioridade: PrioridadeDespacho;
}

export interface PesquisaPedidoDto {
  total: number;
  pagina: number;
  tamanho: number;
  contagemPorStatus: Record<StatusPedidoAdm, number>;
  itens: PedidoItemDto[];
}

export interface LancamentoDto {
  tipo: TipoLancamentoCarteira;
  valor: string;
  pedido: string;
  ocorridoEm: string;
}

export interface CarteiraDto {
  codigo: string;
  saldo: string;
  lancamentos: LancamentoDto[];
}

export interface AcoesPedidoDto {
  despachar: boolean;
  registrarRastreio: boolean;
  confirmarEntrega: boolean;
  cancelar: boolean;
  reembolsar: boolean;
  revogarTransacao: boolean;
}

export interface PedidoDto {
  numero: string;
  cliente: string | null;
  email: string | null;
  comprador: string;
  metodoPagamento: string;
  criadoEm: string;
  pagoEm: string | null;
  status: StatusPedidoAdm;
  statusPagamento: StatusPagamentoAdm;
  prioridade: PrioridadeDespacho;
  custodia: StatusCustodia | null;
  valorCustodia: string | null;
  subtotal: string | null;
  frete: string | null;
  desconto: string | null;
  total: string;
  itens: { produto: string; nome: string; quantidade: number; precoUnitario: string; subtotal: string }[];
  endereco: {
    logradouro: string;
    numero: string;
    complemento: string | null;
    bairro: string;
    cidade: string;
    uf: string;
    cep: string;
  } | null;
  despacho: {
    transportadora: string;
    codigoRastreio: string;
    dataEnvio: string;
    previsaoEntrega: string;
  } | null;
  rastreio: { descricao: string; local: string; ocorridoEm: string }[];
  comprovante: { recebedor: string; entregueEm: string; assinatura: string } | null;
  encerramento: {
    tipo: TipoEncerramento;
    motivo: string | null;
    responsavel: string | null;
    ocorridoEm: string;
  } | null;
  acoes: AcoesPedidoDto;
}

export interface DespachoEntrada {
  transportadora: string;
  codigoRastreio: string;
  dataEnvio: string;
  previsaoEntrega: string;
}

export interface RastreioEntrada {
  descricao: string;
  local: string;
  ocorridoEm: string;
}

export interface EntregaEntrada {
  recebedor: string;
  entregueEm: string;
  assinatura: string;
}

/** Abas da tela T-P09; "Outros" agrupa criados, cancelados e estornados. */
export type AbaPedidos = 'PAGO' | 'ENVIADO' | 'ENTREGUE' | 'REEMBOLSADO' | 'OUTROS';
export const STATUS_OUTROS: StatusPedidoAdm[] = ['CRIADO', 'CANCELADO', 'ESTORNADO'];

export interface FiltrosPedidos {
  aba: AbaPedidos;
  statusOutros: StatusPedidoAdm;
  inicio: string;
  fim: string;
  termo: string;
  pagina: number;
  tamanho: number;
}

export const ROTULO_STATUS: Record<StatusPedidoAdm, string> = {
  CRIADO: 'Criado',
  PAGO: 'Pago',
  ENVIADO: 'Enviado',
  ENTREGUE: 'Entregue',
  CANCELADO: 'Cancelado',
  REEMBOLSADO: 'Reembolsado',
  ESTORNADO: 'Estornado',
};

export const ROTULO_PAGAMENTO: Record<StatusPagamentoAdm, string> = {
  PENDENTE: 'Pendente',
  APROVADO: 'Aprovado',
  REEMBOLSADO: 'Reembolsado',
  REVOGADO: 'Revogado',
};

export const ROTULO_CUSTODIA: Record<StatusCustodia, string> = {
  RETIDA: 'Retida',
  LIBERADA: 'Liberada',
  DEVOLVIDA: 'Devolvida',
};

export const ROTULO_ENCERRAMENTO: Record<TipoEncerramento, string> = {
  CANCELAMENTO: 'Cancelamento',
  REEMBOLSO: 'Reembolso',
  ESTORNO: 'Estorno (transação revogada)',
};

export const TRANSPORTADORAS = ['Correios', 'Jadlog', 'Loggi', 'Total Express'] as const;

export const SUGESTOES_RASTREIO = ['Objeto postado', 'Objeto em trânsito', 'Saiu para entrega'] as const;

/** Classes do selo de cada status, só com tokens do Design System. */
export const CLASSE_STATUS: Record<StatusPedidoAdm, string> = {
  CRIADO: 'bg-surface-container text-secondary',
  PAGO: 'bg-sky-tint text-ocean-blue',
  ENVIADO: 'bg-status-warning-bg text-status-warning-text',
  ENTREGUE: 'bg-status-positive-bg text-status-positive-text',
  CANCELADO: 'bg-surface-container text-secondary',
  REEMBOLSADO: 'bg-status-critical-bg text-status-critical-text',
  ESTORNADO: 'bg-status-critical-bg text-status-critical-text',
};

export function formatarReal(valor: string | number): string {
  const numero = typeof valor === 'number' ? valor : Number(valor);
  return numero.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

export function formatarDataHora(instante: string): string {
  return new Date(instante).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });
}

export function formatarData(data: string): string {
  const [ano, mes, dia] = data.split('-');
  return `${dia}/${mes}/${ano}`;
}

/** `datetime-local` → ISO-8601 com fuso, como o backend espera (Instant). */
export function paraInstante(valorLocal: string): string {
  return new Date(valorLocal).toISOString();
}

/** Agora no formato aceito por `<input type="datetime-local">`. */
export function agoraLocal(): string {
  const agora = new Date();
  agora.setMinutes(agora.getMinutes() - agora.getTimezoneOffset());
  return agora.toISOString().slice(0, 16);
}

export function hojeLocal(): string {
  return agoraLocal().slice(0, 10);
}

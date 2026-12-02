import { chamarApi } from '../../../../lib/api';
import type {
  CarteiraDto,
  DespachoEntrada,
  EntregaEntrada,
  FiltrosPedidos,
  PedidoDto,
  PesquisaPedidoDto,
  RastreioEntrada,
} from '../types/adminOrders.types';

const BASE = '/backend/adm/pedido';

function rota(numero: string, acao: string) {
  return `${BASE}/${encodeURIComponent(numero)}/${acao}`;
}

function postar<T>(url: string, corpo: unknown = {}) {
  return chamarApi<T>(url, { method: 'POST', corpo });
}

export function pesquisarPedidos(filtros: FiltrosPedidos) {
  const params = new URLSearchParams();
  params.set('status', filtros.aba === 'OUTROS' ? filtros.statusOutros : filtros.aba);
  if (filtros.inicio) params.set('inicio', filtros.inicio);
  if (filtros.fim) params.set('fim', filtros.fim);
  if (filtros.termo.trim()) params.set('termo', filtros.termo.trim());
  params.set('pagina', String(filtros.pagina));
  params.set('tamanho', String(filtros.tamanho));
  return chamarApi<PesquisaPedidoDto>(`${BASE}/pesquisa?${params.toString()}`);
}

export const consultarCarteira = () => chamarApi<CarteiraDto>(`${BASE}/carteira`);
export const visualizarPedido = (numero: string) => chamarApi<PedidoDto>(rota(numero, 'visualizacao'));

export const despacharPedido = (numero: string, entrada: DespachoEntrada) =>
  postar<PedidoDto>(rota(numero, 'despachar'), entrada);
export const registrarRastreio = (numero: string, entrada: RastreioEntrada) =>
  postar<PedidoDto>(rota(numero, 'rastreio'), entrada);
export const confirmarEntrega = (numero: string, entrada: EntregaEntrada) =>
  postar<PedidoDto>(rota(numero, 'entregar'), entrada);
export const cancelarPedido = (numero: string, motivo: string) =>
  postar<PedidoDto>(rota(numero, 'cancelar'), { motivo });
export const reembolsarPedido = (numero: string, motivo: string) =>
  postar<PedidoDto>(rota(numero, 'reembolsar'), { motivo });
export const revogarTransacao = (numero: string) => postar<PedidoDto>(rota(numero, 'revogar-transacao'));

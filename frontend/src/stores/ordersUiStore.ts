import { create } from 'zustand';
import type { AbaPedidos, FiltrosPedidos, StatusPedidoAdm } from '../features/adm/orders/types/adminOrders.types';

/** Faixa de resultado exibida após uma ação sobre o pedido (T-P09/T-P10). */
export interface ResultadoPedido {
  tipo: 'sucesso' | 'aviso' | 'critico';
  mensagem: string;
}

/** Modal aberto na tela de detalhes (T-P11 a T-P15). */
export type ModalPedido =
  | 'despachar'
  | 'rastreio'
  | 'entregar'
  | 'cancelar'
  | 'reembolsar'
  | 'revogar'
  | null;

interface EstadoOrdersUi {
  filtros: FiltrosPedidos;
  modal: ModalPedido;
  resultado: ResultadoPedido | null;
  definirAba: (aba: AbaPedidos) => void;
  definirStatusOutros: (status: StatusPedidoAdm) => void;
  definirPeriodo: (inicio: string, fim: string) => void;
  definirTermo: (termo: string) => void;
  irParaPagina: (pagina: number) => void;
  limparFiltros: () => void;
  abrirModal: (modal: Exclude<ModalPedido, null>) => void;
  fecharModal: () => void;
  mostrarResultado: (resultado: ResultadoPedido) => void;
  limparResultado: () => void;
  resetarEstadoUi: () => void;
}

export const TAMANHO_PAGINA_PEDIDOS = 10;

const filtrosIniciais: FiltrosPedidos = {
  aba: 'PAGO',
  statusOutros: 'CRIADO',
  inicio: '',
  fim: '',
  termo: '',
  pagina: 0,
  tamanho: TAMANHO_PAGINA_PEDIDOS,
};

const estadoInicial = {
  filtros: filtrosIniciais,
  modal: null as ModalPedido,
  resultado: null,
};

export const useOrdersUiStore = create<EstadoOrdersUi>((set) => ({
  ...estadoInicial,
  // Mudar aba ou filtro sempre volta para a primeira página.
  definirAba: (aba) => set((s) => ({ filtros: { ...s.filtros, aba, pagina: 0 } })),
  definirStatusOutros: (statusOutros) =>
    set((s) => ({ filtros: { ...s.filtros, statusOutros, pagina: 0 } })),
  definirPeriodo: (inicio, fim) => set((s) => ({ filtros: { ...s.filtros, inicio, fim, pagina: 0 } })),
  definirTermo: (termo) => set((s) => ({ filtros: { ...s.filtros, termo, pagina: 0 } })),
  irParaPagina: (pagina) => set((s) => ({ filtros: { ...s.filtros, pagina: Math.max(0, pagina) } })),
  limparFiltros: () => set((s) => ({ filtros: { ...filtrosIniciais, aba: s.filtros.aba } })),
  abrirModal: (modal) => set({ modal }),
  fecharModal: () => set({ modal: null }),
  mostrarResultado: (resultado) => set({ resultado }),
  limparResultado: () => set({ resultado: null }),
  resetarEstadoUi: () => set(estadoInicial),
}));

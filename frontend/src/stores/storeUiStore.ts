import { create } from 'zustand';
import type {
  MetodoPagamento,
  ModalidadeFrete,
  OrdenacaoCatalogo,
  OrdenacaoPedidos,
  TipoProdutoLoja,
} from '../features/store/checkout/types/store.types';

export type TipoFiltroCatalogo = 'TODOS' | TipoProdutoLoja;

export interface EstadoStoreUi {
  termoBuscaCatalogo: string;
  tipoFiltro: TipoFiltroCatalogo;
  colecaoFiltro: string;
  corFiltro: string;
  raridadeFiltro: string;
  precoMin: string;
  precoMax: string;
  ordenacaoCatalogo: OrdenacaoCatalogo;
  paginaCatalogo: number;
  cepSimulacao: string;
  modalSelecionarEnderecoAberto: boolean;
  modalNovoEnderecoAberto: boolean;
  enderecoEditandoId: string | null;
  enderecoSelecionadoId: string | null;
  modalidadeFrete: ModalidadeFrete;
  metodoPagamento: MetodoPagamento;
  pedidoAtivoId: string | null;
  filtroStatusPedidos: string;
  termoBuscaPedidos: string;
  ordenacaoPedidos: OrdenacaoPedidos;
  feedbackRecente: string | null;
  definirTermoBuscaCatalogo: (termo: string) => void;
  definirTipoFiltro: (tipo: TipoFiltroCatalogo) => void;
  definirColecaoFiltro: (colecao: string) => void;
  definirCorFiltro: (cor: string) => void;
  definirRaridadeFiltro: (raridade: string) => void;
  definirPrecoMin: (precoMin: string) => void;
  definirPrecoMax: (precoMax: string) => void;
  definirOrdenacaoCatalogo: (ordenacao: OrdenacaoCatalogo) => void;
  definirPaginaCatalogo: (pagina: number) => void;
  limparFiltrosCatalogo: () => void;
  definirCepSimulacao: (cep: string) => void;
  abrirModalSelecionarEndereco: () => void;
  fecharModalSelecionarEndereco: () => void;
  abrirModalNovoEndereco: (enderecoId?: string | null) => void;
  fecharModalNovoEndereco: () => void;
  definirEnderecoSelecionadoId: (enderecoId: string | null) => void;
  definirModalidadeFrete: (modalidade: ModalidadeFrete) => void;
  definirMetodoPagamento: (metodo: MetodoPagamento) => void;
  definirPedidoAtivoId: (pedidoId: string | null) => void;
  definirFiltroStatusPedidos: (status: string) => void;
  definirTermoBuscaPedidos: (termo: string) => void;
  definirOrdenacaoPedidos: (ordenacao: OrdenacaoPedidos) => void;
  definirFeedbackRecente: (mensagem: string | null) => void;
  resetarEstadoUi: () => void;
}

const estadoInicial = {
  termoBuscaCatalogo: '',
  tipoFiltro: 'TODOS' as TipoFiltroCatalogo,
  colecaoFiltro: '',
  corFiltro: '',
  raridadeFiltro: '',
  precoMin: '',
  precoMax: '',
  ordenacaoCatalogo: 'RECENTES' as OrdenacaoCatalogo,
  paginaCatalogo: 1,
  cepSimulacao: '',
  modalSelecionarEnderecoAberto: false,
  modalNovoEnderecoAberto: false,
  enderecoEditandoId: null as string | null,
  enderecoSelecionadoId: null as string | null,
  modalidadeFrete: 'PAC' as ModalidadeFrete,
  metodoPagamento: 'PIX' as MetodoPagamento,
  pedidoAtivoId: null as string | null,
  filtroStatusPedidos: 'TODOS',
  termoBuscaPedidos: '',
  ordenacaoPedidos: 'RECENTES' as OrdenacaoPedidos,
  feedbackRecente: null as string | null,
};

/**
 * Store Zustand estritamente para estado efêmero de UI da funcionalidade R2 (Comprar produto).
 * Todo estado remoto permanece no TanStack Query (`clienteConsultas`).
 */
export const useStoreUiStore = create<EstadoStoreUi>((set) => ({
  ...estadoInicial,
  definirTermoBuscaCatalogo: (termoBuscaCatalogo) =>
    set({ termoBuscaCatalogo, paginaCatalogo: 1 }),
  definirTipoFiltro: (tipoFiltro) => set({ tipoFiltro, paginaCatalogo: 1 }),
  definirColecaoFiltro: (colecaoFiltro) => set({ colecaoFiltro, paginaCatalogo: 1 }),
  definirCorFiltro: (corFiltro) => set({ corFiltro, paginaCatalogo: 1 }),
  definirRaridadeFiltro: (raridadeFiltro) => set({ raridadeFiltro, paginaCatalogo: 1 }),
  definirPrecoMin: (precoMin) => set({ precoMin, paginaCatalogo: 1 }),
  definirPrecoMax: (precoMax) => set({ precoMax, paginaCatalogo: 1 }),
  definirOrdenacaoCatalogo: (ordenacaoCatalogo) => set({ ordenacaoCatalogo, paginaCatalogo: 1 }),
  definirPaginaCatalogo: (paginaCatalogo) => set({ paginaCatalogo: Math.max(1, paginaCatalogo) }),
  limparFiltrosCatalogo: () =>
    set({
      termoBuscaCatalogo: '',
      tipoFiltro: 'TODOS',
      colecaoFiltro: '',
      corFiltro: '',
      raridadeFiltro: '',
      precoMin: '',
      precoMax: '',
      ordenacaoCatalogo: 'RECENTES',
      paginaCatalogo: 1,
    }),
  definirCepSimulacao: (cepSimulacao) => set({ cepSimulacao }),
  abrirModalSelecionarEndereco: () => set({ modalSelecionarEnderecoAberto: true }),
  fecharModalSelecionarEndereco: () => set({ modalSelecionarEnderecoAberto: false }),
  abrirModalNovoEndereco: (enderecoId = null) =>
    set({
      modalNovoEnderecoAberto: true,
      enderecoEditandoId: enderecoId ?? null,
    }),
  fecharModalNovoEndereco: () =>
    set({
      modalNovoEnderecoAberto: false,
      enderecoEditandoId: null,
    }),
  definirEnderecoSelecionadoId: (enderecoSelecionadoId) => set({ enderecoSelecionadoId }),
  definirModalidadeFrete: (modalidadeFrete) => set({ modalidadeFrete }),
  definirMetodoPagamento: (metodoPagamento) => set({ metodoPagamento }),
  definirPedidoAtivoId: (pedidoAtivoId) => set({ pedidoAtivoId }),
  definirFiltroStatusPedidos: (filtroStatusPedidos) => set({ filtroStatusPedidos }),
  definirTermoBuscaPedidos: (termoBuscaPedidos) => set({ termoBuscaPedidos }),
  definirOrdenacaoPedidos: (ordenacaoPedidos) => set({ ordenacaoPedidos }),
  definirFeedbackRecente: (feedbackRecente) => set({ feedbackRecente }),
  resetarEstadoUi: () => set(estadoInicial),
}));

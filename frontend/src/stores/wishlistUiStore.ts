import { create } from 'zustand';
import type {
  FiltroDisponibilidadeWishlist,
  FiltroPublicaWishlist,
  OrdenacaoWishlist,
} from '../features/store/wishlist/types/wishlist.types';

export interface EstadoWishlistUi {
  filtroDisponibilidade: FiltroDisponibilidadeWishlist;
  ordenacao: OrdenacaoWishlist;
  modalAdicionarAberto: boolean;
  itemEmEdicaoId: string | null;
  cartaPreSelecionadaId: string | null;
  condicaoPreSelecionada: string | null;
  gavetaAlertasAberta: boolean;
  modalPresenteItemId: string | null;
  filtroPublica: FiltroPublicaWishlist;
  bannerFeedback: string | null;
  itemRecemAdicionadoId: string | null;
  definirFiltroDisponibilidade: (filtro: FiltroDisponibilidadeWishlist) => void;
  definirOrdenacao: (ordenacao: OrdenacaoWishlist) => void;
  abrirModalAdicionar: (cartaId?: string | null, condicao?: string | null) => void;
  abrirModalEdicao: (itemId: string) => void;
  fecharModalAdicionar: () => void;
  abrirGavetaAlertas: () => void;
  fecharGavetaAlertas: () => void;
  abrirModalPresente: (itemId: string) => void;
  fecharModalPresente: () => void;
  definirFiltroPublica: (filtro: FiltroPublicaWishlist) => void;
  definirBannerFeedback: (mensagem: string | null, itemId?: string | null) => void;
  limparBannerFeedback: () => void;
  resetarEstadoUi: () => void;
}

const estadoInicial = {
  filtroDisponibilidade: 'TODOS' as FiltroDisponibilidadeWishlist,
  ordenacao: 'RECENTES' as OrdenacaoWishlist,
  modalAdicionarAberto: false,
  itemEmEdicaoId: null as string | null,
  cartaPreSelecionadaId: null as string | null,
  condicaoPreSelecionada: null as string | null,
  gavetaAlertasAberta: false,
  modalPresenteItemId: null as string | null,
  filtroPublica: 'TODOS' as FiltroPublicaWishlist,
  bannerFeedback: null as string | null,
  itemRecemAdicionadoId: null as string | null,
};

/**
 * Store Zustand estritamente para estado efêmero de UI da funcionalidade R4 (Wishlist).
 * Dados persistidos do servidor permanecem exclusivamente no TanStack Query (`clienteConsultas`).
 */
export const useWishlistUiStore = create<EstadoWishlistUi>((set) => ({
  ...estadoInicial,
  definirFiltroDisponibilidade: (filtroDisponibilidade) => set({ filtroDisponibilidade }),
  definirOrdenacao: (ordenacao) => set({ ordenacao }),
  abrirModalAdicionar: (cartaId = null, condicao = null) =>
    set({
      modalAdicionarAberto: true,
      itemEmEdicaoId: null,
      cartaPreSelecionadaId: cartaId ?? null,
      condicaoPreSelecionada: condicao ?? null,
    }),
  abrirModalEdicao: (itemId) =>
    set({
      modalAdicionarAberto: true,
      itemEmEdicaoId: itemId,
      cartaPreSelecionadaId: null,
      condicaoPreSelecionada: null,
    }),
  fecharModalAdicionar: () =>
    set({
      modalAdicionarAberto: false,
      itemEmEdicaoId: null,
      cartaPreSelecionadaId: null,
      condicaoPreSelecionada: null,
    }),
  abrirGavetaAlertas: () => set({ gavetaAlertasAberta: true }),
  fecharGavetaAlertas: () => set({ gavetaAlertasAberta: false }),
  abrirModalPresente: (itemId) => set({ modalPresenteItemId: itemId }),
  fecharModalPresente: () => set({ modalPresenteItemId: null }),
  definirFiltroPublica: (filtroPublica) => set({ filtroPublica }),
  definirBannerFeedback: (bannerFeedback, itemId = null) =>
    set({ bannerFeedback, itemRecemAdicionadoId: itemId ?? null }),
  limparBannerFeedback: () => set({ bannerFeedback: null, itemRecemAdicionadoId: null }),
  resetarEstadoUi: () => set(estadoInicial),
}));

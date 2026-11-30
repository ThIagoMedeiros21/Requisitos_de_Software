import { create } from 'zustand';

export interface ItemColecaoEditavel {
  cartaId: string;
  card_set_id: string;
  card_name: string;
  set_id: string;
  set_name: string;
  idioma: string;
  condicao: string;
  quantidade: number;
  observacoes: string | null;
}

export interface BannerFeedbackColecao {
  tipo: 'sucesso' | 'info';
  titulo: string;
  detalhe: string;
  cartaId?: string;
  idioma?: string;
  condicao?: string;
}

export interface EstadoCollectionUi {
  modalAdicionarAberto: boolean;
  itemEmEdicao: ItemColecaoEditavel | null;
  termoBuscaModal: string;
  colecaoFiltroModal: string;
  termoBuscaBinder: string;
  colecaoFiltro: string;
  idiomaFiltro: string;
  condicaoFiltro: string;
  feedbackRecente: BannerFeedbackColecao | null;
  abrirModalAdicionar: () => void;
  abrirModalEdicao: (item: ItemColecaoEditavel) => void;
  fecharModal: () => void;
  definirTermoBuscaModal: (termo: string) => void;
  definirColecaoFiltroModal: (colecao: string) => void;
  definirTermoBuscaBinder: (termo: string) => void;
  definirColecaoFiltro: (colecao: string) => void;
  definirIdiomaFiltro: (idioma: string) => void;
  definirCondicaoFiltro: (condicao: string) => void;
  limparFiltrosBinder: () => void;
  definirFeedbackRecente: (feedback: BannerFeedbackColecao | null) => void;
  limparFeedbackRecente: () => void;
  resetarEstadoUi: () => void;
}

const estadoInicial = {
  modalAdicionarAberto: false,
  itemEmEdicao: null as ItemColecaoEditavel | null,
  termoBuscaModal: '',
  colecaoFiltroModal: '',
  termoBuscaBinder: '',
  colecaoFiltro: '',
  idiomaFiltro: '',
  condicaoFiltro: '',
  feedbackRecente: null as BannerFeedbackColecao | null,
};

/**
 * Store Zustand estritamente para estado efêmero de UI da funcionalidade R1 (Minha coleção).
 * Todo estado remoto permanece no TanStack Query (`clienteConsultas`).
 */
export const useCollectionUiStore = create<EstadoCollectionUi>((set) => ({
  ...estadoInicial,
  abrirModalAdicionar: () =>
    set({
      modalAdicionarAberto: true,
      itemEmEdicao: null,
      termoBuscaModal: '',
      colecaoFiltroModal: '',
    }),
  abrirModalEdicao: (itemEmEdicao) =>
    set({
      modalAdicionarAberto: true,
      itemEmEdicao,
      termoBuscaModal: '',
      colecaoFiltroModal: itemEmEdicao.set_id,
    }),
  fecharModal: () =>
    set({
      modalAdicionarAberto: false,
      itemEmEdicao: null,
      termoBuscaModal: '',
      colecaoFiltroModal: '',
    }),
  definirTermoBuscaModal: (termoBuscaModal) => set({ termoBuscaModal }),
  definirColecaoFiltroModal: (colecaoFiltroModal) => set({ colecaoFiltroModal }),
  definirTermoBuscaBinder: (termoBuscaBinder) => set({ termoBuscaBinder }),
  definirColecaoFiltro: (colecaoFiltro) => set({ colecaoFiltro }),
  definirIdiomaFiltro: (idiomaFiltro) => set({ idiomaFiltro }),
  definirCondicaoFiltro: (condicaoFiltro) => set({ condicaoFiltro }),
  limparFiltrosBinder: () =>
    set({
      termoBuscaBinder: '',
      colecaoFiltro: '',
      idiomaFiltro: '',
      condicaoFiltro: '',
    }),
  definirFeedbackRecente: (feedbackRecente) => set({ feedbackRecente }),
  limparFeedbackRecente: () => set({ feedbackRecente: null }),
  resetarEstadoUi: () => set(estadoInicial),
}));

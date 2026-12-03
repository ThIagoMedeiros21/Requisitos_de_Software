import { create } from 'zustand';
import type {
  AbaRecomendacoes,
  FaixaPrecoPreset,
  OrdenacaoRecomendacao,
} from '../features/store/recommendations/types/recommendations.types';

export interface EstadoRecommendationsUi {
  abaAtiva: AbaRecomendacoes;
  modalPreferenciasAberto: boolean;
  cartaMotivoAbertaId: string | null;
  colecaoFiltro: string;
  corFiltro: string;
  tipoFiltro: string;
  raridadeFiltro: string;
  faixaPrecoFiltro: FaixaPrecoPreset;
  precoMinFiltro: string;
  precoMaxFiltro: string;
  ordenacao: OrdenacaoRecomendacao;
  definirAbaAtiva: (aba: AbaRecomendacoes) => void;
  abrirModalPreferencias: () => void;
  fecharModalPreferencias: () => void;
  alternarCartaMotivo: (cartaId: string) => void;
  fecharCartaMotivo: () => void;
  definirColecaoFiltro: (colecao: string) => void;
  definirCorFiltro: (cor: string) => void;
  definirTipoFiltro: (tipo: string) => void;
  definirRaridadeFiltro: (raridade: string) => void;
  definirFaixaPrecoFiltro: (faixa: FaixaPrecoPreset) => void;
  definirPrecoMinFiltro: (precoMin: string) => void;
  definirPrecoMaxFiltro: (precoMax: string) => void;
  definirOrdenacao: (ordenacao: OrdenacaoRecomendacao) => void;
  limparFiltros: () => void;
  resetarEstadoUi: () => void;
}

const estadoFiltrosInicial = {
  colecaoFiltro: '',
  corFiltro: '',
  tipoFiltro: '',
  raridadeFiltro: '',
  faixaPrecoFiltro: '' as FaixaPrecoPreset,
  precoMinFiltro: '',
  precoMaxFiltro: '',
  ordenacao: 'RELEVANCIA' as OrdenacaoRecomendacao,
};

const estadoInicial = {
  abaAtiva: 'PARA_VOCE' as AbaRecomendacoes,
  modalPreferenciasAberto: false,
  cartaMotivoAbertaId: null as string | null,
  ...estadoFiltrosInicial,
};

function faixaPorPreset(preset: FaixaPrecoPreset): {
  precoMinFiltro: string;
  precoMaxFiltro: string;
} {
  switch (preset) {
    case 'ATE_50':
      return { precoMinFiltro: '', precoMaxFiltro: '50' };
    case '50_150':
      return { precoMinFiltro: '50', precoMaxFiltro: '150' };
    case '150_MAIS':
      return { precoMinFiltro: '150', precoMaxFiltro: '' };
    case 'PERSONALIZADA':
      return { precoMinFiltro: '', precoMaxFiltro: '' };
    default:
      return { precoMinFiltro: '', precoMaxFiltro: '' };
  }
}

/**
 * Store Zustand estritamente para estado efêmero de UI da funcionalidade R3 (Recomendação de cartas).
 * Dados do servidor permanecem exclusivamente no TanStack Query (`clienteConsultas`).
 */
export const useRecommendationsUiStore = create<EstadoRecommendationsUi>((set) => ({
  ...estadoInicial,
  definirAbaAtiva: (abaAtiva) => set({ abaAtiva, cartaMotivoAbertaId: null }),
  abrirModalPreferencias: () => set({ modalPreferenciasAberto: true }),
  fecharModalPreferencias: () => set({ modalPreferenciasAberto: false }),
  alternarCartaMotivo: (cartaId) =>
    set((estado) => ({
      cartaMotivoAbertaId: estado.cartaMotivoAbertaId === cartaId ? null : cartaId,
    })),
  fecharCartaMotivo: () => set({ cartaMotivoAbertaId: null }),
  definirColecaoFiltro: (colecaoFiltro) => set({ colecaoFiltro }),
  definirCorFiltro: (corFiltro) => set({ corFiltro }),
  definirTipoFiltro: (tipoFiltro) => set({ tipoFiltro }),
  definirRaridadeFiltro: (raridadeFiltro) => set({ raridadeFiltro }),
  definirFaixaPrecoFiltro: (faixaPrecoFiltro) =>
    set(() => {
      if (faixaPrecoFiltro === 'PERSONALIZADA') {
        return { faixaPrecoFiltro };
      }
      const { precoMinFiltro, precoMaxFiltro } = faixaPorPreset(faixaPrecoFiltro);
      return {
        faixaPrecoFiltro,
        precoMinFiltro,
        precoMaxFiltro,
      };
    }),
  definirPrecoMinFiltro: (precoMinFiltro) =>
    set((estado) => ({
      precoMinFiltro,
      faixaPrecoFiltro:
        precoMinFiltro.trim() || estado.precoMaxFiltro.trim() ? 'PERSONALIZADA' : '',
    })),
  definirPrecoMaxFiltro: (precoMaxFiltro) =>
    set((estado) => ({
      precoMaxFiltro,
      faixaPrecoFiltro:
        estado.precoMinFiltro.trim() || precoMaxFiltro.trim() ? 'PERSONALIZADA' : '',
    })),
  definirOrdenacao: (ordenacao) => set({ ordenacao }),
  limparFiltros: () => set({ ...estadoFiltrosInicial }),
  resetarEstadoUi: () => set(estadoInicial),
}));

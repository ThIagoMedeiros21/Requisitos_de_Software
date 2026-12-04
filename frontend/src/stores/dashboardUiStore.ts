import { create } from 'zustand';
import type {
  FiltrosDashboard,
  Granularidade,
  TipoDashboard,
} from '../features/adm/dashboard/types/adminDashboard.types';

/** Faixa de resultado da exportação de snapshot (T-P18), no padrão da T1. */
export interface ResultadoDashboard {
  tipo: 'sucesso' | 'aviso' | 'critico';
  mensagem: string;
}

/** Limite de seleção da comparação de snapshots (RN008). */
export const MAXIMO_SNAPSHOTS_SELECIONADOS = 2;

interface EstadoDashboardUi {
  filtros: FiltrosDashboard;
  granularidade: Granularidade;
  produtoPreco: string;
  modalExportarAberto: boolean;
  resultado: ResultadoDashboard | null;
  tipoSnapshots: TipoDashboard | '';
  selecionados: string[];
  definirFiltro: <K extends keyof FiltrosDashboard>(campo: K, valor: FiltrosDashboard[K]) => void;
  limparFiltros: () => void;
  definirGranularidade: (granularidade: Granularidade) => void;
  definirProdutoPreco: (sku: string) => void;
  abrirExportar: () => void;
  fecharExportar: () => void;
  mostrarResultado: (resultado: ResultadoDashboard) => void;
  limparResultado: () => void;
  definirTipoSnapshots: (tipo: TipoDashboard | '') => void;
  alternarSelecao: (codigo: string) => void;
  limparSelecao: () => void;
  resetarEstadoUi: () => void;
}

const filtrosIniciais: FiltrosDashboard = {
  inicio: '',
  fim: '',
  colecao: '',
  tipoEvento: '',
  categoria: '',
};

const estadoInicial = {
  filtros: filtrosIniciais,
  granularidade: 'DIA' as Granularidade,
  produtoPreco: '',
  modalExportarAberto: false,
  resultado: null,
  tipoSnapshots: '' as TipoDashboard | '',
  selecionados: [] as string[],
};

export const useDashboardUiStore = create<EstadoDashboardUi>((set) => ({
  ...estadoInicial,
  definirFiltro: (campo, valor) => set((s) => ({ filtros: { ...s.filtros, [campo]: valor } })),
  limparFiltros: () => set({ filtros: filtrosIniciais }),
  definirGranularidade: (granularidade) => set({ granularidade }),
  definirProdutoPreco: (produtoPreco) => set({ produtoPreco }),
  abrirExportar: () => set({ modalExportarAberto: true }),
  fecharExportar: () => set({ modalExportarAberto: false }),
  mostrarResultado: (resultado) => set({ resultado }),
  limparResultado: () => set({ resultado: null }),
  // Trocar o tipo esvazia a seleção: só se comparam snapshots do mesmo tipo.
  definirTipoSnapshots: (tipoSnapshots) => set({ tipoSnapshots, selecionados: [] }),
  alternarSelecao: (codigo) =>
    set((s) => {
      if (s.selecionados.includes(codigo)) {
        return { selecionados: s.selecionados.filter((c) => c !== codigo) };
      }
      if (s.selecionados.length >= MAXIMO_SNAPSHOTS_SELECIONADOS) {
        return s;
      }
      return { selecionados: [...s.selecionados, codigo] };
    }),
  limparSelecao: () => set({ selecionados: [] }),
  resetarEstadoUi: () => set(estadoInicial),
}));
